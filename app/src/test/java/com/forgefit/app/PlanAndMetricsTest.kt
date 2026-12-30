package com.forgefit.app

import com.forgefit.app.data.ExerciseCatalog
import com.forgefit.app.domain.EquipNeed
import com.forgefit.app.domain.Equipment
import com.forgefit.app.domain.Experience
import com.forgefit.app.domain.Goal
import com.forgefit.app.domain.Metrics
import com.forgefit.app.domain.PlanGenerator
import com.forgefit.app.domain.Profile
import com.forgefit.app.domain.Sex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanAndMetricsTest {

    @Test
    fun bmiAndBmr() {
        assertEquals(24.5, Metrics.bmi(75.0, 175), 0.1)
        val man = Profile(age = 30, sex = Sex.MALE, heightCm = 175, weightKg = 75.0)
        // Mifflin-St Jeor: 10*75 + 6.25*175 - 5*30 + 5 = 1698.75
        assertEquals(1698.75, Metrics.bmr(man), 0.01)
        val woman = man.copy(sex = Sex.FEMALE)
        assertEquals(1532.75, Metrics.bmr(woman), 0.01)
    }

    @Test
    fun goalCaloriesDirection() {
        val base = Profile(goal = Goal.MUSCLE)
        assertTrue(Metrics.targetCalories(base) > Metrics.tdee(base))
        assertTrue(Metrics.targetCalories(base.copy(goal = Goal.FAT_LOSS)) < Metrics.tdee(base))
    }

    @Test
    fun planHasSevenDaysAndRightWorkoutCount() {
        for (days in 2..6) {
            val plan = PlanGenerator.generate(
                ExerciseCatalog.all,
                Profile(daysPerWeek = days),
            )
            assertEquals(7, plan.days.size)
            assertEquals(days, plan.workoutDays().size)
            plan.workoutDays().forEach { assertTrue(it.items.isNotEmpty()) }
        }
    }

    @Test
    fun bodyweightPlanUsesOnlyBodyweight() {
        val plan = PlanGenerator.generate(
            ExerciseCatalog.all,
            Profile(equipment = Equipment.BODYWEIGHT, daysPerWeek = 4),
        )
        plan.workoutDays().flatMap { it.items }.forEach {
            assertEquals(EquipNeed.BODY, it.exercise.equip)
        }
    }

    @Test
    fun dumbbellPlanSkipsGymOnly() {
        val plan = PlanGenerator.generate(
            ExerciseCatalog.all,
            Profile(equipment = Equipment.DUMBBELL, daysPerWeek = 5),
        )
        plan.workoutDays().flatMap { it.items }.forEach {
            assertTrue(it.exercise.equip != EquipNeed.GYM)
        }
    }

    @Test
    fun beginnerSkipsAdvancedAndStrengthScheme() {
        val plan = PlanGenerator.generate(
            ExerciseCatalog.all,
            Profile(experience = Experience.BEGINNER, goal = Goal.STRENGTH, daysPerWeek = 3),
        )
        val items = plan.workoutDays().flatMap { it.items }
        items.forEach { assertTrue(it.exercise.level != Experience.ADVANCED) }
        assertTrue(items.any { it.exercise.compound && it.reps == "۵" })
    }

    @Test
    fun fatLossHasFinisherMobilityHasMobilityDays() {
        val fat = PlanGenerator.generate(ExerciseCatalog.all, Profile(goal = Goal.FAT_LOSS))
        assertTrue(fat.workoutDays().all { it.finisher != null })
        val mob = PlanGenerator.generate(
            ExerciseCatalog.all,
            Profile(goal = Goal.MOBILITY, daysPerWeek = 4),
        )
        assertTrue(mob.workoutDays().any { it.title.contains("تحرک") })
    }

    @Test
    fun catalogIsLargeAndUnique() {
        assertTrue(ExerciseCatalog.all.size >= 72)
        assertEquals(ExerciseCatalog.all.size, ExerciseCatalog.all.map { it.id }.toSet().size)
    }
}
