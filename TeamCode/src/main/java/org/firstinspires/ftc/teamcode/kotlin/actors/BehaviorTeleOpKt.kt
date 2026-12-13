package org.firstinspires.ftc.teamcode.kotlin.actors

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.rmsftc.actors.behavior.actor
import com.rmsftc.actors.behavior.becomeStacked
import com.rmsftc.actors.behavior.onMessage
import com.rmsftc.actors.behavior.otherwise
import com.rmsftc.actors.core.ActorRef
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot

/** Actors the short way in Kotlin: handler table + state switch.
 * `onMessage<T>` names only the message subtype (v1.1.0). */
@TeleOp(name = "Kotlin Actors: Behavior", group = "BehaviorArchitectures")
class BehaviorTeleOpKt : ArchitecturalOpMode() {

    sealed class IntakeMsg {
        object Start : IntakeMsg()
        object Stop : IntakeMsg()
    }

    private val robot = Robot()
    private lateinit var intake: ActorRef<IntakeMsg>

    override fun onInit() {
        robot.init(hardwareMap)
    }

    override fun build(manager: ArchitectureManager) {
        intake = actor<IntakeMsg>("intake") {
            onMessage<IntakeMsg.Start> {
                robot.setIntakePower(1.0)
                becomeStacked {
                    onMessage<IntakeMsg.Stop> {
                        robot.setIntakePower(0.0)
                        unbecome()
                    }
                    otherwise { stash(it) }
                }
            }
            otherwise { /* already off */ }
        }
    }

    override fun onLoop() {
        if (gamepad1.a) intake.tell(IntakeMsg.Start)
        if (gamepad1.b) intake.tell(IntakeMsg.Stop)
    }

    override fun onStop() {
        robot.stopAll()
    }
}
