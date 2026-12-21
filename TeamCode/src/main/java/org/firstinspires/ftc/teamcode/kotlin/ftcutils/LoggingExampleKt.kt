package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.rmsftc.ftc.ArchitecturalOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.rmsftc.ftc.BAFault
import com.rmsftc.ftc.BAType
import com.rmsftc.ftc.Faults
import com.rmsftc.utils.ftc.telemetry.LogSinks
import com.rmsftc.utils.logger.CsvValueLogSystem
import com.rmsftc.utils.logger.FileLogSystem
import com.rmsftc.utils.logger.LogFileOptions
import com.rmsftc.utils.logger.LogLevel
import com.rmsftc.utils.logger.LogType
import com.rmsftc.utils.logger.Logger
import org.firstinspires.ftc.teamcode.robot.Robot
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

/**
 * Logging from Kotlin: the same tour as the Java `LoggingExample`,
 * in Kotlin syntax.
 *
 * - **Quiet by default:** every message has a [LogType] (which part
 *   of the robot it came from). Untagged messages are
 *   `LogType.UTILITY`. Only UTILITY plus WARN/ERROR of any type
 *   reach the sinks until you opt a type in with
 *   `Logger.enableType(...)` (or `disableType`, `setEnabledTypes`,
 *   `enableAllTypes`).
 * - **One-call setup:** `enableLogging(telemetry)` is
 *   quiet; naming types — `enableLogging(telemetry, BAType.TREES)` —
 *   also opts those modules' DEBUG/INFO in. `wireLogging()`
 *   connects every module with all types on and adds no sink.
 * - **Ready-made sinks:** [LogSinks] `telemetry(...)`, `logcat()`,
 *   and `file()` — a [FileLogSystem] appending to
 *   `/sdcard/FIRST/ftcutils.log` by default; close it at stop.
 * - **Levels:** DEBUG, INFO (plain `Logger.log`), WARN, ERROR;
 *   `setMinimumLevel` drops everything below it, and lazy messages
 *   are only built when someone will receive them.
 * - **Faults:** a fault is a named problem that is active
 *   (happening now) or cleared, with a count of how often it has
 *   happened. `Logger.faults().raise("shooter-jam", ...)` marks it
 *   active; re-raising only bumps the count, so a loop can raise
 *   every iteration without flooding the log — only becoming
 *   active logs a WARN, clearing logs an INFO.
 *   `Logger.faults().summary()` (or `LogSinks.faultSummary(telemetry)`)
 *   is one telemetry line of active faults and counts.
 *   BehaviorArchitectures raises its own typed [BAFault]s (rejected
 *   command, GOAP no-plan, loop overrun, crash) into the same
 *   registry once logging is wired; `Faults.telemetryLine()` shows
 *   just those.
 * - **Numeric values to CSV:** `Logger.logValue(name, value)`
 *   records one number for graphing after the match. Values go to
 *   value sinks, never to telemetry or the text sinks.
 *   `LogSinks.sessionValueFile(...)` writes a per-run CSV
 *   (`timestamp_ms,name,value` rows). Untagged values record by
 *   default; typed ones only while their type is enabled.
 *   `logValues(map)` records several at once; `logValueEvery(...)`
 *   caps a fast loop to one sample per interval.
 *
 */
@TeleOp(name = "Kotlin FTCUtils: Logging", group = "BehaviorArchitectures")
class LoggingExampleKt : ArchitecturalOpMode() {

    /** Your own log types: an enum implementing [LogType]. */
    enum class MyType : LogType {
        SHOOTER, INTAKE;

        override fun label(): String = name
    }

    private val robot = Robot()
    // Sinks/state set up in build(), read in onLoop(), closed in onStop().
    private val eventCount = AtomicInteger()
    private lateinit var countingSink: com.rmsftc.utils.logger.LogSystem
    private lateinit var telemetrySink: com.rmsftc.utils.logger.LogSystem
    private var fileLog: FileLogSystem? = null
    private var valueLog: CsvValueLogSystem? = null

    override fun onInit() {
        robot.init(hardwareMap)
    }

    override fun build() {

        // Core bus with a counting sink (a LogSystem is just a lambda).
        countingSink = com.rmsftc.utils.logger.LogSystem { _, _, _ ->
            eventCount.incrementAndGet()
        }
        Logger.attachLogger(countingSink)

        // Quiet by default, with tree events opted in. For fully
        // quiet (WARN/ERROR + untagged only), drop the type:
        // enableLogging(telemetry)
        telemetrySink = enableLogging(telemetry, BAType.TREES)

        // Full history: Android logcat, and a file on the Control Hub.
        Logger.attachLogger(LogSinks.logcat())
        // BehaviorArchitectures' one-call file sink: attaches a
        // per-run file under /sdcard/FIRST itself and returns it —
        // null (with a WARN logged) if it cannot open; it never
        // throws. FTCUtils' equivalent is LogSinks.file() (appends
        // to /sdcard/FIRST/ftcutils.log; attach it yourself, and it
        // throws IOException). Use one or the other, not both.
        fileLog = enableFileLogging("LoggingExampleKt")

        // Your own events: untagged is UTILITY, always shown.
        Logger.log("MyRobot", "custom caption, custom data")
        Logger.debug("MyRobot", "loop tick detail")
        Logger.warn("MyRobot", "speed dropping")
        Logger.error("MyRobot", "motor not responding")
        // Lazy message: only built if someone will receive it.
        Logger.log(LogLevel.DEBUG, "MyRobot") { "events so far: " + eventCount.get() }
        // Logger.setMinimumLevel(LogLevel.WARN) // uncomment for matches

        // Type filtering: opt a module in or out at any time.
        // WARN/ERROR always get through either way.
        Logger.enableType(BAType.CMD2)
        Logger.disableType(BAType.CMD2)
        // Logger.setEnabledTypes(LogType.UTILITY, BAType.TREES) // exactly these
        // Logger.enableAllTypes() // everything, including unseen types

        // Your own types work the same way:
        Logger.debug(MyType.SHOOTER, "MyRobot", "typed debug detail")
        Logger.enableType(MyType.SHOOTER)

        // Faults: raise when a problem starts, clear when it ends.
        // Re-raising while active only bumps the count (no log spam).
        Logger.faults().raise("shooter-jam", "ball stuck at ramp")
        Logger.faults().raise("shooter-jam") // count is now 2, still one WARN
        Logger.faults().clear("shooter-jam") // cleared; the count stays
        // BA's own BAFaults are raised by the modules (enableLogging
        // wired that); below we only read them.

        // Numeric values to a CSV file: one per OpMode run in
        // /sdcard/FIRST/logs. asyncQueueCapacity writes off the
        // OpMode thread; maxFiles keeps only the newest 20 CSVs.
        try {
            valueLog = LogSinks.sessionValueFile(
                hardwareMap, "LoggingExampleKt",
                File(FileLogSystem.DEFAULT_DIRECTORY),
                LogFileOptions().asyncQueueCapacity(4096).maxFiles(20)
            )
            Logger.attachValueSink(valueLog)
        } catch (e: IOException) {
            telemetry.addData("Value file", "could not open: " + e.message)
        }
        Logger.logValue("busEventsAtInit", eventCount.get().toDouble())

    }

    override fun onLoop() {
        // The base class ticks everything before onLoop and
        // updates telemetry after it; do not tickAll() again
        // (the double-tick guard would skip it anyway).

        // Faults: your own (all of them) and BA's typed ones.
        LogSinks.faultSummary(telemetry)
        telemetry.addData("BA faults", Faults.telemetryLine())
        telemetry.addData(
            "Loop overruns",
            Faults.count(BAFault.LOOP_OVERRUN).toString() +
                if (Faults.isActive(BAFault.LOOP_OVERRUN)) " (active)" else ""
        )

        // Values: one sample, several at once, a throttled one,
        // and a typed one (recorded only while SHOOTER is on).
        Logger.logValue("busEvents", eventCount.get().toDouble())
        Logger.logValues(
            mapOf<String, Double>(
                "leftStickY" to -gamepad1.left_stick_y.toDouble(),
                "rightStickX" to gamepad1.right_stick_x.toDouble()
            )
        )
        Logger.logValueEvery(
            "sticks", 100, "leftStickYThrottled",
            -gamepad1.left_stick_y.toDouble()
        )
        Logger.logValue(MyType.SHOOTER, "shooterTrim", 0.0)

        telemetry.addData("Bus events seen", eventCount.get())
    }

    override fun onStop() {
        // Clean up: detach sinks so the next OpMode starts quiet.
        // The base class already invalidated everything and cleared
        // the blackboard before onStop.
        Logger.removeLogger(countingSink)
        Logger.removeLogger(telemetrySink)
        fileLog?.let {
            Logger.removeLogger(it)
            it.close()
        }
        valueLog?.let {
            Logger.removeValueSink(it)
            it.close() // drains the async queue, then closes
        }
        Logger.flush() // drain any async text/value writers
        Logger.reset() // also restores quiet type defaults, forgets faults
        robot.stopAll()
    }
}
