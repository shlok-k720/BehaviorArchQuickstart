package org.firstinspires.ftc.teamcode.kotlin.actors

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.rmsftc.actors.core.Actor
import com.rmsftc.actors.core.ActorRef
import com.rmsftc.actors.core.Actors
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot

/**
 * Actors in Kotlin (new in v1.0.0): the intake is an actor, buttons
 * send it messages. Sealed class = closed message list.
 */
@TeleOp(name = "Kotlin Actors: TeleOp", group = "BehaviorArchitectures")
class ActorTeleOpKt : ArchitecturalOpMode() {

    sealed class IntakeMessage {
        class Run(val power: Double) : IntakeMessage()
        class Stop : IntakeMessage()
    }

    private val robot = Robot()
    private lateinit var intake: ActorRef<IntakeMessage>
    private var wasA = false

    override fun onInit() {
        robot.init(hardwareMap)
        intake = Actors.spawn(object : Actor<IntakeMessage>("intake") {
            override fun receive(message: IntakeMessage) {
                when (message) {
                    is IntakeMessage.Run -> robot.setIntakePower(message.power)
                    is IntakeMessage.Stop -> robot.setIntakePower(0.0)
                }
            }
        })
    }

    override fun build(manager: ArchitectureManager) {
        // Actors are ticked by the manager; nothing to schedule.
    }

    override fun onLoop() {
        robot.drive(-gamepad1.left_stick_y.toDouble(),
            gamepad1.left_stick_x.toDouble(), gamepad1.right_stick_x.toDouble())
        if (gamepad1.a && !wasA) intake.tell(IntakeMessage.Run(1.0))
        if (!gamepad1.a && wasA) intake.tell(IntakeMessage.Stop())
        wasA = gamepad1.a
        telemetry.addData("Actors", "hold A = intake (via messages)")
    }

    override fun onStop() {
        robot.stopAll()
    }
}
