package org.firstinspires.ftc.teamcode.autopark;

import com.rmsftc.autopark.algorithms.DijkstraParkAlgorithm;
import com.rmsftc.autopark.follow.BallDetection;
import com.rmsftc.autopark.follow.FollowAlgorithm;
import com.rmsftc.autopark.follow.FollowResult;
import com.rmsftc.autopark.follow.IntakeBallPath;
import com.rmsftc.autopark.follow.TargetRoutePlanner;
import com.rmsftc.autopark.follow.WeaverRoutePlanner;
import com.rmsftc.autopark.sample.BiobuzzField;
import com.rmsftc.autopark.util.Obstacle;
import com.rmsftc.autopark.util.PathResult;
import com.rmsftc.autopark.util.RobotConfig;
import com.rmsftc.autopark.util.Waypoint;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * Following a route through targets, and planning an intake route
 * from camera detections.
 *
 * <p>Two {@link FollowAlgorithm} implementations plan a route from
 * the robot through a list of target waypoints, around obstacles:
 * {@link TargetRoutePlanner} orders the targets and plans each leg
 * with a park algorithm (A* by default, or pass your own);
 * {@link WeaverRoutePlanner} weaves a smooth curve through them
 * (constructor: clearance inches, intake width inches). Both return
 * a {@link FollowResult}: the path, its Bézier control points (empty
 * for TargetRoutePlanner), and which targets were visited vs skipped
 * as unreachable — skipped targets are reported, never dropped
 * silently.
 *
 * <p>{@link IntakeBallPath} goes one step earlier: it turns camera
 * {@link BallDetection}s (confidence %, target area %, tx/ty degrees,
 * optional detector label) plus the measured {@code CameraMount}
 * geometry into a route through up to N balls. Every number it uses
 * is in {@code Tunables} — calibrate {@code areaDistanceScale} and
 * {@code intakeOffsetInches} on your robot before trusting it.
 */
public final class FollowExample {

    private FollowExample() {
    }

    public static String demo() {
        RobotConfig config = new RobotConfig();
        config.setBotWidth(17.0);
        config.setBotLength(17.0);
        Waypoint start = new Waypoint(24.0, 24.0, 0.0);
        List<Waypoint> targets = Arrays.asList(
                new Waypoint(30.0, 40.0, 0.0),
                new Waypoint(30.0, 80.0, 0.0),
                new Waypoint(55.0, 115.0, 0.0));
        Obstacle[] obstacles = BiobuzzField.allObstacles(true); // autonomous: + midline

        FollowAlgorithm targetPlanner = new TargetRoutePlanner();
        FollowAlgorithm targetDijkstra = new TargetRoutePlanner(new DijkstraParkAlgorithm());
        FollowAlgorithm weaver = new WeaverRoutePlanner();
        FollowAlgorithm weaverTuned = new WeaverRoutePlanner(2.0, 14.0);

        FollowResult targetRoute = targetPlanner.follow(config, start, targets, obstacles);
        FollowResult weaverRoute = weaver.follow(config, start, targets, obstacles);
        int dijkstraLegs = targetDijkstra.follow(config, start, targets, obstacles)
                .getVisitedTargets().size();
        int weaverTunedVisited = weaverTuned.follow(config, start, targets, obstacles)
                .getVisitedTargets().size();

        // Build a FollowResult by hand (both constructors): with and
        // without Bézier control points.
        FollowResult manual = new FollowResult(targets, targets,
                Collections.singletonList(targets.get(0)),
                Collections.singletonList(targets.get(1)));
        FollowResult manualNoControl = new FollowResult(targets,
                Collections.singletonList(targets.get(0)),
                Collections.<Waypoint>emptyList());

        // --- Intake route from detections ---------------------------
        // Lens 6 in up, pitched down 35 degrees, 8 in ahead of centre.
        IntakeBallPath.CameraMount mount = new IntakeBallPath.CameraMount(6.0, 35.0, 8.0, 0.0);
        IntakeBallPath.Tunables tunables = new IntakeBallPath.Tunables();
        tunables.areaDistanceScale = 3.1;        // calibrate: distance ~= scale / sqrt(area)
        tunables.minConfidence = 0.35;
        tunables.minTargetArea = 0.005;
        tunables.minForwardDistanceInches = 1.0;
        tunables.maxForwardDistanceInches = 48.0;
        tunables.maxLateralOffsetInches = 10.0;
        tunables.mergeDistanceInches = 2.5;
        tunables.adaptiveHandleFraction = 1.0 / 3.0;
        tunables.curveThroughMaxTurnRadians = Math.toRadians(70);
        tunables.curveThroughMaxSpacingRatio = 1.8;
        tunables.scoreConfidenceWeight = 0.45;
        tunables.scoreAreaWeight = 0.35;
        tunables.scoreLateralWeight = 0.20;
        tunables.scoreTurnWeight = 0.90;
        tunables.scoreGapWeight = 0.01;
        tunables.ballRadiusInches = 1.4;         // 2.8 in pollen ball
        tunables.intakeOffsetInches = 0.0;       // centre over ball; measure yours
        tunables.fieldMarginInches = 9.0;
        tunables.acceptLabels = new HashSet<>(Collections.singletonList("pollen"));

        BallDetection labeled = new BallDetection(90.0, 2.0, -4.0, 6.0, "pollen");
        BallDetection unlabeled = new BallDetection(85.0, 1.0, 5.0, 2.0);
        List<BallDetection> detections = Arrays.asList(labeled, unlabeled);

        PathResult intake = IntakeBallPath.generateIntakePath(
                start, detections, mount, 4, tunables);
        PathResult intakeAvoiding = IntakeBallPath.generateIntakePath(
                start, detections, mount, 4, tunables, BiobuzzField.obstacles());

        return String.format(
                "target %d pts visited %d/%d, weaver %d pts ctrl %d, dijkstra legs %d, "
                        + "weaver tuned %d, manual %d/%d, intake %d pts (%d avoiding), "
                        + "mount h=%.1f pitch=%.1f fwd=%.1f lat=%.1f, det %s conf=%.0f area=%.1f "
                        + "tx=%.1f ty=%.1f label=%s same=%s hash=%d",
                targetRoute.getPath().size(), targetRoute.getVisitedTargets().size(),
                targetRoute.getUnvisitedTargets().size(),
                weaverRoute.getPath().size(), weaverRoute.getControlPoints().size(),
                dijkstraLegs, weaverTunedVisited,
                manual.getPath().size(), manualNoControl.getControlPoints().size(),
                intake.getPath().size(), intakeAvoiding.getPath().size(),
                mount.lensHeightInches, mount.pitchDownDegrees,
                mount.lensForwardInches, mount.lensLateralInches,
                labeled.toString(), labeled.confidencePercent, labeled.targetAreaPercent,
                labeled.targetXDegrees, labeled.targetYDegrees, labeled.label,
                labeled.equals(unlabeled), labeled.hashCode());
    }
}
