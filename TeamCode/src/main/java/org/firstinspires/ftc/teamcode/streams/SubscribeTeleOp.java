package org.firstinspires.ftc.teamcode.streams;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.cmd2.frp.Stream;
import com.rmsftc.cmd2.frp.Streams;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * subscribe(command) (v1.0.1): every time the stream's value changes,
 * schedule the command. Here: claw opens/closes when the trigger
 * crosses halfway, without polling in onLoop.
 */
@TeleOp(name = "Streams: Subscribe", group = "BehaviorArchitectures")
public class SubscribeTeleOp extends ArchitecturalOpMode {

    private final Robot robot = new Robot();

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        robot.closeClaw();
    }

    @Override
    protected void build(ArchitectureManager manager) {
        Stream<Boolean> triggerPressed = Streams
                .source(() -> gamepad1.right_trigger > 0.5);
        triggerPressed.subscribe(() -> Streams.runOnce(() -> {
            if (gamepad1.right_trigger > 0.5) robot.openClaw();
            else robot.closeClaw();
        }));
        manager.scheduleStream(triggerPressed);
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
