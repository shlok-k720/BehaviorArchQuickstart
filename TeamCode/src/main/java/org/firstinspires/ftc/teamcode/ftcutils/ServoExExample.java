package org.firstinspires.ftc.teamcode.ftcutils;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.rmsftc.utils.control.LimiterConfig;
import com.rmsftc.utils.ftc.hardware.Actuator;
import com.rmsftc.utils.ftc.hardware.Direction;
import com.rmsftc.utils.ftc.hardware.ServoEx;
import com.rmsftc.utils.math.units.basic.PositionUnit;
import com.rmsftc.utils.math.units.basic.VelocityUnit;

/**
 * ServoEx (FTCUtils v0.3.0): standard and continuous servos through
 * the same {@link Actuator} interface as {@code MotorEx}, with a
 * limiter (smooth motion instead of snapping) and a write cache.
 *
 * <p>Standard servo: position only — {@code setPower} /
 * {@code setVelocity} throw. Continuous servo: power, open-loop
 * velocity without a sensor, and closed-loop position/velocity once
 * you give it a position sensor. Setters store a target; call
 * {@code update(dtSeconds)} once per loop.
 *
 * <p>Hardware names: {@code claw} (Servo), {@code intakeServo}
 * (CRServo). Add them to your robot configuration to run this.
 */
public class ServoExExample {
    private final ServoEx claw;
    private final Actuator intake;

    public ServoExExample(HardwareMap hardwareMap) {
        claw = new ServoEx(hardwareMap.get(Servo.class, "claw"),
                new LimiterConfig(c -> c.maxRate.set(2.0)));
        // Declare the real travel so degrees mean degrees.
        claw.setAngleRange(0.0, 270.0);
        claw.setDirection(Direction.FORWARD);

        ServoEx continuous = new ServoEx(
                hardwareMap.get(CRServo.class, "intakeServo"));
        // Closed-loop position needs an external encoder: here a
        // stand-in supplier — replace with your encoder's position,
        // and declare its unit so typed targets convert correctly.
        continuous.setPositionSensor(() -> 0.0, PositionUnit.ticks(560.0));
        continuous.getPositionController().p.set(0.01);
        intake = continuous;
    }

    /** Standard servo by angle: degrees, or the same target typed. */
    public void openClaw(double dtSeconds) {
        claw.setPositionDegrees(90.0);
        // Equivalent: claw.setPosition(PositionUnit.DEGREE.of(90.0));
        claw.update(dtSeconds);
    }

    public double clawDegrees() {
        return claw.getPositionDegrees();
    }

    /** Continuous servo: power, then closed-loop position in ticks. */
    public void runIntake(double dtSeconds) {
        intake.setPower(1.0);
        intake.update(dtSeconds);
    }

    public boolean intakeTo(double revolutions, double dtSeconds) {
        intake.setPosition(PositionUnit.REVOLUTION.of(revolutions));
        intake.update(dtSeconds);
        return intake.atTarget(PositionUnit.DEGREE.of(10.0));
    }

    /** Continuous-servo velocity (closed-loop with the sensor above). */
    public void spinIntake(double dtSeconds) {
        intake.setVelocity(VelocityUnit.RPM.of(120.0));
        intake.update(dtSeconds);
    }

    public void stop() {
        claw.stopNow(); // holds its current position, does not snap to 0
        intake.stopNow();
    }
}
