package org.firstinspires.ftc.teamcode.ftcutils;

import com.rmsftc.utils.math.units.CompoundUnit;
import com.rmsftc.utils.math.units.NumericalValue;
import com.rmsftc.utils.math.units.basic.AngleUnit;
import com.rmsftc.utils.math.units.basic.PositionUnit;
import com.rmsftc.utils.math.units.basic.TimeUnit;
import com.rmsftc.utils.math.units.basic.VelocityUnit;

/**
 * Typed units (FTCUtils v0.3.0): a number plus its unit, so
 * conversions are checked by type instead of by comment.
 *
 * <p>Three families: general units ({@link AngleUnit} — now including
 * {@code REVOLUTION} — distance, time), actuator position
 * ({@link PositionUnit}: revolutions/degrees/ticks/servo fraction),
 * and actuator velocity ({@link VelocityUnit}: RPM, ticks/sec, ...).
 * Units also divide/multiply into {@link CompoundUnit}s
 * (angle / time = velocity), and a position unit {@code per(...)} a
 * time unit is the matching velocity unit.
 */
public final class UnitsExample {

    private UnitsExample() {
    }

    public static String demo() {
        // One revolution, three ways.
        double degrees = AngleUnit.REVOLUTION.of(1.0)
                .convertTo(AngleUnit.DEGREE).getValue();        // 360
        double radians = AngleUnit.REVOLUTION.of(1.0)
                .convertTo(AngleUnit.RADIAN).getValue();        // 2*pi

        // Actuator units: 90 degrees of a 560-tick encoder is 140 ticks.
        double ticks = PositionUnit.DEGREE.of(90.0)
                .convertTo(PositionUnit.ticks(560.0)).getValue();
        // 3000 RPM of the same encoder, in ticks/sec.
        double ticksPerSecond = VelocityUnit.RPM.of(3000.0)
                .convertTo(VelocityUnit.ticksPerSecond(560.0)).getValue();

        // Compound units: 180 degrees in 2 seconds is 90 deg/s,
        // which is 15 rev/min.
        NumericalValue<CompoundUnit> spin = AngleUnit.DEGREE.of(180.0)
                .dividedBy(TimeUnit.SECOND.of(2.0));
        double revPerMinute = spin.convertTo(
                AngleUnit.REVOLUTION.divide(TimeUnit.MINUTE)).getValue();

        // Typed per/times: position per time is velocity, and back.
        VelocityUnit rpm = PositionUnit.REVOLUTION.per(TimeUnit.MINUTE);
        double revPerSecond = rpm.of(60.0)
                .convertTo(VelocityUnit.REVOLUTIONS_PER_SECOND).getValue(); // 1
        PositionUnit degreesAgain =
                VelocityUnit.DEGREES_PER_SECOND.times(TimeUnit.SECOND);
        double quarter = degreesAgain.of(90.0)
                .convertTo(PositionUnit.REVOLUTION).getValue(); // 0.25

        return String.format(
                "1 rev = %.0f deg = %.3f rad; 90 deg = %.0f ticks; "
                        + "3000 rpm = %.0f ticks/s; spin = %.0f rev/min; "
                        + "60 rpm = %.0f rev/s; 90 deg = %.2f rev",
                degrees, radians, ticks, ticksPerSecond, revPerMinute,
                revPerSecond, quarter);
    }
}
