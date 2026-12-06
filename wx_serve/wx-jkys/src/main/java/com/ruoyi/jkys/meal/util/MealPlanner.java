package com.ruoyi.jkys.meal.util;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.meal.domain.MealActual;
import com.ruoyi.jkys.meal.domain.MealDish;
import com.ruoyi.jkys.meal.domain.MealSlot;
import com.ruoyi.jkys.meal.domain.MealTargets;

/**
 * 三餐组合：份量系数 0.6-1.2、3 道组合、每餐 top10、全天 1000 组合优化。
 */
public final class MealPlanner
{
    private static final Map<String, String> MEAL_TIMES;
    private static final double[] COARSE_PORTIONS = {0.6, 0.8, 1.0, 1.2};
    private static final double[] FINE_PORTIONS = buildFinePortions();
    private static final double TWO_DISH_PENALTY = 0.02;
    private static final double COOKING_SAME_PENALTY = 0.05;
    private static final int FINE_SET_LIMIT = 50;
    private static final int TOP_CANDIDATES = 10;
    private static final int DAY_TOP_K = 5;

    static
    {
        Map<String, String> times = new LinkedHashMap<String, String>();
        times.put("早餐", "07:00-09:00");
        times.put("午餐", "11:30-13:30");
        times.put("晚餐", "17:30-19:30");
        MEAL_TIMES = Collections.unmodifiableMap(times);
    }

    private MealPlanner()
    {
    }

    public static List<MealSlot> topCandidates(String mealType, MealTargets target,
                                               List<WxDish> mainPool, List<WxDish> sidePool,
                                               Set<String> preferences, Set<Long> excludedDishIds)
    {
        List<WxDish> mains = filter(mainPool, preferences, excludedDishIds);
        List<WxDish> sides = filter(sidePool, preferences, excludedDishIds);
        Set<Long> mainIds = ids(mains);
        List<WxDish> combined = "晚餐".equals(mealType) ? union(mains, sides) : mains;

        List<DishSet> strict = generateSets(mealType, combined, mainIds, false);
        List<MealSlot> strictTop = buildTop(mealType, target, strict);
        if (strictTop.isEmpty())
        {
            return buildTop(mealType, target, generateSets(mealType, combined, mainIds, true));
        }

        double strictMaxProtein = 0.0;
        for (MealSlot slot : strictTop)
        {
            if (slot.getActual() != null && slot.getActual().getProtein() != null)
            {
                strictMaxProtein = Math.max(strictMaxProtein, slot.getActual().getProtein());
            }
        }
        if (target != null && target.getProtein() != null && target.getProtein() > 0
                && strictMaxProtein < target.getProtein() * 0.85)
        {
            List<MealSlot> relaxedTop = buildTop(mealType, target,
                    generateSets(mealType, combined, mainIds, true));
            List<MealSlot> merged = new ArrayList<MealSlot>(strictTop);
            merged.addAll(relaxedTop);
            sortSlots(merged, target);
            return top(merged, TOP_CANDIDATES);
        }
        return strictTop;
    }

    private static List<MealSlot> buildTop(String mealType, MealTargets target, List<DishSet> sets)
    {
        if (sets == null || sets.isEmpty())
        {
            return Collections.emptyList();
        }
        List<SetCandidate> coarse = new ArrayList<SetCandidate>();
        for (DishSet set : sets)
        {
            PortionResult result = bestPortion(set, target, false);
            if (result != null)
            {
                coarse.add(new SetCandidate(set, result));
            }
        }
        sortSetCandidates(coarse);
        int limit = Math.min(FINE_SET_LIMIT, coarse.size());
        List<SetCandidate> fine = new ArrayList<SetCandidate>();
        for (int i = 0; i < limit; i++)
        {
            SetCandidate candidate = coarse.get(i);
            PortionResult result = bestPortion(candidate.set, target, true);
            if (result != null)
            {
                fine.add(new SetCandidate(candidate.set, result));
            }
        }
        sortSetCandidates(fine);
        List<MealSlot> slots = new ArrayList<MealSlot>();
        int top = Math.min(TOP_CANDIDATES, fine.size());
        for (int i = 0; i < top; i++)
        {
            SetCandidate candidate = fine.get(i);
            slots.add(buildSlot(mealType, target, candidate.set, candidate.portion));
        }
        return slots;
    }

    private static void sortSlots(List<MealSlot> slots, final MealTargets target)
    {
        Collections.sort(slots, new Comparator<MealSlot>()
        {
            @Override
            public int compare(MealSlot first, MealSlot second)
            {
                int scoreCompare = Double.compare(slotScore(first, target), slotScore(second, target));
                if (scoreCompare != 0)
                {
                    return scoreCompare;
                }
                return slotKey(first).compareTo(slotKey(second));
            }
        });
    }

    private static List<MealSlot> top(List<MealSlot> slots, int limit)
    {
        List<MealSlot> result = new ArrayList<MealSlot>();
        Set<String> seen = new LinkedHashSet<String>();
        for (MealSlot slot : slots)
        {
            if (seen.add(slotKey(slot)))
            {
                result.add(slot);
                if (result.size() >= limit) break;
            }
        }
        return result;
    }

    private static double slotScore(MealSlot slot, MealTargets target)
    {
        MealActual actual = slot.getActual();
        if (actual == null) return 1.0;
        double kcalDev = deviation(actual.getKcal(), target == null ? 0 : target.getKcal());
        double proteinDev = deviation(actual.getProtein(), target == null ? 0 : target.getProtein());
        double fatDev = deviation(actual.getFat(), target == null ? 0 : target.getFat());
        double carbDev = deviation(actual.getCarb(), target == null ? 0 : target.getCarb());
        double fiberDev = deviation(actual.getFiber(), target == null ? 0 : target.getFiber());
        return 0.45 * kcalDev + 0.25 * proteinDev + 0.15 * fatDev
                + 0.10 * carbDev + 0.05 * fiberDev + rangePenalty(actual, target);
    }

    private static double rangePenalty(MealActual actual, MealTargets target)
    {
        if (target == null) return 0.0;
        double penalty = 0.0;
        if (deviation(actual.getKcal(), target.getKcal()) > 0.15) penalty += 0.10;
        if (deviation(actual.getProtein(), target.getProtein()) > 0.15) penalty += 0.10;
        if (deviation(actual.getFat(), target.getFat()) > 0.15) penalty += 0.10;
        if (deviation(actual.getCarb(), target.getCarb()) > 0.15) penalty += 0.10;
        if (target.getFiber() != null && target.getFiber() > 0
                && actual.getFiber() != null && actual.getFiber() < target.getFiber() * 0.8)
        {
            penalty += 0.10;
        }
        return penalty;
    }

    private static String slotKey(MealSlot slot)
    {
        StringBuilder builder = new StringBuilder();
        for (MealDish dish : slot.getDishes())
        {
            if (builder.length() > 0) builder.append("+");
            builder.append(dish.getDishId()).append(":").append(dish.getPortion());
        }
        return builder.toString();
    }

    public static MealSlot buildFixedSlot(String mealType, MealTargets target,
                                          List<WxDish> dishes, List<Double> portions)
    {
        if (dishes == null || portions == null || dishes.isEmpty())
        {
            return null;
        }
        WxDish main = "晚餐".equals(mealType) ? dishes.get(0) : null;
        List<DishPortion> items = new ArrayList<DishPortion>();
        for (int i = 0; i < dishes.size() && i < portions.size(); i++)
        {
            items.add(new DishPortion(dishes.get(i), portions.get(i)));
        }
        return buildSlot(mealType, target, items, main);
    }

    public static DayPlan optimizeDay(MealTargets dailyTarget, String seed, boolean vary,
                                      List<MealSlot> breakfast, List<MealSlot> lunch, List<MealSlot> dinner)
    {
        if (breakfast.isEmpty() || lunch.isEmpty() || dinner.isEmpty())
        {
            return new DayPlan(Collections.<MealSlot>emptyList(),
                    new MealActual(0, 0.0, 0.0, 0.0, 0.0),
                    "部分餐次暂无可选菜品", 0.0);
        }
        List<DayCombo> combos = new ArrayList<DayCombo>();
        for (MealSlot breakfastSlot : breakfast)
        {
            for (MealSlot lunchSlot : lunch)
            {
                for (MealSlot dinnerSlot : dinner)
                {
                    if (hasDuplicateDishes(breakfastSlot, lunchSlot, dinnerSlot))
                    {
                        continue;
                    }
                    DayCombo combo = new DayCombo(breakfastSlot, lunchSlot, dinnerSlot, dailyTarget);
                    combos.add(combo);
                }
            }
        }
        if (combos.isEmpty())
        {
            return new DayPlan(Collections.<MealSlot>emptyList(),
                    new MealActual(0, 0.0, 0.0, 0.0, 0.0),
                    "部分餐次暂无可选菜品", 0.0);
        }
        sortDayCombos(combos);
        int topK = vary ? Math.min(DAY_TOP_K, combos.size()) : 1;
        int index = vary ? (int) Math.floorMod(MealHashUtils.hash(seed), (long) topK) : 0;
        DayCombo selected = combos.get(index);
        MealSlot dinnerSlot = selected.dinner;
        if (dinnerSlot.getActual() != null && dinnerSlot.getActual().getKcal() != null
                && dinnerSlot.getActual().getKcal() < 650)
        {
            dinnerSlot.setNote("晚餐实际低于650kcal，建议补充晚餐菜");
        }
        String note = dailyNote(selected, dailyTarget);
        return new DayPlan(asList(selected), selected.total, note, selected.score);
    }

    public static MealSlot optimizeSwap(MealTargets dailyTarget, String seed, boolean vary,
                                         String mealType, MealSlot breakfast, MealSlot lunch, MealSlot dinner,
                                         List<MealSlot> candidates)
    {
        if (candidates == null || candidates.isEmpty())
        {
            return null;
        }
        List<DayCombo> combos = new ArrayList<DayCombo>();
        for (MealSlot candidate : candidates)
        {
            MealSlot b = "早餐".equals(mealType) ? candidate : breakfast;
            MealSlot l = "午餐".equals(mealType) ? candidate : lunch;
            MealSlot d = "晚餐".equals(mealType) ? candidate : dinner;
            if (b == null || l == null || d == null)
            {
                continue;
            }
            if (hasDuplicateDishes(b, l, d))
            {
                continue;
            }
            combos.add(new DayCombo(b, l, d, dailyTarget));
        }
        if (combos.isEmpty())
        {
            return null;
        }
        sortDayCombos(combos);
        int topK = vary ? Math.min(3, combos.size()) : 1;
        int index = vary ? (int) Math.floorMod(MealHashUtils.hash(seed), (long) topK) : 0;
        DayCombo selected = combos.get(index);
        MealSlot result = "早餐".equals(mealType) ? selected.breakfast
                : "午餐".equals(mealType) ? selected.lunch : selected.dinner;
        if ("晚餐".equals(mealType) && result.getActual() != null
                && result.getActual().getKcal() != null && result.getActual().getKcal() < 650)
        {
            result.setNote("晚餐实际低于650kcal，建议补充晚餐菜");
        }
        return result;
    }

    private static List<DishSet> generateSets(String mealType, List<WxDish> pool,
                                               Set<Long> mainIds, boolean relaxed)
    {
        List<DishSet> result = new ArrayList<DishSet>();
        int size = pool.size();
        for (int i = 0; i < size; i++)
        {
            for (int j = i + 1; j < size; j++)
            {
                for (int k = j + 1; k < size; k++)
                {
                    List<WxDish> dishes = new ArrayList<WxDish>();
                    dishes.add(pool.get(i));
                    dishes.add(pool.get(j));
                    dishes.add(pool.get(k));
                    if (!roleValid(mealType, dishes, relaxed))
                    {
                        continue;
                    }
                    WxDish main = mainDish(mealType, dishes, mainIds);
                    if ("晚餐".equals(mealType) && main == null)
                    {
                        continue;
                    }
                    result.add(new DishSet(dishes, main, relaxed, true, keyOf(dishes)));
                }
            }
        }
        for (int i = 0; i < size; i++)
        {
            for (int j = i + 1; j < size; j++)
            {
                List<WxDish> dishes = new ArrayList<WxDish>();
                dishes.add(pool.get(i));
                dishes.add(pool.get(j));
                if (!roleValid(mealType, dishes, relaxed))
                {
                    continue;
                }
                WxDish main = mainDish(mealType, dishes, mainIds);
                if ("晚餐".equals(mealType) && main == null)
                {
                    continue;
                }
                result.add(new DishSet(dishes, main, relaxed, false, keyOf(dishes)));
            }
        }
        return result;
    }

    private static WxDish mainDish(String mealType, List<WxDish> dishes, Set<Long> mainIds)
    {
        if (!"晚餐".equals(mealType))
        {
            return dishes.isEmpty() ? null : dishes.get(0);
        }
        for (WxDish dish : dishes)
        {
            if (dish.getDishId() != null && mainIds.contains(dish.getDishId()))
            {
                return dish;
            }
        }
        return null;
    }

    private static boolean roleValid(String mealType, List<WxDish> dishes, boolean relaxed)
    {
        int stapleCount = 0;
        int proteinCount = 0;
        int vegCount = 0;
        int pureProteinCount = 0;
        for (WxDish dish : dishes)
        {
            boolean staple = RoleClassifier.isStapleHeavy(dish);
            boolean protein = RoleClassifier.isProteinRich(dish);
            boolean veg = RoleClassifier.isVegRich(dish);
            if (staple) stapleCount++;
            if (protein) proteinCount++;
            if (veg) vegCount++;
            if (protein && !staple && !veg) pureProteinCount++;
        }
        if ("早餐".equals(mealType))
        {
            return stapleCount == 1
                    && ((!relaxed && pureProteinCount <= 1) || (relaxed && pureProteinCount <= 2))
                    && (proteinCount >= 1 || vegCount >= 1);
        }
        if (relaxed)
        {
            return proteinCount >= 1 && proteinCount <= 2 && stapleCount <= 1
                    && (stapleCount >= 1 || vegCount >= 1);
        }
        return proteinCount == 1 && stapleCount <= 1
                && (stapleCount >= 1 || vegCount >= 1);
    }

    private static PortionResult bestPortion(DishSet set, MealTargets target, boolean fine)
    {
        double[] values = fine ? FINE_PORTIONS : COARSE_PORTIONS;
        PortionResult best = null;
        int[] indices = new int[set.dishes.size()];
        best = iteratePortions(set, target, values, indices, 0, best, fine);
        return best;
    }

    private static PortionResult iteratePortions(DishSet set, MealTargets target, double[] values,
                                                  int[] indices, int depth, PortionResult best, boolean fine)
    {
        if (depth == set.dishes.size())
        {
            PortionResult current = evaluatePortions(set, target, values, indices);
            if (best == null || current.score < best.score)
            {
                return current;
            }
            return best;
        }
        for (int i = 0; i < values.length; i++)
        {
            indices[depth] = i;
            best = iteratePortions(set, target, values, indices, depth + 1, best, fine);
        }
        return best;
    }

    private static PortionResult evaluatePortions(DishSet set, MealTargets target, double[] values, int[] indices)
    {
        double[] portions = new double[set.dishes.size()];
        double kcal = 0.0;
        double protein = 0.0;
        double fat = 0.0;
        double carb = 0.0;
        double fiber = 0.0;
        for (int i = 0; i < set.dishes.size(); i++)
        {
            double portion = values[indices[i]];
            portions[i] = round2(portion);
            WxDish dish = set.dishes.get(i);
            kcal += dishKcal(dish) * portion;
            protein += dishMacroTotal(dish.getDishDbz(), dish) * portion;
            fat += dishMacroTotal(dish.getDishZf(), dish) * portion;
            carb += dishMacroTotal(dish.getDishTs(), dish) * portion;
            fiber += dishMacroTotal(dish.getDishQw(), dish) * portion;
        }
        int kcalInt = (int) Math.round(kcal);
        MealActual actual = new MealActual(kcalInt, round1(protein), round1(fat), round1(carb), round1(fiber));
        double score = score(actual, target, set.dishes, set.threeDish);
        return new PortionResult(portions, actual, score);
    }

    private static double score(MealActual actual, MealTargets target, List<WxDish> dishes, boolean threeDish)
    {
        double kcalDev = deviation(actual.getKcal(), target == null ? 0 : target.getKcal());
        double proteinDev = deviation(actual.getProtein(), target == null ? 0 : target.getProtein());
        double fatDev = deviation(actual.getFat(), target == null ? 0 : target.getFat());
        double carbDev = deviation(actual.getCarb(), target == null ? 0 : target.getCarb());
        double fiberDev = deviation(actual.getFiber(), target == null ? 0 : target.getFiber());
        double score = 0.45 * kcalDev + 0.25 * proteinDev + 0.15 * fatDev
                + 0.10 * carbDev + 0.05 * fiberDev;
        score += rangePenalty(actual, target);
        if (!threeDish)
        {
            score += TWO_DISH_PENALTY;
        }
        for (int i = 0; i < dishes.size(); i++)
        {
            for (int j = i + 1; j < dishes.size(); j++)
            {
                String first = dishes.get(i).getCookingMethod();
                String second = dishes.get(j).getCookingMethod();
                if (first != null && first.equals(second))
                {
                    score += COOKING_SAME_PENALTY;
                }
            }
        }
        return score;
    }

    private static MealSlot buildSlot(String mealType, MealTargets target, DishSet set, PortionResult result)
    {
        List<DishPortion> items = new ArrayList<DishPortion>();
        for (int i = 0; i < set.dishes.size(); i++)
        {
            items.add(new DishPortion(set.dishes.get(i), result.portions[i]));
        }
        return buildSlot(mealType, target, items, set.main);
    }

    private static MealSlot buildSlot(String mealType, MealTargets target, List<DishPortion> items, WxDish mainDish)
    {
        List<DishPortion> ordered = orderItems(mealType, items, mainDish);
        MealSlot slot = new MealSlot();
        slot.setMealType(mealType);
        slot.setLabel(mealType);
        slot.setTime(MEAL_TIMES.get(mealType));
        slot.setTargetKcal(target == null ? 0 : target.getKcal());
        slot.setTarget(target);
        slot.setNote("");
        List<MealDish> dishes = new ArrayList<MealDish>();
        double protein = 0.0;
        double fat = 0.0;
        double carb = 0.0;
        double fiber = 0.0;
        int kcal = 0;
        for (int i = 0; i < ordered.size(); i++)
        {
            DishPortion item = ordered.get(i);
            WxDish dish = item.dish;
            double portion = round2(item.portion);
            double grams = round1(toDouble(dish.getDishWeight()) * portion);
            int dishKcal = (int) Math.round(dishKcal(dish) * portion);
            double dishProtein = round1(dishMacroTotal(dish.getDishDbz(), dish) * portion);
            double dishFat = round1(dishMacroTotal(dish.getDishZf(), dish) * portion);
            double dishCarb = round1(dishMacroTotal(dish.getDishTs(), dish) * portion);
            double dishFiber = round1(dishMacroTotal(dish.getDishQw(), dish) * portion);
            MealDish mealDish = new MealDish();
            mealDish.setDishId(dish.getDishId());
            mealDish.setName(dish.getDishName());
            mealDish.setPic(dish.getDishPic());
            mealDish.setGrams(grams);
            mealDish.setPortion(portion);
            mealDish.setKcal(dishKcal);
            mealDish.setProtein(dishProtein);
            mealDish.setFat(dishFat);
            mealDish.setCarb(dishCarb);
            mealDish.setFiber(dishFiber);
            mealDish.setSourceMealType(dish.getMealType());
            mealDish.setRoleLabel("晚餐".equals(mealType)
                    ? (dish == mainDish ? "主菜" : "配菜") : "");
            dishes.add(mealDish);
            kcal += dishKcal;
            protein += dishProtein;
            fat += dishFat;
            carb += dishCarb;
            fiber += dishFiber;
        }
        slot.setDishes(dishes);
        slot.setActual(new MealActual(kcal, round1(protein), round1(fat), round1(carb), round1(fiber)));
        return slot;
    }

    private static List<DishPortion> orderItems(String mealType, List<DishPortion> items, WxDish mainDish)
    {
        List<DishPortion> ordered = new ArrayList<DishPortion>(items);
        Collections.sort(ordered, new Comparator<DishPortion>()
        {
            @Override
            public int compare(DishPortion first, DishPortion second)
            {
                if ("早餐".equals(mealType))
                {
                    boolean firstStaple = RoleClassifier.isStapleHeavy(first.dish);
                    boolean secondStaple = RoleClassifier.isStapleHeavy(second.dish);
                    if (firstStaple != secondStaple)
                    {
                        return firstStaple ? -1 : 1;
                    }
                }
                if ("晚餐".equals(mealType))
                {
                    if (first.dish == mainDish) return -1;
                    if (second.dish == mainDish) return 1;
                }
                boolean firstProtein = RoleClassifier.isProteinRich(first.dish);
                boolean secondProtein = RoleClassifier.isProteinRich(second.dish);
                if (firstProtein != secondProtein)
                {
                    return firstProtein ? -1 : 1;
                }
                return Long.compare(first.dish.getDishId() == null ? 0L : first.dish.getDishId(),
                        second.dish.getDishId() == null ? 0L : second.dish.getDishId());
            }
        });
        return ordered;
    }

    private static void sortSetCandidates(List<SetCandidate> candidates)
    {
        Collections.sort(candidates, new Comparator<SetCandidate>()
        {
            @Override
            public int compare(SetCandidate first, SetCandidate second)
            {
                int scoreCompare = Double.compare(first.portion.score, second.portion.score);
                if (scoreCompare != 0)
                {
                    return scoreCompare;
                }
                return first.set.key.compareTo(second.set.key);
            }
        });
    }

    private static void sortDayCombos(List<DayCombo> combos)
    {
        Collections.sort(combos, new Comparator<DayCombo>()
        {
            @Override
            public int compare(DayCombo first, DayCombo second)
            {
                if (first.primaryPass != second.primaryPass)
                {
                    return first.primaryPass ? -1 : 1;
                }
                if (first.macroPass != second.macroPass)
                {
                    return first.macroPass ? -1 : 1;
                }
                int scoreCompare = Double.compare(first.score, second.score);
                if (scoreCompare != 0)
                {
                    return scoreCompare;
                }
                return first.key.compareTo(second.key);
            }
        });
    }

    private static String dailyNote(DayCombo combo, MealTargets dailyTarget)
    {
        StringBuilder note = new StringBuilder();
        if (!combo.primaryPass)
        {
            note.append("受餐品库限制：热量/纤维未完全达标");
        }
        if (!combo.macroPass)
        {
            if (note.length() > 0) note.append("；");
            note.append("受餐品库限制：蛋白/脂肪/碳水存在偏差");
        }
        return note.toString();
    }

    private static boolean hasDuplicateDishes(MealSlot breakfast, MealSlot lunch, MealSlot dinner)
    {
        Set<Long> ids = new LinkedHashSet<Long>();
        return !addIds(ids, breakfast) || !addIds(ids, lunch) || !addIds(ids, dinner);
    }

    private static boolean addIds(Set<Long> ids, MealSlot slot)
    {
        if (slot == null || slot.getDishes() == null)
        {
            return true;
        }
        for (MealDish dish : slot.getDishes())
        {
            if (dish.getDishId() != null && !ids.add(dish.getDishId()))
            {
                return false;
            }
        }
        return true;
    }

    private static List<MealSlot> asList(DayCombo combo)
    {
        List<MealSlot> meals = new ArrayList<MealSlot>();
        meals.add(combo.breakfast);
        meals.add(combo.lunch);
        meals.add(combo.dinner);
        return meals;
    }

    private static List<WxDish> filter(List<WxDish> pool, Set<String> preferences, Set<Long> excluded)
    {
        List<WxDish> result = new ArrayList<WxDish>();
        if (pool == null)
        {
            return result;
        }
        Set<Long> seen = new LinkedHashSet<Long>();
        for (WxDish dish : pool)
        {
            if (dish == null || dish.getDishId() == null || !seen.add(dish.getDishId()))
            {
                continue;
            }
            if (excluded != null && excluded.contains(dish.getDishId()))
            {
                continue;
            }
            if (!PreferenceFilter.matches(dish, preferences))
            {
                continue;
            }
            result.add(dish);
        }
        return result;
    }

    private static List<WxDish> union(List<WxDish> first, List<WxDish> second)
    {
        List<WxDish> result = new ArrayList<WxDish>(first);
        Set<Long> ids = ids(first);
        for (WxDish dish : second)
        {
            if (dish.getDishId() != null && !ids.contains(dish.getDishId()))
            {
                result.add(dish);
                ids.add(dish.getDishId());
            }
        }
        return result;
    }

    private static Set<Long> ids(List<WxDish> dishes)
    {
        Set<Long> result = new LinkedHashSet<Long>();
        for (WxDish dish : dishes)
        {
            if (dish.getDishId() != null)
            {
                result.add(dish.getDishId());
            }
        }
        return result;
    }

    private static String keyOf(List<WxDish> dishes)
    {
        List<Long> ids = new ArrayList<Long>();
        for (WxDish dish : dishes)
        {
            ids.add(dish.getDishId() == null ? 0L : dish.getDishId());
        }
        Collections.sort(ids);
        StringBuilder builder = new StringBuilder();
        for (Long id : ids)
        {
            if (builder.length() > 0) builder.append("|");
            builder.append(id);
        }
        return builder.toString();
    }

    private static double dishKcal(WxDish dish)
    {
        if (dish.getDishTotalKcal() != null)
        {
            return dish.getDishTotalKcal().doubleValue();
        }
        return toDouble(dish.getDishNl()) * toDouble(dish.getDishWeight()) / 100.0;
    }

    private static double dishMacroTotal(BigDecimal per100, WxDish dish)
    {
        if (per100 == null)
        {
            return 0.0;
        }
        return per100.doubleValue() * toDouble(dish.getDishWeight()) / 100.0;
    }

    private static double deviation(double actual, double target)
    {
        if (target <= 0)
        {
            return 0.0;
        }
        return Math.abs(actual - target) / target;
    }

    private static double toDouble(BigDecimal value)
    {
        return value == null ? 0.0 : value.doubleValue();
    }

    private static double toDouble(Long value)
    {
        return value == null ? 0.0 : value.doubleValue();
    }

    private static double round1(double value)
    {
        return Math.round(value * 10.0) / 10.0;
    }

    private static double round2(double value)
    {
        return Math.round(value * 100.0) / 100.0;
    }

    private static double[] buildFinePortions()
    {
        double[] values = new double[13];
        for (int i = 0; i < values.length; i++)
        {
            values[i] = round2(0.6 + i * 0.05);
        }
        return values;
    }

    private static final class DishSet
    {
        private final List<WxDish> dishes;
        private final WxDish main;
        private final boolean relaxed;
        private final boolean threeDish;
        private final String key;

        private DishSet(List<WxDish> dishes, WxDish main, boolean relaxed, boolean threeDish, String key)
        {
            this.dishes = dishes;
            this.main = main;
            this.relaxed = relaxed;
            this.threeDish = threeDish;
            this.key = key;
        }
    }

    private static final class DishPortion
    {
        private final WxDish dish;
        private final double portion;

        private DishPortion(WxDish dish, double portion)
        {
            this.dish = dish;
            this.portion = portion;
        }
    }

    private static final class PortionResult
    {
        private final double[] portions;
        private final MealActual actual;
        private final double score;

        private PortionResult(double[] portions, MealActual actual, double score)
        {
            this.portions = portions;
            this.actual = actual;
            this.score = score;
        }
    }

    private static final class SetCandidate
    {
        private final DishSet set;
        private final PortionResult portion;

        private SetCandidate(DishSet set, PortionResult portion)
        {
            this.set = set;
            this.portion = portion;
        }
    }

    public static final class DayPlan
    {
        private final List<MealSlot> meals;
        private final MealActual total;
        private final String note;
        private final double score;

        private DayPlan(List<MealSlot> meals, MealActual total, String note, double score)
        {
            this.meals = meals;
            this.total = total;
            this.note = note;
            this.score = score;
        }

        public List<MealSlot> getMeals()
        {
            return meals;
        }

        public MealActual getTotal()
        {
            return total;
        }

        public String getNote()
        {
            return note;
        }

        public double getScore()
        {
            return score;
        }
    }

    private static final class DayCombo
    {
        private final MealSlot breakfast;
        private final MealSlot lunch;
        private final MealSlot dinner;
        private final MealActual total;
        private final boolean primaryPass;
        private final boolean macroPass;
        private final double score;
        private final String key;

        private DayCombo(MealSlot breakfast, MealSlot lunch, MealSlot dinner, MealTargets target)
        {
            this.breakfast = breakfast;
            this.lunch = lunch;
            this.dinner = dinner;
            this.total = sum(breakfast, lunch, dinner);
            double kcalDev = deviation(total.getKcal(), target == null ? 0 : target.getKcal());
            double proteinDev = deviation(total.getProtein(), target == null ? 0 : target.getProtein());
            double fatDev = deviation(total.getFat(), target == null ? 0 : target.getFat());
            double carbDev = deviation(total.getCarb(), target == null ? 0 : target.getCarb());
            double fiberDev = deviation(total.getFiber(), target == null ? 0 : target.getFiber());
            this.primaryPass = kcalDev <= 0.10 && total.getFiber() != null
                    && target != null && target.getFiber() != null
                    && total.getFiber() >= target.getFiber() * 0.8;
            this.macroPass = proteinDev <= 0.15 && fatDev <= 0.15 && carbDev <= 0.15;
            this.score = 0.35 * kcalDev + 0.20 * fiberDev + 0.15 * proteinDev
                    + 0.15 * fatDev + 0.15 * carbDev;
            this.key = keyOf(breakfast) + "|" + keyOf(lunch) + "|" + keyOf(dinner);
        }
    }

    private static MealActual sum(MealSlot breakfast, MealSlot lunch, MealSlot dinner)
    {
        return new MealActual(
                (breakfast.getActual().getKcal() == null ? 0 : breakfast.getActual().getKcal())
                        + (lunch.getActual().getKcal() == null ? 0 : lunch.getActual().getKcal())
                        + (dinner.getActual().getKcal() == null ? 0 : dinner.getActual().getKcal()),
                round1((breakfast.getActual().getProtein() == null ? 0.0 : breakfast.getActual().getProtein())
                        + (lunch.getActual().getProtein() == null ? 0.0 : lunch.getActual().getProtein())
                        + (dinner.getActual().getProtein() == null ? 0.0 : dinner.getActual().getProtein())),
                round1((breakfast.getActual().getFat() == null ? 0.0 : breakfast.getActual().getFat())
                        + (lunch.getActual().getFat() == null ? 0.0 : lunch.getActual().getFat())
                        + (dinner.getActual().getFat() == null ? 0.0 : dinner.getActual().getFat())),
                round1((breakfast.getActual().getCarb() == null ? 0.0 : breakfast.getActual().getCarb())
                        + (lunch.getActual().getCarb() == null ? 0.0 : lunch.getActual().getCarb())
                        + (dinner.getActual().getCarb() == null ? 0.0 : dinner.getActual().getCarb())),
                round1((breakfast.getActual().getFiber() == null ? 0.0 : breakfast.getActual().getFiber())
                        + (lunch.getActual().getFiber() == null ? 0.0 : lunch.getActual().getFiber())
                        + (dinner.getActual().getFiber() == null ? 0.0 : dinner.getActual().getFiber())));
    }

    private static String keyOf(MealSlot slot)
    {
        StringBuilder builder = new StringBuilder();
        for (MealDish dish : slot.getDishes())
        {
            if (builder.length() > 0) builder.append("+");
            builder.append(dish.getDishId()).append(":").append(dish.getPortion());
        }
        return builder.toString();
    }
}
