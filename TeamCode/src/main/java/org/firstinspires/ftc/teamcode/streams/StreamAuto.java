package org.firstinspires.ftc.teamcode.streams;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.rmsftc.cmd2.frp.Streams;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * Stream-based autonomous example: drive forward while intaking, score,
 * drive back. Built from sequence/parallel/race stream operators.
 */
@Autonomous(name = "Streams: Auto", group = "BehaviorArchitectures")
public class StreamAuto extends ArchitecturalOpMode {

    private final Robot robot = new Robot();

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        robot.closeClaw();
    }

    @Override
    protected void build(ArchitectureManager manager) {
        manager.scheduleStream(Streams.sequence(
                // Drive forward and intake at the same time, for 2 seconds.
                Streams.parallel(
                        Streams.run(() -> robot.drive(0.5, 0, 0)),
                        Streams.startEnd(
                                () -> robot.setIntakePower(1.0),
                                () -> robot.setIntakePower(0)))
                        .withTimeout(2000),
                Streams.runOnce(() -> robot.stopDrive()),
                // Score.
                Streams.runOnce(() -> robot.openClaw()),
                Streams.waitMs(500),
                Streams.runOnce(() -> robot.closeClaw()),
                // Drive back for 1 second.
                Streams.run(() -> robot.drive(-0.5, 0, 0)).withTimeout(1000),
                Streams.runOnce(() -> robot.stopAll())));
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
