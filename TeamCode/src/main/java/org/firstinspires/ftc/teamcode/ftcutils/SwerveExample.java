package org.firstinspires.ftc.teamcode.ftcutils;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.rmsftc.utils.control.MotorConfig;
import com.rmsftc.utils.ftc.hardware.Direction;
import com.rmsftc.utils.ftc.hardware.MotorEx;
import com.rmsftc.utils.ftc.hardware.drivetrain.SwerveDrive;
import com.rmsftc.utils.ftc.hardware.drivetrain.SwerveModule;

/**
 * Swerve drive (FTCUtils v0.3.0): four modules, each a drive
 * {@code Actuator} plus a steer {@code Actuator} — here both are
 * {@code MotorEx} (steer in position mode). {@link SwerveDrive} does
 * the kinematics, module-angle optimization (flip 180° instead of
 * steering the long way), and field-centric rotation.
 *
 * <p>Hardware names: {@code flDrive}/{@code flSteer},
 * {@code frDrive}/{@code frSteer}, {@code blDrive}/{@code blSteer},
 * {@code brDrive}/{@code brSteer}. Calibrate
 * {@code steerUnitsPerRadian} (encoder ticks per radian of module
 * rotation, gearing included) and each module's angle offset on your
 * robot; the numbers here are placeholders.
 */
public class SwerveExample {
    private static final double STEER_TICKS_PER_REV = 560.0;

    private final SwerveDrive drive;

    public SwerveExample(HardwareMap hardwareMap) {
        drive = new SwerveDrive(
                module(hardwareMap, "fl"),
                module(hardwareMap, "fr"),
                module(hardwareMap, "bl"),
                module(hardwareMap, "br"));
        drive.setDeadband(0.05);
        drive.setOptimize(true);
        // Optional: drive wheels in velocity mode (ticks/sec) instead
        // of power. Needs velocity gains on each drive MotorEx.
        // drive.setVelocityMode(true, 2800.0);
    }

    private SwerveModule module(HardwareMap hardwareMap, String prefix) {
        MotorEx driveMotor = new MotorEx(
                hardwareMap.get(DcMotorEx.class, prefix + "Drive"),
                new MotorConfig(c -> c.ticksPerRev.set(STEER_TICKS_PER_REV)));
        MotorEx steerMotor = new MotorEx(
                hardwareMap.get(DcMotorEx.class, prefix + "Steer"),
                new MotorConfig(c -> c.ticksPerRev.set(STEER_TICKS_PER_REV)));
        steerMotor.setDirection(Direction.FORWARD);
        steerMotor.getPositionController().p.set(0.01);
        // Steer targets arrive in radians; convert to encoder ticks.
        return new SwerveModule(driveMotor, steerMotor,
                STEER_TICKS_PER_REV / (2.0 * Math.PI), 0.0);
    }

    /** Robot-centric: forward/strafe/rotate in [-1, 1]. */
    public void drive(double forward, double strafe, double rotate,
                      double dtSeconds) {
        drive.drive(forward, strafe, rotate);
        drive.update(dtSeconds);
    }

    /** Field-centric: pass the robot heading in radians. */
    public void driveFieldCentric(double forward, double strafe,
                                  double rotate, double headingRadians,
                                  double dtSeconds) {
        drive.driveFieldCentric(forward, strafe, rotate, headingRadians);
        drive.update(dtSeconds);
    }

    /** X-lock: modules angled inward so the robot resists pushing. */
    public void lock(double dtSeconds) {
        drive.lock();
        drive.update(dtSeconds);
    }

    public void stop() {
        drive.stopNow();
    }
}
