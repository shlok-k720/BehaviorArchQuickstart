package org.firstinspires.ftc.teamcode.kotlin.dsl

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.rmsftc.cmd2.dsl.TextScript
import com.rmsftc.cmd2.dsl.VerbRegistry
import com.rmsftc.cmd2.frp.Stream
import com.rmsftc.cmd2.frp.Streams
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot

/**
 * Making your OWN auto script language in Kotlin (works with v1.0.0):
 * register your robot verbs by name, write the auto as text.
 */
@Autonomous(name = "Kotlin DSL: Custom AutoScript", group = "BehaviorArchitectures")
class CustomAutoScriptKt : ArchitecturalOpMode() {

    private val robot = Robot()

    private fun driveFor(millis: Long, power: Double): Stream<Boolean> =
        Streams.run({ robot.drive(power, 0.0, 0.0) })
            .withTimeout(millis)
            .andThen(Streams.runOnce({ robot.stopDrive() }))

    private fun intakeFor(millis: Long): Stream<Boolean> =
        Streams.startEnd({ robot.setIntakePower(1.0) }, { robot.setIntakePower(0.0) })
            .withTimeout(millis)

    private fun score(): Stream<Boolean> = Streams.sequence(
        Streams.runOnce({ robot.openClaw() }),
        Streams.waitMs(500),
        Streams.runOnce({ robot.closeClaw() }))

    override fun onInit() {
        robot.init(hardwareMap)
        robot.closeClaw()
    }

    override fun build(manager: ArchitectureManager) {
        val verbs = VerbRegistry()
            .register("drive") { args -> driveFor(args[0].toLong(), 0.5) }
            .register("intake") { args -> intakeFor(args[0].toLong()) }
            .register("score") { score() }

        val autoText = """
            # collect, then score
            drive 2000
            intake 1000
            score
            wait 300
        """.trimIndent()

        manager.scheduleStream(TextScript.parse(verbs, autoText))
    }

    override fun onStop() {
        robot.stopAll()
    }
}
