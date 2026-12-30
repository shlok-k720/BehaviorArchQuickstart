package org.firstinspires.ftc.teamcode.kotlin.autopark

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp

/**
 * One runnable tour of the FtcAutoPark Kotlin examples: parking,
 * leaving, target/intake following, field/config types, and the
 * Pedro facade. Each telemetry line comes from the matching example
 * in this package. Planning runs once at init; nothing here drives
 * the robot. Twin of `autopark.AutoParkTour`.
 */
@TeleOp(name = "FtcAutoPark: Tour (Kotlin)", group = "BehaviorArchitectures")
class AutoParkTourKt : LinearOpMode() {

    override fun runOpMode() {
        val park = ParkExampleKt.demo()
        val leave = LeaveExampleKt.demo()
        val follow = FollowExampleKt.demo()
        val field = FieldConfigExampleKt.demo()
        val facade = PedroFacadeExampleKt.demo()

        waitForStart()
        while (opModeIsActive()) {
            telemetry.addData("Park", park)
            telemetry.addData("Leave", leave)
            telemetry.addData("Follow", follow)
            telemetry.addData("Field/config", field)
            telemetry.addData("Pedro facade", facade)
            telemetry.update()
        }
    }
}
