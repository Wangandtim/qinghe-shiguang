package com.ruoyi.jkys.service.impl;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.jkys.domain.WxColl;
import com.ruoyi.jkys.domain.WxFood;
import com.ruoyi.jkys.domain.WxRecord;
import com.ruoyi.jkys.domain.WxUserinfo;
import com.ruoyi.jkys.domain.RecommendPage;
import com.ruoyi.jkys.service.IWxCollService;
import com.ruoyi.jkys.service.IWxFoodService;
import com.ruoyi.jkys.service.IWxRecordService;
import com.ruoyi.jkys.service.IWxRecommendService;
import com.ruoyi.jkys.service.IWxUserinfoService;
import com.ruoyi.common.utils.StringUtils;

/**
 * 饮食推荐Service业务层处理
 *
 * @author sac
 */
@Service
public class WxRecommendServiceImpl implements IWxRecommendService {

    private static final int MAX_GROUP_PER_PAGE = 2;
    private static final int GOAL_WINDOW = 3;
    private static final double DIVERSITY_PENALTY = 0.30;
    private static final Set<String> PROTEIN_VEG_FOOD_TYPES =
            new HashSet<>(Arrays.asList("2", "3", "4", "6", "7", "8"));
    
    @Autowired
    private IWxCollService wxCollService;
    
    @Autowired
    private IWxRecordService wxRecordService;
    
    @Autowired
    private IWxFoodService wxFoodService;

    @Autowired
    private IWxUserinfoService wxUserinfoService;

    @Override
    public List<WxFood> recommendFoodsByCollaborativeFiltering(String userId, int limit) {
        if (userId == null || userId.trim().isEmpty() || limit <= 0) {
            return Collections.emptyList();
        }
        // 1. 获取用户的收藏和饮食记录
        WxColl queryColl = new WxColl();
        queryColl.setPr(userId);
        List<WxColl> userColls = wxCollService.selectWxCollList(queryColl);
        
        WxRecord queryRecord = new WxRecord();
        queryRecord.setPr(userId);
        List<WxRecord> userRecords = wxRecordService.selectWxRecordList(queryRecord);
        
        // 2. 获取用户的食物偏好
        Set<Long> userFoodIds = new HashSet<>();
        userColls.forEach(coll -> userFoodIds.add(coll.getFoodId()));
        userRecords.forEach(record -> userFoodIds.add(record.getFoodId()));
        userFoodIds.remove(null);
        
        if (userFoodIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 3. 构建食物相似度矩阵
        Map<Long, Map<Long, Double>> similarityMatrix = buildSimilarityMatrix(userFoodIds);
        
        // 4. 计算推荐分数
        Map<Long, Double> recommendScores = new HashMap<>();
        for (Long foodId : userFoodIds) {
            Map<Long, Double> similarities = similarityMatrix.get(foodId);
            if (similarities != null) {
                similarities.forEach((similarFoodId, similarity) -> {
                    if (!userFoodIds.contains(similarFoodId)) {
                        recommendScores.merge(similarFoodId, similarity, Double::sum);
                    }
                });
            }
        }
        
        // 5. 获取推荐食物列表
        List<Long> recommendedFoodIds = recommendScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 6. 查询食物详情
        List<WxFood> recommendedFoods = new ArrayList<>();
        for (Long foodId : recommendedFoodIds) {
            WxFood food = wxFoodService.selectWxFoodByFoodId(foodId);
            if (food != null) {
                recommendedFoods.add(food);
            }
        }
        
        return recommendedFoods;
    }

    @Override
    public List<WxFood> recommendSimilarFoods(Long foodId, int limit) {
        if (foodId == null || limit <= 0) {
            return Collections.emptyList();
        }
        // 1. 获取目标食物
        WxFood targetFood = wxFoodService.selectWxFoodByFoodId(foodId);
        if (targetFood == null) {
            return Collections.emptyList();
        }
        
        // 2. 获取所有食物
        WxFood queryFood = new WxFood();
        List<WxFood> allFoods = wxFoodService.selectWxFoodList(queryFood);
        
        // 3. 计算相似度并排序
        List<WxFood> similarFoods = allFoods.stream()
                .filter(food -> !food.getFoodId().equals(foodId))
                .sorted((f1, f2) -> Double.compare(
                        calculateFoodSimilarity(targetFood, f2),
                        calculateFoodSimilarity(targetFood, f1)))
                .limit(limit)
                .collect(Collectors.toList());
        
        return similarFoods;
    }

    @Override
    public RecommendPage<WxFood> recommendFoodsForYou(String userNk, int pageNum, int pageSize) {
        int page = Math.max(1, pageNum);
        int size = Math.min(50, Math.max(1, pageSize));
        List<WxFood> allFoods = wxFoodService.selectWxFoodList(new WxFood());
        Set<Long> userFoodIds = userFoodIds(userNk);
        if (!userFoodIds.isEmpty()) {
            Map<Long, Double> scores = new HashMap<>();
            for (Long seedId : userFoodIds) {
                WxFood seed = allFoods.stream()
                        .filter(food -> seedId.equals(food.getFoodId()))
                        .findFirst().orElse(null);
                if (seed == null) {
                    continue;
                }
                for (WxFood candidate : allFoods) {
                    if (userFoodIds.contains(candidate.getFoodId())) {
                        continue;
                    }
                    scores.merge(candidate.getFoodId(), calculateFoodSimilarity(seed, candidate), Double::sum);
                }
            }
            List<WxFood> ordered = allFoods.stream()
                    .filter(food -> scores.containsKey(food.getFoodId()))
                    .sorted(Comparator.comparingDouble((WxFood food) -> scores.get(food.getFoodId())).reversed()
                            .thenComparingLong(WxFood::getFoodId))
                    .collect(Collectors.toList());
            List<WxFood> diversified = diversifyPersonalizedFoods(ordered, scores, size);
            ensureGoalFood(diversified);
            return paginateFoods(diversified, page, size, true);
        }
        List<WxFood> cold = coldStartFoods(allFoods, goalOf(userNk));
        ensureGoalFood(cold);
        return paginateFoods(cold, page, size, false);
    }

    private Set<Long> userFoodIds(String userNk) {
        Set<Long> ids = new HashSet<>();
        if (StringUtils.isEmpty(userNk)) {
            return ids;
        }
        WxColl queryColl = new WxColl();
        queryColl.setPr(userNk);
        wxCollService.selectWxCollList(queryColl).forEach(coll -> ids.add(coll.getFoodId()));
        WxRecord queryRecord = new WxRecord();
        queryRecord.setPr(userNk);
        wxRecordService.selectWxRecordList(queryRecord).forEach(record -> ids.add(record.getFoodId()));
        ids.remove(null);
        return ids;
    }

    private RecommendPage<WxFood> paginateFoods(List<WxFood> ordered, int pageNum, int pageSize, boolean personalized) {
        int from = Math.min(ordered.size(), (pageNum - 1) * pageSize);
        int to = Math.min(ordered.size(), from + pageSize);
        List<WxFood> rows = from >= to ? Collections.emptyList() : ordered.subList(from, to);
        RecommendPage<WxFood> page = new RecommendPage<>(new ArrayList<>(rows), ordered.size(), pageNum, pageSize);
        page.setPersonalized(personalized);
        return page;
    }

    private List<WxFood> coldStartFoods(List<WxFood> foods, String goal) {
        List<String> preferred = preferredTags(goal);
        double minKcal = foods.stream().mapToDouble(food -> number(food.getFoodNl())).min().orElse(0.0);
        double maxKcal = foods.stream().mapToDouble(food -> number(food.getFoodNl())).max().orElse(0.0);
        List<WxFood> ordered = new ArrayList<>(foods);
        ordered.sort(Comparator.comparingDouble((WxFood food) -> {
            Set<String> tags = tagSet(food.getHealthTags());
            double matched = preferred.isEmpty() ? 0.0
                    : preferred.stream().filter(tags::contains).count() * 1.0 / preferred.size();
            double lowKcal = maxKcal <= minKcal ? 0.0 : (maxKcal - number(food.getFoodNl())) / (maxKcal - minKcal);
            return 0.7 * matched + 0.3 * lowKcal;
        }).reversed().thenComparingLong(WxFood::getFoodId));
        return diversifyFoods(ordered);
    }

    private List<WxFood> diversifyFoods(List<WxFood> ordered) {
        Map<String, List<WxFood>> groups = new TreeMap<>();
        for (WxFood food : ordered) {
            String type = food.getFoodType() == null ? "其他" : food.getFoodType();
            groups.computeIfAbsent(type, key -> new ArrayList<>()).add(food);
        }
        int max = groups.values().stream().mapToInt(List::size).max().orElse(0);
        List<WxFood> result = new ArrayList<>();
        for (int index = 0; index < max; index++) {
            for (List<WxFood> group : groups.values()) {
                if (index < group.size()) {
                    result.add(group.get(index));
                }
            }
        }
        return result;
    }

    /**
     * 个性化结果按页做 MMR 重排：同类惩罚 + 单页同类上限，避免首页全是主食。
     */
    private List<WxFood> diversifyPersonalizedFoods(List<WxFood> ordered, Map<Long, Double> scores, int pageSize) {
        List<WxFood> remaining = new ArrayList<>(ordered);
        List<WxFood> result = new ArrayList<>();
        while (!remaining.isEmpty()) {
            int target = Math.min(pageSize, remaining.size());
            List<WxFood> block = new ArrayList<>();
            Map<String, Integer> groupCounts = new HashMap<>();
            while (block.size() < target) {
                WxFood best = null;
                double bestAdjusted = Double.NEGATIVE_INFINITY;
                for (WxFood candidate : remaining) {
                    int count = groupCounts.getOrDefault(foodGroup(candidate), 0);
                    if (count >= MAX_GROUP_PER_PAGE) {
                        continue;
                    }
                    double adjusted = scoreOf(candidate, scores) - DIVERSITY_PENALTY * count;
                    if (best == null || adjusted > bestAdjusted
                            || (adjusted == bestAdjusted && Long.compare(candidate.getFoodId(), best.getFoodId()) < 0)) {
                        best = candidate;
                        bestAdjusted = adjusted;
                    }
                }
                if (best == null) {
                    break;
                }
                block.add(best);
                remaining.remove(best);
                groupCounts.merge(foodGroup(best), 1, Integer::sum);
            }
            while (block.size() < target) {
                WxFood best = highestScoreFood(remaining, scores);
                block.add(best);
                remaining.remove(best);
            }
            result.addAll(block);
        }
        return result;
    }

    /**
     * 首屏 3 个推荐里至少放一个蛋白/蔬菜类，避免目标用户只看到主食。
     */
    private void ensureGoalFood(List<WxFood> ordered) {
        int window = Math.min(GOAL_WINDOW, ordered.size());
        for (int index = 0; index < window; index++) {
            if (isProteinOrVegFood(ordered.get(index))) {
                return;
            }
        }
        for (int index = window; index < ordered.size(); index++) {
            if (isProteinOrVegFood(ordered.get(index))) {
                WxFood goal = ordered.remove(index);
                ordered.add(0, goal);
                return;
            }
        }
    }

    private WxFood highestScoreFood(List<WxFood> foods, Map<Long, Double> scores) {
        WxFood best = null;
        for (WxFood food : foods) {
            if (best == null
                    || scoreOf(food, scores) > scoreOf(best, scores)
                    || (scoreOf(food, scores) == scoreOf(best, scores)
                        && Long.compare(food.getFoodId(), best.getFoodId()) < 0)) {
                best = food;
            }
        }
        return best;
    }

    private double scoreOf(WxFood food, Map<Long, Double> scores) {
        Double score = scores.get(food.getFoodId());
        return score == null ? 0.0 : score;
    }

    private String foodGroup(WxFood food) {
        return food.getFoodType() == null ? "其他" : food.getFoodType();
    }

    private boolean isProteinOrVegFood(WxFood food) {
        return food.getFoodType() != null && PROTEIN_VEG_FOOD_TYPES.contains(food.getFoodType());
    }

    private String goalOf(String userNk) {
        if (StringUtils.isEmpty(userNk)) {
            return "maintain";
        }
        WxUserinfo info = wxUserinfoService.selectWxUserinfoByUserNk(userNk);
        return info == null || StringUtils.isEmpty(info.getFitnessGoal()) ? "maintain" : info.getFitnessGoal();
    }

    private List<String> preferredTags(String goal) {
        String value = goal == null ? "" : goal.toLowerCase();
        if (value.contains("lose") || value.contains("减")) {
            return Arrays.asList("低热量", "低脂", "高纤维");
        }
        if (value.contains("gain") || value.contains("增")) {
            return Arrays.asList("高蛋白", "低脂");
        }
        return Arrays.asList("低脂", "高蛋白", "高纤维");
    }

    private Set<String> tagSet(String raw) {
        if (StringUtils.isEmpty(raw)) {
            return Collections.emptySet();
        }
        Set<String> result = new HashSet<>();
        for (String item : raw.split("[,，、]")) {
            String value = item.trim();
            if (!value.isEmpty()) {
                result.add(value);
            }
        }
        return result;
    }

    private double number(Number value) {
        return value == null ? 0.0 : value.doubleValue();
    }
    
    /**
     * 构建食物相似度矩阵
     */
    private Map<Long, Map<Long, Double>> buildSimilarityMatrix(Set<Long> foodIds) {
        Map<Long, Map<Long, Double>> matrix = new HashMap<>();
        // 候选必须包含用户尚未选择的食物，否则过滤后永远得不到推荐。
        List<WxFood> foods = wxFoodService.selectWxFoodList(new WxFood());
        
        // 计算食物间的相似度
        for (WxFood food1 : foods) {
            if (!foodIds.contains(food1.getFoodId())) {
                continue;
            }
            Map<Long, Double> similarities = new HashMap<>();
            for (WxFood food2 : foods) {
                if (!food1.getFoodId().equals(food2.getFoodId())) {
                    double similarity = calculateFoodSimilarity(food1, food2);
                    similarities.put(food2.getFoodId(), similarity);
                }
            }
            matrix.put(food1.getFoodId(), similarities);
        }
        
        return matrix;
    }
    
    /**
     * 计算两个食物之间的相似度
     */
    private double calculateFoodSimilarity(WxFood food1, WxFood food2) {
        double similarity = 0.0;
        
        // 1. 基于食物分类的相似度 (30%)
        if (Objects.equals(food1.getFoodType(), food2.getFoodType())) {
            similarity += 0.3;
        }
        
        // 2. 基于营养成分的相似度 (70%)
        double nutritionSimilarity = calculateNutritionSimilarity(food1, food2);
        similarity += 0.7 * nutritionSimilarity;
        
        return similarity;
    }
    
    /**
     * 计算营养成分相似度
     */
    private double calculateNutritionSimilarity(WxFood food1, WxFood food2) {
        double similarity = 0.0;
        int totalFactors = 0;
        
        // 比较各个营养成分
        if (food1.getFoodDbz() != null && food2.getFoodDbz() != null) {
            similarity += 1.0 - Math.abs(food1.getFoodDbz() - food2.getFoodDbz()) / 100.0;
            totalFactors++;
        }
        
        if (food1.getFoodZf() != null && food2.getFoodZf() != null) {
            similarity += 1.0 - Math.abs(food1.getFoodZf() - food2.getFoodZf()) / 100.0;
            totalFactors++;
        }
        
        if (food1.getFoodTs() != null && food2.getFoodTs() != null) {
            similarity += 1.0 - Math.abs(food1.getFoodTs() - food2.getFoodTs()) / 100.0;
            totalFactors++;
        }
        
        if (food1.getFoodQw() != null && food2.getFoodQw() != null) {
            similarity += 1.0 - Math.abs(food1.getFoodQw() - food2.getFoodQw()) / 100.0;
            totalFactors++;
        }
        
        if (food1.getFoodGi() != null && food2.getFoodGi() != null) {
            similarity += 1.0 - Math.abs(food1.getFoodGi() - food2.getFoodGi()) / 100.0;
            totalFactors++;
        }
        
        return totalFactors > 0 ? similarity / totalFactors : 0.0;
    }
} 
