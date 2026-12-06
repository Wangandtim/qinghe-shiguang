package com.ruoyi.jkys.meal.util;

import com.ruoyi.jkys.meal.domain.MealTargets;
import com.ruoyi.jkys.meal.util.NutritionCalculator.NutritionResult;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class NutritionCalculatorTest
{
    @Test
    public void maleMaintainTargetsMatchDocumentedExample()
    {
        NutritionResult result = NutritionCalculator.calculate("男", 60.0, 172.0, 30, "moderate", "maintain");
        assertEquals(1530.0, result.getBmr(), 0.01);
        assertEquals(2371.5, result.getTdee(), 0.01);
        MealTargets targets = result.getTargets();
        assertEquals(2370, targets.getKcal().intValue());
        assertEquals(72, targets.getProtein().intValue());
        assertEquals(71, targets.getFat().intValue());
        assertEquals(361, targets.getCarb().intValue());
        assertEquals(30, targets.getFiber().intValue());
        assertMacroEquation(targets);
    }

    @Test
    public void femaleBmrUsesFemaleConstant()
    {
        NutritionResult result = NutritionCalculator.calculate("女", 55.0, 165.0, 30, "light", "maintain");
        assertEquals(1270.25, result.getBmr(), 0.01);
        assertEquals(1270.25 * 1.375, result.getTdee(), 0.01);
        assertMacroEquation(result.getTargets());
    }

    @Test
    public void loseTargetNeverDropsBelowBmrOrGenderFloor()
    {
        NutritionResult result = NutritionCalculator.calculate("男", 60.0, 172.0, 30, "sedentary", "lose");
        assertEquals(1530.0, result.getBmr(), 0.01);
        assertEquals(1836.0, result.getTdee(), 0.01);
        assertEquals(1530, result.getTargets().getKcal().intValue());
        assertMacroEquation(result.getTargets());
    }

    @Test
    public void underweightBmiForcesMaintain()
    {
        NutritionResult result = NutritionCalculator.calculate("女", 48.0, 165.0, 20, "moderate", "lose");
        assertEquals("maintain", result.getEffectiveGoal());
        assertTrue(result.getNotes().toString().contains("BMI 偏低"));
        assertMacroEquation(result.getTargets());
    }

    @Test
    public void macroEquationStaysWithinTenCaloriesForNormalProfiles()
    {
        assertMacroEquation(NutritionCalculator.calculate("男", 80.0, 178.0, 40, "light", "lose").getTargets());
        assertMacroEquation(NutritionCalculator.calculate("女", 52.0, 160.0, 25, "active", "gain").getTargets());
        assertMacroEquation(NutritionCalculator.calculate("男", 120.0, 180.0, 50, "sedentary", "lose").getTargets());
        assertMacroEquation(NutritionCalculator.calculate("女", 45.0, 170.0, 19, "very_active", "gain").getTargets());
    }

    @Test
    public void mealRatiosSumToDailyTarget()
    {
        MealTargets daily = new MealTargets(2370, 72, 71, 361, 30);
        MealTargets breakfast = NutritionCalculator.split(daily, 0.28);
        MealTargets lunch = NutritionCalculator.split(daily, 0.40);
        MealTargets dinner = NutritionCalculator.remainder(daily, breakfast, lunch);
        assertEquals(660, breakfast.getKcal().intValue());
        assertEquals(950, lunch.getKcal().intValue());
        assertEquals(760, dinner.getKcal().intValue());
        assertEquals(2370, breakfast.getKcal() + lunch.getKcal() + dinner.getKcal());
        assertEquals(72, breakfast.getProtein() + lunch.getProtein() + dinner.getProtein());
        assertEquals(71, breakfast.getFat() + lunch.getFat() + dinner.getFat());
        assertEquals(361, breakfast.getCarb() + lunch.getCarb() + dinner.getCarb());
        assertEquals(30, breakfast.getFiber() + lunch.getFiber() + dinner.getFiber());
    }

    @Test
    public void bmiLevelsUseChineseThresholds()
    {
        assertEquals("偏瘦", NutritionCalculator.bmiLevel(17.0));
        assertEquals("正常", NutritionCalculator.bmiLevel(22.0));
        assertEquals("超重", NutritionCalculator.bmiLevel(26.0));
        assertEquals("肥胖", NutritionCalculator.bmiLevel(30.0));
    }

    private static void assertMacroEquation(MealTargets targets)
    {
        int kcal = targets.getKcal();
        int calculated = 4 * targets.getProtein() + 9 * targets.getFat() + 4 * targets.getCarb();
        assertTrue("macro equation off by " + Math.abs(calculated - kcal),
                Math.abs(calculated - kcal) <= 10);
    }
}
