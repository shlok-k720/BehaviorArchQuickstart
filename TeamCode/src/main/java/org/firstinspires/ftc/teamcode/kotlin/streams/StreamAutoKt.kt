package org.firstinspires.ftc.teamcode.kotlin.streams

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.rmsftc.cmd2.frp.Streams
import com.rmsftc.ftc.ArchitectureManager
import com.rmsftc.ftc.ArchitecturalOpMode
import org.firstinspires.ftc.teamcode.robot.Robot

/** Stream-based autonomous in Kotlin: same routine as the Java StreamAuto. */
@Autonomous(name = "Kotlin Streams: Auto", group = "BehaviorArchitectures")
class StreamAutoKt : ArchitecturalOpMode() {

    private val robot = Robot()

    override fun onInit() {
        robot.init(hardwareMap)
        robot.closeClaw()
    }

    override fun build(manager: ArchitectureManager) {
        manager.scheduleStream(Streams.sequence(
            Streams.parallel(
                Streams.run(Runnable { robot.drive(0.5, 0.0, 0.0) }),
                Streams.startEnd({ robot.setIntakePower(1.0) }, { robot.setIntakePower(0.0) }))
                .withTimeout(2000),
            Streams.runOnce(Runnable { robot.stopDrive() }),
            Streams.runOnce(Runnable { robot.openClaw() }),
            Streams.waitMs(500),
            Streams.runOnce(Runnable { robot.closeClaw() }),
            Streams.run(Runnable { robot.drive(-0.5, 0.0, 0.0) }).withTimeout(1000),
            Streams.runOnce(Runnable { robot.stopAll() })))
    }

    override fun onStop() {
        robot.stopAll()
    }
}
