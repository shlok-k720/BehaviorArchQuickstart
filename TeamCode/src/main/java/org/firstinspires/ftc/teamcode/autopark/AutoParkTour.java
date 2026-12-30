package org.firstinspires.ftc.teamcode.autopark;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * One runnable tour of the FtcAutoPark examples: parking, leaving,
 * target/intake following, field/config types, and the Pedro facade.
 * Each telemetry line comes from the matching example class in this
 * package — open those files to see the API behind each result.
 * Planning runs once at init (it is not free per loop); nothing here
 * drives the robot.
 */
@TeleOp(name = "FtcAutoPark: Tour", group = "BehaviorArchitectures")
public class AutoParkTour extends LinearOpMode {

    @Override
    public void runOpMode() {
        String park = ParkExample.demo();
        String leave = LeaveExample.demo();
        String follow = FollowExample.demo();
        String field = FieldConfigExample.demo();
        String facade = PedroFacadeExample.demo();

        waitForStart();
        while (opModeIsActive()) {
            telemetry.addData("Park", park);
            telemetry.addData("Leave", leave);
            telemetry.addData("Follow", follow);
            telemetry.addData("Field/config", field);
            telemetry.addData("Pedro facade", facade);
            telemetry.update();
        }
    }
}
