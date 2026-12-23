package org.firstinspires.ftc.teamcode.inspector;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.cmd1.cmd.Commands;
import com.rmsftc.ftc.ArchitecturalOpMode;
import com.rmsftc.ftc.inspect.InspectorPage;
import com.rmsftc.utils.ftc.dashboard.UtilDashboard;

import org.firstinspires.ftc.teamcode.robot.Robot;

/**
 * Live inspector (BehaviorArchitectures v1.4.0), Java.
 *
 * <p>The dashboard itself is started once at app startup by
 * {@code DashboardStartup} (ftcutils package, {@code @OnCreateEventLoop});
 * this OpMode only adds the read-only inspector page to that running
 * dashboard: open {@code http://<robot-ip>:20373/inspector} while this
 * OpMode runs. ({@link #enableDashboard()} is the one-call alternative
 * if you do not use a startup class — it creates and starts its own
 * dashboard from the OpMode instead.)
 * The page shows live snapshots of the shared cmd1/cmd2 schedulers,
 * actor system, and dataflow runtime, plus every machine/tree/agent
 * built through this OpMode — taking a snapshot never ticks,
 * schedules, or cancels anything, and non-GET API calls are refused
 * (405). It is a window, not a control panel.
 *
 * <p>Blackboard values are shown only for keys you register
 * ({@code watchBlackboard}); {@code watchValue} adds any custom
 * value, read fresh on every snapshot (keep it quick and
 * side-effect free). Register during {@code build()}, then only
 * snapshot. The same typed {@code inspector().snapshot()} API works
 * without the dashboard, for telemetry or tests.
 *
 * <p>There is no auth on the dashboard, and wireless rules at
 * competitions are strict — this is a pit/practice helper, and the
 * safe default is off (delete/comment out {@code DashboardStartup}).
 * Nothing to stop in {@code onStop()}: the startup class owns the
 * dashboard's lifetime, and the inspector page stays listed between
 * OpModes, showing the last snapshot until the next run replaces it.
 */
@TeleOp(name = "Inspector: TeleOp", group = "BehaviorArchitectures")
public class InspectorTeleOp extends ArchitecturalOpMode {

    private final Robot robot = new Robot();
    private volatile boolean intakeOn;

    @Override
    protected void onInit() {
        robot.init(hardwareMap);
        robot.closeClaw();
    }

    @Override
    protected void build() {
        // Something for the inspector to show: a default drive command
        // and an A-button intake, like CommandTeleOp.
        schedule(Commands.run(
                () -> robot.drive(-gamepad1.left_stick_y,
                        gamepad1.left_stick_x, gamepad1.right_stick_x),
                Robot.DRIVE));
        blackboard().set("intakeOn", false);

        // Watched keys/values only — unregistered blackboard keys
        // never appear on the page.
        inspector()
                .watchBlackboard("shared", blackboard(), "intakeOn")
                .watchValue("intakeOn (field)", () -> intakeOn);

        // Add the inspector page to the dashboard DashboardStartup
        // already started. addPage is safe while it runs, and the
        // page id ("inspector") replaces any previous run's page, so
        // it always shows this OpMode's inspector. No start/stop here.
        UtilDashboard.getInstance().addPage(new InspectorPage(inspector()));
    }

    @Override
    protected void onLoop() {
        intakeOn = gamepad1.a;
        robot.setIntakePower(intakeOn ? 1.0 : 0);
        blackboard().set("intakeOn", intakeOn);
        telemetry.addData("Inspector", "http://<robot-ip>:20373/inspector");
    }

    @Override
    public void onStop() {
        super.onStop();
        // No stopDashboard(): DashboardStartup owns the dashboard.
        robot.stopAll();
    }
}
