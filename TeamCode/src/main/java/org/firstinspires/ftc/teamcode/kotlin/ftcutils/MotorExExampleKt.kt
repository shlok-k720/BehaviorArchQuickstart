package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.HardwareMap
import com.rmsftc.utils.control.LimiterConfig
import com.rmsftc.utils.control.MotorConfig
import com.rmsftc.utils.control.VelocityController
import com.rmsftc.utils.ftc.hardware.Actuator
import com.rmsftc.utils.ftc.hardware.Direction
import com.rmsftc.utils.ftc.hardware.toMotorEx
import com.rmsftc.utils.math.units.basic.PositionUnit
import com.rmsftc.utils.math.units.basic.VelocityUnit

/**
 * MotorEx from Kotlin (FTCUtils v0.3.0): velocity + position modes
 * through the shared [Actuator] interface. [MotorConfig] is shareable
 * motor facts (ticks/rev, max velocity); [VelocityController] is this
 * motor's own gains (PID + kS/kV/kA) — there is no VelocityConfig.
 * Setters store a target; `update(dt)` once per loop moves it.
 */
class MotorExExampleKt(hardwareMap: HardwareMap) {
    private val shooterMotor = hardwareMap.get(DcMotorEx::class.java, "shooter")
        .toMotorEx(
            LimiterConfig { it.maxRate.set(3.0) },
            MotorConfig {
                it.ticksPerRev.set(560.0)
                it.maxVelocity.set(2800.0)
            },
            VelocityController {
                it.p.set(0.001)
                it.kS.set(0.05)
                it.kV.set(1.0 / 2800.0)
            },
        )
    // Held as Actuator: mechanism code does not care motor vs servo.
    private val shooter: Actuator = shooterMotor
    private val lift = hardwareMap.get(DcMotorEx::class.java, "lift")
        .toMotorEx(MotorConfig { it.ticksPerRev.set(560.0) })

    init {
        shooter.setDirection(Direction.FORWARD)
        lift.setDirection(Direction.REVERSE)
        lift.positionController.p.set(0.01)
        // Constant kG holds an elevator against gravity;
        // setGravityArm(...) is the pivoting-arm form.
        lift.positionController.setGravityConstant(0.12)
        lift.setPositionLimits(0.0, 2240.0) // ticks; targets clamp here
    }

    /** Velocity mode with typed units (converted to ticks/sec). */
    fun spinUp(dtSeconds: Double) {
        shooter.setVelocity(VelocityUnit.RPM.of(3000.0))
        shooter.update(dtSeconds)
    }

    /** RPM shorthand + readback. */
    fun shooterRpm(dtSeconds: Double): Double {
        shooterMotor.setVelocityRpm(3000.0)
        shooterMotor.update(dtSeconds)
        return shooterMotor.velocityRpm
    }

    /** Position mode: lift to 2 revolutions (clamped to the limits). */
    fun liftToTop(dtSeconds: Double): Boolean {
        lift.setPosition(PositionUnit.REVOLUTION.of(2.0))
        lift.update(dtSeconds)
        return lift.atTarget(PositionUnit.DEGREE.of(5.0))
    }

    fun loop(dtSeconds: Double) {
        shooter.setPower(0.8)
        shooter.update(dtSeconds)
    }

    fun stop() {
        shooter.stopNow()
        lift.stopNow()
    }
}
