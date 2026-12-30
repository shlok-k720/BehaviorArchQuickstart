package org.firstinspires.ftc.teamcode.ftcutils;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.bttree.Captions;
import com.rmsftc.bttree.NodeStatus;
import com.rmsftc.ftc.ArchitecturalOpMode;
import com.rmsftc.ftc.BAFault;
import com.rmsftc.ftc.BAType;
import com.rmsftc.ftc.Faults;
import com.rmsftc.ftc.Trees;
import com.rmsftc.utils.ftc.telemetry.LogSinks;
import com.rmsftc.utils.logger.CsvValueLogSystem;
import com.rmsftc.utils.logger.FileLogSystem;
import com.rmsftc.utils.logger.LogFileOptions;
import com.rmsftc.utils.logger.LogLevel;
import com.rmsftc.utils.logger.LogSystem;
import com.rmsftc.utils.logger.LogType;
import com.rmsftc.utils.logger.Logger;
import com.rmsftc.utils.telemetry.MultipleTelemetryLogger;
import com.rmsftc.utils.telemetry.StringTelemetryLogger;
import com.rmsftc.utils.telemetry.Strings;
import com.rmsftc.utils.telemetry.SystemTelemetryLogger;
import com.rmsftc.utils.telemetry.TelemetryLogger;
import com.rmsftc.utils.telemetry.html.Html;
import com.rmsftc.utils.telemetry.html.HtmlTelemetryLogger;
import com.rmsftc.utils.ftc.telemetry.FtcTelemetryLogger;

import org.firstinspires.ftc.teamcode.robot.Robot;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The full logging tour: every logging surface in FTCUtils and
 * BehaviorArchitectures, in one OpMode.
 *
 * <p><b>1. The core log bus</b> ({@code com.rmsftc.utils.logger}) — code
 * anywhere calls {@code Logger.log(caption, data)}; every attached
 * {@link LogSystem} sink receives the event with a timestamp. Behavior
 * trees, state machines, and commands log their lifecycle events here
 * (captions in {@link Captions} and its fsm/cmd1 siblings), and with
 * nothing attached logging is a no-op, so hot paths can log freely.
 *
 * <p><b>2. Sinks</b> — a {@code LogSystem} is just a lambda
 * {@code (caption, data, timestampMs) -> ...}, and FTCUtils ships
 * ready-made ones in {@code LogSinks}: {@code telemetry(...)},
 * {@code logcat()}, and {@code file()} (a {@link FileLogSystem}
 * appending to {@code /sdcard/FIRST/ftcutils.log} by default; close
 * it when the OpMode stops). Detach with
 * {@code Logger.removeLogger(...)}, clear all with {@code Logger.reset()}.
 *
 * <p><b>3. Telemetry-module loggers</b> ({@code com.rmsftc.utils.telemetry})
 * — a separate, simpler {@code TelemetryLogger} interface ({@code log(String)}):
 * {@link SystemTelemetryLogger} prints to stdout, {@link StringTelemetryLogger} collects
 * lines you can read back, {@link MultipleTelemetryLogger} fans out to several.
 * {@link Strings} has small formatting helpers.
 *
 * <p><b>Levels</b> — every message has a level: DEBUG, INFO
 * (plain {@code Logger.log}), WARN, ERROR. {@code setMinimumLevel}
 * drops everything below it; lazy messages
 * ({@code Logger.log(level, caption, () -> ...)}) are only built when
 * someone will receive them.
 *
 * <p><b>Types: quiet by default</b> — every message also
 * has a {@link LogType}: which part of the robot it came from.
 * Untagged messages are {@code LogType.UTILITY}. By default only
 * UTILITY plus WARN/ERROR of any type reach the sinks, so library
 * chatter stays off telemetry until you opt a type in with
 * {@code Logger.enableType(...)} (or {@code disableType},
 * {@code setEnabledTypes}, {@code enableAllTypes}).
 * BehaviorArchitectures' types are {@link BAType} (CMD1, CMD2, FSM,
 * TREES, DATAFLOW, ACTORS, GOAP, DSL, FTC):
 * {@code enableLogging(telemetry)} is the quiet one-call
 * setup, {@code enableLogging(telemetry, BAType.TREES)}
 * also opts tree events in, and {@code wireLogging()}
 * connects every module with all types on.
 *
 *
 * <p><b>4. HTML</b> — {@link Html} builds markup ({@code bold},
 * {@code list}, ...); {@code AdvancedTelemetryLogger} sinks render it:
 * {@link FtcTelemetryLogger} writes to FTC telemetry (FTC Dashboard renders
 * the HTML), {@link HtmlTelemetryLogger} collects it as a string.
 *
 * <p><b>5. Faults</b> — a fault is a named problem that is either
 * active (happening now) or cleared, with a count of how many times
 * it has happened. {@code Logger.faults().raise("shooter-jam", ...)}
 * marks it active; raising it again only adds to the count, so a
 * loop can re-raise every iteration without flooding the log — only
 * the change into active logs a WARN, and clearing logs an INFO.
 * {@code Logger.faults().summary()} is one telemetry line naming
 * every active fault and its count
 * ({@code LogSinks.faultSummary(telemetry)} adds that line for you).
 * BehaviorArchitectures raises its own typed faults,
 * {@link BAFault} (a rejected command, GOAP finding no plan, a loop
 * overrun, a crash), into the same registry once logging is wired;
 * {@code Faults.telemetryLine()} shows just those, and
 * {@code Faults.count(...)} / {@code Faults.isActive(...)} read one.
 *
 * <p><b>6. Numeric values to CSV</b> — {@code Logger.logValue(name,
 * value)} records one number (shooter RPM, battery voltage, loop
 * time) for graphing after the match, instead of a text line.
 * Values go to value sinks, never to telemetry or the text sinks.
 * {@code LogSinks.sessionValueFile(...)} is the ready-made one: a
 * CSV file (rows of {@code timestamp_ms,name,value}) named after
 * this OpMode run, next to the session log file. Untagged values
 * are recorded by default; a typed value
 * ({@code Logger.logValue(MyType.SHOOTER, ...)}) is recorded only
 * while that type is enabled, same as DEBUG/INFO text.
 * {@code logValues(map)} records several at once, and
 * {@code logValueEvery(key, intervalMs, ...)} caps a fast loop to
 * one sample per interval.
 */
@TeleOp(name = "FTCUtils: Logging", group = "BehaviorArchitectures")
public class LoggingExample extends ArchitecturalOpMode {

    /** Your own log types: an enum implementing {@link LogType}. */
    public enum MyType implements LogType {
        SHOOTER, INTAKE;

        @Override
        public String label() {
            return name();
        }
    }

    private final Robot robot = new Robot();
    // Sinks/state set up in build(), read in onLoop(), closed in onStop().
    private final AtomicInteger eventCount = new AtomicInteger();
    private LogSystem countingSink;
    private LogSystem telemetrySink;
    private FileLogSystem fileLog;
    private CsvValueLogSystem valueLog;
    private StringTelemetryLogger collected;
    private HtmlTelemetryLogger htmlCollected;

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
    }

    @Override
    protected void build() {

        // --- 1+2: core bus, quiet by default, with sinks ---
        countingSink = (caption, data, timestampMs) -> eventCount.incrementAndGet();
        Logger.attachLogger(countingSink);
        // One-call setup, quiet by default: telemetry gets WARN/ERROR
        // from every module plus untagged (UTILITY) messages. Naming
        // BAType.TREES also opts this example's tree events in.
        // For fully quiet, drop the type: enableLogging(telemetry);
        telemetrySink = enableLogging(telemetry, BAType.TREES);
        // Ready-made sinks for the full history: Android logcat, and a
        // file on the Control Hub (default /sdcard/FIRST/ftcutils.log,
        // appended each run; read it after the match).
        Logger.attachLogger(LogSinks.logcat());
        try {
            fileLog = LogSinks.file();
            Logger.attachLogger(fileLog);
        } catch (IOException e) {
            telemetry.addData("Log file", "could not open: " + e.getMessage());
        }
        // BehaviorArchitectures' one-call version of the file sink:
        // enableFileLogging("LoggingExample") attaches a
        // per-run file under /sdcard/FIRST itself and returns it
        // (null, with a WARN logged, if it cannot open — it never
        // throws). Use it instead of LogSinks.file() above, not as
        // well as, or every event lands in two files. Close the
        // returned sink at stop, same as fileLog below.

        // A tiny tree so real NODE_* caption events flow through the bus.
        tree(t -> t
                .sequence("demo", s -> s
                        .action("drive", () -> {
                            robot.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
                            return NodeStatus.RUNNING;
                        })));

        // Your own events use the same bus; reuse library captions or your own.
        Logger.log(Captions.NODE_STARTED, "LoggingExample initialized");
        Logger.log("MyRobot", "custom caption, custom data");

        // Levels: debug freely while testing, then raise the floor.
        Logger.debug("MyRobot", "loop tick detail");
        Logger.warn("MyRobot", "speed dropping");
        Logger.error("MyRobot", "motor not responding");
        Logger.log(LogLevel.DEBUG, "MyRobot",
                () -> "expensive state dump: " + eventCount.get());
        // Logger.setMinimumLevel(LogLevel.WARN); // uncomment for matches

        // Types: opt another module in or out at any time. WARN/ERROR
        // always get through; these control DEBUG/INFO chatter.
        Logger.enableType(BAType.CMD2);
        Logger.disableType(BAType.CMD2);
        // Logger.setEnabledTypes(LogType.UTILITY, BAType.TREES); // exactly these
        // Logger.enableAllTypes(); // everything, including unseen types
        // wireLogging() would connect every module with all
        // types on (no telemetry sink added); enableLogging above
        // already wired the modules, so do not call both.

        // Your own types work the same way (see MyType below):
        Logger.debug(MyType.SHOOTER, "MyRobot", "typed debug detail");
        Logger.enableType(MyType.SHOOTER);

        // --- 3: telemetry-module loggers ---
        collected = new StringTelemetryLogger();
        TelemetryLogger fanOut =
                MultipleTelemetryLogger.of(new SystemTelemetryLogger(), collected);
        fanOut.log("hello from MultipleTelemetryLogger");
        fanOut.log(Strings.rowOfDashes());

        // --- 4: HTML ---
        FtcTelemetryLogger telemetryLogger = new FtcTelemetryLogger(telemetry);
        telemetryLogger.logBold("LoggingExample ready");
        telemetryLogger.logHTML(Html.list("core bus", "telemetry loggers", "HTML"));
        htmlCollected = new HtmlTelemetryLogger();
        htmlCollected.logHTML(Html.line(Html.bold("collected HTML")));

        // --- 5: faults ---
        // Raise a fault when a problem starts, clear it when it ends.
        // Re-raising while active only bumps the count (no log spam),
        // so checking code can raise every loop safely.
        Logger.faults().raise("shooter-jam", "ball stuck at ramp");
        Logger.faults().raise("shooter-jam"); // count is now 2, still one WARN
        Logger.faults().clear("shooter-jam"); // cleared; the count stays
        // BehaviorArchitectures' own faults (BAFault) are raised by
        // the modules themselves — enableLogging above wired that —
        // so here we only read them (in the loop below):
        // Faults.telemetryLine(), Faults.count(BAFault.LOOP_OVERRUN),
        // Faults.isActive(BAFault.GOAP_NO_PLAN), ...

        // --- 6: numeric values to a CSV file ---
        // One CSV per OpMode run in /sdcard/FIRST/logs, named like
        // 2026-12-15_213704_LoggingExample.csv. asyncQueueCapacity
        // writes off the OpMode thread (values arrive at loop rate);
        // maxFiles keeps only the newest 20 CSVs there.
        try {
            valueLog = LogSinks.sessionValueFile(hardwareMap, "LoggingExample",
                    new File(FileLogSystem.DEFAULT_DIRECTORY),
                    new LogFileOptions().asyncQueueCapacity(4096).maxFiles(20));
            Logger.attachValueSink(valueLog);
        } catch (IOException e) {
            telemetry.addData("Value file", "could not open: " + e.getMessage());
        }
        Logger.logValue("busEventsAtInit", eventCount.get());

    }

    @Override
    protected void onLoop() {
        // The base class ticks the tree (tree events log through
        // the bus each tick) before onLoop, and updates telemetry
        // after it. Do not tickAll() again here: the double-tick
        // guard would skip the second tick anyway.

        // Faults: your own (all of them) and BA's typed ones.
        LogSinks.faultSummary(telemetry); // = addData("Faults", Logger.faults().summary())
        telemetry.addData("BA faults", Faults.telemetryLine());
        telemetry.addData("Loop overruns",
                Faults.count(BAFault.LOOP_OVERRUN)
                        + (Faults.isActive(BAFault.LOOP_OVERRUN) ? " (active)" : ""));

        // Values: one sample, several at once, and a throttled one.
        Logger.logValue("busEvents", eventCount.get());
        Map<String, Double> sticks = new LinkedHashMap<>();
        sticks.put("leftStickY", (double) -gamepad1.left_stick_y);
        sticks.put("rightStickX", (double) gamepad1.right_stick_x);
        Logger.logValues(sticks);
        Logger.logValueEvery("sticks", 100, "leftStickYThrottled",
                -gamepad1.left_stick_y);
        // Typed value: recorded only while MyType.SHOOTER is
        // enabled (it was enabled above).
        Logger.logValue(MyType.SHOOTER, "shooterTrim", 0.0);

        telemetry.addData("Bus events seen", eventCount.get());
        telemetry.addData("StringTelemetryLogger lines", collected.getLines().size());
        telemetry.addData("HtmlTelemetryLogger output", htmlCollected.toString());
    }

    @Override
    protected void onStop() {
        // Clean up: detach sinks so the next OpMode starts quiet.
        // The base class already invalidated trees/commands and
        // cleared the blackboard before onStop.
        Logger.removeLogger(countingSink);
        Logger.removeLogger(telemetrySink);
        if (fileLog != null) {
            Logger.removeLogger(fileLog);
            fileLog.close();
        }
        if (valueLog != null) {
            Logger.removeValueSink(valueLog);
            valueLog.close(); // drains the async queue, then closes
        }
        Logger.flush(); // drain any async text/value writers
        Logger.reset(); // also restores quiet type defaults, forgets faults
        robot.stopAll();
    }
}
