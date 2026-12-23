// Start UtilDashboard once, when the Robot Controller app starts —
// not inside an OpMode.
//
// How it works: the FTC SDK looks for public static methods marked
// @OnCreateEventLoop and calls each one when it creates the event
// loop (app startup, before any OpMode is picked). The method must
// take (Context, FtcEventLoop); we do not need either here, but the
// signature has to match or the SDK will not call it.
//
// Starting here, once, is the point: the dashboard stays up between
// OpModes, so you can open http://<robot-ip>:20373/ in a browser on
// the same network, pick/init/start OpModes from the DriverStation
// page, and watch telemetry/config across runs. OpModes then just
// use UtilDashboard.getInstance() to add pages and publish values
// (see DashboardTeleOp) — they never create, start, or stop it.
//
// Keep only ONE startup class like this in your own project (this
// quickstart ships a Java and a Kotlin twin; the isRunning() guard
// below makes the second one a no-op, so whichever the SDK calls
// first wins).
//
// Safety: there is no password/auth on the dashboard, and anyone on
// the network can open it — including browser gamepad control.
// Check the current FTC game manual / event rules on wireless
// communication before running it at a competition. This is a
// pit/practice helper; to turn it off, delete or comment out this
// class (the safe default is off).
package org.firstinspires.ftc.teamcode.ftcutils;

import android.content.Context;

import com.qualcomm.ftccommon.FtcEventLoop;
import com.rmsftc.utils.ftc.dashboard.UtilDashboard;
import com.rmsftc.utils.ftc.telemetry.LogSinks;
import com.rmsftc.utils.logger.Logger;

import org.firstinspires.ftc.ftccommon.external.OnCreateEventLoop;

import java.io.File;

public class DashboardStartup {

    @OnCreateEventLoop
    public static void startDashboard(Context context,
                                      FtcEventLoop eventLoop) {
        // Already started (e.g. by the Kotlin twin in this
        // quickstart): leave the running dashboard alone.
        if (UtilDashboard.getInstance().isRunning()) {
            return;
        }

        // The Logcat panel streams the real Android logcat (all
        // tags); Logger events appear there because this sink
        // prints them to logcat (and in the session file the Log
        // Files page can download). Attach it once, here.
        Logger.attachLogger(LogSinks.logcat());

        UtilDashboard.create()
                .title("Chimera")
                .subtitle("Team 20373 — BIOBUZZ")
                // Home, DriverStation (panel grid, drag to
                // rearrange), and Log Files (downloads from this
                // directory).
                .logDirectory(new File("/sdcard/FIRST/logs"))
                .addDefaultPages()
                // Sample camera pages (opt-in, not defaults):
                // .addPage(new LimelightPage()) // 172.29.0.1:5800 proxy
                // .addPage(new OpenCvCameraPage().fps(15)
                //         .resolution(640, 480)) // pushFrame(jpeg)
                //         from your OpenCV pipeline
                // Page groups combine panels on one page with a
                // layout: Sequential (stack), Panel (masonry columns,
                // magnet drag + resize), Grid (uniform), Tab, Split
                // (divider), Accordion (collapsible). For example:
                // .addPage(new TabPageGroup("tuning", "Tuning",
                //         new TelemetryPage(), new GraphPage())
                //         .activeTab("graph"))
                // .addPage(new SplitPageGroup("watch", "Watch",
                //         new TelemetryPage(), new GraphPage())
                //         .ratio(0.4))
                // Lock every group's layout: .locked(true)
                // For a standalone Logger page instead:
                // .addPage(LogSinks.loggerPage(dir))
                .start();
    }
}
