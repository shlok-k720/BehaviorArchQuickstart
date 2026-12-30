package org.firstinspires.ftc.teamcode.kotlin.autopark

import com.rmsftc.autopark.logging.AutoParkLogType
import com.rmsftc.autopark.sample.BiobuzzField
import com.rmsftc.autopark.util.Obstacle
import com.rmsftc.autopark.util.ParkZone
import com.rmsftc.autopark.util.PathResult
import com.rmsftc.autopark.util.RobotConfig
import com.rmsftc.autopark.util.SimplePathResult
import com.rmsftc.autopark.util.Waypoint
import com.rmsftc.utils.logger.Logger
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory

/**
 * The field/config/util types every planner is built from, from
 * Kotlin: [Waypoint], [RobotConfig], [Obstacle], [ParkZone],
 * [PathResult]/[SimplePathResult], the [BiobuzzField] preset, and
 * [AutoParkLogType] logging. Twin of `autopark.FieldConfigExample`.
 *
 * Three library types are deliberately not shown because you cannot
 * call them from TeamCode: `PathfinderSupport` and `FieldClamp` are
 * package-private helpers inside the core, and `FinalVar` (the
 * set-once value behind [RobotConfig]'s dimensions) is `internal`
 * in Kotlin, so only Java can reach its public bytecode.
 */
object FieldConfigExampleKt {

    fun demo(): String {
        // Waypoint: field inches + heading radians, immutable fields.
        val here = Waypoint(24.0, 36.0, Math.toRadians(90.0))
        val asArray = here.asArray()
        val asList = here.asList()

        // RobotConfig: 18x18 default, each dimension settable once.
        val config = RobotConfig()
        config.setBotWidth(17.0)
        config.setBotLength(16.0)

        // Obstacle: rect / circle / polygon factories, or wrap any
        // JTS Geometry yourself. geometry() hands the shape back.
        val rect = Obstacle.rect(43.75, 50.0, 49.75, 94.0)
        val circle = Obstacle.circle(70.75, 70.75, 6.0)
        val polygon = Obstacle.polygon(
            Coordinate(10.0, 10.0), Coordinate(20.0, 10.0), Coordinate(15.0, 20.0)
        )
        val raw = GeometryFactory().createPoint(Coordinate(1.0, 2.0)).buffer(3.0)
        val wrapped = Obstacle(raw)

        // ParkZone: a rectangle to park in. parkTarget is the centre
        // spot to aim for: innerVal inches of penetration past the
        // boundary (3 is the starting value), heading 0. It throws
        // IllegalStateException if the robot already overlaps the
        // zone. The 4-argument form takes an explicit field size.
        val red = BiobuzzField.redLoadingZone()
        val blue = BiobuzzField.blueLoadingZone()
        val custom = ParkZone(0.0, 96.0, 12.0, 120.0)
        val approach = Waypoint(40.0, 108.0, 0.0)
        val target = red.parkTarget(config, approach, 3.0)
        val targetExplicitField =
            red.parkTarget(config, approach, 3.0, ParkZone.FIELD_SIZE_INCHES)
        val alreadyIn = red.overlapsRobot(config, Waypoint(10.0, 108.0, 0.0))

        // PathResult is the common result interface; SimplePathResult
        // is the plain list-backed implementation (of / empty).
        val route: PathResult = SimplePathResult.of(listOf(here, target))
        val direct = SimplePathResult(route.getPath())
        val none = SimplePathResult.empty()

        // BiobuzzField preset. allObstacles(true) adds the alliance
        // midline for autonomous; (false) leaves it out for teleop.
        val fieldObstacles = BiobuzzField.obstacles()
        val midline = BiobuzzField.midline()
        val autoCount = BiobuzzField.allObstacles(true).size
        val teleopCount = BiobuzzField.allObstacles(false).size

        // Logging: quiet by default. Opt in to the AUTOPARK type to
        // see planner warnings (no route, already in zone, ...).
        Logger.enableType(AutoParkLogType.AUTOPARK)
        val type = AutoParkLogType.valueOf("AUTOPARK")

        return "wp $here arr=${asArray[0]} list=${asList[1]} heading=${here.heading}, " +
            "robot ${config.botWidth}x${config.botLength}, " +
            "obstacles rect/circle/poly/wrapped areas ${rect.geometry().area}/" +
            "${circle.geometry().area}/${polygon.geometry().area}/${wrapped.geometry().area}, " +
            "red x ${red.minX}-${red.maxX} y ${red.minY}-${red.maxY} " +
            "centroid (${red.centroidX()},${red.centroidY()}), " +
            "blue centroid (${blue.centroidX()},${blue.centroidY()}), custom minX=${custom.minX}, " +
            "target (${target.x},${target.y}) explicit " +
            "(${targetExplicitField.x},${targetExplicitField.y}) alreadyIn=$alreadyIn, " +
            "route ${route.getPath().size} direct ${direct.path.size} empty ${none.path.size}, " +
            "field ${BiobuzzField.FIELD_SIZE_INCHES} midline ${BiobuzzField.MIDLINE_X_INCHES} " +
            "obstacles ${fieldObstacles.size}+${midline.geometry().geometryType} " +
            "auto/teleop $autoCount/$teleopCount, " +
            "log ${type.name} label=${type.label()} types=${AutoParkLogType.values().size}"
    }
}
