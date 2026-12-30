package org.firstinspires.ftc.teamcode.kotlin.autopark

import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import com.pedropathing.paths.interpolator.Interpolator
import com.rmsftc.autopark.algorithms.AStarParkAlgorithm
import com.rmsftc.autopark.algorithms.DijkstraParkAlgorithm
import com.rmsftc.autopark.follow.IntakeBallPath
import com.rmsftc.autopark.follow.TargetRoutePlanner
import com.rmsftc.autopark.ftc.AutoPark
import com.rmsftc.autopark.ftc.BiobuzzPark
import com.rmsftc.autopark.ftc.FollowPedroPath
import com.rmsftc.autopark.ftc.IntakeBallPedroPath
import com.rmsftc.autopark.ftc.NoRouteException
import com.rmsftc.autopark.ftc.ParkPaths
import com.rmsftc.autopark.ftc.PoseConversions
import com.rmsftc.autopark.leave.algorithms.LeaveZoneAlgorithm
import com.rmsftc.autopark.sample.BiobuzzField
import com.rmsftc.autopark.util.RobotConfig
import java.util.function.Supplier

/**
 * The Pedro-facing facade (`com.rmsftc.autopark.ftc`), from Kotlin:
 * poses in, Pedro [Path]s out. It builds paths only — driving them
 * is your Follower's job (`follower.follow(path)`). Twin of
 * `autopark.PedroFacadeExample`.
 *
 * [AutoPark] is constructed with a localizer supplier (read once per
 * call by the no-start overloads), the three planners, the field
 * perimeter, obstacles, and robot config — or use
 * `AutoPark.biobuzz(...)` for the BIOBUZZ preset. The algorithm
 * fields are final; perimeter, obstacles, robot config, and
 * localizer are public and reassignable.
 *
 * Every method throws [NoRouteException] instead of returning an
 * empty path when there is nothing to drive (no route, already in
 * the zone, already clear of the walls). Catch it and skip the park.
 */
object PedroFacadeExampleKt {

    fun demo(): String {
        val config = RobotConfig()
        config.setBotWidth(17.0)
        config.setBotLength(17.0)

        // Stand-in for follower.getPose(): reassign to move.
        var current = Pose(30.0, 30.0, 0.0)

        val preset = AutoPark.biobuzz(Supplier { current }, config)
        val autoPark = AutoPark(
            Supplier { current },
            AStarParkAlgorithm(),
            LeaveZoneAlgorithm(),
            TargetRoutePlanner(),
            BiobuzzField.perimeter(),
            BiobuzzField.allObstacles(true),
            config
        )

        // Public fields: algorithms are final, the rest reassignable.
        val algorithms = "${preset.parkAlgorithm.javaClass.simpleName}/" +
            "${preset.leaveAlgorithm.javaClass.simpleName}/" +
            preset.followAlgorithm.javaClass.simpleName
        autoPark.fieldPerimeter = BiobuzzField.perimeter(3.0)
        autoPark.obstacles = BiobuzzField.obstacles()
        autoPark.robotConfig = config
        autoPark.localizer = Supplier { current }

        val parkSpot = Pose(24.0, 108.0, 0.0)
        val start = Pose(30.0, 30.0, 0.0)

        // Park: every overload, plus the pose-list forms.
        val park1 = autoPark.parkPath(parkSpot)
        val park2 = autoPark.parkPath(parkSpot, DijkstraParkAlgorithm())
        val park3 = autoPark.parkPath(start, parkSpot)
        val park4 = autoPark.parkPath(start, parkSpot, AStarParkAlgorithm())
        val parkPoses1 = autoPark.parkPoses(parkSpot)
        val parkPoses2 = autoPark.parkPoses(start, parkSpot, DijkstraParkAlgorithm())

        // Zone park into the red loading zone, innerVal 3.
        current = Pose(40.0, 108.0, 0.0)
        val red = BiobuzzField.redLoadingZone()
        val zoneTarget = autoPark.parkTarget(red, 3.0)
        val zoneTargetFrom = autoPark.parkTarget(current, red, 3.0)
        val zonePath = autoPark.parkPathToZone(red, 3.0)
        val zonePathDijkstra = autoPark.parkPathToZone(red, 3.0, DijkstraParkAlgorithm())

        // Leave: from near the west wall, current and explicit forms.
        current = Pose(11.0, 70.0, 0.0)
        val leave1 = autoPark.leavePath()
        val leave2 = autoPark.leavePath(current)
        val leavePoses1 = autoPark.leavePoses()
        val leavePoses2 = autoPark.leavePoses(current)

        // Route through targets; then visited / skipped / raw result.
        current = start
        val targets = listOf(
            Pose(30.0, 40.0, 0.0), Pose(30.0, 80.0, 0.0), Pose(55.0, 115.0, 0.0)
        )
        val route1 = autoPark.routePath(targets)
        val route2 = autoPark.routePath(start, targets)
        val result1 = autoPark.routeResult(targets)
        val result2 = autoPark.routeResult(start, targets)
        val visited = autoPark.lastVisitedTargets
        val unvisited = autoPark.lastUnvisitedTargets
        val lastRoute = autoPark.lastRoute

        // Intake: smooth Pedro path through ball poses.
        val intake1 = autoPark.intakePath(targets)
        val intake2 = autoPark.intakePath(targets, IntakeBallPath.Tunables())

        // BiobuzzPark: one-call statics, no AutoPark instance needed.
        val bioPark = BiobuzzPark.parkPath(config, start, parkSpot)
        val bioParkDijkstra =
            BiobuzzPark.parkPath(config, start, parkSpot, DijkstraParkAlgorithm())
        val bioLeave = BiobuzzPark.leavePath(config, Pose(11.0, 70.0, 0.0))

        // Converters. ParkPaths defaults to tangent heading; pass an
        // Interpolator to hold a heading instead.
        val converted = ParkPaths.toPedroPath(parkPoses1)
        val convertedConstant = ParkPaths.toPedroPath(parkPoses1, Interpolator.constant(0.0))
        val followConverted = FollowPedroPath.toPath(result1)
        val intakeConverted = IntakeBallPedroPath.toPedroPath(targets)
        val intakeConvertedTunables =
            IntakeBallPedroPath.toPedroPath(targets, IntakeBallPath.Tunables())

        // Pose <-> Waypoint conversion (headings radians both sides).
        val asWaypoint = PoseConversions.toWaypoint(start)
        val asPose = PoseConversions.toPedro(asWaypoint)
        val asPoses = PoseConversions.toPedro(result2.path)
        val asWaypoints = PoseConversions.toWaypoints(targets)

        // NoRouteException is the "nothing to drive" signal.
        val noRoute = try {
            throw NoRouteException("example: already parked")
        } catch (e: NoRouteException) {
            e.message
        }

        return "$algorithms, park paths ${lengths(park1, park2, park3, park4)} " +
            "poses ${parkPoses1.size}/${parkPoses2.size}, " +
            "zone target (${zoneTarget.x()},${zoneTarget.y()})/" +
            "(${zoneTargetFrom.x()},${zoneTargetFrom.y()}) " +
            "paths ${lengths(zonePath, zonePathDijkstra)}, " +
            "leave poses ${leavePoses1.size}/${leavePoses2.size} " +
            "paths ${lengths(leave1, leave2)}, " +
            "route visited ${visited.size} unvisited ${unvisited.size} " +
            "last ${lastRoute?.path?.size ?: -1}, " +
            "intake/bio/converted paths " +
            lengths(
                route1, route2, intake1, intake2, bioPark, bioParkDijkstra, bioLeave,
                converted, convertedConstant, followConverted,
                intakeConverted, intakeConvertedTunables
            ) +
            ", pose (${asPose.x()},${asPose.y()}) wp (${asWaypoint.x},${asWaypoint.y}) " +
            "lists ${asPoses.size}/${asWaypoints.size}, $noRoute"
    }

    /** Path end poses, so every built path is actually read. */
    private fun lengths(vararg paths: Path): String =
        paths.joinToString("/") { "(%.0f,%.0f)".format(it.endPose().x(), it.endPose().y()) }
}
