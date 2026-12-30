package org.firstinspires.ftc.teamcode.autopark;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.rmsftc.autopark.algorithms.AStarParkAlgorithm;
import com.rmsftc.autopark.algorithms.DijkstraParkAlgorithm;
import com.rmsftc.autopark.follow.FollowResult;
import com.rmsftc.autopark.follow.IntakeBallPath;
import com.rmsftc.autopark.follow.TargetRoutePlanner;
import com.rmsftc.autopark.ftc.AutoPark;
import com.rmsftc.autopark.ftc.BiobuzzPark;
import com.rmsftc.autopark.ftc.FollowPedroPath;
import com.rmsftc.autopark.ftc.IntakeBallPedroPath;
import com.rmsftc.autopark.ftc.NoRouteException;
import com.rmsftc.autopark.ftc.ParkPaths;
import com.rmsftc.autopark.ftc.PoseConversions;
import com.rmsftc.autopark.leave.algorithms.LeaveZoneAlgorithm;
import com.rmsftc.autopark.sample.BiobuzzField;
import com.rmsftc.autopark.util.ParkZone;
import com.rmsftc.autopark.util.RobotConfig;
import com.rmsftc.autopark.util.Waypoint;

import java.util.Arrays;
import java.util.List;

/**
 * The Pedro-facing facade ({@code com.rmsftc.autopark.ftc}): poses in,
 * Pedro {@link Path}s out. It builds paths only — driving them is
 * your Follower's job ({@code follower.follow(path)}).
 *
 * <p>{@link AutoPark} is constructed with a localizer supplier (read
 * once per call by the no-start overloads), the three planners, the
 * field perimeter, obstacles, and robot config — or use
 * {@code AutoPark.biobuzz(...)} for the BIOBUZZ preset (A* park,
 * leave-zone leave, target-route follow, hive/flower obstacles; no
 * midline). The algorithm fields are final; perimeter, obstacles,
 * robot config, and localizer are public and reassignable.
 *
 * <p>Every method throws {@link NoRouteException} instead of
 * returning an empty path when there is nothing to drive (no route,
 * already in the zone, already clear of the walls). Catch it and
 * skip the park — that is the normal "already there" signal.
 */
public final class PedroFacadeExample {

    private PedroFacadeExample() {
    }

    public static String demo() {
        RobotConfig config = new RobotConfig();
        config.setBotWidth(17.0);
        config.setBotLength(17.0);

        // Stand-in for follower.getPose(): swap current[0] to move.
        Pose[] current = {new Pose(30.0, 30.0, 0.0)};

        AutoPark preset = AutoPark.biobuzz(() -> current[0], config);
        AutoPark autoPark = new AutoPark(
                () -> current[0],
                new AStarParkAlgorithm(),
                new LeaveZoneAlgorithm(),
                new TargetRoutePlanner(),
                BiobuzzField.perimeter(),
                BiobuzzField.allObstacles(true),
                config);

        // Public fields: algorithms are final, the rest reassignable.
        String algorithms = preset.parkAlgorithm.getClass().getSimpleName() + "/"
                + preset.leaveAlgorithm.getClass().getSimpleName() + "/"
                + preset.followAlgorithm.getClass().getSimpleName();
        autoPark.fieldPerimeter = BiobuzzField.perimeter(3.0);
        autoPark.obstacles = BiobuzzField.obstacles();
        autoPark.robotConfig = config;
        autoPark.localizer = () -> current[0];

        Pose parkSpot = new Pose(24.0, 108.0, 0.0);
        Pose start = new Pose(30.0, 30.0, 0.0);

        // Park: every overload (current/explicit start, default/given
        // algorithm), plus the pose-list forms for inspecting first.
        Path park1 = autoPark.parkPath(parkSpot);
        Path park2 = autoPark.parkPath(parkSpot, new DijkstraParkAlgorithm());
        Path park3 = autoPark.parkPath(start, parkSpot);
        Path park4 = autoPark.parkPath(start, parkSpot, new AStarParkAlgorithm());
        List<Pose> parkPoses1 = autoPark.parkPoses(parkSpot);
        List<Pose> parkPoses2 = autoPark.parkPoses(start, parkSpot, new DijkstraParkAlgorithm());

        // Zone park: target pose into the red loading zone, then a
        // path to it. innerVal 3 = 3 in of penetration past the edge.
        current[0] = new Pose(40.0, 108.0, 0.0);
        ParkZone red = BiobuzzField.redLoadingZone();
        Pose zoneTarget = autoPark.parkTarget(red, 3.0);
        Pose zoneTargetFrom = autoPark.parkTarget(current[0], red, 3.0);
        Path zonePath = autoPark.parkPathToZone(red, 3.0);
        Path zonePathDijkstra = autoPark.parkPathToZone(red, 3.0, new DijkstraParkAlgorithm());

        // Leave: from near the west wall, current and explicit forms.
        current[0] = new Pose(11.0, 70.0, 0.0);
        Path leave1 = autoPark.leavePath();
        Path leave2 = autoPark.leavePath(current[0]);
        List<Pose> leavePoses1 = autoPark.leavePoses();
        List<Pose> leavePoses2 = autoPark.leavePoses(current[0]);

        // Route through targets; afterwards ask what was visited /
        // skipped, and get the raw FollowResult.
        current[0] = start;
        List<Pose> targets = Arrays.asList(
                new Pose(30.0, 40.0, 0.0), new Pose(30.0, 80.0, 0.0), new Pose(55.0, 115.0, 0.0));
        Path route1 = autoPark.routePath(targets);
        Path route2 = autoPark.routePath(start, targets);
        FollowResult result1 = autoPark.routeResult(targets);
        FollowResult result2 = autoPark.routeResult(start, targets);
        List<Pose> visited = autoPark.getLastVisitedTargets();
        List<Pose> unvisited = autoPark.getLastUnvisitedTargets();
        FollowResult lastRoute = autoPark.getLastRoute();

        // Intake: smooth Pedro path through ball poses (conversion
        // only — estimate the balls with IntakeBallPath, see
        // FollowExample), default and explicit tunables.
        Path intake1 = autoPark.intakePath(targets);
        Path intake2 = autoPark.intakePath(targets, new IntakeBallPath.Tunables());

        // BiobuzzPark: one-call statics, no AutoPark instance needed.
        Path bioPark = BiobuzzPark.parkPath(config, start, parkSpot);
        Path bioParkDijkstra = BiobuzzPark.parkPath(config, start, parkSpot,
                new DijkstraParkAlgorithm());
        Path bioLeave = BiobuzzPark.leavePath(config, new Pose(11.0, 70.0, 0.0));

        // Converters: pose lists / follow results to Pedro paths.
        // ParkPaths defaults to tangent heading; pass an Interpolator
        // (constant, linear, facingPoint, ...) to hold a heading.
        Path converted = ParkPaths.toPedroPath(parkPoses1);
        Path convertedConstant = ParkPaths.toPedroPath(parkPoses1, Interpolator.constant(0.0));
        Path followConverted = FollowPedroPath.toPath(result1);
        Path intakeConverted = IntakeBallPedroPath.toPedroPath(targets);
        Path intakeConvertedTunables = IntakeBallPedroPath.toPedroPath(
                targets, new IntakeBallPath.Tunables());

        // Pose <-> Waypoint conversion (headings radians both sides).
        Waypoint asWaypoint = PoseConversions.toWaypoint(start);
        Pose asPose = PoseConversions.toPedro(asWaypoint);
        List<Pose> asPoses = PoseConversions.toPedro(result2.getPath());
        List<Waypoint> asWaypoints = PoseConversions.toWaypoints(targets);

        // NoRouteException is the "nothing to drive" signal.
        String noRoute;
        try {
            throw new NoRouteException("example: already parked");
        } catch (NoRouteException e) {
            noRoute = e.getMessage();
        }

        return String.format(
                "%s, park paths %s poses %d/%d, zone target (%.1f,%.1f)/(%.1f,%.1f) paths %s, "
                        + "leave poses %d/%d paths %s, route visited %d unvisited %d last %d, "
                        + "intake/bio/converted paths %s, pose (%.0f,%.0f) wp (%.0f,%.0f) "
                        + "lists %d/%d, %s",
                algorithms,
                lengths(park1, park2, park3, park4), parkPoses1.size(), parkPoses2.size(),
                zoneTarget.x(), zoneTarget.y(), zoneTargetFrom.x(), zoneTargetFrom.y(),
                lengths(zonePath, zonePathDijkstra),
                leavePoses1.size(), leavePoses2.size(), lengths(leave1, leave2),
                visited.size(), unvisited.size(),
                lastRoute == null ? -1 : lastRoute.getPath().size(),
                lengths(route1, route2, intake1, intake2, bioPark, bioParkDijkstra, bioLeave,
                        converted, convertedConstant, followConverted,
                        intakeConverted, intakeConvertedTunables),
                asPose.x(), asPose.y(), asWaypoint.x, asWaypoint.y,
                asPoses.size(), asWaypoints.size(), noRoute);
    }

    /** Path end poses, so every built path is actually read. */
    private static String lengths(Path... paths) {
        StringBuilder out = new StringBuilder();
        for (Path path : paths) {
            if (out.length() > 0) out.append('/');
            Pose end = path.endPose();
            out.append(String.format("(%.0f,%.0f)", end.x(), end.y()));
        }
        return out.toString();
    }
}
