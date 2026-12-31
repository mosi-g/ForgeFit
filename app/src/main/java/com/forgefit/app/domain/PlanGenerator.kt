package com.forgefit.app.domain

/**
 * Deterministic rule-based weekly plan from the profile.
 * Pure Kotlin: same profile in, same plan out (unit-tested).
 *
 * Splits by days/week:
 *  2-3 full body, 4 upper/lower, 5 push/pull/legs+upper/lower,
 *  6 push/pull/legs x2. Mobility goal replaces strength days with
 *  mobility + light full body; fat loss/endurance add finishers.
 */
object PlanGenerator {

    private data class Scheme(val sets: Int, val reps: String, val restSec: Int)

    private fun scheme(goal: Goal, compound: Boolean, exp: Experience): Scheme =
        when (goal) {
            Goal.STRENGTH ->
                if (compound) Scheme(4, "۵", 150) else Scheme(3, "۸", 90)
            Goal.MUSCLE ->
                if (compound) Scheme(4, "۸ تا ۱۰", 90) else Scheme(3, "۱۰ تا ۱۲", 60)
            Goal.FAT_LOSS -> Scheme(3, "۱۲ تا ۱۵", 45)
            Goal.ENDURANCE -> Scheme(3, "۱۵ تا ۲۰", 40)
            Goal.MOBILITY -> Scheme(2, "۳۰ تا ۴۵ ثانیه", 30)
        }.let { s ->
            // Beginners do one set less on compounds.
            if (exp == Experience.BEGINNER && compound && s.sets > 3)
                s.copy(sets = s.sets - 1) else s
        }

    private fun usable(e: Exercise, p: Profile): Boolean {
        val equipOk = when (p.equipment) {
            Equipment.GYM -> true
            Equipment.DUMBBELL -> e.equip != EquipNeed.GYM
            Equipment.BODYWEIGHT -> e.equip == EquipNeed.FLOOR || e.equip == EquipNeed.BODY
            // Truly nothing: floor only, no bar/chair/bench/wall/rope.
            Equipment.HOME_NONE -> e.equip == EquipNeed.FLOOR
        }
        if (!equipOk) return false
        // Beginners skip advanced-only movements.
        if (p.experience == Experience.BEGINNER && e.level == Experience.ADVANCED) return false
        return true
    }

    /** Fallback order when a split's own categories cannot fill a day
     * (e.g. HOME_NONE has no floor back/shoulders/arms exercise):
     * big floor-friendly work first, stretches last. */
    private val fallbackCats = listOf(
        Category.LEGS, Category.GLUTES, Category.CHEST, Category.CORE,
        Category.CARDIO, Category.FULL_BODY, Category.BACK,
        Category.SHOULDERS, Category.ARMS, Category.MOBILITY,
    )

    /** Picks [count] exercises from categories in order, compounds first,
     * rotating by [seed] so repeated days differ. If those categories
     * hold fewer than [count] usable exercises (empty pool included),
     * the day is filled from the other usable categories so it never
     * comes out empty or near-empty; the equipment filter still
     * applies to every fallback pick. */
    private fun pick(
        catalog: List<Exercise>,
        p: Profile,
        cats: List<Category>,
        count: Int,
        seed: Int,
    ): List<PlannedExercise> {
        fun rotated(pool: List<Exercise>): List<Exercise> =
            if (pool.isEmpty()) pool
            else pool.drop(seed % pool.size) + pool.take(seed % pool.size)

        val pool = rotated(
            catalog.filter { it.category in cats && usable(it, p) }
                .sortedWith(compareByDescending<Exercise> { it.compound }.thenBy { it.id }),
        )
        // Prefer one per category first for balance, then fill.
        val chosen = mutableListOf<Exercise>()
        for (c in cats) pool.firstOrNull { it.category == c && it !in chosen }
            ?.let { chosen += it }
        for (e in pool) {
            if (chosen.size >= count) break
            if (e !in chosen) chosen += e
        }
        if (chosen.size < count) {
            val fallbackPool = catalog.filter { it.category !in cats && usable(it, p) }
            // One per fallback category first, rotating within each
            // category by seed so repeated days (push A/B, pull A/B
            // at home) do not come out as near-copies.
            for ((ci, c) in fallbackCats.withIndex()) {
                if (chosen.size >= count) break
                val inCat = fallbackPool.filter { it.category == c && it !in chosen }
                    .sortedWith(compareByDescending<Exercise> { it.compound }.thenBy { it.id })
                if (inCat.isNotEmpty()) chosen += inCat[(seed + ci) % inCat.size]
            }
            val rest = rotated(
                fallbackPool.sortedWith(
                    compareByDescending<Exercise> { it.compound }
                        .thenBy { fallbackCats.indexOf(it.category) }
                        .thenBy { it.id },
                ),
            )
            for (e in rest) {
                if (chosen.size >= count) break
                if (e !in chosen) chosen += e
            }
        }
        return chosen.take(count).map { e ->
            val s = scheme(p.goal, e.compound, p.experience)
            PlannedExercise(e, s.sets, s.reps, s.restSec)
        }
    }

    private fun exerciseCount(p: Profile): Int = when {
        p.sessionMinutes <= 30 -> 4
        p.sessionMinutes <= 45 -> 5
        p.sessionMinutes <= 60 -> 6
        p.sessionMinutes <= 75 -> 7
        else -> 8
    }

    /** Warmup text follows the equipment the user actually has:
     * HOME_NONE never mentions a bike, bench or wall. */
    private fun warmup(p: Profile): List<String> = when (p.equipment) {
        Equipment.GYM -> listOf(
            "۵ دقیقه راه رفتن سریع یا دوچرخه سبک",
            "چرخش لگن و شانه، هر کدام ۱۰ بار",
            "۱۰ اسکوات وزن بدن و ۸ شنا شیب‌دار",
        )
        Equipment.DUMBBELL, Equipment.BODYWEIGHT -> listOf(
            "۳ دقیقه راه رفتن سریع درجا و بالا آوردن زانو",
            "چرخش لگن و شانه، هر کدام ۱۰ بار",
            "۱۰ اسکوات وزن بدن و ۸ شنا شیب‌دار",
        )
        Equipment.HOME_NONE -> listOf(
            "۳ دقیقه راه رفتن درجا و بالا آوردن زانو",
            "چرخش لگن و شانه، هر کدام ۱۰ بار",
            "۱۰ اسکوات وزن بدن و ۶ تا ۸ شنا با دامنه راحت",
        )
    }

    private val cooldown = listOf(
        "کشش سینه و پشت ران، هر کدام ۳۰ ثانیه",
        "حالت کودک و کشش گربه، ۱ دقیقه",
        "نفس عمیق و راه رفتن آرام ۲ دقیقه",
    )

    private fun finisher(p: Profile): String? = when (p.goal) {
        Goal.FAT_LOSS -> when (p.equipment) {
            Equipment.GYM ->
                "فینیشر: ۸ دقیقه اینتروال (۳۰ ثانیه سریع، ۳۰ ثانیه آرام) با طناب یا دوچرخه"
            Equipment.DUMBBELL, Equipment.BODYWEIGHT ->
                "فینیشر: ۸ دقیقه اینتروال (۳۰ ثانیه سریع، ۳۰ ثانیه آرام) با طناب یا کوهنوردی درجا"
            Equipment.HOME_NONE ->
                "فینیشر: ۸ دقیقه اینتروال درجا (۳۰ ثانیه کوهنوردی یا اسکوات سریع، ۳۰ ثانیه آرام)"
        }
        Goal.ENDURANCE -> when (p.equipment) {
            Equipment.GYM ->
                "فینیشر: ۱۰ دقیقه هوازی با ریتم ثابت (تردمیل، دوچرخه یا روئینگ)"
            Equipment.DUMBBELL, Equipment.BODYWEIGHT ->
                "فینیشر: ۱۰ دقیقه هوازی با ریتم ثابت (راه رفتن سریع درجا، طناب آرام یا کوهنوردی سبک)"
            Equipment.HOME_NONE ->
                "فینیشر: ۱۰ دقیقه حرکت پیوسته درجا (راه رفتن سریع درجا، کوهنوردی آرام و اسکوات سبک به نوبت)"
        }
        else -> null
    }

    private fun day(
        title: String,
        focus: String,
        items: List<PlannedExercise>,
        p: Profile,
    ): WorkoutDay = WorkoutDay(title, focus, items, warmup(p), cooldown, finisher(p))

    private fun mobilityDay(catalog: List<Exercise>, p: Profile, seed: Int): WorkoutDay {
        val items = pick(catalog, p, listOf(Category.MOBILITY, Category.CORE), 6, seed)
            .map { it.copy(sets = 2, reps = "۳۰ تا ۴۵ ثانیه", restSec = 20) }
        return WorkoutDay(
            "تحرک و کشش", "انعطاف، تعادل و ریکاوری", items,
            listOf(
                if (p.equipment == Equipment.HOME_NONE) "۳ دقیقه راه رفتن آرام درجا"
                else "۳ دقیقه راه رفتن آرام",
            ),
            cooldown, null,
        )
    }

    fun generate(catalog: List<Exercise>, p: Profile): WeekPlan {
        val n = exerciseCount(p)
        val days = mutableListOf<WorkoutDay>()
        if (p.goal == Goal.MOBILITY) {
            // Alternate mobility with light full-body strength.
            var seed = 0
            repeat(p.daysPerWeek.coerceIn(2, 6)) { i ->
                days += if (i % 2 == 0) mobilityDay(catalog, p, seed)
                else day(
                    "تمام بدن سبک", "قدرت پایه با وزن بدن",
                    pick(catalog, p, listOf(Category.LEGS, Category.CHEST, Category.BACK, Category.CORE), 5, seed), p,
                )
                seed += 3
            }
            return withRestDays(days, p.daysPerWeek)
        }
        val splits: List<Triple<String, String, List<Category>>> = when (p.daysPerWeek.coerceIn(2, 6)) {
            2, 3 -> listOf(
                Triple("تمام بدن A", "پا، سینه، پشت", listOf(Category.LEGS, Category.CHEST, Category.BACK, Category.CORE)),
                Triple("تمام بدن B", "پا، سرشانه، بازو", listOf(Category.LEGS, Category.SHOULDERS, Category.ARMS, Category.GLUTES)),
                Triple("تمام بدن C", "تمام بدن و میان‌تنه", listOf(Category.FULL_BODY, Category.BACK, Category.CHEST, Category.CORE)),
            )
            4 -> listOf(
                Triple("بالاتنه A", "سینه، پشت، سرشانه", listOf(Category.CHEST, Category.BACK, Category.SHOULDERS, Category.ARMS)),
                Triple("پایین‌تنه A", "پا و باسن", listOf(Category.LEGS, Category.GLUTES, Category.CORE)),
                Triple("بالاتنه B", "پشت، سینه، بازو", listOf(Category.BACK, Category.CHEST, Category.ARMS, Category.SHOULDERS)),
                Triple("پایین‌تنه B", "پا، باسن، میان‌تنه", listOf(Category.LEGS, Category.GLUTES, Category.CORE)),
            )
            5 -> listOf(
                Triple("پوش", "سینه، سرشانه، پشت بازو", listOf(Category.CHEST, Category.SHOULDERS, Category.ARMS)),
                Triple("پول", "پشت و جلو بازو", listOf(Category.BACK, Category.ARMS, Category.CORE)),
                Triple("پا", "پا و باسن", listOf(Category.LEGS, Category.GLUTES)),
                Triple("بالاتنه", "سینه، پشت، بازو", listOf(Category.CHEST, Category.BACK, Category.ARMS)),
                Triple("پایین‌تنه و میان‌تنه", "پا، باسن، شکم", listOf(Category.LEGS, Category.GLUTES, Category.CORE)),
            )
            else -> listOf(
                Triple("پوش A", "سینه، سرشانه، پشت بازو", listOf(Category.CHEST, Category.SHOULDERS, Category.ARMS)),
                Triple("پول A", "پشت و جلو بازو", listOf(Category.BACK, Category.ARMS)),
                Triple("پا A", "پا و باسن", listOf(Category.LEGS, Category.GLUTES, Category.CORE)),
                Triple("پوش B", "سرشانه، سینه، پشت بازو", listOf(Category.SHOULDERS, Category.CHEST, Category.ARMS)),
                Triple("پول B", "پشت، جلو بازو، میان‌تنه", listOf(Category.BACK, Category.ARMS, Category.CORE)),
                Triple("پا B", "پا، باسن، میان‌تنه", listOf(Category.GLUTES, Category.LEGS, Category.CORE)),
            )
        }
        val count = p.daysPerWeek.coerceIn(2, 6)
        for (i in 0 until count) {
            val (title, focus, cats) = splits[i % splits.size]
            days += day(title, focus, pick(catalog, p, cats, n, seed = i * 3), p)
        }
        return withRestDays(days, count)
    }

    /** Lays workout days over a 7-day week (Sat..Fri) with rest days
     * spread out: training days first pattern per count. */
    private fun withRestDays(workouts: List<WorkoutDay>, count: Int): WeekPlan {
        val trainIdx = when (count.coerceIn(2, 6)) {
            2 -> setOf(0, 3)
            3 -> setOf(0, 2, 4)
            4 -> setOf(0, 1, 3, 4)
            5 -> setOf(0, 1, 2, 4, 5)
            else -> setOf(0, 1, 2, 3, 4, 5)
        }
        val week = mutableListOf<WorkoutDay>()
        var w = 0
        for (i in 0..6) {
            if (i in trainIdx && w < workouts.size) week += workouts[w++]
            else week += WorkoutDay("استراحت", "ریکاوری، خواب و پروتئین کافی", emptyList(), emptyList(), emptyList(), null, restDay = true)
        }
        return WeekPlan(week)
    }

    val weekdayFa = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه")
}
