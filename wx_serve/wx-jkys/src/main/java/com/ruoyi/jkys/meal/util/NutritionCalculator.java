package com.ruoyi.jkys.meal.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.ruoyi.jkys.meal.domain.MealTargets;

/**
 * Mifflin-St Jeor + 活动系数 + 目标热量/宏量素计算。
 */
public final class NutritionCalculator
{
    private static final Map<String, Double> ACTIVITY_FACTORS;
    private static final Map<String, String> ACTIVITY_LABELS;
    private static final Map<String, String> GOAL_LABELS;

    static
    {
        Map<String, Double> factors = new LinkedHashMap<String, Double>();
        factors.put("sedentary", 1.2);
        factors.put("light", 1.375);
        factors.put("moderate", 1.55);
        factors.put("active", 1.725);
        factors.put("very_active", 1.9);
        ACTIVITY_FACTORS = Collections.unmodifiableMap(factors);

        Map<String, String> activityLabels = new LinkedHashMap<String, String>();
        activityLabels.put("sedentary", "久坐（几乎不运动）");
        activityLabels.put("light", "轻度（每周1-3次）");
        activityLabels.put("moderate", "中度（每周3-5次）");
        activityLabels.put("active", "高强度（每周6-7次）");
        activityLabels.put("very_active", "极高强度（每天2次训练/重体力劳动）");
        ACTIVITY_LABELS = Collections.unmodifiableMap(activityLabels);

        Map<String, String> goalLabels = new LinkedHashMap<String, String>();
        goalLabels.put("lose", "减脂");
        goalLabels.put("maintain", "维持");
        goalLabels.put("gain", "增肌");
        GOAL_LABELS = Collections.unmodifiableMap(goalLabels);
    }

    private NutritionCalculator()
    {
    }

    public static boolean isValidActivity(String code)
    {
        return code != null && ACTIVITY_FACTORS.containsKey(code);
    }

    public static boolean isValidGoal(String code)
    {
        return code != null && GOAL_LABELS.containsKey(code);
    }

    public static String activityLabel(String code)
    {
        return ACTIVITY_LABELS.get(code);
    }

    public static String goalLabel(String code)
    {
        return GOAL_LABELS.get(code);
    }

    public static NutritionResult calculate(String sex, double weight, double height, int age,
                                            String activityLevel, String fitnessGoal)
    {
        boolean male;
        if ("男".equals(sex))
        {
            male = true;
        }
        else if ("女".equals(sex))
        {
            male = false;
        }
        else
        {
            throw new IllegalArgumentException("性别不合法");
        }
        if (!isValidActivity(activityLevel))
        {
            throw new IllegalArgumentException("活动量不合法");
        }
        if (!isValidGoal(fitnessGoal))
        {
            throw new IllegalArgumentException("目标不合法");
        }

        double bmr = male
                ? 10.0 * weight + 6.25 * height - 5.0 * age + 5.0
                : 10.0 * weight + 6.25 * height - 5.0 * age - 161.0;
        double tdee = bmr * ACTIVITY_FACTORS.get(activityLevel);

        List<String> notes = new ArrayList<String>();
        String effectiveGoal = fitnessGoal;
        double bmi = bmi(weight, height);
        String bmiLevel = bmiLevel(bmi);
        if (bmi < 18.5 && "lose".equals(effectiveGoal))
        {
            effectiveGoal = "maintain";
            notes.add("BMI 偏低，不建议减脂，已按维持计算");
        }
        if (bmi >= 28.0 && "lose".equals(fitnessGoal))
        {
            notes.add("BMI≥28，减脂请结合医生建议");
        }

        double rawTarget;
        if ("lose".equals(effectiveGoal))
        {
            rawTarget = tdee - Math.min(500.0, tdee * 0.20);
            double floor = Math.max(bmr, male ? 1500.0 : 1200.0);
            if (rawTarget < floor)
            {
                rawTarget = floor;
            }
        }
        else if ("gain".equals(effectiveGoal))
        {
            rawTarget = tdee + 250.0;
        }
        else
        {
            rawTarget = tdee;
        }

        int targetKcal = roundTo10(rawTarget);
        double proteinPerKg = "maintain".equals(effectiveGoal) ? 1.2 : 1.6;
        double proteinRaw = Math.min(proteinPerKg * weight, 2.0 * weight);
        double fatRaw = targetKcal * 0.27 / 9.0;
        MealTargets targets = buildTargets(targetKcal, proteinRaw, fatRaw, male);

        return new NutritionResult(bmr, tdee, bmi, bmiLevel, effectiveGoal, targets, notes);
    }

    public static double bmi(double weight, double height)
    {
        double meters = height / 100.0;
        return weight / (meters * meters);
    }

    public static String bmiLevel(double bmi)
    {
        if (bmi < 18.5)
        {
            return "偏瘦";
        }
        if (bmi < 24.0)
        {
            return "正常";
        }
        if (bmi < 28.0)
        {
            return "超重";
        }
        return "肥胖";
    }

    public static MealTargets split(MealTargets daily, double ratio)
    {
        int kcal = roundTo10(daily.getKcal() * ratio);
        int protein = roundInt(daily.getProtein() * ratio);
        int fat = roundInt(daily.getFat() * ratio);
        int carb = roundInt(daily.getCarb() * ratio);
        int fiber = roundInt(daily.getFiber() * ratio);
        return new MealTargets(kcal, protein, fat, carb, fiber);
    }

    public static MealTargets remainder(MealTargets daily, MealTargets first, MealTargets second)
    {
        return new MealTargets(
                Math.max(0, daily.getKcal() - first.getKcal() - second.getKcal()),
                Math.max(0, daily.getProtein() - first.getProtein() - second.getProtein()),
                Math.max(0, daily.getFat() - first.getFat() - second.getFat()),
                Math.max(0, daily.getCarb() - first.getCarb() - second.getCarb()),
                Math.max(0, daily.getFiber() - first.getFiber() - second.getFiber()));
    }

    public static int roundTo10(double value)
    {
        return (int) (Math.round(value / 10.0) * 10);
    }

    private static int roundInt(double value)
    {
        return (int) Math.round(value);
    }

    private static MealTargets buildTargets(int kcal, double proteinRaw, double fatRaw, boolean male)
    {
        int protein = Math.max(0, roundInt(proteinRaw));
        int fat = Math.max(0, roundInt(fatRaw));

        if (4 * protein + 9 * fat > kcal)
        {
            fat = Math.max(0, roundInt(kcal * 0.20 / 9.0));
            int maxProtein = Math.max(0, (kcal - 9 * fat) / 4);
            if (protein > maxProtein)
            {
                protein = maxProtein;
            }
        }

        int carb = Math.max(0, roundInt((kcal - 4 * protein - 9 * fat) / 4.0));
        for (int i = 0; i < 3; i++)
        {
            int diff = kcal - (4 * protein + 9 * fat + 4 * carb);
            if (Math.abs(diff) <= 10)
            {
                break;
            }
            if (diff > 0)
            {
                carb += roundInt(diff / 4.0);
            }
            else
            {
                int reduceFat = Math.min(fat, (int) Math.ceil((-diff) / 9.0));
                fat -= reduceFat;
                int diff2 = kcal - (4 * protein + 9 * fat + 4 * carb);
                if (Math.abs(diff2) > 10 && protein > 0)
                {
                    int reduceProtein = Math.min(protein, (int) Math.ceil((-diff2) / 4.0));
                    protein -= reduceProtein;
                }
                carb = Math.max(0, roundInt((kcal - 4 * protein - 9 * fat) / 4.0));
            }
        }

        int fiber = male ? 30 : 25;
        return new MealTargets(kcal, protein, fat, carb, fiber);
    }

    public static final class NutritionResult
    {
        private final double bmr;
        private final double tdee;
        private final double bmi;
        private final String bmiLevel;
        private final String effectiveGoal;
        private final MealTargets targets;
        private final List<String> notes;

        public NutritionResult(double bmr, double tdee, double bmi, String bmiLevel,
                               String effectiveGoal, MealTargets targets, List<String> notes)
        {
            this.bmr = bmr;
            this.tdee = tdee;
            this.bmi = bmi;
            this.bmiLevel = bmiLevel;
            this.effectiveGoal = effectiveGoal;
            this.targets = targets;
            this.notes = notes;
        }

        public double getBmr()
        {
            return bmr;
        }

        public double getTdee()
        {
            return tdee;
        }

        public double getBmi()
        {
            return bmi;
        }

        public String getBmiLevel()
        {
            return bmiLevel;
        }

        public String getEffectiveGoal()
        {
            return effectiveGoal;
        }

        public MealTargets getTargets()
        {
            return targets;
        }

        public List<String> getNotes()
        {
            return notes;
        }
    }
}
