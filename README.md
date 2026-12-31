# ForgeFit

A clean Persian (RTL) Android workout app. First run builds a profile
(name, age, sex, height, weight, activity, experience, goal, days/week,
session length, equipment), then generates a weekly plan from it.
Equipment is honest: full gym, dumbbells at home, bodyweight with
a bar/chair/bench, or **home with no equipment at all** — that mode
only uses the 19 floor exercises (no bar, chair, bench, wall or
rope) and its warmup/finisher text never names gear you lack:
full-body / upper-lower / push-pull-legs splits by days per week,
sets/reps/rest by goal (muscle, fat loss, strength, endurance,
mobility), warmup/cooldown and cardio finishers. BMI, BMR
(Mifflin-St Jeor), TDEE, goal calories and protein target are shown
on the home tab.

- 89 exercises with Persian instructions, search and category filter.
- Exercise photos are the two real start/end frames from
  [free-exercise-db](https://github.com/yuhonas/free-exercise-db)
  (Unlicense dataset), loaded from its GitHub raw CDN and crossfaded
  as a frame animation. Images are not bundled in the APK.
- Guided session: set check-off, rest timer, progress, history and
  streak stored locally. No account, no cloud.
- Only permission: INTERNET (for the photos).
- Builds for arm64-v8a, armeabi-v7a, x86, x86_64 and universal
  (no native code, so every APK genuinely runs); the workflow
  uploads all five.

Not medical advice; stop if something hurts.

## Build

Push to GitHub and run the `debug-apk` workflow, or locally:
`./gradlew :app:assembleDebug` (JDK 21).

## فارسی

اپ تمرین ورزشی فارسی و راست‌چین. اول پروفایل می‌گیرد و بر اساس هدف
(عضله‌سازی، چربی‌سوزی، قدرت، استقامت، انعطاف) برنامه‌ی هفتگی می‌سازد.
امکانات چهار حالت دارد: باشگاه کامل، دمبل در خانه، وزن بدن
(میله/صندلی) و خانه بدون امکانات — حالت آخر فقط با ۱۹ حرکت روی زمین
و بدون هیچ وسیله‌ای برنامه می‌سازد.
۸۹ حرکت با آموزش فارسی و عکس؛ انیمیشن از دو عکس واقعی شروع/پایان حرکت
از free-exercise-db ساخته می‌شود. جلسه‌ی تمرین هدایت‌شده با تیک ست،
تایمر استراحت و تاریخچه‌ی محلی دارد. فقط مجوز اینترنت برای عکس‌ها.
