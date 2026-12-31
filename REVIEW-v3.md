# ForgeFit v3 — review

Version 1.2.0 (versionCode 3; per-ABI offsets unchanged, so splits
are 31/32/33/34 and universal is 30). Based on v2, copied to
`workout-app-v3/`. Zip `WorkoutApp-v3.zip`, 33 entries,
testzip clean.

Owner ask: «یه حالت خانه بدون امکانات هم بزار با ui جدید و بهتر»
(add a no-equipment home mode, with a new and better UI).

## Home with no equipment (خانه بدون امکانات)

The old BODYWEIGHT mode was not truly equipment-free: its pool
included pull-up bar, parallel-bar, bench, chair, wall and rope
exercises. Fixed honestly:

- New `Equipment.HOME_NONE` «خانه بدون امکانات»; BODYWEIGHT
  renamed «وزن بدن (میله/صندلی)». Each equipment option now also
  carries a one-line description shown in the profile form.
- New `EquipNeed.FLOOR` for exercises that need truly nothing but
  the floor. Exactly 19 reclassified, verified against the
  catalog: Pushups, Bodyweight_Squat, Bodyweight_Walking_Lunge,
  Plank, Crunches, Russian_Twist, Mountain_Climbers, Dead_Bug,
  Side_Bridge, Butt_Lift_Bridge, Single_Leg_Glute_Bridge,
  Glute_Kickback, Spider_Crawl, Cat_Stretch, Childs_Pose,
  Worlds_Greatest_Stretch, Standing_Hip_Circles,
  All_Fours_Quad_Stretch, Dynamic_Chest_Stretch.
  The 11 bar/chair/bench/wall/rope ones stay `BODY` (Pullups,
  Chin-Up, Inverted_Row, Dips, Incline/Decline Push-Up, Bench
  Dips, Hanging Leg Raise, Rope Jumping, calf wall stretch,
  chair stretch). Catalog counts: FLOOR 19, BODY 11, DUMBBELL 19,
  GYM 40, total 89.
- PlanGenerator filter: HOME_NONE = FLOOR only; BODYWEIGHT =
  FLOOR+BODY; DUMBBELL = anything except GYM; GYM = all.
- There is no honest floor exercise for back/shoulders/arms in
  the catalog, so `pick()` now fills a day from the other usable
  categories when the split's own pool is empty or too small
  (equipment filter still applies to every fallback pick; big
  floor work first, stretches last, rotated by seed so push A/B
  and pull A/B at home are not near-copies). The Plan tab says
  this plainly in a note card when HOME_NONE is selected instead
  of pretending a pull day trains the back.
- Warmup/finisher text follows the equipment: HOME_NONE never
  mentions bike, treadmill, rope, rowing, bench, chair, bar or
  wall (in-place marching, mountain climbers, bodyweight squats
  instead). Dumbbell/bodyweight finishers also dropped the bike/
  treadmill assumption; gym text unchanged.
- Stored profiles keep working: equipment persists by enum name,
  old BODYWEIGHT values still load, HOME_NONE saves the same way.

## New UI (Persian RTL, same flows, no new dependencies)

- Theme: richer palette in both light and dark — layered
  surface-container depths, secondary (teal) and tertiary
  (amber) containers, larger radii (10–32dp), fuller type scale
  with generous line heights and no letterSpacing (it breaks
  Persian letter joining).
- Components: cards with elevation + hairline borders, bordered
  chips, gradient-bar section titles with optional subtitle,
  thicker progress ring, and a new `OptionCard` (glyph tile,
  title, subtitle, filled check, selected border/elevation;
  stacked variant for half-width cards). Exercise rows now show
  the honest equipment chip («بدون امکانات» highlighted,
  «میله/صندلی», «دمبل», «باشگاه»); the detail dialog shows it too.
- Profile: equipment is a 2×2 grid of selectable cards with
  glyph + subtitle per option including the new mode, plus a
  plain explanation when HOME_NONE is chosen; goals are full
  option cards with glyphs; grouped cards with gradient markers;
  sliders with value chips and themed tracks; choice chips with
  selected fill/border; bigger submit button.
- App: floating rounded bottom navigation with border and
  elevation, gradient onboarding header that names the
  no-equipment mode, home hero with three-stop gradient, border
  and equipment/exercise-count chips, greeting and profile
  headers show goal + equipment chips, stat cards with glyphs,
  rest-day hero in teal, plan day cards with today elevation,
  library chips/search/empty state polished, session cards with
  larger radii and set-card elevation. All Persian strings and
  flows preserved; additions are the equipment labels/notes.

## Verification (honest)

- Logic harness compiled from the real domain + catalog code:
  HOME_NONE across every goal × days 2–6 × experience × session
  length 20–120 min (450 combos) — 7-day weeks, correct workout
  count, no empty or duplicate-filled days, every exercise
  FLOOR, warmup/cooldown/finisher free of bike/treadmill/rope/
  rowing/bench/chair/bar/wall words; day size 4–8 exercises.
  All four equipment modes × goal × days × experience
  (300 combos) — non-empty days, equipment rules hold,
  beginners never get advanced movements. Passed.
- Owner-like profile (fat loss, 6 days, 30 min, HOME_NONE):
  6 workout days × 4 floor exercises, in-place interval
  finisher, varied days. Passed.
- Unit tests: 11 (3 new — floor-only for every HOME_NONE combo,
  short fat-loss home week, exact FLOOR/BODY catalog sets;
  bodyweight test updated to FLOOR+BODY). Run locally against a
  JUnit stub since Gradle cannot run here: 11/11 passed. The
  real JUnit run is the CI workflow's `testDebugUnitTest` step.
- Kotlinc parse scan of all 11 main Kotlin files: no syntax
  errors; the errors reported are unresolved Android/Compose
  references and their cascades, as expected without the SDK.
  The two riskiest new Compose APIs (`FilterChipDefaults.
  filterChipBorder` parameter names, `surfaceContainer*`
  color-scheme parameters) were checked against the Material3
  API reference.
- XML: 6 files parse. Workflow YAML parses and is unchanged
  (multi-arch splits + per-ABI versionCode offsets kept).
- Diff vs v2 accounted: 11 files changed (README, version bump,
  catalog, Models, PlanGenerator, 5 UI files, tests) plus this
  report; Store, MainActivity, Metrics, manifest, resources and
  workflow untouched.
- Full Gradle build NOT claimed: distribution download SSL
  blocks it here. CI/phone is the proof, including the visual
  result of the new UI and that the five APKs come out with the
  expected names/versionCodes.

## Limits

Images need internet; rule-based plan, not a coach; no
weight-progress tracking or reminders; limitations text (e.g.
back injury) is stored and shown as a caution, not auto-filtered
from exercise selection; home-none back/arms days are filled
with core/legs/cardio floor work as noted above; debug signing
only.
