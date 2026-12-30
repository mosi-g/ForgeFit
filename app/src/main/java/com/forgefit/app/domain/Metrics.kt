package com.forgefit.app.domain

import kotlin.math.roundToInt

/** Body metrics: BMI, BMR (Mifflin-St Jeor), TDEE and goal calories.
 * Estimates only, not medical advice. */
object Metrics {

    fun bmi(weightKg: Double, heightCm: Int): Double {
        if (heightCm <= 0) return 0.0
        val m = heightCm / 100.0
        return weightKg / (m * m)
    }

    fun bmiLabel(bmi: Double): String = when {
        bmi <= 0 -> "—"
        bmi < 18.5 -> "کم‌وزن"
        bmi < 25.0 -> "طبیعی"
        bmi < 30.0 -> "اضافه‌وزن"
        else -> "چاقی"
    }

    /** Mifflin-St Jeor basal metabolic rate, kcal/day. */
    fun bmr(p: Profile): Double {
        val base = 10.0 * p.weightKg + 6.25 * p.heightCm - 5.0 * p.age
        return if (p.sex == Sex.MALE) base + 5.0 else base - 161.0
    }

    fun tdee(p: Profile): Double = bmr(p) * p.activity.factor

    /** Daily calorie target for the goal: surplus for muscle/strength,
     * deficit for fat loss, maintenance otherwise. */
    fun targetCalories(p: Profile): Int {
        val t = tdee(p)
        val adjusted = when (p.goal) {
            Goal.MUSCLE -> t + 300.0
            Goal.STRENGTH -> t + 200.0
            Goal.FAT_LOSS -> t - 500.0
            Goal.ENDURANCE, Goal.MOBILITY -> t
        }
        // Never prescribe below a sane floor.
        return maxOf(adjusted, 1200.0).roundToInt()
    }

    /** Rough protein target in grams/day by goal. */
    fun proteinGrams(p: Profile): Int {
        val perKg = when (p.goal) {
            Goal.MUSCLE, Goal.STRENGTH -> 1.8
            Goal.FAT_LOSS -> 2.0
            Goal.ENDURANCE -> 1.4
            Goal.MOBILITY -> 1.2
        }
        return (p.weightKg * perKg).roundToInt()
    }
}
