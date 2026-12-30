package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.Servo
import com.rmsftc.utils.control.LimiterConfig
import com.rmsftc.utils.ftc.hardware.Actuator
import com.rmsftc.utils.ftc.hardware.Direction
import com.rmsftc.utils.ftc.hardware.ServoEx
import com.rmsftc.utils.ftc.hardware.toServoEx
import com.rmsftc.utils.math.units.basic.PositionUnit
import com.rmsftc.utils.math.units.basic.VelocityUnit

/**
 * ServoEx from Kotlin (FTCUtils v0.3.0): standard + continuous servos
 * through the shared [Actuator] interface. Standard servo is
 * position-only (setPower/setVelocity throw); a continuous servo gets
 * closed-loop position/velocity once it has a position sensor.
 * Setters store a target; `update(dt)` once per loop moves it.
 * Hardware names: `claw` (Servo), `intakeServo` (CRServo).
 */
class ServoExExampleKt(hardwareMap: HardwareMap) {
    private val claw = hardwareMap.get(Servo::class.java, "claw")
        .toServoEx(LimiterConfig { it.maxRate.set(2.0) })
    private val intake: Actuator =
        hardwareMap.get(CRServo::class.java, "intakeServo").toServoEx()

    init {
        claw.setAngleRange(0.0, 270.0) // so degrees mean degrees
        claw.setDirection(Direction.FORWARD)
        // Replace the stand-in supplier with your encoder's position.
        (intake as ServoEx)
            .setPositionSensor({ 0.0 }, PositionUnit.ticks(560.0))
        intake.positionController.p.set(0.01)
    }

    fun openClaw(dtSeconds: Double) {
        claw.setPositionDegrees(90.0)
        // Equivalent: claw.setPosition(PositionUnit.DEGREE.of(90.0))
        claw.update(dtSeconds)
    }

    fun runIntake(dtSeconds: Double) {
        intake.setPower(1.0)
        intake.update(dtSeconds)
    }

    fun intakeTo(revolutions: Double, dtSeconds: Double): Boolean {
        intake.setPosition(PositionUnit.REVOLUTION.of(revolutions))
        intake.update(dtSeconds)
        return intake.atTarget(PositionUnit.DEGREE.of(10.0))
    }

    fun spinIntake(dtSeconds: Double) {
        intake.setVelocity(VelocityUnit.RPM.of(120.0))
        intake.update(dtSeconds)
    }

    fun stop() {
        claw.stopNow() // holds position, does not snap to 0
        intake.stopNow()
    }
}
