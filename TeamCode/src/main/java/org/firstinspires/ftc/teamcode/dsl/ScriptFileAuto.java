package org.firstinspires.ftc.teamcode.dsl;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.rmsftc.cmd2.dsl.ScriptSyntax;
import com.rmsftc.cmd2.dsl.TextScript;
import com.rmsftc.cmd2.dsl.VerbRegistry;
import com.rmsftc.cmd2.frp.Stream;
import com.rmsftc.cmd2.frp.Streams;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

import java.io.File;
import java.util.List;

/**
 * Auto from a .auto file (v1.0.1): edit the file in the pit, no recompile.
 * The script is checked first; problems show on telemetry instead of
 * crashing. Syntax is configurable — this example uses // comments.
 *
 * <p>Put auto.auto in the Robot Controller's FIRST folder:
 * /sdcard/FIRST/auto.auto
 */
@Autonomous(name = "DSL: Script File", group = "BehaviorArchitectures")
public class ScriptFileAuto extends ArchitecturalOpMode {

    private final Robot robot = new Robot();

    private Stream<Boolean> driveFor(long millis, double power) {
        return Streams.run(() -> robot.drive(power, 0, 0))
                .withTimeout(millis)
                .andThen(Streams.runOnce(() -> robot.stopDrive()));
    }

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
    }

    @Override
    protected void build(ArchitectureManager manager) {
        VerbRegistry verbs = new VerbRegistry()
                .register("drive", args -> driveFor(Long.parseLong(args[0]), 0.5))
                .register("score", args -> Streams.sequence(
                        Streams.runOnce(() -> robot.openClaw()),
                        Streams.waitMs(500),
                        Streams.runOnce(() -> robot.closeClaw())));

        ScriptSyntax syntax = ScriptSyntax.builder().comment("//").build();
        File file = new File("/sdcard/FIRST/auto.auto");

        try {
            String text = new String(java.nio.file.Files.readAllBytes(file.toPath()),
                    java.nio.charset.StandardCharsets.UTF_8);
            List<String> problems = TextScript.check(verbs, syntax, text);
            if (!problems.isEmpty()) {
                telemetry.addData("script problems", problems);
                return;
            }
            manager.scheduleStream(TextScript.parseFile(verbs, syntax, file));
        } catch (Exception e) {
            telemetry.addData("script", "could not read " + file + ": " + e.getMessage());
        }
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
