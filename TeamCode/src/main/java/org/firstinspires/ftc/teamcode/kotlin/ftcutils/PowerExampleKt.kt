package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.rmsftc.utils.power.measured
import com.rmsftc.utils.power.powerSystem

/**
 * Power: brownout derating, current budget, loop scheduling, and
 * Photon-style caching (FTCUtils v0.4.0), Kotlin.
 *
 * Same wiring as the Java `PowerExample`, in DSL form: tuning as
 * properties, registrations at top level. Writes queue all loop and
 * flush once (`runLoop` does it); unchanged/coalesced values never
 * reach the bus. `LynxBulkCache.install(hardwareMap, power)` (ftc
 * module) sets hubs to manual bulk caching for reads.
 *
 * Tune the defaults on your robot: 11.5 V warn / 10.5 V critical /
 * 18 A budget are starting points, not recommendations.
 * `parallelize(servos = ...)` must be off with a REV Servo Hub /
 * Servo Power Module, and acknowledgement-skipping Lynx writes are
 * deliberately not borrowed from PhotonCore (SDK internals +
 * USB hub-to-hub cabling, not RS485).
 */
class PowerExampleKt {

    // Stand-ins for hardware state.
    var batteryVolts = 13.0
    var drivePower = 0.0
    var shooterPower = 0.0
    var intakePower = 0.0
    private var encoderTicks = 0.0
    private var servoPosition = 0.0

    private val power = powerSystem {
        voltage { batteryVolts }
        brownout(11.5, 10.5) // tune on your robot (see class doc)
        reserveAmps = 1.0
        loopBudgetMillis = 20.0
        maxTasksPerLoop = 4
        critical("drive", maxAmps = 12.0)
        high("shooter", minAmps = 1.5)
        consumer("intake")
        sheddable("leds")
        read("encoders") { encoderTicks++ }
        read("imu", every = 2) { /* imu.update() */ }
        read("color", every = 5) { /* color.update() */ }
        write("servos", every = 2) { servoPosition = 0.5 }
        onBrownout { println(it.line()) }
        motor("drive", hub = "control") { drivePower = it }
        servo("claw", hub = "expansion", tolerance = 0.002,
            maxRefreshHz = 50.0) { servoPosition = it }
        parallelize(servos = false) // servo power module
        bulkRead("control", "encoder") { encoderTicks }
    }

    /** Call every loop with the powers you want to write. */
    fun loop(wantDrive: Double, wantShooter: Double, wantIntake: Double): String {
        // Bulk snapshot + voltage/brownout derate + due reads/writes
        // + loop timing, then the body, then queued writes flush.
        power.runLoop {
            power.measured("drive-math") {
                // ... follower / PID math ...
            }
            power.requestPower("drive", wantDrive, 9.6)
                .requestPower("shooter", wantShooter, 6.0)
                .requestPower("intake", wantIntake, 4.0)
                .request("leds", 0.5)
                .allocate()
            shooterPower = power.applyToPower("shooter", wantShooter)
            intakePower = power.applyToPower("intake", wantIntake)
            // Queue instead of writing directly.
            power.queueScaled("drive", wantDrive).queue("claw", 0.5)
        }
        return power.summary() +
            " | writes suppressed: ${power.writes().totalSuppressed}"
    }
}
