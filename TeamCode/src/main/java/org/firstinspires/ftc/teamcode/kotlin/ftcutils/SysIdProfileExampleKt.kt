package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.rmsftc.utils.control.profile.ProfileConstraints
import com.rmsftc.utils.control.profile.ProfileType
import com.rmsftc.utils.control.sysid.sysIdConfig
import com.rmsftc.utils.ftc.hardware.Actuator
import com.rmsftc.utils.ftc.sysid.profiledController
import com.rmsftc.utils.ftc.sysid.sysIdRunner

/**
 * SysId characterization + motion profiling (FTCUtils v0.4.0), Kotlin.
 *
 * Same wiring as the Java `SysIdProfileExample`: quasistatic/dynamic
 * tests both directions fit kS/kV/kA (power units; `kSVolts()` etc.
 * for volts) instead of guessed feedforward, and the fitted gains
 * feed a jerk-limited S-curve profile. Safety limits are mandatory —
 * position bounds are required unless explicitly waived for a
 * free-spinning mechanism (`allowUnboundedPosition()`), with
 * power/voltage caps, timeouts, and stall/velocity/loop watchdog
 * aborts. The numbers below are placeholders: set bounds to your
 * mechanism's travel in its position units before running. The
 * dashboard alternative is `SysIdPage(runner)` (ftc module).
 */
class SysIdProfileExampleKt(liftMotor: Actuator, batteryVolts: () -> Double) {

    private val runner = liftMotor.sysIdRunner(sysIdConfig {
        positionBounds(0.0, 3000.0) // YOUR travel, ticks
        maxPower(0.6)
        batteryVoltage { batteryVolts() }
        quasistaticRampRate(0.05) // power per second
    })

    private val lift = liftMotor.profiledController(
        // max velocity, max acceleration, max jerk (ticks/s^n)
        ProfileConstraints.of(2000.0, 8000.0, 60000.0),
        ProfileType.S_CURVE,
    )

    /** Start all four tests (quasistatic/dynamic, forward/reverse). */
    fun startCharacterization() = runner.startAll()

    /**
     * Call every loop while characterizing. Returns a telemetry line;
     * when the tests finish, the fitted gains are applied straight to
     * the profiled controller.
     */
    fun characterizationLoop(dtSeconds: Double): String {
        runner.update(dtSeconds)
        if (runner.isRunning) {
            return "SysId: ${runner.currentTestType} ${runner.currentDirection}" +
                " power=${runner.commandedPower}"
        }
        runner.abortReason?.let { return "SysId aborted: $it ${runner.abortDetail}" }
        val result = runner.analyze()
        result.applyTo(lift.controller)
        // Paste result.toKotlinCode() into your constants so the gains
        // survive a restart; check result.warnings first.
        return "SysId done: ${result.summary()}"
    }

    /** Profiled move to a goal position (ticks); call liftLoop per loop. */
    fun moveLiftTo(goalTicks: Double) = lift.setGoal(goalTicks)

    /** Call every loop; true once the profile has finished. */
    fun liftLoop(dtSeconds: Double): Boolean = lift.update(dtSeconds)
}
