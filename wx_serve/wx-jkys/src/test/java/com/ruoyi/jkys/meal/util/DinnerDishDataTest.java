package com.ruoyi.jkys.meal.util;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

/**
 * 008 八道新菜的整份/每100g 公式一致性。
 */
public class DinnerDishDataTest
{
    @Test
    public void eightNewDishesAreConsistent()
    {
        assertDish(52, 92.0, 184.4, 200, 21.7, 12.6, 0.9, 0.0, 20.0, 11.6, 0.8, 0.0);
        assertDish(53, 118.0, 257.9, 219, 15.9, 11.3, 14.2, 0.0, 18.8, 13.3, 16.7, 0.0);
        assertDish(54, 170.0, 300.0, 176, 2.9, 0.6, 41.2, 2.1, 5.0, 1.0, 70.0, 3.5);
        assertDish(55, 165.0, 290.0, 176, 2.7, 0.6, 40.9, 1.5, 4.5, 1.0, 67.5, 2.5);
        assertDish(56, 215.0, 150.0, 70, 2.1, 4.4, 5.6, 3.0, 4.5, 9.5, 12.0, 6.5);
        assertDish(57, 264.0, 141.0, 53, 2.8, 3.4, 3.8, 3.3, 7.5, 9.0, 10.0, 8.75);
        assertDish(60, 205.0, 101.0, 49, 2.9, 2.4, 3.9, 2.0, 6.0, 5.0, 8.0, 4.0);
        assertDish(61, 205.0, 99.0, 48, 3.9, 2.4, 3.9, 2.9, 8.0, 5.0, 8.0, 6.0);
    }

    private static void assertDish(long id, double weight, double totalKcal,
                                   double nl100, double p100, double f100, double c100, double fiber100,
                                   double totalP, double totalF, double totalC, double totalFiber)
    {
        assertClose("kcal " + id, totalKcal, weight * nl100 / 100.0, 1.5);
        assertClose("P " + id, totalP, weight * p100 / 100.0, 0.2);
        assertClose("F " + id, totalF, weight * f100 / 100.0, 0.2);
        assertClose("C " + id, totalC, weight * c100 / 100.0, 0.2);
        assertClose("fiber " + id, totalFiber, weight * fiber100 / 100.0, 0.2);
    }

    private static void assertClose(String label, double expected, double actual, double tolerance)
    {
        assertTrue(label + " expected " + expected + " actual " + actual
                + " diff " + Math.abs(expected - actual),
                Math.abs(expected - actual) <= tolerance);
    }
}
