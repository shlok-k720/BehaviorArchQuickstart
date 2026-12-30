# BehaviorArchitectures Quickstart

A ready-to-run FTC project showing how to use
[**BehaviorArchitectures**](https://github.com/shlok-k720/BehaviorArchitectures) —
a library that gives your robot code composable ways to structure
behavior:

- **Behavior trees** — reactive, priority-ordered decision making
  ("if this, else that", re-evaluated every tick).
- **Commands** — WPILib-style command-based programming with a scheduler,
  requirement tokens, triggers, and command groups.
- **State machines** — explicit states with transitions, for routines that
  are naturally "do this, then that, then the other thing".
- **Streams** (`cmd2`) — values that update every loop, and actions built
  from them. The main way to write actions in v1.0.0.
- **Dataflow** — sensor values wired through math, filters, and PID.
- **Actors** — parts of the robot that talk by sending messages.
- **GOAP** — autos that plan their own steps and replan when things change.

All of them run through one `ArchitecturalOpMode` (call the
delegate methods — `tree(...)`, `commands(...)`, `schedule(...)`,
`enableLogging(...)` — directly in `build()`; `ArchitectureManager` and
`build(manager)` are deprecated) with one shared blackboard, which is
cleared on every reset/init, so board values do not persist across OpModes,
and they convert into each other: a command can run as a state-machine
state, a tree can run as a command, and so on. This quickstart is based on
the official FIRST Tech Challenge SDK quickstart for the BIOBUZZ
(2026–2027) season, with the library wired in and examples in `TeamCode`.

## Getting started

1. Clone this repository and open it in Android Studio (Narwhal 3 or later).
2. Let Gradle sync. The BehaviorArchitectures dependency is already
   declared in `TeamCode/build.gradle`:

   ```groovy
   repositories {
       maven { url 'https://jitpack.io' }
       maven { url 'https://repo.dairy.foundation/releases' } // Sloth, via FTCUtils
   }

   dependencies {
       // One line: BA's ftc artifact re-exports all of FTCUtils'
       // runtime modules, so no separate FTCUtils line is needed
       // even though the examples import FTCUtils directly.
       implementation 'com.github.shlok-k720.BehaviorArchitectures:ftc:v1.4.1'
       // FtcAutoPark: automated leaving/parking and target/intake
       // routing (the autopark examples below)
       implementation 'com.github.shlok-k720.FtcAutoPark:ftc:v0.3.2'
       // FTCUtils' geometry classes extend Pedro types (compileOnly
       // there), so projects using them declare Pedro themselves.
       implementation 'com.pedropathing:core:3.0.2'
   }
   ```

3. Create a robot configuration with these device names (the examples
   expect exactly these):

   | Name        | Type  | What it is    |
   |-------------|-------|---------------|
   | `leftFront` | Motor | Drive motor   |
   | `rightFront`| Motor | Drive motor   |
   | `leftBack`  | Motor | Drive motor   |
   | `rightBack` | Motor | Drive motor   |
   | `intake`    | Motor | Intake motor  |
   | `claw`      | Servo | Claw servo    |

4. Deploy to the Robot Controller and pick an OpMode from the
   **BehaviorArchitectures** group.

## The examples

Every example drives the same simple robot (`robot/Robot.java`: mecanum
drive + intake + claw), so you can compare the same behavior written several
ways.

### `org.firstinspires.ftc.teamcode.robot`

- **`Robot.java`** — hardware wrapper shared by all examples. Also defines
  the requirement tokens (`DRIVE`, `INTAKE`, `CLAW`) the command examples
  use.

### `org.firstinspires.ftc.teamcode.trees` — behavior trees

- **`TreeTeleOp`** — a reactive selector: while **A** is held the intake
  runs, otherwise the robot drives from the sticks. Shows conditions,
  actions, and how a reactive tree re-decides every tick.
- **`TreeAuto`** — a sequence: drive forward, intake for 2 s (a `waitMs`
  timeout decorator), drive back, open the claw.
- **`DriveForTimeNode`** — writing your own leaf node by subclassing
  `BehaviorNode` (`onStart` / `onTick` / `onEnd`).

### `org.firstinspires.ftc.teamcode.commands` — command-based

- **`CommandTeleOp`** — a default drive command plus gamepad triggers:
  **A** held runs the intake (`whileTrue`), **B** runs a score sequence
  (`onTrue`). `scheduler()` is typed as the `Scheduler` interface
  (the shared instance can be swapped, see below).
- **`CommandAuto`** — a sequential routine built with
  `commands(...)`; timed drives use `race` against a wait.
- **`DriveCommand`** — writing your own command by subclassing `CommandBase`
  (`Command` is now the interface it implements)
  (`start` / `loop` / `isRunning` / `end`), with requirement tokens.

### `org.firstinspires.ftc.teamcode.fsm` — state machines

- **`FsmTeleOp`** — `IDLE` / `INTAKE` / `SCORE` states with button-driven
  transitions.
- **`FsmAuto`** — an ordered routine: timed drive cases, an intake case,
  an instant score case.
- **`DriveCase`** and **`IntakeCase`** — writing your own cases by
  subclassing `Case`, timing with FTCUtils' `Clock.Helper` (see `TimingExample`).

### `org.firstinspires.ftc.teamcode.streams` — streams (new in v1.0.0)

- **`StreamTeleOp`** — default drive stream plus button triggers for
  intake and scoring, each claiming its subsystem.
- **`StreamAuto`** — sequence/parallel/timeout stream operators.
- **`SubscribeTeleOp`** — `subscribe(command)`: schedule a command every
  time a stream's value changes (claw on a trigger crossing halfway),
  without polling in `onLoop`.

### `org.firstinspires.ftc.teamcode.dsl` — auto scripts (new in v1.0.0)

Includes `ScriptFileAuto`, which runs the `.auto` script bundled in
`TeamCode/src/main/assets/auto.auto` — it ships inside the APK, no
copying by hand. Edit scripts in the browser editor on the
docs site.

- **`DslAuto`** — the auto as a readable script: timeout/parallel blocks,
  steps top to bottom. Kotlin version in `kotlin/dsl`.
- **`CustomAutoScript`** — making your own script language: register your
  robot's actions as named verbs, then write the auto as text.
- **`ScriptFileAuto`** — runs the bundled `.auto` script file (above).

### `org.firstinspires.ftc.teamcode.dataflow` — dataflow (new in v1.0.0)

- **`DataflowTeleOp`** — stick values smoothed, shaped, and deadbanded
  as a node graph read every loop.

### `org.firstinspires.ftc.teamcode.actors` — actors (new in v1.0.0)

- **`ActorTeleOp`** — the intake is an actor; buttons send it messages.
- **`BehaviorTeleOp`** — actors the short way: a behavior (handler) table
  with `become`/`unbecome` state switching and stashing, no subclass.
- **`SupervisorTeleOp`** — a supervisor owns named child actors: route a
  message to one child, broadcast to all, stopped children restart.

### `org.firstinspires.ftc.teamcode.goap` — GOAP (new in v1.0.0)

- **`GoapAuto`** — actions with needs/effects/costs; the planner finds
  collect → score on its own and replans if the world changes.

### `org.firstinspires.ftc.teamcode.mixed` — all together

- **`MixedAuto`** — one state machine whose states are a plain case, a
  wrapped **command** (`ArchitectureConverter.toCase`), and a wrapped
  **behavior tree** (`toCase` again). This is the composition the library
  is built around. Note the rule: converted things run *inline* inside
  whatever wraps them, so drive each mechanism from exactly one place at
  a time.

### `org.firstinspires.ftc.teamcode.ftcutils` — FTCUtils features

BehaviorArchitectures builds on [FTCUtils](https://github.com/shlok-k720/FTCUtils),
and its `ftc` artifact re-exports every FTCUtils runtime module
(`core`, `logger`, `telemetry`, `health`, `power`, and FTCUtils'
`ftc`) — so this project needs no separate FTCUtils dependency line
in `TeamCode/build.gradle`, and every FTCUtils feature is available
in your OpModes too. This package tours it:

- **`FtcUtilsTour`** — one runnable OpMode printing the results of the
  pure-JVM examples below.
- **`RobotConfig`** — the config system: `Var`/`Val` tunables in a
  `Configuration` (the pattern `PidConfig`/`LimiterConfig` use).
- **`TimingExample`** — the shared clock (`Clock.getInstance()` in
  Java, `Clock.instance` in Kotlin; swap in a fake with
  `Clock.setInstance(...)` / `Clock.instance = ...`) and the
  `Clock.Helper` delta-time pattern used across this quickstart, plus
  unit-tagged
  `NumericalValue` conversions (degrees↔radians, inches↔meters, …).
- **`MathExample`** — `MathUtils` (clamp, deadband, angle wrapping,
  rate limiting), `Statistics`, and `Matrix` algebra.
- **`ControlExample`** — PIDF via `PidConfig`, plain `Controller.pid`,
  gain-scheduled `PiecewiseController`, and slew-rate `Limiter`s.
- **`FilterExample`** — low-pass / moving-average filters via
  `FilterState`, a constant-velocity `KalmanFilter`, and an
  `ExtendedKalmanFilter` with a nonlinear measurement.
- **`GeometryExample`** — the mutable Pedro geometry family (`Pose`,
  `Vector`, `Vector2D`, `DriveVector`) and the shared enums
  (`AllianceColor`, …). Needs Pedro on the classpath (declared in
  `TeamCode/build.gradle`).
- **`BlackboardLoggerExample`** — typed `Blackboard` values with change
  callbacks, and the `Logger`/`LogSystem` pipeline (with `Html`
  formatting helpers).
- **`LoggingExample`** — the full logging tour: typed log types
  (`LogType`, `BAType`), quiet by default with opt-in per type
  (`enableLogging(telemetry, BAType.TREES)`,
  `Logger.enableType(...)`), `LogSinks` for telemetry/logcat/file,
  and faults.
- **`TelemetryLoggerExample`** — the telemetry display loggers
  (`TelemetryLogger`, `MultipleTelemetryLogger`,
  `StringTelemetryLogger`, `SystemTelemetryLogger`, and the FTC one,
  `FtcTelemetryLogger`). `Logger` now only means the log system.
- **`DashboardStartup`** — starts UtilDashboard once at app startup,
  not in an OpMode: a `public static` method marked
  `@OnCreateEventLoop` (the SDK calls it when the Robot Controller
  app starts, before any OpMode is picked) runs
  `UtilDashboard.create()...addDefaultPages().start()`. The dashboard
  then stays up between OpModes at `http://<robot-ip>:20373/`
  (Home / DriverStation / Log Files default pages, gamepad view and
  browser control, commented Limelight/OpenCV camera pages and
  Tab/Split page-group examples), so you can init/start OpModes from
  the browser. Keep only one startup class in your own project (the
  Java/Kotlin twins here guard with `isRunning()`, so the second is a
  no-op). **No auth** — anyone on the network can open it, browser
  gamepad control included; pit/practice only, and deleting this
  class is the off switch (safe default off).
- **`DashboardTeleOp`** — using the already-running dashboard from an
  OpMode: `UtilDashboard.getInstance()`, add your own page and config
  values, publish telemetry/graphs. No create/start/stop in the
  OpMode — `DashboardStartup` owns the dashboard's lifetime.
- **`MotorExExample`** — `MotorEx` power/velocity/position modes
  through the shared `Actuator` interface (FTCUtils v0.3.0):
  shareable `MotorConfig` facts (ticks/rev, max velocity) vs each
  motor's own `VelocityController` gains (PID + kS/kV/kA; no
  VelocityConfig), typed `VelocityUnit.RPM` / `PositionUnit.REVOLUTION`
  targets, `Direction`, position gravity feedforward, and
  `MecanumDrive`. (`SmartDriveTeleOp` still shows the older
  `SmartMotor` spelling with robot- and field-centric driving.)
- **`ServoExExample`** — standard + continuous servos through the
  same `Actuator` interface: angle range/degrees, typed position,
  continuous-servo power/velocity, closed-loop position with an
  external encoder.
- **`UnitsExample`** — typed units: `AngleUnit.REVOLUTION`,
  `PositionUnit`/`VelocityUnit` conversions, compound units
  (angle / time = velocity), and typed `per(...)`/`times(...)`.
- **`SwerveExample`** — four-module swerve (`SwerveDrive` +
  `SwerveModule`, drive + steer actuators), robot/field-centric
  driving, optimize, and X-lock. Needs `flDrive`/`flSteer`-style
  hardware names; calibrate steer units/offset on your robot.
- **`DaemonsExample`** — explicit `Daemons.register`/`Daemons.start`
  background work, and `Clock.getInstance()` (its dt is the daemon
  tick interval, about 5 ms, not your loop time).
- **`MenuAuto`** — pre-match `Prompter`/`GamepadMenu` selection
  (alliance, start position) persisted with `Storage`.
- **`SysIdProfileExample`** (v0.4.0) — measured feedforward instead of
  guessed: quasistatic/dynamic SysId tests both directions fit
  kS/kV/kA (power units, R²/RMSE, paste-ready constants; also drivable
  from the dashboard `SysIdPage`), applied straight to a jerk-limited
  S-curve `ProfiledActuatorController`. Safety limits are mandatory:
  position bounds required unless explicitly waived for free-spinning
  mechanisms, plus power/voltage caps, timeouts, and watchdog aborts.
- **`PoseEstimatorExample`** (v0.4.0) — Pinpoint odometry every loop +
  AprilTag/Limelight fixes whenever a tag is seen = a fused pose that
  stops drifting. Delayed fixes apply at capture time (stamp fixes
  when the frame was captured), the gate rejects outliers, corrections
  are clamped, `setEnabled(false)` falls back to pure odometry, and
  `FusedLocalizer` wraps any Pedro `Localizer` so the follower drives
  on the fused pose. One shared frame: Pedro inches from the corner,
  heading radians CCW from +x — convert center-origin tag poses first.
- **`HealthExample`** (v0.4.0, `:health`) — preflight checks at init,
  a fault registry, and loop/stall/stale/battery monitors through one
  `HealthSystem` (dashboard: `HealthPage`). Health detects; power
  acts. Wire once per process — duplicate check/monitor names throw.
- **`PowerExample`** (v0.4.0, `:power`) — brownout derating,
  current-budget priority shedding, a loop profiler, a hardware
  scheduler, and Photon-style caching: queue writes all loop, flush
  once (latest wins, unchanged within tolerance never reaches the
  bus, parallel across hubs), with `LynxBulkCache.install(...)` for
  manual bulk reads. **Tune the defaults on your robot** — 11.5/10.5 V
  and 18 A are starting points, not recommendations.
  `parallelize(servos)` must be off with a REV Servo Hub / Servo
  Power Module, and acknowledgement-skipping Lynx writes are
  deliberately not borrowed from PhotonCore.
- **`BallisticsShadowExample`** (v0.4.0) — projectile solver with
  moving-robot lead and typed infeasibility (it says *why* no shot
  exists), run in shadow mode first: `ShadowShooter`
  compares/logs/passes through and deliberately cannot drive
  hardware, so your existing shot code keeps driving while you
  collect evidence.
- **`VariablesPersistenceExample`** (v0.4.0) — named `Var`s persist
  through a `VarStorage` (file on the robot, in-memory in ftcsim —
  the swap is the whole robot/sim difference), every set records
  provenance (who/when/old/new/source), and a match lock blocks all
  sets during a match.

### `org.firstinspires.ftc.teamcode.autopark` — FtcAutoPark (v0.3.2)

[FtcAutoPark](https://github.com/shlok-k720/FtcAutoPark) plans
body-clear routes for parking, leaving the walls, following targets,
and intaking balls from camera detections. It builds Pedro `Path`s;
driving them is still your Follower's job. Coordinates are field
inches from one corner, headings radians. Every public type and
method of the v0.3.2 API is exercised in these examples, in Java and
in Kotlin twins under `kotlin/autopark` — the only exceptions are
`PathfinderSupport` and `FieldClamp` (package-private core helpers
you cannot call from TeamCode) and `FinalVar` from Kotlin (it is
`internal` there; the Java example uses it).

- **`AutoParkTour`** — one runnable OpMode printing every example
  below on telemetry (planning runs once at init; nothing drives).
- **`ParkExample`** — the core park planners behind the
  `ParkAlgorithm` interface: `AStarParkAlgorithm` (grid search) and
  `DijkstraParkAlgorithm` (visibility graph), default and explicit
  clearance, plus the lower-level `findPath` with a JTS forbidden
  space. A result under 2 waypoints means no body-clear route.
- **`LeaveExample`** — `LeaveZoneAlgorithm` against a
  `FieldPerimeter` (BIOBUZZ preset, custom buffer, custom field):
  leave route, leave target, distance to nearest wall, and the
  touching-a-wall check.
- **`FollowExample`** — route through targets with
  `TargetRoutePlanner` (A* legs by default, or your own park
  algorithm) and `WeaverRoutePlanner` (smooth curve, Bézier control
  points), reading `FollowResult` visited/unvisited targets; then
  `IntakeBallPath` from `BallDetection`s + a measured `CameraMount`,
  with every `Tunables` field set explicitly — calibrate
  `areaDistanceScale` and `intakeOffsetInches` on your robot.
- **`FieldConfigExample`** — the types underneath: `Waypoint`,
  set-once `RobotConfig`/`FinalVar`, `Obstacle`
  rect/circle/polygon/JTS-wrap, `ParkZone` targets (throws when
  already in the zone), `PathResult`/`SimplePathResult`, the whole
  `BiobuzzField` preset (zones, midline, autonomous vs teleop
  obstacle sets), and opting in to `AutoParkLogType` logging.
- **`PedroFacadeExample`** — the Pedro facade: `AutoPark` (full
  constructor and `biobuzz(...)` preset, public fields) with every
  park/zone-park/leave/route/intake overload, `BiobuzzPark`
  one-call statics, the `ParkPaths`/`FollowPedroPath`/
  `IntakeBallPedroPath` converters (including a constant-heading
  `Interpolator`), `PoseConversions`, and `NoRouteException` — the
  "nothing to drive, already there" signal to catch.

### `org.firstinspires.ftc.teamcode.inspector` — live inspector (BA v1.4.0)

- **`InspectorTeleOp`** — adds the read-only inspector page to the
  dashboard `DashboardStartup` already started
  (`UtilDashboard.getInstance().addPage(new InspectorPage(inspector()))`;
  same page id replaces the previous run's page, nothing to stop in
  `onStop()`): `http://<robot-ip>:20373/inspector`, live snapshots of
  the shared schedulers/actors/dataflow and everything built through
  the OpMode, watched blackboard keys only
  (`inspector().watchBlackboard(...)` / `watchValue(...)`), non-GET
  API calls refused. Taking a snapshot never ticks or cancels
  anything. (`enableDashboard()` / `stopDashboard()` remain the
  one-call alternative if you don't use a startup class.) No auth on
  the dashboard — pit/practice only, safe default off.

### `org.firstinspires.ftc.teamcode.kotlin` — Kotlin versions

Kotlin is set up in the Gradle files (Kotlin 2.3.20, `jvmTarget 1.8`).
Not every Java example has a Kotlin twin; the ones that do live under
`kotlin/`, named with a `Kt` suffix, and use the Kotlin DSLs:

- **`kotlin.trees.TreeTeleOpKt`** — `kDSLTree { b -> with(b) { ... } }` with lambda
  `action`/`condition` nodes.
- **`kotlin.commands.CommandAutoKt`** — the `commandsDsl { b -> with(b) { ... } }`
  DSL (`runOnce`, `waitMs`, `race`, Java commands via `command(...)`).
- **`kotlin.fsm.FsmAutoKt`** — the `kDSLStateMachine { b -> with(b) { ... } }` DSL
  (`case { onStart / onExecute / transitionToNext() }`).
- **`kotlin.streams.StreamTeleOpKt`** and **`kotlin.streams.StreamAutoKt`**
  — the stream TeleOp and auto, Kotlin syntax.
- **`kotlin.dataflow.DataflowTeleOpKt`** — the dataflow node graph.
- **`kotlin.actors.ActorTeleOpKt`** — the intake actor; a sealed class is
  the closed message list.
- **`kotlin.actors.BehaviorTeleOpKt`** — the behavior-table actor, with
  single-argument `onMessage<T>` handlers.
- **`kotlin.goap.GoapAutoKt`** — the self-planning GOAP auto.
- **`kotlin.dsl.DslAutoKt`** — the auto script with receiver lambdas.
- **`kotlin.dsl.CustomAutoScriptKt`** — your own script verbs, in Kotlin.
- **`kotlin.mixed.MixedAutoKt`** — `ArchitectureConverter` composition,
  Kotlin syntax.
- **`kotlin.ftcutils.FtcUtilsKt`** — FTCUtils from Kotlin (`Clock`,
  units, `MathUtils`, `Statistics`, the shared Java config class).
- **`kotlin.ftcutils.LoggingExampleKt`**,
  **`kotlin.ftcutils.DashboardStartupKt`** (an `object` with a
  `@JvmStatic @OnCreateEventLoop` method — the Kotlin twin of
  `DashboardStartup`; keep only one startup class in your project),
  **`kotlin.ftcutils.DashboardTeleOpKt`**,
  **`kotlin.ftcutils.MotorExExampleKt`**,
  **`kotlin.ftcutils.ServoExExampleKt`**,
  **`kotlin.ftcutils.UnitsExampleKt`**,
  **`kotlin.ftcutils.SwerveExampleKt`**,
  **`kotlin.ftcutils.DaemonsExampleKt`**,
  **`kotlin.ftcutils.SysIdProfileExampleKt`**,
  **`kotlin.ftcutils.PoseEstimatorExampleKt`**,
  **`kotlin.ftcutils.HealthExampleKt`**,
  **`kotlin.ftcutils.PowerExampleKt`**,
  **`kotlin.ftcutils.BallisticsShadowExampleKt`**,
  **`kotlin.ftcutils.VariablesPersistenceExampleKt`**, and
  **`kotlin.inspector.InspectorTeleOpKt`**, and
  **`kotlin.autopark.*Kt`** (`ParkExampleKt`, `LeaveExampleKt`,
  `FollowExampleKt`, `FieldConfigExampleKt`,
  `PedroFacadeExampleKt`, `AutoParkTourKt`) — Kotlin twins of the
  FTCUtils/inspector examples above, using the Kotlin DSLs
  (`sysIdConfig { ... }`, `kalmanPoseEstimator { ... }`,
  `healthSystem { ... }`, `powerSystem { ... }`, `shadowShooter { ... }`).

Java and Kotlin examples share the same `Robot` class and can be mixed
freely — write each OpMode in whichever language you prefer.

## Using BehaviorArchitectures in your own project

Add the JitPack repository and the `ftc` artifact. That one line is
enough: it exports the `behaviorTrees`, `cmd1`, `cmd2`, `dataflow`,
`actors`, `goap`, and `fsm` modules, and it re-exports all of
[FTCUtils](https://github.com/shlok-k720/FTCUtils)' runtime modules
(`core`, `logger`, `telemetry`, `health`, `power`, and FTCUtils'
`ftc`), so code that imports FTCUtils directly — as this
quickstart's examples do — needs no separate FTCUtils line. (The one
exception is FTCUtils `test-utils`: add it yourself as
`testImplementation` if you want it.)

```groovy
// build.gradle (TeamCode)
repositories {
    maven { url 'https://jitpack.io' }
    maven { url 'https://repo.dairy.foundation/releases' } // Sloth, via FTCUtils
}

dependencies {
    implementation 'com.github.shlok-k720.BehaviorArchitectures:ftc:v1.4.1'
    // FtcAutoPark: automated leaving/parking and target/intake
    // routing (the autopark examples below)
    implementation 'com.github.shlok-k720.FtcAutoPark:ftc:v0.3.2'
    // Needed if you use FTCUtils' geometry classes (they extend Pedro
    // types; Pedro is compileOnly in FTCUtils).
    implementation 'com.pedropathing:core:3.0.2'
}
```

```kotlin
// build.gradle.kts (TeamCode)
repositories {
    maven { url = uri("https://jitpack.io") }
    maven { url = uri("https://repo.dairy.foundation/releases") } // Sloth, via FTCUtils
}

dependencies {
    implementation("com.github.shlok-k720.BehaviorArchitectures:ftc:v1.4.1")
    // FtcAutoPark: automated leaving/parking and target/intake
    // routing (the autopark examples below)
    implementation("com.github.shlok-k720.FtcAutoPark:ftc:v0.3.2")
    // Needed if you use FTCUtils' geometry classes (they extend Pedro
    // types; Pedro is compileOnly in FTCUtils).
    implementation("com.pedropathing:core:3.0.2")
}
```

Then extend `ArchitecturalOpMode` instead of `LinearOpMode`. The lifecycle
is fixed — `runOpMode()` is final — so you fill in hooks:

```java
@Autonomous(name = "My Auto")
public class MyAuto extends ArchitecturalOpMode {

    @Override
    protected void onInit() {
        // hardware setup, once
    }

    @Override
    protected void build() {
        // build trees, state machines, and commands here with the
        // delegate methods (tree(...), commands(...), ...);
        // they start running on the first loop tick
    }

    @Override
    protected void onLoop() {
        // optional extra work each loop (telemetry updates for you)
    }
}
```

Java and Kotlin are both fully supported: every builder has a Java-facing
form (used throughout this quickstart) and a Kotlin DSL form.

## What changed in BA v1.4.0 / FTCUtils v0.4.0

- **Live inspector (BA):** a read-only `/inspector` UtilDashboard
  page (`InspectorPage`, added to the dashboard `DashboardStartup`
  starts at app startup via `@OnCreateEventLoop` — or one-call
  `enableDashboard()` on `ArchitecturalOpMode` without a startup
  class); typed `inspector().snapshot()` API per module, watched
  blackboard keys only, non-GET API calls get 405. See
  `DashboardStartup` / `InspectorTeleOp` and their Kotlin twins.
  No auth — pit/practice only.
- **SysId + motion profiling (FTCUtils):** quasistatic/dynamic tests
  both directions fit kS/kV/kA (optional kG) with R²/RMSE and
  paste-ready constants, from code or the dashboard `SysIdPage`;
  trapezoid + jerk-limited S-curve profiles with unit-typed
  constraints, tracked by `ProfiledPositionController` /
  `ProfiledActuatorController` with the SysId feedforward. Safety
  limits are mandatory (see `SysIdProfileExample`).
- **Pose estimator (FTCUtils):** `KalmanPoseEstimator` fuses Pinpoint
  odometry with delayed vision fixes applied at capture time; gate,
  correction clamp, stats, pure-odometry fallback, hard resets.
  `FusedLocalizer` wraps any Pedro `Localizer`. See
  `PoseEstimatorExample`.
- **`:health` and `:power` modules (FTCUtils,** exported by `:ftc`**):**
  preflight/faults/monitors, and brownout derating/current-budget
  shedding/loop profiler/hardware scheduler, each with a Kotlin DSL
  and dashboard pages. Power defaults (11.5/10.5 V, 18 A) need
  on-robot tuning. Photon-style caching lives in `power.caching`
  (write coalescing + bulk-read snapshots, `LynxBulkCache` in `:ftc`);
  acknowledgement-skipping Lynx writes are deliberately not borrowed.
  See `HealthExample` / `PowerExample`.
- **Ballistics (FTCUtils core):** projectile solver with lead and
  typed infeasibility, plus `ShadowShooter` — compares/logs/passes
  through and cannot drive hardware. Shadow-mode first; see
  `BallisticsShadowExample`.
- **Variables (FTCUtils):** persistence through `VarStorage` (file on
  the robot, in-memory for ftcsim, one-line swap), provenance history
  for every set, and a match lock that blocks all sets during a
  match. See `VariablesPersistenceExample`.
- **FtcAutoPark v0.3.2** (companion library): FTCUtils `:logger` pin
  bump only, no API changes. It is now a real dependency of this
  quickstart, with examples covering its whole public API — see the
  `autopark` package below.

## What changed in BA v1.3.1 / FTCUtils v0.3.1

- **Shared clock (breaking):** `Clock.SYSTEM` is gone. Read the shared
  clock as `Clock.instance` (Kotlin) / `Clock.getInstance()` (Java)
  everywhere, so swapping it takes effect: `Clock.instance = fake`
  (Kotlin) / `Clock.setInstance(fake)` (Java) installs a fake clock for
  tests — install before building anything that captures it, restore
  with `Clock.system()`. Core `Clock` is now a Kotlin `fun interface`.
  See `TimingExample` / `kotlin.ftcutils.FtcUtilsKt`.
- **`setInstance(...)` is back on every shared instance:**
  cmd1 `Scheduler.setInstance(...)` (Kotlin: `Scheduler.instance = ...`),
  cmd2 `Scheduler.setInstance(...)`, `ActorSystem.setInstance(...)`,
  and `DataflowRuntime.setInstance(...)` replace the shared instance —
  install before building/scheduling/spawning anything; the old
  instance is not reset for you.
- **`scheduler()` returns the `Scheduler` interface**, not
  `SchedulerImpl` (`ArchitecturalOpMode.scheduler()` and the deprecated
  `ArchitectureManager.scheduler()`), because the installed instance
  may be a `QueueScheduler` (one command at a time, no
  triggers/defaults — strictly sequential autos; see `CommandAuto`).
  Cast to `SchedulerImpl` for impl-only accessors (`blackboard()`,
  `runningCommands()`, `clock()`). The runtime always uses the shared
  scheduler instance; the use-shared-scheduler opt-out (and
  `ArchitectureManager(clock, isOpModeActive)`'s second argument) is
  deleted — install a custom `SchedulerImpl`/`QueueScheduler` via
  `Scheduler.setInstance(...)` instead.
- **FtcAutoPark v0.3.1** (companion library): FTCUtils `:logger` pin
  bump only, no API changes.

## What changed in BA v1.3.0 / FTCUtils v0.3.0

- Interfaces dropped the `I` prefix: `ICommand` → `Command` (the old
  `Command` base class is now `CommandBase`, the one you subclass),
  `IScheduler` → `Scheduler`/`SchedulerImpl`, `IActorSystem` →
  `ActorSystem`/`ActorSystemImpl`, `IMailbox` → `Mailbox`,
  `IDataflowRuntime` → `DataflowRuntime`/`DataflowRuntimeImpl`,
  `IGoapAgent` → `GoapAgent`/`GoapAgentImpl`, `IPlanner` → `Planner`.
  Shared instances come from `getInstance()` (e.g.
  `Scheduler.getInstance()`).
- `ArchitectureManager` is deprecated: extend `ArchitecturalOpMode`,
  override no-arg `build()`, and call its delegates directly. The
  blackboard is cleared on invalidate/reset/init, and a double-tick
  guard makes a second `tickAll()` in one loop a no-op — do not tick
  by hand inside `onLoop()`.
- FTCUtils actuators: `MotorEx`/`ServoEx` implement `Actuator`
  (power/velocity/position, typed units, `Direction`, clamped
  position targets, gravity feedforward). `MotorConfig` +
  `VelocityController` replace VelocityConfig. Typed/compound units
  gained `REVOLUTION`; `MecanumDrive`/`SwerveDrive` take actuators,
  and `Controller` gained the Pedro forms `evaluate(error)` and
  `evaluateWithVelocity(target, error, velocity)`.

## Which architecture when?

- **State machine** — the routine is a fixed sequence of steps with clear
  transitions (most autonomous routines, mechanism cycles like
  intake → transfer → score).
- **Commands** — driver control with lots of button bindings, default
  commands per mechanism, and interruptible actions (most TeleOps).
- **Behavior tree** — behavior is a priority list that must react
  continuously ("if we have a game piece, do X; else if the intake is
  free, do Y; else drive").
- **Streams** (`cmd2`) — you think in values that update every loop
  (stick position, sensor reading, "is the claw closed?") and want
  actions built from them: triggers, timeouts, and requirement claims
  without a scheduler to manage by hand.
- **Dataflow** — a sensor value needs a pipeline before anyone uses it:
  smoothing, deadband, shaping, PID. Wire the nodes once, read the
  result every loop.
- **Actors** — a mechanism owns its own state and other code should ask
  it by message instead of reaching into it ("start intake", "stop"),
  especially when messages can arrive while it is busy.
- **GOAP** — the auto's steps depend on the world: actions declare what
  they need and what they achieve, and the planner finds (and replans)
  the order itself.
- **Auto scripts (DSL)** — the routine reads best as a list of named
  steps, or you want to edit the auto as a text file (`.auto`) instead
  of recompiling.

And when one routine needs two styles, convert instead of rewriting:
`ArchitectureConverter` wraps commands as cases, trees as commands, state
machines as tree nodes, and more.

## Links

- [BehaviorArchitectures](https://github.com/shlok-k720/BehaviorArchitectures) — the library
- [FTCUtils](https://github.com/shlok-k720/FTCUtils) — utilities the library builds on (blackboard, clocks, logging)
- [FTC SDK](https://github.com/FIRST-Tech-Challenge/FtcRobotController) — the upstream quickstart this project is based on

