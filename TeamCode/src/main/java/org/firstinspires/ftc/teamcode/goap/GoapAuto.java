package org.firstinspires.ftc.teamcode.goap;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.rmsftc.ftc.ArchitecturalOpMode;
import com.rmsftc.goap.agent.GoapAgent;
import com.rmsftc.goap.agent.GoapAgentImpl;
import com.rmsftc.goap.core.Fact;
import com.rmsftc.goap.core.GoapAction;
import com.rmsftc.goap.core.WorldState;

import org.firstinspires.ftc.teamcode.robot.Robot;

import java.util.Arrays;

/**
 * GOAP example (new in v1.0.0): the auto plans itself.
 *
 * <p>Instead of a fixed step list, each action says what it needs, what
 * it changes, and what it costs. The planner finds the cheapest sequence
 * that scores, and replans if the world changes. Here: collect (drive +
 * intake), then score (open claw) — the order is discovered, not written.
 */
@Autonomous(name = "GOAP: Auto", group = "BehaviorArchitectures")
public class GoapAuto extends ArchitecturalOpMode {

    static final Fact<Boolean> HAS_BALL = Fact.of(false);
    static final Fact<Integer> SCORED = Fact.of(0);

    private final Robot robot = new Robot();
    private boolean hasBall;
    private int scored;
    private long collectStartMs;

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        robot.closeClaw();
    }

    @Override
    protected void build() {
        GoapAction collect = GoapAction.named("collect")
                .requires(HAS_BALL, false)
                .effect(HAS_BALL, true)
                .cost(3)
                .perform(() -> {
                    collectStartMs = System.currentTimeMillis();
                    robot.setIntakePower(1.0);
                    robot.drive(0.5, 0, 0);
                })
                .doneWhen(() -> {
                    if (System.currentTimeMillis() - collectStartMs > 2000) {
                        robot.stopDrive();
                        robot.setIntakePower(0);
                        hasBall = true;
                        return true;
                    }
                    return false;
                })
                .build();

        GoapAction score = GoapAction.named("score")
                .requires(HAS_BALL, true)
                .effect(SCORED, 1)
                .cost(1)
                .perform(() -> {
                    robot.openClaw();
                    scored = 1;
                })
                .build();

        GoapAgent agent = new GoapAgentImpl(
                () -> WorldState.empty()
                        .with(HAS_BALL, hasBall)
                        .with(SCORED, scored),
                WorldState.empty().with(SCORED, 1),
                Arrays.asList(collect, score));
        agent(agent); // GoapAgent is the interface; GoapAgentImpl runs it
    }

    @Override
    protected void onLoop() {
        telemetry.addData("GOAP", "hasBall=%s scored=%d", hasBall, scored);
    }

    @Override
    protected void onStop() {
        robot.stopAll();
    }
}
