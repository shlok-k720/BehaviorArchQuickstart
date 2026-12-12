package org.firstinspires.ftc.teamcode.kotlin.dataflow

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.rmsftc.dataflow.BooleanNode
import com.rmsftc.dataflow.DoubleNode
import com.rmsftc.dataflow.Nodes
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot
import kotlin.math.abs

/**
 * Dataflow in Kotlin (new in v1.0.0): stick values smoothed, shaped,
 * and deadbanded as a node graph read every loop.
 */
@TeleOp(name = "Kotlin Dataflow: TeleOp", group = "BehaviorArchitectures")
class DataflowTeleOpKt : ArchitecturalOpMode() {

    private val robot = Robot()
    private lateinit var forward: DoubleNode
    private lateinit var turn: DoubleNode
    private lateinit var intakeOn: BooleanNode

    override fun onInit() {
        robot.init(hardwareMap)
        forward = Nodes.doubleSource { -gamepad1.left_stick_y.toDouble() }
            .lowPass(0.4)
            .mapDouble { v -> if (abs(v) < 0.05) 0.0 else v * abs(v) }
        turn = Nodes.doubleSource { gamepad1.right_stick_x.toDouble() }.lowPass(0.4)
        intakeOn = Nodes.booleanSource { gamepad1.a }.debounce(50)
    }

    override fun build(manager: ArchitectureManager) {
        // Nothing to schedule: the graph is read in onLoop().
    }

    override fun onLoop() {
        robot.drive(forward.asDouble, gamepad1.left_stick_x.toDouble(), turn.asDouble)
        robot.setIntakePower(if (intakeOn.asBoolean) 1.0 else 0.0)
        telemetry.addData("forward", forward.asDouble)
    }

    override fun onStop() {
        robot.stopAll()
    }
}
