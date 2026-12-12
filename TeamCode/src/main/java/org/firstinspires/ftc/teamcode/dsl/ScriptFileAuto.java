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

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Auto from a .auto script file.
 *
 * <p>The script ships inside the app: put it in
 * {@code TeamCode/src/main/assets/auto.auto} and it is bundled into the
 * APK automatically — no copying to the Robot Controller by hand.
 *
 * <p>Pit override: if {@code /sdcard/FIRST/auto.auto} exists on the Robot
 * Controller, that file wins, so you can edit the auto between matches
 * without rebuilding. Delete it to go back to the bundled script.
 *
 * <p>The script is checked first; problems show on telemetry instead of
 * crashing.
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

        try {
            String text = loadScript();
            List<String> problems = TextScript.check(verbs, syntax, text);
            if (!problems.isEmpty()) {
                telemetry.addData("script problems", problems);
                return;
            }
            manager.scheduleStream(TextScript.parse(verbs, syntax, text));
        } catch (Exception e) {
            telemetry.addData("script", "could not load: " + e.getMessage());
        }
    }

    /** Pit override file first, bundled asset second. */
    private String loadScript() throws Exception {
        File override = new File("/sdcard/FIRST/auto.auto");
        if (override.exists()) {
            telemetry.addData("script", "pit override " + override);
            return new String(Files.readAllBytes(override.toPath()),
                    StandardCharsets.UTF_8);
        }
        telemetry.addData("script", "bundled assets/auto.auto");
        try (InputStream in = hardwareMap.appContext.getAssets().open("auto.auto")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
