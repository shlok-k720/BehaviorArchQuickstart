package org.firstinspires.ftc.teamcode.actors;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.actors.core.ActorRef;
import com.rmsftc.actors.behavior.Behavior;
import com.rmsftc.actors.core.Actors;
import com.rmsftc.ftc.ArchitectureManager;
import com.rmsftc.ftc.ArchitecturalOpMode;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * Actors the short way (v1.0.1): a behavior table, no subclass.
 * The intake actor has two states — off and running — switched with
 * become/unbecome. Messages it can't handle yet are stashed.
 */
@TeleOp(name = "Actors: Behavior", group = "BehaviorArchitectures")
public class BehaviorTeleOp extends ArchitecturalOpMode {

    public abstract static class IntakeMsg {
        public static final class Start extends IntakeMsg {}
        public static final class Stop extends IntakeMsg {}
    }

    private final Robot robot = new Robot();
    private ActorRef<IntakeMsg> intake;

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
    }

    @Override
    protected void build(ArchitectureManager manager) {
        intake = Actors.spawn("intake", b -> b
                .on(IntakeMsg.Start.class, (ctx, msg) -> {
                    robot.setIntakePower(1.0);
                    ctx.becomeStacked(Behavior.<IntakeMsg>create()
                            .on(IntakeMsg.Stop.class, (c, m) -> {
                                robot.setIntakePower(0);
                                c.unbecome();
                            })
                            .otherwise((c, m) -> c.stash(m)));
                })
                .otherwise((ctx, msg) -> { /* already off */ }));
    }

    @Override
    protected void onLoop() {
        if (gamepad1.a) intake.tell(new IntakeMsg.Start());
        if (gamepad1.b) intake.tell(new IntakeMsg.Stop());
        telemetry.addData("intake", "A = start, B = stop");
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
