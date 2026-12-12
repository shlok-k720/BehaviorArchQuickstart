package org.firstinspires.ftc.teamcode.kotlin.dsl

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.rmsftc.cmd2.dsl.autoScript
import com.rmsftc.cmd2.frp.Streams
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot

/**
 * DSL in Kotlin (new in v1.0.0): same script as the Java DslAuto,
 * with receiver lambdas so blocks read like a language.
 */
@Autonomous(name = "Kotlin DSL: Auto", group = "BehaviorArchitectures")
class DslAutoKt : ArchitecturalOpMode() {

    private val robot = Robot()

    override fun onInit() {
        robot.init(hardwareMap)
        robot.closeClaw()
    }

    override fun build(manager: ArchitectureManager) {
        manager.scheduleStream(autoScript {
            timeout(2000) {
                parallel {
                    step(Streams.run(Runnable { robot.drive(0.5, 0.0, 0.0) }))
                    step(Streams.startEnd({ robot.setIntakePower(1.0) }, { robot.setIntakePower(0.0) }))
                }
            }
            runOnce { robot.stopAll() }
            runOnce { robot.openClaw() }
            waitMs(500)
            runOnce { robot.closeClaw() }
            step(Streams.run(Runnable { robot.drive(-0.5, 0.0, 0.0) }).withTimeout(1000))
            runOnce { robot.stopAll() }
        })
    }

    override fun onStop() {
        robot.stopAll()
    }
}
