package org.firstinspires.ftc.teamcode.ftcutils;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.rmsftc.utils.control.LimiterConfig;
import com.rmsftc.utils.ftc.hardware.MotorEx;
import com.rmsftc.utils.ftc.hardware.drivetrain.MecanumDrive;

/** Example: see the class body and the README inventory. */
public class MotorExExample {
    private final MotorEx shooter;
    private final MecanumDrive drive;

    public MotorExExample(HardwareMap hardwareMap) {
        shooter = new MotorEx(hardwareMap.get(DcMotorEx.class, "shooter"),
                new LimiterConfig(c -> c.maxRate.set(3.0)));
        // One shared config, four separate limiters/caches.
        drive = new MecanumDrive(
                hardwareMap.get(DcMotorEx.class, "frontLeft"),
                hardwareMap.get(DcMotorEx.class, "frontRight"),
                hardwareMap.get(DcMotorEx.class, "backLeft"),
                hardwareMap.get(DcMotorEx.class, "backRight"),
                new LimiterConfig(c -> c.maxRate.set(4.0)));
    }

    public void loop(double dtSeconds) {
        shooter.setPower(0.8);
        shooter.update(dtSeconds); // writes only when the power changed
        drive.drive(0.5, 0.0, 0.0);
        drive.update(dtSeconds);
    }

    public void stop() {
        shooter.stopNow();
        drive.stopNow();
    }
}
