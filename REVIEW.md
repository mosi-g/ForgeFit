# ForgeFit v1 — review

Version 1.0.0 (1), applicationId `com.forgefit.app`, ARM64 only,
minSdk 24 / targetSdk 36. Single-module Kotlin + Compose
(AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Coil 2.7.0 —
same toolchain family as FormatForge). Only permission: INTERNET.

## What mosi asked / what was built

- Beautiful clean app: Persian RTL UI, dark charcoal + lime accent,
  cards, 4 tabs (خانه، برنامه، حرکات، پروفایل).
- First-run profile: name, sex, age, height, weight, activity level,
  experience, goal (muscle / fat loss / strength / endurance /
  mobility), days per week 2-6, session minutes, equipment
  (gym / dumbbells / bodyweight), optional limitations note.
  Editable later; plan regenerates.
- Plan generator (deterministic, pure Kotlin): full-body (2-3d),
  upper/lower (4d), PPL+upper/lower (5d), PPLx2 (6d); mobility goal
  alternates mobility days with light full body. Sets/reps/rest by
  goal, warmup/cooldown, fat-loss/endurance cardio finisher, rest
  days spread over Sat-Fri week. Equipment and experience filter
  exercise selection (beginners skip advanced movements).
- Metrics: BMI + label, BMR (Mifflin-St Jeor), TDEE, goal calories
  (surplus/deficit with 1200 floor), protein target.
- 89 exercises across chest/back/legs/shoulders/arms/core/glutes/
  cardio/mobility/full-body, each with Persian name, English name,
  muscle, level, 2-4 Persian instruction steps written for this app,
  and a tip. Search + category filter.
- Photos/animation: ids verified against free-exercise-db
  exercises.json (897 entries fetched 2026-12-30; all 89 ids present
  with images). Photos hotlink from its GitHub raw CDN, not bundled
  (image origin unclear); attribution shown in app. Animation =
  crossfade between the two real start/end frames every ~900ms,
  tap to pause — honestly labeled, not a GIF, not self-made.
  ExerciseDB GIFs were not used (license unclear).
- Guided session: exercise by exercise, animated photo, steps,
  set check-off, rest timer (+15 / skip), progress bar, elapsed
  time, finish summary; history + streak + totals on home, stored
  locally (SharedPreferences + JSON). No account/cloud.
- Safety note in onboarding and metrics card; limitations note is
  stored and shown with advice to consult a professional (it does
  not auto-filter exercises — stated honestly in UI copy).

## Verification here

- Pure-logic harness compiled and ran real Models/Metrics/
  PlanGenerator/ExerciseCatalog: all day counts 2-6 x all goals x
  all equipment produce 7-day plans with non-empty workout days;
  bodyweight plans contain only bodyweight exercises; BMI/BMR
  values checked. Unit tests for CI in app/src/test.
- kotlinc parse scan of all 12 Kotlin files: no syntax errors
  (unresolved-reference noise only, no Android/Compose classpath).
- XML and workflow YAML parse clean.
- Image URL spot-check: 5 exercises x 2 frames, all HTTP 200.
- Gradle build attempted: stops downloading the distribution
  (SSLException in this sandbox, same as Vexa/FormatForge).
  No full compile claimed; CI + phone are the proof.
- Zip contents checked; no keystore/secret material.

## Phone test steps

1. Push to a GitHub repo, run `debug-apk` workflow, install the
   arm64 artifact.
2. First run: fill profile with each goal once (edit in پروفایل)
   and check the week plan changes sensibly.
3. Open a few exercises: photos load and animate, tap pauses.
4. Start today's workout: check sets, rest timer counts down,
   finish, history + streak update on home.
5. Airplane mode: app works, photos show blank/white boxes
   (known limit — images are online by design).

## Known limits

- Photos need internet; no offline image cache beyond Coil's.
- Plan is rule-based, not AI/coach; no weight progression tracking
  per exercise yet, no notifications/reminders.
- Limitations text does not filter exercises automatically.
- es/ru/zh-style extra locales: UI is Persian only (app name English).
- Release signing not set up; debug APK only.
