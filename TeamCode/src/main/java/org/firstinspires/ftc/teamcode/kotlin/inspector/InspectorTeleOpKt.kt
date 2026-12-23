package org.firstinspires.ftc.teamcode.kotlin.inspector

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.rmsftc.cmd1.cmd.Commands
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot

/**
 * Live inspector (BehaviorArchitectures v1.4.0), Kotlin.
 *
 * Same wiring as the Java `InspectorTeleOp`: `enableDashboard()`
 * serves the read-only inspector page at
 * `http://<robot-ip>:20373/inspector` — live snapshots of the
 * shared schedulers/actors/dataflow and everything built through
 * this OpMode, watched blackboard keys only, non-GET API calls
 * refused. No auth on the dashboard: pit/practice only, safe
 * default off, and pair it with `stopDashboard()` in `onStop()`.
 */
@TeleOp(name = "Kotlin Inspector: TeleOp", group = "BehaviorArchitectures")
class InspectorTeleOpKt : ArchitecturalOpMode() {

    private val robot = Robot()
    @Volatile private var intakeOn = false

    override fun onInit() {
        robot.init(hardwareMap)
        robot.closeClaw()
    }

    override fun build() {
        schedule(Commands.run({
            robot.drive(-gamepad1.left_stick_y.toDouble(),
                gamepad1.left_stick_x.toDouble(),
                gamepad1.right_stick_x.toDouble())
        }, Robot.DRIVE))
        blackboard().set("intakeOn", false)

        // Watched keys/values only.
        inspector()
            .watchBlackboard("shared", blackboard(), "intakeOn")
            .watchValue("intakeOn (field)") { intakeOn }

        enableDashboard()
    }

    override fun onLoop() {
        intakeOn = gamepad1.a
        robot.setIntakePower(if (intakeOn) 1.0 else 0.0)
        blackboard().set("intakeOn", intakeOn)
        telemetry.addData("Inspector", "http://<robot-ip>:20373/inspector")
    }

    override fun onStop() {
        super.onStop()
        stopDashboard()
        robot.stopAll()
    }
}
