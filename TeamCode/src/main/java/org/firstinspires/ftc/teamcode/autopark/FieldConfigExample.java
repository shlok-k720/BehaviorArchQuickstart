package org.firstinspires.ftc.teamcode.autopark;

import com.rmsftc.autopark.logging.AutoParkLogType;
import com.rmsftc.autopark.sample.BiobuzzField;
import com.rmsftc.autopark.util.FinalVar;
import com.rmsftc.autopark.util.Obstacle;
import com.rmsftc.autopark.util.ParkZone;
import com.rmsftc.autopark.util.PathResult;
import com.rmsftc.autopark.util.RobotConfig;
import com.rmsftc.autopark.util.SimplePathResult;
import com.rmsftc.autopark.util.Waypoint;
import com.rmsftc.utils.logger.Logger;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;

import java.util.Arrays;
import java.util.List;

/**
 * The field/config/util types every planner above is built from:
 * {@link Waypoint}, {@link RobotConfig}, {@link Obstacle},
 * {@link ParkZone}, {@link PathResult}/{@link SimplePathResult}, the
 * {@link BiobuzzField} preset, and {@link AutoParkLogType} logging.
 *
 * <p>Two library types are deliberately not shown because you cannot
 * call them from TeamCode: {@code PathfinderSupport} and
 * {@code FieldClamp} are package-private helpers inside the core.
 * {@link FinalVar} is internal in Kotlin (see the Kotlin twin) but
 * public bytecode, so Java can use it: a value that can be set once —
 * it is what makes {@code RobotConfig}'s dimensions set-once.
 */
public final class FieldConfigExample {

    private FieldConfigExample() {
    }

    public static String demo() {
        // Waypoint: field inches + heading radians, immutable fields.
        Waypoint here = new Waypoint(24.0, 36.0, Math.toRadians(90));
        double[] asArray = here.asArray();
        List<Double> asList = here.asList();

        // RobotConfig: 18x18 default, each dimension settable once.
        RobotConfig config = new RobotConfig();
        config.setBotWidth(17.0);
        config.setBotLength(16.0);

        // FinalVar: set-once value (a second set throws).
        FinalVar clearance = new FinalVar(2.0);
        clearance.set(3.0);

        // Obstacle: rect / circle / polygon factories, or wrap any
        // JTS Geometry yourself. geometry() hands the shape back.
        Obstacle rect = Obstacle.rect(43.75, 50.0, 49.75, 94.0);
        Obstacle circle = Obstacle.circle(70.75, 70.75, 6.0);
        Obstacle polygon = Obstacle.polygon(
                new Coordinate(10, 10), new Coordinate(20, 10), new Coordinate(15, 20));
        Geometry raw = new GeometryFactory().createPoint(new Coordinate(1, 2)).buffer(3.0);
        Obstacle wrapped = new Obstacle(raw);

        // ParkZone: a rectangle to park in. parkTarget is the centre
        // spot to aim for: innerVal inches of penetration past the
        // boundary (3 is the starting value), heading 0. It throws
        // IllegalStateException if the robot already overlaps the
        // zone — no park path is required then. The 4-argument form
        // takes an explicit field size for the wall clamp.
        ParkZone red = BiobuzzField.redLoadingZone();
        ParkZone blue = BiobuzzField.blueLoadingZone();
        ParkZone custom = new ParkZone(0.0, 96.0, 12.0, 120.0);
        Waypoint approach = new Waypoint(40.0, 108.0, 0.0);
        Waypoint target = red.parkTarget(config, approach, 3.0);
        Waypoint targetExplicitField = red.parkTarget(config, approach, 3.0, ParkZone.FIELD_SIZE_INCHES);
        boolean alreadyIn = red.overlapsRobot(config, new Waypoint(10.0, 108.0, 0.0));

        // PathResult is the common result interface; SimplePathResult
        // is the plain list-backed implementation (of / empty).
        PathResult route = SimplePathResult.of(Arrays.asList(here, target));
        SimplePathResult direct = new SimplePathResult(route.getPath());
        SimplePathResult none = SimplePathResult.empty();

        // BiobuzzField preset: sizes, perimeter, obstacles, zones.
        // allObstacles(true) adds the alliance midline for autonomous;
        // allObstacles(false) leaves it out for teleop.
        Obstacle[] fieldObstacles = BiobuzzField.obstacles();
        Obstacle midline = BiobuzzField.midline();
        int autoCount = BiobuzzField.allObstacles(true).length;
        int teleopCount = BiobuzzField.allObstacles(false).length;

        // Logging: quiet by default. Opt in to the AUTOPARK type to
        // see planner warnings (no route, already in zone, ...).
        Logger.enableType(AutoParkLogType.AUTOPARK);
        AutoParkLogType type = AutoParkLogType.valueOf("AUTOPARK");

        return String.format(
                "wp %s arr=%.0f list=%.0f heading=%.2f, robot %.0fx%.0f, clearance=%.0f, "
                        + "obstacles rect/circle/poly/wrapped areas %.0f/%.0f/%.0f/%.0f, "
                        + "red x %.0f-%.0f y %.0f-%.0f centroid (%.0f,%.0f), blue centroid (%.0f,%.0f), "
                        + "custom minX=%.0f, target (%.1f,%.1f) explicit (%.1f,%.1f) alreadyIn=%s, "
                        + "route %d direct %d empty %d, field %.1f midline %.2f obstacles %d+%s "
                        + "auto/teleop %d/%d, log %s label=%s types=%d",
                here.toString(), asArray[0], asList.get(1), here.heading,
                config.getBotWidth(), config.getBotLength(), clearance.getValue(),
                rect.geometry().getArea(), circle.geometry().getArea(),
                polygon.geometry().getArea(), wrapped.geometry().getArea(),
                red.minX, red.maxX, red.minY, red.maxY, red.centroidX(), red.centroidY(),
                blue.centroidX(), blue.centroidY(), custom.minX,
                target.x, target.y, targetExplicitField.x, targetExplicitField.y, alreadyIn,
                route.getPath().size(), direct.getPath().size(), none.getPath().size(),
                BiobuzzField.FIELD_SIZE_INCHES, BiobuzzField.MIDLINE_X_INCHES,
                fieldObstacles.length, midline.geometry().getGeometryType(),
                autoCount, teleopCount,
                type.name(), type.label(), AutoParkLogType.values().length);
    }
}
