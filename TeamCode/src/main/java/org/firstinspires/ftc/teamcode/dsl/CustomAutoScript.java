package org.firstinspires.ftc.teamcode.dsl;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.rmsftc.cmd2.dsl.AutoScript;
import com.rmsftc.cmd2.dsl.TextScript;
import com.rmsftc.cmd2.dsl.VerbRegistry;
import com.rmsftc.cmd2.frp.Stream;
import com.rmsftc.cmd2.frp.Streams;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * Making your OWN auto script language (works with v1.0.0).
 *
 * <p>The DSL is a script builder: steps top to bottom, blocks for
 * parallel/timeout/repeat. The power is adding your own verbs — robot
 * actions with names — so an auto reads like your robot, not the library:
 *
 * <pre>
 * drive 2000
 * intake
 * score
 * </pre>
 *
 * Two ways, same verbs:
 * <ol>
 *   <li><b>Text script</b> — register verbs once, write the auto as text.
 *       Edit the text in the pit without recompiling the logic.</li>
 *   <li><b>Code script</b> — AutoScript blocks with your own step methods
 *       (see {@link #driveFor} / {@link #score} helpers below).</li>
 * </ol>
 */
@Autonomous(name = "DSL: Custom AutoScript", group = "BehaviorArchitectures")
public class CustomAutoScript extends ArchitecturalOpMode {

    private final Robot robot = new Robot();

    // ---- Your own robot verbs: one method per action ----

    private Stream<Boolean> driveFor(long millis, double power) {
        return Streams.run(() -> robot.drive(power, 0, 0))
                .withTimeout(millis)
                .andThen(Streams.runOnce(() -> robot.stopDrive()));
    }

    private Stream<Boolean> intakeFor(long millis) {
        return Streams.startEnd(
                () -> robot.setIntakePower(1.0),
                () -> robot.setIntakePower(0)).withTimeout(millis);
    }

    private Stream<Boolean> score() {
        return Streams.sequence(
                Streams.runOnce(() -> robot.openClaw()),
                Streams.waitMs(500),
                Streams.runOnce(() -> robot.closeClaw()));
    }

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        robot.closeClaw();
    }

    @Override
    protected void build(ArchitectureManager manager) {
        // Way 1: text script with your verbs registered by name.
        VerbRegistry verbs = new VerbRegistry()
                .register("drive", args -> driveFor(Long.parseLong(args[0]), 0.5))
                .register("intake", args -> intakeFor(Long.parseLong(args[0])))
                .register("score", args -> score());

        String autoText =
                "# collect, then score, then back away\n"
                + "drive 2000\n"
                + "intake 1000\n"
                + "score\n"
                + "wait 300\n";

        manager.scheduleStream(TextScript.parse(verbs, autoText));

        // Way 2 (same verbs, code script) would be:
        // manager.scheduleStream(AutoScript.script(script -> script
        //         .step(driveFor(2000, 0.5))
        //         .step(intakeFor(1000))
        //         .step(score())
        //         .waitMs(300)));
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
