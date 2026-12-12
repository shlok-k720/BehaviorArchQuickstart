package org.firstinspires.ftc.teamcode.actors;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.actors.core.Actor;
import com.rmsftc.actors.core.ActorRef;
import com.rmsftc.actors.core.Actors;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * Actor example (new in v1.0.0): the intake is an actor.
 *
 * <p>Nobody calls the intake directly. Buttons send it messages
 * ("run at this power", "stop"), and the actor handles them one at a
 * time, in order. The manager ticks actors every loop.
 */
@TeleOp(name = "Actors: TeleOp", group = "BehaviorArchitectures")
public class ActorTeleOp extends ArchitecturalOpMode {

    /** Every message the intake actor accepts, in one closed list. */
    public abstract static class IntakeMessage {
        private IntakeMessage() {}

        public static final class Run extends IntakeMessage {
            public final double power;
            public Run(double power) { this.power = power; }
        }

        public static final class Stop extends IntakeMessage {}
    }

    private final Robot robot = new Robot();
    private ActorRef<IntakeMessage> intake;
    private boolean wasA;

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        intake = Actors.spawn(new Actor<IntakeMessage>("intake") {
            @Override
            protected void receive(IntakeMessage message) {
                if (message instanceof IntakeMessage.Run) {
                    robot.setIntakePower(((IntakeMessage.Run) message).power);
                } else if (message instanceof IntakeMessage.Stop) {
                    robot.setIntakePower(0);
                }
            }
        });
    }

    @Override
    protected void build(ArchitectureManager manager) {
        // Actors are ticked by the manager; nothing to schedule.
    }

    @Override
    protected void onLoop() {
        robot.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        if (gamepad1.a && !wasA) intake.tell(new IntakeMessage.Run(1.0));
        if (!gamepad1.a && wasA) intake.tell(new IntakeMessage.Stop());
        wasA = gamepad1.a;
        telemetry.addData("Actors", "hold A = intake (via messages)");
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
