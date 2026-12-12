package org.firstinspires.ftc.teamcode.kotlin.goap

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import com.rmsftc.goap.agent.GoapAgent
import com.rmsftc.goap.core.Fact
import com.rmsftc.goap.core.GoapAction
import com.rmsftc.goap.core.WorldState
import org.firstinspires.ftc.teamcode.robot.Robot

/**
 * GOAP in Kotlin (new in v1.0.0): same self-planning auto as the Java
 * GoapAuto — collect, then score, discovered by the planner.
 */
@Autonomous(name = "Kotlin GOAP: Auto", group = "BehaviorArchitectures")
class GoapAutoKt : ArchitecturalOpMode() {

    companion object {
        val HAS_BALL: Fact<Boolean> = Fact.of(false)
        val SCORED: Fact<Int> = Fact.of(0)
    }

    private val robot = Robot()
    private var hasBall = false
    private var scored = 0
    private var collectStartMs = 0L

    override fun onInit() {
        robot.init(hardwareMap)
        robot.closeClaw()
    }

    override fun build(manager: ArchitectureManager) {
        val collect = GoapAction.named("collect")
            .requires(HAS_BALL, false)
            .effect(HAS_BALL, true)
            .cost(3.0)
            .perform {
                collectStartMs = System.currentTimeMillis()
                robot.setIntakePower(1.0)
                robot.drive(0.5, 0.0, 0.0)
            }
            .doneWhen {
                if (System.currentTimeMillis() - collectStartMs > 2000) {
                    robot.stopDrive()
                    robot.setIntakePower(0.0)
                    hasBall = true
                    true
                } else false
            }
            .build()

        val score = GoapAction.named("score")
            .requires(HAS_BALL, true)
            .effect(SCORED, 1)
            .cost(1.0)
            .perform {
                robot.openClaw()
                scored = 1
            }
            .build()

        manager.agent(GoapAgent(
            { WorldState.empty().with(HAS_BALL, hasBall).with(SCORED, scored) },
            WorldState.empty().with(SCORED, 1),
            listOf(collect, score)))
    }

    override fun onLoop() {
        telemetry.addData("GOAP", "hasBall=%s scored=%d", hasBall, scored)
    }

    override fun onStop() {
        robot.stopAll()
    }
}
