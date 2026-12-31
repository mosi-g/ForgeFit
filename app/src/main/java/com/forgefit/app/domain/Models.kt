package com.forgefit.app.domain

enum class Sex(val fa: String) { MALE("مرد"), FEMALE("زن") }

enum class ActivityLevel(val fa: String, val factor: Double) {
    SEDENTARY("کم‌تحرک", 1.2),
    LIGHT("فعالیت سبک", 1.375),
    MODERATE("فعالیت متوسط", 1.55),
    ACTIVE("فعال", 1.725),
    ATHLETE("ورزشکار", 1.9),
}

enum class Experience(val fa: String) {
    BEGINNER("مبتدی"), INTERMEDIATE("متوسط"), ADVANCED("پیشرفته")
}

enum class Goal(val fa: String, val desc: String) {
    MUSCLE("عضله‌سازی", "حجم و فرم عضله"),
    FAT_LOSS("چربی‌سوزی", "کاهش وزن و چربی"),
    STRENGTH("قدرت", "قوی‌تر شدن در حرکات اصلی"),
    ENDURANCE("استقامت و تناسب", "نفس و آمادگی عمومی"),
    MOBILITY("انعطاف و تحرک", "کشش، تعادل و مفصل سالم"),
}

enum class Equipment(val fa: String, val desc: String) {
    GYM("باشگاه کامل", "همه دستگاه‌ها و وزنه‌ها"),
    DUMBBELL("دمبل در خانه", "فقط یک جفت دمبل"),
    BODYWEIGHT("وزن بدن (میله/صندلی)", "میله، صندلی یا نیمکت داری"),
    HOME_NONE("خانه بدون امکانات", "فقط خودت و زمین؛ هیچ وسیله‌ای لازم نیست"),
}

/** Equipment an exercise honestly needs.
 * FLOOR: truly nothing but the floor (no bar, chair, bench, wall
 * or rope). BODY: bodyweight but needs a bar/chair/bench/wall/rope.
 * DUMBBELL: dumbbells (or a gym). GYM: gym machines/barbell. */
enum class EquipNeed(val fa: String) {
    FLOOR("بدون امکانات"),
    BODY("میله/صندلی"),
    DUMBBELL("دمبل"),
    GYM("باشگاه"),
}

enum class Category(val fa: String) {
    CHEST("سینه"), BACK("پشت"), LEGS("پا"), SHOULDERS("سرشانه"),
    ARMS("بازو"), CORE("شکم و میان‌تنه"), GLUTES("باسن"),
    CARDIO("هوازی"), MOBILITY("کشش و تحرک"), FULL_BODY("تمام بدن"),
}

data class Profile(
    val name: String = "",
    val age: Int = 25,
    val sex: Sex = Sex.MALE,
    val heightCm: Int = 175,
    val weightKg: Double = 75.0,
    val activity: ActivityLevel = ActivityLevel.MODERATE,
    val experience: Experience = Experience.BEGINNER,
    val goal: Goal = Goal.MUSCLE,
    val daysPerWeek: Int = 3,
    val sessionMinutes: Int = 60,
    val equipment: Equipment = Equipment.GYM,
    val limitations: String = "",
)

data class Exercise(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val category: Category,
    val muscleFa: String,
    val equip: EquipNeed,
    val level: Experience,
    val steps: List<String>,
    val tip: String,
    val compound: Boolean = false,
) {
    val imageStart: String
        get() = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/$id/0.jpg"
    val imageEnd: String
        get() = "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises/$id/1.jpg"
}

data class PlannedExercise(
    val exercise: Exercise,
    val sets: Int,
    val reps: String,
    val restSec: Int,
)

data class WorkoutDay(
    val title: String,
    val focus: String,
    val items: List<PlannedExercise>,
    val warmup: List<String>,
    val cooldown: List<String>,
    val finisher: String? = null,
    val restDay: Boolean = false,
)

data class WeekPlan(val days: List<WorkoutDay>) {
    fun workoutDays(): List<WorkoutDay> = days.filter { !it.restDay }
}

data class HistoryEntry(
    val dateIso: String,
    val title: String,
    val exercisesDone: Int,
    val setsDone: Int,
    val minutes: Int,
)
