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
// Lifecycle: this OpMode does NOT start the dashboard.
// DashboardStartupKt (same package) starts it once at app startup
// via @OnCreateEventLoop, and it stays up between OpModes — so you
// can init/start OpModes from the browser, and config edits survive
// across runs. Here we only use UtilDashboard.getInstance(): add our
// page, register a config value, publish telemetry/graphs. No
// create(), no start(), no stop(). (If you delete DashboardStartupKt,
// getInstance() still returns a dashboard object, but nothing serves
// it — the page will not load.)
//
// Safety: no password/auth on the dashboard, and anyone on the
// network can open it — including browser gamepad control. Check the
// current FTC game manual / event rules on wireless communication
// before running it at a competition. Pit/practice helper; the safe
// default is off (delete/comment out DashboardStartupKt).
package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.rmsftc.utils.ftc.dashboard.Json
import com.rmsftc.utils.ftc.dashboard.Page
import com.rmsftc.utils.ftc.dashboard.Request
import com.rmsftc.utils.ftc.dashboard.Response
import com.rmsftc.utils.ftc.dashboard.UtilDashboard
import com.rmsftc.utils.logger.Logger

@TeleOp(name = "Dashboard TeleOp (Kotlin)", group = "Examples")
class DashboardTeleOpKt : LinearOpMode() {

    // @Volatile: the Config panel writes this from a server thread
    // while the OpMode loop reads it.
    @Volatile private var targetRpm = 3200.0

    // Cached in the loop for BatteryPageKt: page handlers run on
    // server threads and should not touch hardwareMap directly.
    @Volatile var batteryVolts = 0.0

    override fun runOpMode() {
        // The dashboard DashboardStartupKt started at app startup.
        // getInstance() reaches that same dashboard from any class.
        val dashboard = UtilDashboard.getInstance()

        // Add this OpMode's own page next to the defaults. addPage is
        // safe while the dashboard is running, and adding a page with
        // the same id ("battery") replaces the old one — so re-running
        // this OpMode swaps in a page wired to the new instance
        // instead of stacking duplicates. The page stays listed after
        // the OpMode stops, showing the last cached value.
        dashboard.addPage(BatteryPageKt(this))
        telemetry.addData("Dashboard", dashboard.url())
        telemetry.update()

        // Editable in the Config panel while the OpMode runs (edits are
        // in memory only — copy tuned values back into code).
        // Re-registering the same group + name replaces the old entry,
        // so this is safe on every run. The annotation alternative
        // needs real Java fields: a companion object property needs
        // @JvmField, e.g.
        //   companion object {
        //       @JvmField @DashboardConfig(group = "Shooter", min = 0.0, max = 6000.0)
        //       @Volatile var targetRpm = 3200.0
        //   }
        //   dashboard.config().scan(DashboardTeleOpKt::class.java)
        dashboard.config().registerDouble("Shooter", "targetRpm",
            { targetRpm }, { value -> targetRpm = value }, 0.0, 6000.0)

        waitForStart()
        while (opModeIsActive()) {
            val voltage = hardwareMap.voltageSensor.iterator().next().voltage
            batteryVolts = voltage

            // Telemetry + Graph panels. update() publishes the
            // batch, same as FTC telemetry.
            dashboard.telemetry().addData("Battery", voltage)
            dashboard.telemetry().update()
            dashboard.graphs().add("batteryVolts", voltage)

            // Logcat panel (throttled so it does not flood).
            // DashboardStartupKt attached the logcat sink at startup.
            Logger.infoEvery("battery", 1000, "Battery", "$voltage V")

            telemetry.addData("Battery", voltage)
            telemetry.update()
        }
        // No dashboard.stop() here: DashboardStartupKt owns the
        // dashboard's lifetime, and it stays up for the next OpMode.
    }

    /**
     * A minimal custom page: an id, a title, an HTML fragment that
     * polls `/api/page/<id>/data`, and [onApi] answering it. `context()`
     * gives access to the shared services
     * (opModes/telemetry/config/graphs), `broadcast` for pushing to
     * browsers, and `navigate` for switching pages.
     */
    class BatteryPageKt(private val opMode: DashboardTeleOpKt) : Page() {

        override fun id(): String = "battery"

        override fun title(): String = "Battery"

        override fun description(): String = "Battery voltage, live."

        override fun html(): String =
            """
            <section><h1>Battery</h1>
            <p id="volts">…</p>
            <script>setInterval(function(){
            fetch('/api/page/battery/data')
            .then(function(r){return r.json();})
            .then(function(d){
            document.getElementById('volts').textContent =
            d.volts.toFixed(2)+' V';});},500);</script></section>
            """.trimIndent()

        override fun onApi(request: Request): Response {
            // subPath is the part after /api/page/battery (here
            // "/data"). Runs on a server thread: read the cached
            // value, not hardwareMap. Build JSON with Json.obj()
            // instead of string templates so values are escaped.
            if (request.subPath != "/data") return Response.notFound()
            return Response.json(
                Json.obj()
                    .put("volts", opMode.batteryVolts)
                    .put("label", "battery")
                    .build()
            )
        }

        override fun onMessage(message: String) {
            // No client controls on this page.
        }
    }
}
