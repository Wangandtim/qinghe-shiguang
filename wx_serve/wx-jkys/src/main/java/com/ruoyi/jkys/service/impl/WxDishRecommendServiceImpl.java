package com.ruoyi.jkys.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.jkys.domain.RecommendPage;
import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.domain.WxUserinfo;
import com.ruoyi.jkys.service.IWxDishRecommendService;
import com.ruoyi.jkys.service.IWxDishService;
import com.ruoyi.jkys.service.IWxUserLikeService;
import com.ruoyi.jkys.service.IWxUserinfoService;

/**
 * 菜品内容推荐：同餐次、烹饪方式、标签、营养向量、配料 Jaccard。
 */
@Service
public class WxDishRecommendServiceImpl implements IWxDishRecommendService
{
    private static final double W_MEAL_TYPE = 0.25;
    private static final double W_COOKING = 0.10;
    private static final double W_TAGS = 0.25;
    private static final double W_NUTRITION = 0.25;
    private static final double W_INGREDIENTS = 0.15;

    private static final int MAX_GROUP_PER_PAGE = 2;
    private static final int GOAL_WINDOW = 3;
    private static final double DIVERSITY_PENALTY = 0.30;
    private static final String[] PROTEIN_VEG_KEYWORDS = {
        "鸡", "猪", "牛", "羊", "鱼", "虾", "蟹", "蛋", "奶",
        "豆腐", "豆浆", "黄豆", "绿豆", "赤小豆", "黑豆",
        "菜", "瓜", "茄", "椒", "菇", "笋", "萝卜", "菠菜",
        "芹菜", "番茄", "西兰花", "海带", "木耳", "藕"
    };

    private static final List<String> MEAL_ORDER =
        Arrays.asList("早餐", "午餐", "晚餐", "加餐");

    @Autowired
    private IWxDishService wxDishService;

    @Autowired
    private IWxUserLikeService wxUserLikeService;

    @Autowired
    private IWxUserinfoService wxUserinfoService;

    @Override
    public List<WxDish> recommendSimilarDishes(Long dishId, String userNk, int limit)
    {
        if (dishId == null || limit <= 0)
        {
            return Collections.emptyList();
        }
        List<WxDish> all = wxDishService.selectWxDishList(new WxDish());
        WxDish target = all.stream()
            .filter(dish -> dishId.equals(dish.getDishId()))
            .findFirst()
            .orElse(null);
        if (target == null)
        {
            return Collections.emptyList();
        }
        Set<Long> liked = new HashSet<>(wxUserLikeService.selectLikedIds(userNk, "dish"));
        NutritionNormalizer normalizer = new NutritionNormalizer(all);
        return all.stream()
            .filter(dish -> !dishId.equals(dish.getDishId()))
            .filter(dish -> !liked.contains(dish.getDishId()))
            .map(dish -> new ScoredDish(dish, similarity(target, dish, normalizer)))
            .sorted(SCORE_ORDER)
            .limit(limit)
            .map(scored -> scored.dish)
            .collect(Collectors.toList());
    }

    @Override
    public RecommendPage<WxDish> recommendDishesForYou(String userNk, int pageNum, int pageSize)
    {
        int pageNo = Math.max(1, pageNum);
        int size = Math.min(50, Math.max(1, pageSize));
        List<WxDish> all = wxDishService.selectWxDishList(new WxDish());
        if (!StringUtils.isEmpty(userNk))
        {
            Set<Long> liked = new HashSet<>(wxUserLikeService.selectLikedIds(userNk, "dish"));
            List<WxDish> seeds = all.stream()
                .filter(dish -> liked.contains(dish.getDishId()))
                .collect(Collectors.toList());
            if (!seeds.isEmpty())
            {
                NutritionNormalizer normalizer = new NutritionNormalizer(all);
                List<ScoredDish> scored = all.stream()
                    .filter(dish -> !liked.contains(dish.getDishId()))
                    .map(dish -> new ScoredDish(dish, averageSimilarity(seeds, dish, normalizer)))
                    .sorted(SCORE_ORDER)
                    .collect(Collectors.toList());
                List<WxDish> diversified = diversifyPersonalizedDishes(scored, size);
                ensureGoalDish(diversified);
                RecommendPage<WxDish> result = paginate(diversified, pageNo, size);
                result.setPersonalized(true);
                return result;
            }
        }
        String goal = goalOf(userNk);
        List<WxDish> cold = coldStart(all, goal, new NutritionNormalizer(all));
        ensureGoalDish(cold);
        RecommendPage<WxDish> result = paginate(cold, pageNo, size);
        result.setPersonalized(false);
        return result;
    }

    private double averageSimilarity(List<WxDish> seeds, WxDish candidate, NutritionNormalizer normalizer)
    {
        double total = 0.0;
        for (WxDish seed : seeds)
        {
            total += similarity(seed, candidate, normalizer);
        }
        return total / seeds.size();
    }

    private double similarity(WxDish left, WxDish right, NutritionNormalizer normalizer)
    {
        double score = 0.0;
        if (Objects.equals(left.getMealType(), right.getMealType()))
        {
            score += W_MEAL_TYPE;
        }
        if (Objects.equals(left.getCookingMethod(), right.getCookingMethod()))
        {
            score += W_COOKING;
        }
        score += W_TAGS * jaccard(tagSet(left.getDishTags()), tagSet(right.getDishTags()));
        score += W_INGREDIENTS * jaccard(ingredientSet(left.getDishIngredients()),
            ingredientSet(right.getDishIngredients()));
        score += W_NUTRITION * normalizer.similarity(left, right);
        return score;
    }

    private List<WxDish> coldStart(List<WxDish> all, String goal, NutritionNormalizer normalizer)
    {
        List<String> preferred = preferredTags(goal);
        List<ScoredDish> scored = new ArrayList<>();
        for (WxDish dish : all)
        {
            Set<String> tags = tagSet(dish.getDishTags());
            double matched = preferred.isEmpty() ? 0.0
                : preferred.stream().filter(tags::contains).count() * 1.0 / preferred.size();
            double lowKcal = 1.0 - normalizer.normalizedKcal(dish);
            scored.add(new ScoredDish(dish, 0.7 * matched + 0.3 * lowKcal));
        }
        scored.sort(SCORE_ORDER);
        return diversify(scored.stream().map(item -> item.dish).collect(Collectors.toList()));
    }

    /**
     * 个性化菜品按页做 MMR 重排：同餐次惩罚 + 单页同餐次上限。
     */
    private List<WxDish> diversifyPersonalizedDishes(List<ScoredDish> ordered, int pageSize)
    {
        List<ScoredDish> remaining = new ArrayList<>(ordered);
        List<WxDish> result = new ArrayList<>();
        while (!remaining.isEmpty())
        {
            int target = Math.min(pageSize, remaining.size());
            List<ScoredDish> block = new ArrayList<>();
            Map<String, Integer> groupCounts = new LinkedHashMap<>();
            while (block.size() < target)
            {
                ScoredDish best = null;
                double bestAdjusted = -Double.MAX_VALUE;
                for (ScoredDish candidate : remaining)
                {
                    String group = dishGroup(candidate.dish);
                    int count = groupCounts.getOrDefault(group, 0);
                    if (count >= MAX_GROUP_PER_PAGE)
                    {
                        continue;
                    }
                    double adjusted = candidate.score - DIVERSITY_PENALTY * count;
                    if (best == null || adjusted > bestAdjusted
                        || (adjusted == bestAdjusted
                            && Long.compare(candidate.dish.getDishId(), best.dish.getDishId()) < 0))
                    {
                        best = candidate;
                        bestAdjusted = adjusted;
                    }
                }
                if (best == null)
                {
                    break;
                }
                block.add(best);
                remaining.remove(best);
                groupCounts.merge(dishGroup(best.dish), 1, Integer::sum);
            }
            while (block.size() < target)
            {
                ScoredDish best = highestScoreDish(remaining);
                block.add(best);
                remaining.remove(best);
            }
            block.forEach(item -> result.add(item.dish));
        }
        return result;
    }

    private ScoredDish highestScoreDish(List<ScoredDish> dishes)
    {
        ScoredDish best = null;
        for (ScoredDish item : dishes)
        {
            if (best == null || item.score > best.score
                || (item.score == best.score
                    && Long.compare(item.dish.getDishId(), best.dish.getDishId()) < 0))
            {
                best = item;
            }
        }
        return best;
    }

    /**
     * 首屏 3 个推荐里至少放一个蛋白/蔬菜类菜品。
     */
    private void ensureGoalDish(List<WxDish> ordered)
    {
        int window = Math.min(GOAL_WINDOW, ordered.size());
        for (int index = 0; index < window; index++)
        {
            if (isProteinOrVegDish(ordered.get(index)))
            {
                return;
            }
        }
        for (int index = window; index < ordered.size(); index++)
        {
            if (isProteinOrVegDish(ordered.get(index)))
            {
                WxDish goal = ordered.remove(index);
                ordered.add(0, goal);
                return;
            }
        }
    }

    private boolean isProteinOrVegDish(WxDish dish)
    {
        if (dish.getDishTags() != null && dish.getDishTags().contains("高蛋白"))
        {
            return true;
        }
        String ingredients = dish.getDishIngredients();
        if (ingredients == null)
        {
            return false;
        }
        for (String keyword : PROTEIN_VEG_KEYWORDS)
        {
            if (ingredients.contains(keyword))
            {
                return true;
            }
        }
        return false;
    }

    private String dishGroup(WxDish dish)
    {
        return dish.getMealType() == null ? "其他" : dish.getMealType();
    }

    private RecommendPage<WxDish> paginate(List<WxDish> ordered, int pageNum, int pageSize)
    {
        int from = Math.min(ordered.size(), (pageNum - 1) * pageSize);
        int to = Math.min(ordered.size(), from + pageSize);
        List<WxDish> rows = from >= to ? Collections.emptyList() : ordered.subList(from, to);
        return new RecommendPage<>(new ArrayList<>(rows), ordered.size(), pageNum, pageSize);
    }

    private List<WxDish> diversify(List<WxDish> ordered)
    {
        Map<String, List<WxDish>> groups = new LinkedHashMap<>();
        for (String meal : MEAL_ORDER)
        {
            groups.put(meal, new ArrayList<>());
        }
        for (WxDish dish : ordered)
        {
            String meal = dish.getMealType() == null ? "其他" : dish.getMealType();
            groups.computeIfAbsent(meal, key -> new ArrayList<>()).add(dish);
        }
        int max = groups.values().stream().mapToInt(List::size).max().orElse(0);
        List<WxDish> result = new ArrayList<>();
        for (int index = 0; index < max; index++)
        {
            for (List<WxDish> group : groups.values())
            {
                if (index < group.size())
                {
                    result.add(group.get(index));
                }
            }
        }
        return result;
    }

    private String goalOf(String userNk)
    {
        if (StringUtils.isEmpty(userNk))
        {
            return "maintain";
        }
        WxUserinfo info = wxUserinfoService.selectWxUserinfoByUserNk(userNk);
        return info == null || StringUtils.isEmpty(info.getFitnessGoal())
            ? "maintain" : info.getFitnessGoal();
    }

    private List<String> preferredTags(String goal)
    {
        String value = goal == null ? "" : goal.toLowerCase();
        if (value.contains("lose") || value.contains("减"))
        {
            return Arrays.asList("低热量", "低脂", "高纤维");
        }
        if (value.contains("gain") || value.contains("增"))
        {
            return Arrays.asList("高蛋白", "低脂");
        }
        return Arrays.asList("低脂", "高蛋白", "高纤维");
    }

    private Set<String> tagSet(String raw)
    {
        if (StringUtils.isEmpty(raw))
        {
            return Collections.emptySet();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String item : raw.split("[,，、]"))
        {
            String value = item.trim();
            if (!value.isEmpty())
            {
                result.add(value);
            }
        }
        return result;
    }

    private Set<String> ingredientSet(String raw)
    {
        if (StringUtils.isEmpty(raw))
        {
            return Collections.emptySet();
        }
        Set<String> result = new LinkedHashSet<>();
        for (String item : raw.split("[,，、]"))
        {
            String value = item.trim()
                .replaceAll("\\s*[0-9]+(\\.[0-9]+)?\\s*(千克|kg|毫升|ml|克|g|个|片|勺|%|％)?\\s*$", "")
                .trim();
            if (!value.isEmpty())
            {
                result.add(value);
            }
        }
        return result;
    }

    private double jaccard(Set<String> left, Set<String> right)
    {
        if (left.isEmpty() || right.isEmpty())
        {
            return 0.0;
        }
        Set<String> union = new HashSet<>(left);
        union.addAll(right);
        Set<String> intersection = new HashSet<>(left);
        intersection.retainAll(right);
        return intersection.size() * 1.0 / union.size();
    }

    private static final Comparator<ScoredDish> SCORE_ORDER =
        Comparator.comparingDouble((ScoredDish item) -> item.score).reversed()
            .thenComparingLong(item -> item.dish.getDishId());

    private static final class ScoredDish
    {
        private final WxDish dish;
        private final double score;

        private ScoredDish(WxDish dish, double score)
        {
            this.dish = dish;
            this.score = score;
        }
    }

    private static final class NutritionNormalizer
    {
        private final double[] min = new double[5];
        private final double[] max = new double[5];

        private NutritionNormalizer(List<WxDish> dishes)
        {
            Arrays.fill(min, Double.MAX_VALUE);
            Arrays.fill(max, -Double.MAX_VALUE);
            for (WxDish dish : dishes)
            {
                double[] vector = vector(dish);
                for (int index = 0; index < vector.length; index++)
                {
                    min[index] = Math.min(min[index], vector[index]);
                    max[index] = Math.max(max[index], vector[index]);
                }
            }
        }

        private double similarity(WxDish left, WxDish right)
        {
            double[] a = normalized(left);
            double[] b = normalized(right);
            double sum = 0.0;
            for (int index = 0; index < a.length; index++)
            {
                double diff = a[index] - b[index];
                sum += diff * diff;
            }
            return Math.max(0.0, 1.0 - Math.sqrt(sum / a.length));
        }

        private double normalizedKcal(WxDish dish)
        {
            return normalized(dish)[0];
        }

        private double[] normalized(WxDish dish)
        {
            double[] vector = vector(dish);
            double[] result = new double[vector.length];
            for (int index = 0; index < vector.length; index++)
            {
                double span = max[index] - min[index];
                result[index] = span <= 0.0 ? 0.0 : (vector[index] - min[index]) / span;
            }
            return result;
        }

        private double[] vector(WxDish dish)
        {
            return new double[]{
                number(dish.getDishNl()),
                number(dish.getDishDbz()),
                number(dish.getDishZf()),
                number(dish.getDishTs()),
                number(dish.getDishQw())
            };
        }

        private double number(Number value)
        {
            return value == null ? 0.0 : value.doubleValue();
        }

        private double number(BigDecimal value)
        {
            return value == null ? 0.0 : value.doubleValue();
        }
    }
}
