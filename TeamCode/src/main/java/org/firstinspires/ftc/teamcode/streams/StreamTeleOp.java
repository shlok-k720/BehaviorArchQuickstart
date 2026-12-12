package org.firstinspires.ftc.teamcode.streams;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.cmd2.frp.Stream;
import com.rmsftc.cmd2.frp.Streams;
import com.rmsftc.cmd2.requirements.Subsystem;
import com.rmsftc.cmd2.trigger.Trigger;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * Stream-based TeleOp example (cmd2, new in v1.0.0).
 *
 * <p>Streams are values that update every loop, and actions built from
 * them. The drive is a stream that reads the sticks; the intake and score
 * actions are streams bound to buttons with triggers. Each action claims
 * its subsystem, so two actions never fight over the same mechanism.
 */
@TeleOp(name = "Streams: TeleOp", group = "BehaviorArchitectures")
public class StreamTeleOp extends ArchitecturalOpMode {

    private final Robot robot = new Robot();
    private final Subsystem drive = new Subsystem("drive") {};
    private final Subsystem intake = new Subsystem("intake") {};
    private final Subsystem claw = new Subsystem("claw") {};

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        robot.closeClaw();
    }

    @Override
    protected void build(ArchitectureManager manager) {
        // Default drive stream: runs every loop until interrupted.
        Stream<Boolean> driveStream = Streams.run(() -> robot.drive(
                -gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x))
                .requiring(drive);
        drive.setDefaultStream(driveStream);
        manager.scheduleStream(driveStream);

        // A held: intake on; released: intake off.
        new Trigger(() -> gamepad1.a)
                .whileTrue(Streams.startEnd(
                        () -> robot.setIntakePower(1.0),
                        () -> robot.setIntakePower(0)).requiring(intake));

        // B pressed: score sequence.
        new Trigger(() -> gamepad1.b)
                .onTrue(Streams.sequence(
                        Streams.runOnce(() -> robot.openClaw()),
                        Streams.waitMs(500),
                        Streams.runOnce(() -> robot.closeClaw())).requiring(claw));
    }

    @Override
    protected void onLoop() {
        telemetry.addData("Streams", "drive default; A = intake, B = score");
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
