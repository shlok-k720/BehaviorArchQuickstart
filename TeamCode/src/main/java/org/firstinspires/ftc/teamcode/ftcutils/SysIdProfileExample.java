package org.firstinspires.ftc.teamcode.ftcutils;

import com.rmsftc.utils.control.profile.ProfileConstraints;
import com.rmsftc.utils.control.profile.ProfileType;
import com.rmsftc.utils.control.sysid.SysIdConfig;
import com.rmsftc.utils.control.sysid.SysIdResult;
import com.rmsftc.utils.control.sysid.SysIdRunner;
import com.rmsftc.utils.ftc.hardware.Actuator;
import com.rmsftc.utils.ftc.hardware.ProfiledActuatorController;
import com.rmsftc.utils.ftc.sysid.ActuatorSysIdMechanism;

import java.util.function.DoubleSupplier;

/**
 * SysId characterization + motion profiling (FTCUtils v0.4.0), Java.
 *
 * <p>Instead of guessing feedforward gains, run the mechanism through
 * quasistatic (slow ramp) and dynamic (step) tests in both directions;
 * {@link SysIdRunner#analyze()} fits kS/kV/kA (plus optional gravity kG)
 * with R-squared/RMSE and paste-ready constants
 * ({@code result.toJavaCode()}). Gains are in <b>power units</b>
 * (controller output); {@code kSVolts()} etc. give the volt versions.
 *
 * <p>Safety limits are mandatory, not optional: position bounds are
 * required unless you explicitly waive them for a free-spinning
 * mechanism ({@code allowUnboundedPosition()}, e.g. a flywheel), and
 * power/voltage caps, timeouts, and stall/velocity/loop watchdogs can
 * abort a test. Set the bounds to <i>your</i> mechanism's travel in
 * <i>its</i> position units (ticks here) before running this — the
 * numbers below are placeholders. The same runner can be driven from
 * the dashboard instead of code: {@code dashboard.addPage(new
 * SysIdPage(runner))} (ftc module).
 *
 * <p>The profile half: a jerk-limited S-curve
 * ({@link ProfileType#S_CURVE}; {@code TRAPEZOID} ignores jerk) moves
 * the lift smoothly, and the SysId gains feed forward into it, so the
 * profile's velocity/acceleration become power without waiting for
 * position error to build up.
 */
public final class SysIdProfileExample {

    private final SysIdRunner runner;
    private final ProfiledActuatorController lift;

    public SysIdProfileExample(Actuator liftMotor, DoubleSupplier batteryVolts) {
        SysIdConfig config = SysIdConfig.builder()
                .positionBounds(0, 3000)      // YOUR travel, ticks
                .maxPower(0.6)
                .batteryVoltage(batteryVolts) // voltage caps/logging
                .quasistaticRampRate(0.05)    // power per second
                .build();
        // Bounds are filled from the actuator's own limits when unset.
        this.runner = ActuatorSysIdMechanism.runner(liftMotor, config);
        this.lift = new ProfiledActuatorController(liftMotor,
                // max velocity, max acceleration, max jerk (ticks/s^n)
                ProfileConstraints.of(2000, 8000, 60000),
                ProfileType.S_CURVE);
    }

    /** Start all four tests (quasistatic/dynamic, forward/reverse). */
    public void startCharacterization() {
        runner.startAll();
    }

    /**
     * Call every loop while characterizing. Returns a telemetry line;
     * when the tests finish, the fitted gains are applied straight to
     * the profiled controller.
     */
    public String characterizationLoop(double dtSeconds) {
        runner.update(dtSeconds);
        if (runner.isRunning()) {
            return "SysId: " + runner.getCurrentTestType() + " "
                    + runner.getCurrentDirection()
                    + " power=" + runner.getCommandedPower();
        }
        if (runner.getAbortReason() != null) {
            return "SysId aborted: " + runner.getAbortReason()
                    + " " + runner.getAbortDetail();
        }
        SysIdResult result = runner.analyze();
        result.applyTo(lift.getController());
        // Paste result.toJavaCode() into your constants so the gains
        // survive a restart; check result.getWarnings() first.
        return "SysId done: " + result.summary();
    }

    /** Profiled move to a goal position (ticks); call update() per loop. */
    public void moveLiftTo(double goalTicks) {
        lift.setGoal(goalTicks);
    }

    /** Call every loop; true once the profile has finished. */
    public boolean liftLoop(double dtSeconds) {
        return lift.update(dtSeconds);
    }
}
