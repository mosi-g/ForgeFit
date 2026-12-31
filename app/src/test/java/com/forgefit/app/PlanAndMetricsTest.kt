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
    fun bodyweightPlanUsesFloorAndBodyOnly() {
        for (days in 2..6) {
            val plan = PlanGenerator.generate(
                ExerciseCatalog.all,
                Profile(equipment = Equipment.BODYWEIGHT, daysPerWeek = days),
            )
            plan.workoutDays().flatMap { it.items }.forEach {
                assertTrue(
                    it.exercise.equip == EquipNeed.FLOOR ||
                        it.exercise.equip == EquipNeed.BODY,
                )
            }
        }
    }

    @Test
    fun homeNonePlanIsFloorOnlyForEveryCombo() {
        // Every goal x days x experience: full week, right number of
        // workout days, none empty, every exercise truly no-equipment,
        // and no warmup/finisher text naming gear the user lacks.
        val banned = listOf("دوچرخه", "تردمیل", "طناب", "روئینگ", "نیمکت", "صندلی", "میله", "دیوار")
        for (goal in Goal.entries) for (days in 2..6) for (exp in Experience.entries) {
            val plan = PlanGenerator.generate(
                ExerciseCatalog.all,
                Profile(
                    goal = goal, daysPerWeek = days, experience = exp,
                    equipment = Equipment.HOME_NONE,
                ),
            )
            assertEquals(7, plan.days.size)
            assertEquals(days, plan.workoutDays().size)
            plan.workoutDays().forEach { day ->
                assertTrue("empty day: $goal/$days/$exp", day.items.isNotEmpty())
                // 60-minute sessions ask for 6 (mobility light day: 5);
                // fallback fill must keep days reasonably full.
                assertTrue("thin day: $goal/$days/$exp", day.items.size >= 5)
                assertEquals(day.items.size, day.items.map { it.exercise.id }.toSet().size)
                day.items.forEach {
                    assertEquals(EquipNeed.FLOOR, it.exercise.equip)
                }
                val texts = day.warmup + day.cooldown + listOfNotNull(day.finisher)
                texts.forEach { t -> banned.forEach { b -> assertTrue("$b in: $t", b !in t) } }
            }
        }
    }

    @Test
    fun homeNoneShortFatLossWeekIsFull() {
        // Owner-like profile: fat loss, 6 days, 30 minutes, no gear.
        val plan = PlanGenerator.generate(
            ExerciseCatalog.all,
            Profile(
                goal = Goal.FAT_LOSS, daysPerWeek = 6, sessionMinutes = 30,
                equipment = Equipment.HOME_NONE, limitations = "آسیب کمر",
            ),
        )
        assertEquals(6, plan.workoutDays().size)
        plan.workoutDays().forEach { day ->
            assertEquals(4, day.items.size)
            day.items.forEach { assertEquals(EquipNeed.FLOOR, it.exercise.equip) }
            assertTrue(day.finisher != null && day.finisher?.contains("طناب") == false)
        }
    }

    @Test
    fun floorCatalogIsExactlyTheNoEquipmentSet() {
        val floorIds = ExerciseCatalog.all
            .filter { it.equip == EquipNeed.FLOOR }.map { it.id }.toSet()
        assertEquals(
            setOf(
                "Pushups", "Bodyweight_Squat", "Bodyweight_Walking_Lunge",
                "Plank", "Crunches", "Russian_Twist", "Mountain_Climbers",
                "Dead_Bug", "Side_Bridge", "Butt_Lift_Bridge",
                "Single_Leg_Glute_Bridge", "Glute_Kickback", "Spider_Crawl",
                "Cat_Stretch", "Childs_Pose", "Worlds_Greatest_Stretch",
                "Standing_Hip_Circles", "All_Fours_Quad_Stretch",
                "Dynamic_Chest_Stretch",
            ),
            floorIds,
        )
        // Bar/chair/bench/wall/rope work stays BODY, never FLOOR.
        val bodyIds = ExerciseCatalog.all
            .filter { it.equip == EquipNeed.BODY }.map { it.id }.toSet()
        assertEquals(
            setOf(
                "Pullups", "Chin-Up", "Inverted_Row", "Dips_-_Chest_Version",
                "Incline_Push-Up", "Decline_Push-Up", "Bench_Dips",
                "Hanging_Leg_Raise", "Rope_Jumping",
                "Calf_Stretch_Hands_Against_Wall", "Chair_Lower_Back_Stretch",
            ),
            bodyIds,
        )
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
