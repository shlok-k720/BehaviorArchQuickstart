package org.firstinspires.ftc.teamcode.ftcutils;

import com.rmsftc.utils.health.FaultSeverity;
import com.rmsftc.utils.health.HealthSystem;
import com.rmsftc.utils.health.PreflightReport;

/**
 * Health: preflight checks, faults, and monitors (FTCUtils v0.4.0,
 * the {@code :health} module — exported by the {@code :ftc} artifact,
 * so no extra dependency), Java.
 *
 * <p>Three pieces wired through one {@link HealthSystem}:
 * <ul>
 *   <li><b>Preflight</b> — checks you run at init and show before the
 *       match (battery, camera connected, …). Optional checks warn
 *       instead of blocking readiness.</li>
 *   <li><b>Faults</b> — a registry of named problems
 *       ({@code registerFault}) that monitors raise/clear on
 *       transitions; faults mirror into the Logger.</li>
 *   <li><b>Monitors</b> — loop-time, stall, stale, and battery
 *       watchers evaluated every {@code tick()}.</li>
 * </ul>
 * Health <i>detects</i>; it does not act. Pair it with
 * {@code PowerExample} for the acting half (brownout derating and
 * current-budget shedding). The dashboard page is
 * {@code new HealthPage()} (ftc module), showing this same shared
 * system. Wire it once per process — registering the same
 * check/monitor name twice throws. In a real OpMode the suppliers
 * read the voltage sensor, the camera, and the shooter; here they
 * read stand-in fields.
 */
public final class HealthExample {

    // Stand-ins for hardware readings.
    public double batteryVolts = 12.6;
    public boolean cameraConnected = true;
    public double shooterPower;
    public double shooterRpm;

    private final HealthSystem health = HealthSystem.shared()
            .registerFault("shooter-jam", FaultSeverity.CRITICAL,
                    "shooter", "Ball stuck at the ramp")
            .batteryCheck(() -> batteryVolts)
            .booleanCheck("camera", () -> cameraConnected, "not connected")
            .optionalBooleanCheck("leds", () -> false, "not connected")
            .batteryMonitor(() -> batteryVolts)
            .loopMonitor()
            .stallMonitor("shooter-stall",
                    () -> shooterPower, () -> shooterRpm, 200);

    /** Call at OpMode init; show problems before the match starts. */
    public String init() {
        PreflightReport report = health.runPreflight();
        return report.isReady()
                ? "preflight: ready"
                : "preflight problems: " + report.problemLines();
    }

    /** Call every loop; monitors raise/clear faults on transitions. */
    public String loop() {
        return health.tick();
    }
}
