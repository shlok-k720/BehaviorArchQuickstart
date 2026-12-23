// UtilDashboard example: depends on FTCUtils' ftc module. Open
// http://<robot-ip>:20373/ in a browser on the same network.
//
// UtilDashboard serves the default pages (Home, DriverStation —
// independent masonry columns: OpModes over Graph, Config over
// Telemetry (fixed gap, not row-aligned), Logcat and Gamepads
// (live view + opt-in browser control — complete takeover,
// physical gamepads ignored while LIVE) full-width below —
// and Log Files) via addDefaultPages(). Panels drag between/within columns with magnet snap and
// resize by their edges (persisted per browser) unless locked
// with .locked(true) on the dashboard or group. The
// Log Files page lists/downloads the logDirectory.
//
// Lifecycle: this OpMode does NOT start the dashboard. DashboardStartup
// (same package) starts it once at app startup via @OnCreateEventLoop,
// and it stays up between OpModes — so you can init/start OpModes from
// the browser, and config edits survive across runs. Here we only use
// UtilDashboard.getInstance(): add our page, register a config value,
// publish telemetry/graphs. No create(), no start(), no stop().
// (If you delete DashboardStartup, getInstance() still returns a
// dashboard object, but nothing serves it — the page will not load.)
//
// Safety: no password/auth on the dashboard, and anyone on the network
// can open it — including browser gamepad control. Check the current
// FTC game manual / event rules on wireless communication before
// running it at a competition. Pit/practice helper; the safe default
// is off (delete/comment out DashboardStartup).
package org.firstinspires.ftc.teamcode.ftcutils;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.rmsftc.utils.ftc.dashboard.Json;
import com.rmsftc.utils.ftc.dashboard.Page;
import com.rmsftc.utils.ftc.dashboard.Request;
import com.rmsftc.utils.ftc.dashboard.Response;
import com.rmsftc.utils.ftc.dashboard.UtilDashboard;
import com.rmsftc.utils.logger.Logger;

@TeleOp(name = "Dashboard TeleOp", group = "Examples")
public class DashboardTeleOp extends LinearOpMode {

    // volatile: the Config panel writes this from a server thread while
    // the OpMode loop reads it.
    private volatile double targetRpm = 3200;

    // Cached in the loop for BatteryPage: page handlers run on server
    // threads and should not touch hardwareMap directly.
    private volatile double batteryVolts = 0;

    @Override
    public void runOpMode() {
        // The dashboard DashboardStartup started at app startup.
        // getInstance() reaches that same dashboard from any class.
        UtilDashboard dashboard = UtilDashboard.getInstance();

        // Add this OpMode's own page next to the defaults. addPage is
        // safe while the dashboard is running, and adding a page with
        // the same id ("battery") replaces the old one — so re-running
        // this OpMode swaps in a page wired to the new instance
        // instead of stacking duplicates. The page stays listed after
        // the OpMode stops, showing the last cached value.
        dashboard.addPage(new BatteryPage(this));
        telemetry.addData("Dashboard", dashboard.url());
        telemetry.update();

        // Editable in the Config panel while the OpMode runs (edits are
        // in memory only — copy tuned values back into code).
        // Re-registering the same group + name replaces the old entry,
        // so this is safe on every run. The annotation alternative for
        // static fields:
        //   @DashboardConfig(group = "Shooter", min = 0, max = 6000)
        //   public static volatile double targetRpm = 3200;
        //   dashboard.config().scan(Shooter.class);
        dashboard.config().registerDouble("Shooter", "targetRpm",
                () -> targetRpm, value -> targetRpm = value, 0, 6000);

        waitForStart();
        while (opModeIsActive()) {
            double voltage = hardwareMap.voltageSensor.iterator().next()
                    .getVoltage();
            batteryVolts = voltage;

            // Telemetry + Graph panels. update() publishes the
            // batch, same as FTC telemetry.
            dashboard.telemetry().addData("Battery", voltage);
            dashboard.telemetry().update();
            dashboard.graphs().add("batteryVolts", voltage);

            // Logcat panel (throttled so it does not flood).
            // DashboardStartup attached the logcat sink at startup.
            Logger.infoEvery("battery", 1000, "Battery",
                    voltage + " V");

            telemetry.addData("Battery", voltage);
            telemetry.update();
        }
        // No dashboard.stop() here: DashboardStartup owns the
        // dashboard's lifetime, and it stays up for the next OpMode.
    }

    /**
     * A minimal custom page: an id, a title, an HTML fragment that
     * polls {@code /api/page/<id>/data}, and {@code onApi} answering it.
     * {@code context()} gives access to the shared services
     * (opModes/telemetry/config/graphs), {@code broadcast} for
     * pushing to browsers, and {@code navigate} for switching pages.
     */
    static class BatteryPage extends Page {
        private final DashboardTeleOp opMode;

        BatteryPage(DashboardTeleOp opMode) {
            this.opMode = opMode;
        }

        @Override
        public String id() {
            return "battery";
        }

        @Override
        public String title() {
            return "Battery";
        }

        @Override
        public String description() {
            return "Battery voltage, live.";
        }

        @Override
        public String html() {
            return "<section><h1>Battery</h1>"
                    + "<p id=\"volts\">…</p>"
                    + "<script>setInterval(function(){"
                    + "fetch('/api/page/battery/data')"
                    + ".then(function(r){return r.json();})"
                    + ".then(function(d){"
                    + "document.getElementById('volts').textContent="
                    + "d.volts.toFixed(2)+' V';});},500);</script></section>";
        }

        @Override
        public Response onApi(Request request) {
            // subPath is the part after /api/page/battery (here
            // "/data"). Runs on a server thread: read the cached
            // value, not hardwareMap. Build JSON with Json.obj()
            // instead of string concatenation so values are escaped.
            if (!"/data".equals(request.subPath)) {
                return Response.notFound();
            }
            return Response.json(Json.obj()
                    .put("volts", opMode.batteryVolts)
                    .put("label", "battery")
                    .build());
        }

        @Override
        public void onMessage(String message) {
            // No client controls on this page.
        }
    }
}
