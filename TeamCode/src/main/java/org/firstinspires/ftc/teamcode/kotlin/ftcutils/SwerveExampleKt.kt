package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.HardwareMap
import com.rmsftc.utils.control.MotorConfig
import com.rmsftc.utils.ftc.hardware.Actuator
import com.rmsftc.utils.ftc.hardware.Direction
import com.rmsftc.utils.ftc.hardware.drivetrain.SwerveDrive
import com.rmsftc.utils.ftc.hardware.drivetrain.SwerveModule
import com.rmsftc.utils.ftc.hardware.toMotorEx
import kotlin.math.PI

/**
 * Swerve drive from Kotlin (FTCUtils v0.3.0): four modules, each a
 * drive + steer [Actuator] (both
 * MotorEx here, steer in position mode). Hardware names:
 * `flDrive`/`flSteer`, `fr…`, `bl…`, `br…`. Calibrate
 * steer-units-per-radian and angle offsets on your robot.
 */
class SwerveExampleKt(hardwareMap: HardwareMap) {
    private val drive: SwerveDrive

    init {
        fun module(prefix: String): SwerveModule {
            val config = MotorConfig { it.ticksPerRev.set(STEER_TICKS_PER_REV) }
            val driveMotor = hardwareMap.get(DcMotorEx::class.java, prefix + "Drive")
                .toMotorEx(config.copy())
            val steerMotor = hardwareMap.get(DcMotorEx::class.java, prefix + "Steer")
                .toMotorEx(config.copy())
            steerMotor.setDirection(Direction.FORWARD)
            steerMotor.positionController.p.set(0.01)
            // Steer targets arrive in radians; convert to ticks.
            return SwerveModule(
                driveMotor, steerMotor,
                STEER_TICKS_PER_REV / (2.0 * PI), 0.0,
            )
        }
        drive = SwerveDrive(
            module("fl"), module("fr"), module("bl"), module("br"),
        )
        drive.setDeadband(0.05)
        drive.setOptimize(true)
        // Optional velocity mode (ticks/sec; needs velocity gains):
        // drive.setVelocityMode(true, 2800.0)
    }

    fun drive(forward: Double, strafe: Double, rotate: Double, dtSeconds: Double) {
        drive.drive(forward, strafe, rotate)
        drive.update(dtSeconds)
    }

    fun driveFieldCentric(
        forward: Double, strafe: Double, rotate: Double,
        headingRadians: Double, dtSeconds: Double,
    ) {
        drive.driveFieldCentric(forward, strafe, rotate, headingRadians)
        drive.update(dtSeconds)
    }

    fun lock(dtSeconds: Double) {
        drive.lock()
        drive.update(dtSeconds)
    }

    fun stop() = drive.stopNow()

    companion object {
        private const val STEER_TICKS_PER_REV = 560.0
    }
}
