package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.rmsftc.utils.health.FaultSeverity
import com.rmsftc.utils.health.HealthSystem
import com.rmsftc.utils.health.healthSystem
import com.rmsftc.utils.health.ready

/**
 * Health: preflight checks, faults, and monitors (FTCUtils v0.4.0),
 * Kotlin.
 *
 * Same wiring as the Java `HealthExample`, in DSL form. This one
 * builds an isolated system with `healthSystem { ... }` so it can
 * coexist with the Java example's shared one; use
 * `sharedHealthSystem { ... }` when the `HealthPage` dashboard page
 * should show it. Wire once per process — registering the same
 * check/monitor name twice throws. Health detects; `PowerExampleKt`
 * is the acting half.
 */
class HealthExampleKt {
    // Stand-ins for hardware readings.
    var batteryVolts = 12.6
    var cameraConnected = true
    var shooterPower = 0.0
    var shooterRpm = 0.0

    val health: HealthSystem = healthSystem {
        fault("shooter-jam", FaultSeverity.CRITICAL, "shooter", "Ball stuck at the ramp")
        preflight {
            batteryVoltage { batteryVolts }
            booleanCheck("camera", failMessage = "not connected") { cameraConnected }
            optionalBooleanCheck("leds", failMessage = "not connected") { false }
        }
        monitors {
            batteryVoltage { batteryVolts }
            loopTime()
            stall("shooter-stall", minVelocity = 200.0,
                power = { shooterPower }, velocity = { shooterRpm })
        }
    }

    /** Call at OpMode init; show problems before the match starts. */
    fun init(): String {
        val report = health.runPreflight()
        return if (health.ready) "preflight: ready"
        else "preflight problems: ${report.problemLines()}"
    }

    /** Call every loop; monitors raise/clear faults on transitions. */
    fun loop(): String = health.tick()
}
