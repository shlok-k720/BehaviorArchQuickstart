package org.firstinspires.ftc.teamcode.dataflow;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.dataflow.BooleanNode;
import com.rmsftc.dataflow.DoubleNode;
import com.rmsftc.dataflow.Nodes;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * Dataflow example (new in v1.0.0): values wired through math.
 *
 * <p>The left stick is smoothed with a low-pass filter, shaped with a
 * square curve for fine control, and deadbanded. The manager ticks
 * dataflow every loop; nodes only compute when read.
 */
@TeleOp(name = "Dataflow: TeleOp", group = "BehaviorArchitectures")
public class DataflowTeleOp extends ArchitecturalOpMode {

    private final Robot robot = new Robot();
    private DoubleNode forward;
    private DoubleNode turn;
    private BooleanNode intakeOn;

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        forward = Nodes.doubleSource(() -> -gamepad1.left_stick_y)
                .lowPass(0.4)
                .mapDouble(v -> Math.abs(v) < 0.05 ? 0 : v * Math.abs(v));
        turn = Nodes.doubleSource(() -> gamepad1.right_stick_x).lowPass(0.4);
        intakeOn = Nodes.booleanSource(() -> gamepad1.a).debounce(50);
    }

    @Override
    protected void build(ArchitectureManager manager) {
        // Nothing to schedule: the graph is read in onLoop().
    }

    @Override
    protected void onLoop() {
        robot.drive(forward.getAsDouble(), gamepad1.left_stick_x, turn.getAsDouble());
        robot.setIntakePower(intakeOn.getAsBoolean() ? 1.0 : 0);
        telemetry.addData("forward", forward.getAsDouble());
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
