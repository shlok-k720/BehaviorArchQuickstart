package org.firstinspires.ftc.teamcode.ftcutils;

import com.rmsftc.utils.ftc.daemons.Clock;
import com.rmsftc.utils.ftc.daemons.Daemons;

/** Example: see the class body and the README inventory. */
public class DaemonsExample {
    private volatile long lastChangeTick = -1;

    public void init() {
        // Bookkeeping only: record when something changed. Never hardware.
        Daemons.register("change-watcher", ctx -> {
            if (ctx.getTickIndex() % 200 == 0) {
                lastChangeTick = ctx.getTickIndex();
            }
        });
        Daemons.start(); // 5 ms; Clock ticks first
    }

    public void loop() {
        double now = Clock.getInstance().nowSeconds();
        // NOTE: Clock dt is the daemon tick interval (~0.005), not loop dt.
        double daemonDt = Clock.getInstance().dtSeconds();
        if (Clock.getInstance().isStale()) {
            // daemons stopped or never started; snapshot is old
        }
    }

    public void stop() {
        Daemons.stop(); // also force-stopped on PostStop/Destroy
    }
}
