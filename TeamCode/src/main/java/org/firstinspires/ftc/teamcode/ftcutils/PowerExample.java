package org.firstinspires.ftc.teamcode.ftcutils;

import com.rmsftc.utils.power.CurrentPriority;
import com.rmsftc.utils.power.PowerSystem;

/**
 * Power: brownout derating, current budget, loop scheduling, and
 * Photon-style caching (FTCUtils v0.4.0, the {@code :power} module —
 * exported by the {@code :ftc} artifact), Java.
 *
 * <p>Health monitors; power <i>controls</i>. One {@link PowerSystem}
 * wires together:
 * <ul>
 *   <li><b>Brownout</b> — as voltage sags past warn/critical,
 *       {@code applyToPower}/{@code queueScaled} derate outputs
 *       instead of browning out the hub.</li>
 *   <li><b>Current budget</b> — consumers declare priority
 *       (critical drive, sheddable LEDs); when requests exceed the
 *       budget, low-priority consumers are shed first.</li>
 *   <li><b>Hardware scheduler + loop profiler</b> — reads/writes run
 *       on staggered periods with per-loop caps, and
 *       {@code measure(...)} times code sections.</li>
 *   <li><b>Caching</b> ({@code power.caching}) — queue writes all
 *       loop, flush once: latest value wins, unchanged values within
 *       tolerance never reach the bus (motor/CR-servo zero always
 *       writes; non-finite never does), refresh caps defer rather
 *       than drop, and flushing is parallel across hubs, ordered
 *       within one. {@code LynxBulkCache.install(hardwareMap, power)}
 *       (ftc module) sets hubs to MANUAL bulk caching for the read
 *       side; {@code restoreAuto()} undoes it.</li>
 * </ul>
 *
 * <p><b>Tune the defaults on your robot.</b> 11.5 V warn / 10.5 V
 * critical / 18 A budget are starting points, not recommendations.
 * Two caching warnings: {@code parallelize(..., servos)} must be
 * <b>off</b> with a REV Servo Hub / Servo Power Module (hence
 * {@code false} below), and acknowledgement-skipping Lynx writes are
 * deliberately <i>not</i> borrowed from PhotonCore — they need SDK
 * internals/reflection and USB hub-to-hub cabling, not RS485.
 *
 * <p>In a real OpMode the voltage supplier reads the hub voltage
 * sensor, scheduler bodies do the actual hardware reads/writes, and
 * the writers are {@code flMotor::setPower} etc. Dashboard pages:
 * {@code PowerPage} and {@code LoopSchedulerPage} (ftc module).
 */
public final class PowerExample {

    // Stand-ins for hardware state.
    public double batteryVolts = 13.0;
    public double drivePower;
    public double shooterPower;
    public double intakePower;
    private double encoderTicks;
    private double servoPosition;

    private final PowerSystem power = PowerSystem.builder()
            .voltageSupplier(() -> batteryVolts)
            .brownout(11.5, 10.5) // tune on your robot (see class doc)
            .reserveAmps(1.0)
            .consumer("drive", CurrentPriority.CRITICAL, 12.0)
            .consumerWithFloor("shooter", CurrentPriority.HIGH, 1.5)
            .consumer("intake", CurrentPriority.NORMAL)
            .consumer("leds", CurrentPriority.SHEDDABLE)
            .read("encoders", () -> encoderTicks++)
            .read("imu", 2, () -> { /* imu.update() */ })
            .read("color", 5, () -> { /* color.update() */ })
            .write("servos", 2, () -> servoPosition = 0.5)
            .maxTasksPerLoop(4)
            .loopBudgetMillis(20)
            .onBrownout(event -> System.out.println(event.line()))
            .motor("drive", "control", v -> drivePower = v)
            .servo("claw", "expansion", 0.002, 50, v -> servoPosition = v)
            .parallelize(true, false) // servos off: servo power module
            .bulkRead("control", "encoder", () -> encoderTicks)
            .build();

    /** Call every loop with the powers you want to write. */
    public String loop(double wantDrive, double wantShooter, double wantIntake) {
        // Bulk snapshot + voltage/brownout derate + due reads/writes
        // + loop timing, then the body, then queued writes flush.
        power.runLoop(() -> {
            power.measure("drive-math", () -> {
                // ... follower / PID math ...
            });
            power.requestPower("drive", wantDrive, 9.6)
                    .requestPower("shooter", wantShooter, 6.0)
                    .requestPower("intake", wantIntake, 4.0)
                    .request("leds", 0.5)
                    .allocate();
            shooterPower = power.applyToPower("shooter", wantShooter);
            intakePower = power.applyToPower("intake", wantIntake);
            // Queue instead of writing directly; unchanged/coalesced
            // values never reach the bus.
            power.queueScaled("drive", wantDrive).queue("claw", 0.5);
        });
        return power.summary()
                + " | writes suppressed: " + power.writes().getTotalSuppressed();
    }
}
