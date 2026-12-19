package org.firstinspires.ftc.teamcode.ftcutils;

import com.rmsftc.utils.logger.Logger;
import com.rmsftc.utils.telemetry.MultipleTelemetryLogger;
import com.rmsftc.utils.telemetry.StringTelemetryLogger;
import com.rmsftc.utils.telemetry.SystemTelemetryLogger;
import com.rmsftc.utils.telemetry.TelemetryLogger;

/** Example: see the class body and the README inventory. */
public class TelemetryLoggerExample {
    public void demo() {
        // TelemetryLogger = display lines for a human. Logger = log system.
        TelemetryLogger display = new MultipleTelemetryLogger(
                new SystemTelemetryLogger(), new StringTelemetryLogger());
        display.log("ready");
        Logger.info("Example", "recorded event, not a display line");
    }
}
