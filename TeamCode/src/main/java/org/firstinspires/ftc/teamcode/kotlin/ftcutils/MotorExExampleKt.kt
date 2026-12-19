package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.HardwareMap
import com.rmsftc.utils.control.LimiterConfig
import com.rmsftc.utils.ftc.hardware.toMotorEx

/** Example: see the class body and the README inventory. */
class MotorExExampleKt(hardwareMap: HardwareMap) {
    private val shooter = hardwareMap.get(DcMotorEx::class.java, "shooter")
        .toMotorEx(LimiterConfig { it.maxRate.set(3.0) })

    fun loop(dtSeconds: Double) {
        shooter.setPower(0.8)
        shooter.update(dtSeconds)
    }

    fun stop() = shooter.stopNow()
}
