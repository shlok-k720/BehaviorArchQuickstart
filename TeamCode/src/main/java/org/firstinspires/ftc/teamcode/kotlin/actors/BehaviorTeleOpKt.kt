package org.firstinspires.ftc.teamcode.kotlin.actors

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.rmsftc.actors.behavior.Behavior
import com.rmsftc.actors.behavior.actor
import com.rmsftc.actors.core.ActorRef
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot

/** Actors the short way in Kotlin (v1.0.1): handler table + state switch. */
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
            on(IntakeMsg.Start::class.java) { ctx, _ ->
                robot.setIntakePower(1.0)
                ctx.becomeStacked(
                    Behavior.create<IntakeMsg>()
                        .on(IntakeMsg.Stop::class.java) { c, _ ->
                            robot.setIntakePower(0.0)
                            c.unbecome()
                        }
                        .otherwise { c, msg -> c.stash(msg) }
                )
            }
            otherwise { _, _ -> /* already off */ }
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
