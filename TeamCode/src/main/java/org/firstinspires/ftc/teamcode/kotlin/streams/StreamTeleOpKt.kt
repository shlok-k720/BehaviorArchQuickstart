package org.firstinspires.ftc.teamcode.kotlin.streams

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.rmsftc.cmd2.frp.Streams
import com.rmsftc.cmd2.requirements.Subsystem
import com.rmsftc.cmd2.trigger.Trigger
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot

/**
 * Stream-based TeleOp in Kotlin (cmd2, new in v1.0.0).
 *
 * Same behavior as the Java StreamTeleOp: default drive stream, A held
 * runs the intake, B runs the score sequence.
 */
@TeleOp(name = "Kotlin Streams: TeleOp", group = "BehaviorArchitectures")
class StreamTeleOpKt : ArchitecturalOpMode() {

    private val robot = Robot()
    private val drive = object : Subsystem("drive") {}
    private val intake = object : Subsystem("intake") {}
    private val claw = object : Subsystem("claw") {}

    override fun onInit() {
        robot.init(hardwareMap)
        robot.closeClaw()
    }

    override fun build(manager: ArchitectureManager) {
        val driveStream = Streams.run(Runnable {
            robot.drive(-gamepad1.left_stick_y.toDouble(),
                gamepad1.left_stick_x.toDouble(), gamepad1.right_stick_x.toDouble())
        }).requiring(drive)
        drive.setDefaultStream(driveStream)
        manager.scheduleStream(driveStream)

        Trigger { gamepad1.a }.whileTrue(
            Streams.startEnd({ robot.setIntakePower(1.0) }, { robot.setIntakePower(0.0) })
                .requiring(intake))

        Trigger { gamepad1.b }.onTrue(
            Streams.sequence(
                Streams.runOnce(Runnable { robot.openClaw() }),
                Streams.waitMs(500),
                Streams.runOnce(Runnable { robot.closeClaw() })).requiring(claw))
    }

    override fun onLoop() {
        telemetry.addData("Streams", "drive default; A = intake, B = score")
    }

    override fun onStop() {
        robot.stopAll()
    }
}
