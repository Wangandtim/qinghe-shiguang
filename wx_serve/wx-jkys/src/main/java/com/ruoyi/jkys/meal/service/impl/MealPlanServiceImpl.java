package com.ruoyi.jkys.meal.service.impl;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.ruoyi.jkys.domain.WxDish;
import com.ruoyi.jkys.domain.WxUserinfo;
import com.ruoyi.jkys.mapper.WxDishMapper;
import com.ruoyi.jkys.mapper.WxUserinfoMapper;
import com.ruoyi.jkys.meal.domain.MealPlanResponse;
import com.ruoyi.jkys.meal.domain.MealProfile;
import com.ruoyi.jkys.meal.domain.MealSlot;
import com.ruoyi.jkys.meal.domain.MealTargets;
import com.ruoyi.jkys.meal.service.IMealPlanService;
import com.ruoyi.jkys.meal.util.MealPlanner;
import com.ruoyi.jkys.meal.util.NutritionCalculator;
import com.ruoyi.jkys.meal.util.NutritionCalculator.NutritionResult;
import com.ruoyi.jkys.meal.util.PreferenceFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 每日三餐推荐服务。
 */
@Service
public class MealPlanServiceImpl implements IMealPlanService
{
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final String DISCLAIMER = "估算值，不构成医疗建议";

    @Autowired
    private WxUserinfoMapper wxUserinfoMapper;

    @Autowired
    private WxDishMapper wxDishMapper;

    @Override
    public MealPlanResponse daily(String userNk, String date, String nonce)
    {
        String safeUserNk = safeUserNk(userNk);
        LocalDate planDate = parseDate(date);
        String safeNonce = safeNonce(nonce);
        WxUserinfo user = wxUserinfoMapper.selectWxUserinfoByUserNk(safeUserNk);

        ProfileState state = buildProfile(user, planDate);
        if (!state.missing.isEmpty())
        {
            return incomplete(state);
        }

        NutritionResult result = NutritionCalculator.calculate(
                state.sex, state.weight, state.height, state.age, state.activity, state.goal);
        MealProfile profile = state.profile;
        profile.setBmi(round1(result.getBmi()));
        profile.setBmiLevel(result.getBmiLevel());
        profile.setGoalLabel(NutritionCalculator.goalLabel(result.getEffectiveGoal()));

        MealTargets targets = result.getTargets();
        MealTargets breakfastTarget = NutritionCalculator.split(targets, 0.28);
        MealTargets lunchTarget = NutritionCalculator.split(targets, 0.40);
        MealTargets dinnerTarget = NutritionCalculator.remainder(targets, breakfastTarget, lunchTarget);

        List<WxDish> breakfast = loadDishes("早餐");
        List<WxDish> lunch = loadDishes("午餐");
        List<WxDish> dinner = loadDishes("晚餐");
        List<WxDish> snack = loadDishes("加餐");
        List<WxDish> dinnerSide = new ArrayList<WxDish>(dinner);
        dinnerSide.addAll(snack);

        String seedBase = safeUserNk + "|" + planDate + "|" + safeNonce;
        Set<Long> noExcluded = Collections.<Long>emptySet();
        List<MealSlot> breakfastTop = MealPlanner.topCandidates("早餐", breakfastTarget,
                breakfast, breakfast, state.preferences, noExcluded);
        List<MealSlot> lunchTop = MealPlanner.topCandidates("午餐", lunchTarget,
                lunch, lunch, state.preferences, noExcluded);
        List<MealSlot> dinnerTop = MealPlanner.topCandidates("晚餐", dinnerTarget,
                dinner, dinnerSide, state.preferences, noExcluded);

        MealPlanner.DayPlan dayPlan = MealPlanner.optimizeDay(targets, seedBase,
                !safeNonce.isEmpty(), breakfastTop, lunchTop, dinnerTop);

        MealPlanResponse response = new MealPlanResponse();
        response.setProfileComplete(true);
        response.setMissingFields(Collections.<String>emptyList());
        response.setProfile(profile);
        response.setTargets(targets);
        response.setMeals(dayPlan.getMeals());

        StringBuilder note = new StringBuilder(DISCLAIMER);
        for (String extra : result.getNotes())
        {
            appendNote(note, extra);
        }
        appendNote(note, dayPlan.getNote());
        response.setNote(note.toString());
        return response;
    }

    @Override
    public MealSlot swap(String userNk, String date, String mealType, String nonce,
                         String excludeDishIds, String keepDishIds, String keepPortions)
    {
        String safeUserNk = safeUserNk(userNk);
        LocalDate planDate = parseDate(date);
        String safeNonce = safeNonce(nonce);
        String safeMealType = safeMealType(mealType);
        WxUserinfo user = wxUserinfoMapper.selectWxUserinfoByUserNk(safeUserNk);

        ProfileState state = buildProfile(user, planDate);
        if (!state.missing.isEmpty())
        {
            throw new IllegalArgumentException("请先完善个人信息");
        }

        NutritionResult result = NutritionCalculator.calculate(
                state.sex, state.weight, state.height, state.age, state.activity, state.goal);
        MealTargets targets = result.getTargets();
        MealTargets breakfastTarget = NutritionCalculator.split(targets, 0.28);
        MealTargets lunchTarget = NutritionCalculator.split(targets, 0.40);
        MealTargets dinnerTarget = NutritionCalculator.remainder(targets, breakfastTarget, lunchTarget);

        List<WxDish> breakfast = loadDishes("早餐");
        List<WxDish> lunch = loadDishes("午餐");
        List<WxDish> dinner = loadDishes("晚餐");
        List<WxDish> snack = loadDishes("加餐");
        List<WxDish> dinnerSide = new ArrayList<WxDish>(dinner);
        dinnerSide.addAll(snack);

        Map<Long, WxDish> dishIndex = indexDishes(breakfast, lunch, dinner, snack);
        List<Long> keepIds = parseIdList(keepDishIds);
        List<Double> keepPorts = parsePortionList(keepPortions);
        MealSlot fixedBreakfast = null;
        MealSlot fixedLunch = null;
        MealSlot fixedDinner = null;
        if (!keepIds.isEmpty())
        {
            List<WxDish> bDishes = new ArrayList<WxDish>();
            List<Double> bPorts = new ArrayList<Double>();
            List<WxDish> lDishes = new ArrayList<WxDish>();
            List<Double> lPorts = new ArrayList<Double>();
            List<WxDish> dDishes = new ArrayList<WxDish>();
            List<Double> dPorts = new ArrayList<Double>();
            for (int i = 0; i < keepIds.size(); i++)
            {
                WxDish dish = dishIndex.get(keepIds.get(i));
                if (dish == null) continue;
                double portion = i < keepPorts.size() ? clampPortion(keepPorts.get(i)) : 1.0;
                if ("早餐".equals(dish.getMealType()))
                {
                    bDishes.add(dish);
                    bPorts.add(portion);
                }
                else if ("午餐".equals(dish.getMealType()))
                {
                    lDishes.add(dish);
                    lPorts.add(portion);
                }
                else
                {
                    dDishes.add(dish);
                    dPorts.add(portion);
                }
            }
            fixedBreakfast = MealPlanner.buildFixedSlot("早餐", breakfastTarget, bDishes, bPorts);
            fixedLunch = MealPlanner.buildFixedSlot("午餐", lunchTarget, lDishes, lPorts);
            fixedDinner = MealPlanner.buildFixedSlot("晚餐", dinnerTarget, dDishes, dPorts);
        }

        Set<Long> excluded = parseExcludedIds(excludeDishIds);
        MealTargets target;
        List<WxDish> mainPool;
        List<WxDish> sidePool;
        if ("早餐".equals(safeMealType))
        {
            target = breakfastTarget;
            mainPool = breakfast;
            sidePool = breakfast;
        }
        else if ("午餐".equals(safeMealType))
        {
            target = lunchTarget;
            mainPool = lunch;
            sidePool = lunch;
        }
        else
        {
            target = dinnerTarget;
            mainPool = dinner;
            sidePool = dinnerSide;
        }
        List<MealSlot> candidates = MealPlanner.topCandidates(safeMealType, target,
                mainPool, sidePool, state.preferences, excluded);
        if (candidates.isEmpty())
        {
            throw new IllegalArgumentException("暂无可替换组合");
        }

        if (fixedBreakfast == null)
        {
            fixedBreakfast = firstOrNull(MealPlanner.topCandidates("早餐", breakfastTarget,
                    breakfast, breakfast, state.preferences, Collections.<Long>emptySet()));
        }
        if (fixedLunch == null)
        {
            fixedLunch = firstOrNull(MealPlanner.topCandidates("午餐", lunchTarget,
                    lunch, lunch, state.preferences, Collections.<Long>emptySet()));
        }
        if (fixedDinner == null)
        {
            fixedDinner = firstOrNull(MealPlanner.topCandidates("晚餐", dinnerTarget,
                    dinner, dinnerSide, state.preferences, Collections.<Long>emptySet()));
        }

        String seed = safeUserNk + "|" + planDate + "|" + safeNonce + "|" + safeMealType;
        MealSlot swapped = MealPlanner.optimizeSwap(targets, seed, !safeNonce.isEmpty(),
                safeMealType, fixedBreakfast, fixedLunch, fixedDinner, candidates);
        if (swapped == null)
        {
            throw new IllegalArgumentException("暂无可替换组合");
        }
        return swapped;
    }

    private MealPlanResponse incomplete(ProfileState state)
    {
        MealPlanResponse response = new MealPlanResponse();
        response.setProfileComplete(false);
        response.setMissingFields(new ArrayList<String>(state.missing));
        response.setProfile(state.profile);
        response.setTargets(null);
        response.setMeals(Collections.<MealSlot>emptyList());
        response.setNote("请完善个人信息后生成三餐");
        return response;
    }

    private ProfileState buildProfile(WxUserinfo user, LocalDate planDate)
    {
        ProfileState state = new ProfileState();
        state.profile = new MealProfile();
        if (user == null)
        {
            state.missing.addAll(Arrays.asList(
                    "sex", "birthday", "height", "weight", "activityLevel", "fitnessGoal"));
            state.preferences = Collections.emptySet();
            return state;
        }

        state.profile.setNickName(user.getUserNk());
        state.preferences = PreferenceFilter.parse(user.getDietPreferences());
        state.profile.setPreferences(new ArrayList<String>(state.preferences));

        String sex = trim(user.getUserSex());
        if ("男".equals(sex) || "女".equals(sex))
        {
            state.sex = sex;
            state.profile.setSex(sex);
        }
        else
        {
            state.missing.add("sex");
        }

        LocalDate birthday = parseBirthday(user.getUserBr());
        if (birthday != null)
        {
            int age = Period.between(birthday, planDate).getYears();
            if (!birthday.isAfter(planDate) && age >= 18 && age <= 70)
            {
                state.age = age;
                state.profile.setAge(age);
            }
            else
            {
                state.missing.add("birthday");
            }
        }
        else
        {
            state.missing.add("birthday");
        }

        Double height = parseDouble(user.getUserSg());
        if (height != null && height >= 120.0 && height <= 220.0)
        {
            state.height = height;
            state.profile.setHeight(round1(height));
        }
        else
        {
            state.missing.add("height");
        }

        Double weight = parseDouble(user.getUserTz());
        if (weight != null && weight >= 30.0 && weight <= 200.0)
        {
            state.weight = weight;
            state.profile.setWeight(round1(weight));
        }
        else
        {
            state.missing.add("weight");
        }

        String activity = trim(user.getActivityLevel());
        if (NutritionCalculator.isValidActivity(activity))
        {
            state.activity = activity;
            state.profile.setActivityLabel(NutritionCalculator.activityLabel(activity));
        }
        else
        {
            state.missing.add("activityLevel");
        }

        String goal = trim(user.getFitnessGoal());
        if (NutritionCalculator.isValidGoal(goal))
        {
            state.goal = goal;
            state.profile.setGoalLabel(NutritionCalculator.goalLabel(goal));
        }
        else
        {
            state.missing.add("fitnessGoal");
        }

        if (state.height != null && state.weight != null)
        {
            double bmi = round1(NutritionCalculator.bmi(state.weight, state.height));
            state.profile.setBmi(bmi);
            state.profile.setBmiLevel(NutritionCalculator.bmiLevel(bmi));
        }
        return state;
    }

    private List<WxDish> loadDishes(String mealType)
    {
        WxDish query = new WxDish();
        query.setMealType(mealType);
        List<WxDish> list = wxDishMapper.selectWxDishList(query);
        return list == null ? Collections.<WxDish>emptyList() : list;
    }

    private LocalDate parseDate(String date)
    {
        if (date == null || date.trim().isEmpty())
        {
            return LocalDate.now(ZONE);
        }
        try
        {
            return LocalDate.parse(date.trim());
        }
        catch (DateTimeParseException ex)
        {
            throw new IllegalArgumentException("日期格式需为 yyyy-MM-dd");
        }
    }

    private String safeUserNk(String userNk)
    {
        String value = trim(userNk);
        if (value.isEmpty())
        {
            throw new IllegalArgumentException("缺少用户昵称");
        }
        return value;
    }

    private String safeMealType(String mealType)
    {
        String value = trim(mealType);
        if (!"早餐".equals(value) && !"午餐".equals(value) && !"晚餐".equals(value))
        {
            throw new IllegalArgumentException("餐次需为早餐/午餐/晚餐");
        }
        return value;
    }

    private String safeNonce(String nonce)
    {
        String value = trim(nonce);
        return value.length() > 64 ? value.substring(0, 64) : value;
    }

    private Map<Long, WxDish> indexDishes(List<WxDish>... pools)
    {
        Map<Long, WxDish> result = new LinkedHashMap<Long, WxDish>();
        for (List<WxDish> pool : pools)
        {
            if (pool == null) continue;
            for (WxDish dish : pool)
            {
                if (dish.getDishId() != null)
                {
                    result.put(dish.getDishId(), dish);
                }
            }
        }
        return result;
    }

    private List<Long> parseIdList(String value)
    {
        List<Long> result = new ArrayList<Long>();
        if (value == null || value.trim().isEmpty())
        {
            return result;
        }
        for (String part : value.split(","))
        {
            if (result.size() >= 20) break;
            try
            {
                result.add(Long.valueOf(part.trim()));
            }
            catch (NumberFormatException ex)
            {
                // 忽略非法 id
            }
        }
        return result;
    }

    private List<Double> parsePortionList(String value)
    {
        List<Double> result = new ArrayList<Double>();
        if (value == null || value.trim().isEmpty())
        {
            return result;
        }
        for (String part : value.split(","))
        {
            try
            {
                result.add(clampPortion(Double.valueOf(part.trim())));
            }
            catch (NumberFormatException ex)
            {
                result.add(1.0);
            }
        }
        return result;
    }

    private double clampPortion(double value)
    {
        return Math.max(0.6, Math.min(1.2, Math.round(value * 20.0) / 20.0));
    }

    private MealSlot firstOrNull(List<MealSlot> slots)
    {
        return slots == null || slots.isEmpty() ? null : slots.get(0);
    }

    private Set<Long> parseExcludedIds(String value)
    {
        Set<Long> result = new LinkedHashSet<Long>();
        if (value == null || value.trim().isEmpty())
        {
            return result;
        }
        for (String part : value.split(","))
        {
            if (result.size() >= 10)
            {
                break;
            }
            try
            {
                result.add(Long.valueOf(part.trim()));
            }
            catch (NumberFormatException ex)
            {
                // 忽略非法 id
            }
        }
        return result;
    }

    private LocalDate parseBirthday(String value)
    {
        String text = trim(value);
        if (text.isEmpty())
        {
            return null;
        }
        try
        {
            return LocalDate.parse(text);
        }
        catch (DateTimeParseException ex)
        {
            return null;
        }
    }

    private Double parseDouble(String value)
    {
        String text = trim(value);
        if (text.isEmpty())
        {
            return null;
        }
        try
        {
            return Double.valueOf(text);
        }
        catch (NumberFormatException ex)
        {
            return null;
        }
    }

    private String trim(String value)
    {
        return value == null ? "" : value.trim();
    }

    private double round1(double value)
    {
        return Math.round(value * 10.0) / 10.0;
    }

    private void appendNote(StringBuilder builder, String note)
    {
        if (note == null || note.isEmpty())
        {
            return;
        }
        if (builder.length() > 0)
        {
            builder.append("；");
        }
        builder.append(note);
    }

    private static class ProfileState
    {
        private MealProfile profile;
        private final Set<String> missing = new LinkedHashSet<String>();
        private Set<String> preferences = Collections.emptySet();
        private String sex;
        private Integer age;
        private Double height;
        private Double weight;
        private String activity;
        private String goal;
    }
}
