package org.firstinspires.ftc.teamcode.ftcutils;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.rmsftc.utils.control.LimiterConfig;
import com.rmsftc.utils.control.MotorConfig;
import com.rmsftc.utils.control.VelocityController;
import com.rmsftc.utils.ftc.hardware.Actuator;
import com.rmsftc.utils.ftc.hardware.Direction;
import com.rmsftc.utils.ftc.hardware.MotorEx;
import com.rmsftc.utils.ftc.hardware.drivetrain.MecanumDrive;
import com.rmsftc.utils.math.units.basic.PositionUnit;
import com.rmsftc.utils.math.units.basic.VelocityUnit;

/**
 * MotorEx (FTCUtils v0.3.0): one motor wrapper with power, velocity,
 * and position modes, through the shared {@link Actuator} interface.
 *
 * <p>The split to remember: {@link MotorConfig} holds facts about the
 * motor (ticks per revolution, max velocity) and may be shared between
 * motors of the same type; {@link VelocityController} holds the gains
 * (PID + kS/kV/kA feedforward) and state, so each motor owns its own
 * (a second claim throws; {@code copy()} for the same gains). There is
 * no VelocityConfig in v0.3.0 — gains live on the controller, facts on
 * the config.
 *
 * <p>Setters only store a target and pick the mode; nothing moves
 * until {@code update(dtSeconds)} once per loop.
 */
public class MotorExExample {
    // Held as Actuator: mechanism code does not care motor vs servo.
    private final Actuator shooter;
    private final MotorEx lift;
    private final MecanumDrive drive;

    public MotorExExample(HardwareMap hardwareMap) {
        // Shareable facts: 560 ticks/rev, clamp targets to 2800 ticks/s.
        MotorConfig motorConfig = new MotorConfig(c -> {
            c.ticksPerRev.set(560.0);
            c.maxVelocity.set(2800.0);
        });
        // This shooter's own gains (tune kV so kV * target ticks/s
        // is about the power that holds that speed).
        VelocityController velocity = new VelocityController(c -> {
            c.p.set(0.001);
            c.kS.set(0.05);
            c.kV.set(1.0 / 2800.0);
        });
        shooter = new MotorEx(hardwareMap.get(DcMotorEx.class, "shooter"),
                new LimiterConfig(c -> c.maxRate.set(3.0)),
                motorConfig, velocity);
        shooter.setDirection(Direction.FORWARD);

        lift = new MotorEx(hardwareMap.get(DcMotorEx.class, "lift"),
                motorConfig.copy());
        lift.setDirection(Direction.REVERSE);
        // Position gains + gravity feedforward on its own controller:
        // constant kG for an elevator (setGravityArm for a pivoting arm).
        lift.getPositionController().p.set(0.01);
        lift.getPositionController().setGravityConstant(0.12);
        lift.setPositionLimits(0.0, 2240.0); // ticks; targets clamp here

        // One shared config, four separate limiters/caches.
        drive = new MecanumDrive(
                hardwareMap.get(DcMotorEx.class, "frontLeft"),
                hardwareMap.get(DcMotorEx.class, "frontRight"),
                hardwareMap.get(DcMotorEx.class, "backLeft"),
                hardwareMap.get(DcMotorEx.class, "backRight"),
                new LimiterConfig(c -> c.maxRate.set(4.0)));
        drive.setDirections(Direction.REVERSE, Direction.FORWARD,
                Direction.REVERSE, Direction.FORWARD);
    }

    /** Velocity mode: spin the shooter up and hold speed. */
    public void spinUp(double dtSeconds) {
        // Typed units convert into the motor's ticks/sec for you.
        shooter.setVelocity(VelocityUnit.RPM.of(3000.0));
        shooter.update(dtSeconds);
    }

    /** Same thing in RPM shorthand, plus the RPM readback. */
    public double shooterRpm(double dtSeconds) {
        ((MotorEx) shooter).setVelocityRpm(3000.0);
        shooter.update(dtSeconds);
        return ((MotorEx) shooter).getVelocityRpm();
    }

    /** Position mode: lift to 2 revolutions (clamped to the limits). */
    public boolean liftToTop(double dtSeconds) {
        lift.setPosition(PositionUnit.REVOLUTION.of(2.0));
        lift.update(dtSeconds);
        return lift.atTarget(PositionUnit.DEGREE.of(5.0));
    }

    public void loop(double dtSeconds) {
        shooter.setPower(0.8);
        shooter.update(dtSeconds); // writes only when the power changed
        drive.drive(0.5, 0.0, 0.0);
        drive.update(dtSeconds);
    }

    public void stop() {
        shooter.stopNow();
        lift.stopNow();
        drive.stopNow();
    }
}
