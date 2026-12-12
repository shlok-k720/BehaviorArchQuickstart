package org.firstinspires.ftc.teamcode.actors;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.actors.core.Actors;
import com.rmsftc.actors.supervision.Supervisor;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * A supervisor owns named child actors (v1.0.1): route a message to one
 * child, broadcast to all, and stopped children restart automatically.
 */
@TeleOp(name = "Actors: Supervisor", group = "BehaviorArchitectures")
public class SupervisorTeleOp extends ArchitecturalOpMode {

    public abstract static class Msg {
        public static final class Run extends Msg {
            public final double power;
            public Run(double power) { this.power = power; }
        }
        public static final class StopAll extends Msg {}
    }

    private final Robot robot = new Robot();
    private Supervisor<Msg> supervisor;

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
    }

    @Override
    protected void build(ArchitectureManager manager) {
        supervisor = Supervisor.create("robot");
        supervisor.supervise("intake", b -> b
                .on(Msg.Run.class, (ctx, msg) -> robot.setIntakePower(msg.power))
                .on(Msg.StopAll.class, (ctx, msg) -> robot.setIntakePower(0)));
        supervisor.supervise("claw", b -> b
                .on(Msg.Run.class, (ctx, msg) -> robot.openClaw())
                .on(Msg.StopAll.class, (ctx, msg) -> robot.closeClaw()));
        Actors.spawn(supervisor);
    }

    @Override
    protected void onLoop() {
        if (gamepad1.a) supervisor.tell("intake", new Msg.Run(1.0));
        if (gamepad1.x) supervisor.tell("claw", new Msg.Run(1.0));
        if (gamepad1.b) supervisor.broadcast(new Msg.StopAll());
        telemetry.addData("children", supervisor.childNames());
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
