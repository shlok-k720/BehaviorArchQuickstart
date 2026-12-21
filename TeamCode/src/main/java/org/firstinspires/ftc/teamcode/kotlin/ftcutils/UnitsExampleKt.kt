package org.firstinspires.ftc.teamcode.kotlin.ftcutils

import com.rmsftc.utils.math.units.basic.AngleUnit
import com.rmsftc.utils.math.units.basic.PositionUnit
import com.rmsftc.utils.math.units.basic.TimeUnit
import com.rmsftc.utils.math.units.basic.VelocityUnit
import com.rmsftc.utils.math.units.basic.div
import com.rmsftc.utils.math.units.basic.times

/**
 * Typed units from Kotlin (FTCUtils v0.3.0): [AngleUnit.REVOLUTION],
 * actuator [PositionUnit]/[VelocityUnit], and compound units with
 * the `/` and `*` operators (angle / time = velocity).
 */
object UnitsExampleKt {

    fun demo(): String {
        val degrees = AngleUnit.REVOLUTION.of(1.0)
            .convertTo(AngleUnit.DEGREE).value // 360
        val ticks = PositionUnit.DEGREE.of(90.0)
            .convertTo(PositionUnit.ticks(560.0)).value // 140
        val ticksPerSecond = VelocityUnit.RPM.of(3000.0)
            .convertTo(VelocityUnit.ticksPerSecond(560.0)).value

        // Compound: 180 degrees in 2 s = 90 deg/s = 15 rev/min.
        val spin = AngleUnit.DEGREE.of(180.0)
            .dividedBy(TimeUnit.SECOND.of(2.0))
        val revPerMinute = spin
            .convertTo(AngleUnit.REVOLUTION / TimeUnit.MINUTE).value
        // Velocity * time = angle again.
        val angle = (AngleUnit.DEGREE / TimeUnit.SECOND).of(90.0) *
            TimeUnit.SECOND.of(2.0) // 180 degrees

        // Typed per/times on actuator units.
        val rpm = PositionUnit.REVOLUTION.per(TimeUnit.MINUTE)
        val revPerSecond = rpm.of(60.0)
            .convertTo(VelocityUnit.REVOLUTIONS_PER_SECOND).value // 1

        return "1 rev = $degrees deg; 90 deg = $ticks ticks; " +
            "3000 rpm = $ticksPerSecond ticks/s; spin = $revPerMinute " +
            "rev/min; angle = ${angle.value}; 60 rpm = $revPerSecond rev/s"
    }
}
