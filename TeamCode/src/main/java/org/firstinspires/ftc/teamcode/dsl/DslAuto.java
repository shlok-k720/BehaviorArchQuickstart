package org.firstinspires.ftc.teamcode.dsl;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.rmsftc.cmd2.dsl.AutoScript;
import com.rmsftc.cmd2.frp.Streams;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * DSL example (new in v1.0.0): write an auto as a script.
 *
 * <p>Steps read top to bottom. Blocks like {@code parallel} and
 * {@code timeout} group steps. The whole script builds into one stream.
 */
@Autonomous(name = "DSL: Auto", group = "BehaviorArchitectures")
public class DslAuto extends ArchitecturalOpMode {

    private final Robot robot = new Robot();

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        robot.closeClaw();
    }

    @Override
    protected void build(ArchitectureManager manager) {
        manager.scheduleStream(AutoScript.script(script -> script
                // Drive forward while intaking, at most 2 seconds.
                .timeout(2000, block -> block.parallel(inner -> inner
                        .step(Streams.run(() -> robot.drive(0.5, 0, 0)))
                        .step(Streams.startEnd(
                                () -> robot.setIntakePower(1.0),
                                () -> robot.setIntakePower(0)))))
                .runOnce(() -> robot.stopAll())
                // Score.
                .runOnce(() -> robot.openClaw())
                .waitMs(500)
                .runOnce(() -> robot.closeClaw())
                // Drive back.
                .step(Streams.run(() -> robot.drive(-0.5, 0, 0)).withTimeout(1000))
                .runOnce(() -> robot.stopAll())));
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
