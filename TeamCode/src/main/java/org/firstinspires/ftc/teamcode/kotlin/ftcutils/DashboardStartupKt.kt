// Start UtilDashboard once, when the Robot Controller app starts —
// not inside an OpMode. Kotlin twin of ftcutils/DashboardStartup.java;
// see that file for the full explanation.
//
// The FTC SDK looks for public static methods marked
// @OnCreateEventLoop and calls each one at app startup, before any
// OpMode is picked. In Kotlin that means an `object` with a
// @JvmStatic method taking (Context, FtcEventLoop) — @JvmStatic is
// what makes it a real static method the SDK can find. We do not
// need either parameter here, but the signature has to match.
//
// The dashboard then stays up between OpModes at
// http://<robot-ip>:20373/; OpModes use UtilDashboard.getInstance()
// (see DashboardTeleOpKt) and never create, start, or stop it.
//
// Keep only ONE startup class like this in your own project (this
// quickstart ships a Java and a Kotlin twin; the isRunning() guard
// makes the second one a no-op).
//
// Safety: no password/auth on the dashboard, and anyone on the
// network can open it — including browser gamepad control. Check
// the current FTC game manual / event rules on wireless
// communication before running it at a competition. Pit/practice
// helper; to turn it off, delete or comment out this file (the
// safe default is off).
package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import android.content.Context
import com.qualcomm.ftccommon.FtcEventLoop
import com.rmsftc.utils.ftc.dashboard.UtilDashboard
import com.rmsftc.utils.ftc.telemetry.LogSinks
import com.rmsftc.utils.logger.Logger
import org.firstinspires.ftc.ftccommon.external.OnCreateEventLoop
import java.io.File

object DashboardStartupKt {

    @JvmStatic
    @OnCreateEventLoop
    fun startDashboard(context: Context, eventLoop: FtcEventLoop) {
        // Already started (e.g. by the Java twin in this
        // quickstart): leave the running dashboard alone.
        if (UtilDashboard.getInstance().isRunning) {
            return
        }

        // Logger events reach the Logcat panel (and the session
        // file the Log Files page can download) via this sink.
        // Attach it once, here.
        Logger.attachLogger(LogSinks.logcat())

        UtilDashboard.create()
            .title("Chimera")
            .subtitle("Team 20373 — BIOBUZZ")
            // Home, DriverStation (panel grid, drag to
            // rearrange), and Log Files (downloads from this
            // directory).
            .logDirectory(File("/sdcard/FIRST/logs"))
            .addDefaultPages()
            // Page groups combine panels on one page with a
            // layout: Sequential (stack), Panel (grid with
            // spans), Grid (uniform), Tab, Split (divider),
            // Accordion (collapsible). For example:
            // .addPage(TabPageGroup("tuning", "Tuning",
            //         TelemetryPage(), GraphPage())
            //         .activeTab("graph"))
            // .addPage(SplitPageGroup("watch", "Watch",
            //         TelemetryPage(), GraphPage())
            //         .ratio(0.4))
            // Lock every group's layout: .locked(true)
            .start()
    }
}
