package org.firstinspires.ftc.teamcode.kotlin.autopark

import com.rmsftc.autopark.algorithms.DijkstraParkAlgorithm
import com.rmsftc.autopark.follow.BallDetection
import com.rmsftc.autopark.follow.FollowAlgorithm
import com.rmsftc.autopark.follow.FollowResult
import com.rmsftc.autopark.follow.IntakeBallPath
import com.rmsftc.autopark.follow.TargetRoutePlanner
import com.rmsftc.autopark.follow.WeaverRoutePlanner
import com.rmsftc.autopark.sample.BiobuzzField
import com.rmsftc.autopark.util.RobotConfig
import com.rmsftc.autopark.util.Waypoint

/**
 * Following a route through targets, and planning an intake route
 * from camera detections, from Kotlin. Twin of
 * `autopark.FollowExample`.
 *
 * Two [FollowAlgorithm] implementations plan a route from the robot
 * through target waypoints, around obstacles: [TargetRoutePlanner]
 * orders the targets and plans each leg with a park algorithm (A*
 * by default, or pass your own); [WeaverRoutePlanner] weaves a
 * smooth curve through them (constructor: clearance inches, intake
 * width inches). Both return a [FollowResult]: the path, its Bézier
 * control points (empty for TargetRoutePlanner), and which targets
 * were visited vs skipped as unreachable.
 *
 * [IntakeBallPath] turns camera [BallDetection]s (confidence %,
 * target area %, tx/ty degrees, optional detector label) plus the
 * measured `CameraMount` geometry into a route through up to N
 * balls. Every number it uses is in `Tunables` — calibrate
 * `areaDistanceScale` and `intakeOffsetInches` on your robot.
 */
object FollowExampleKt {

    fun demo(): String {
        val config = RobotConfig()
        config.setBotWidth(17.0)
        config.setBotLength(17.0)
        val start = Waypoint(24.0, 24.0, 0.0)
        val targets = listOf(
            Waypoint(30.0, 40.0, 0.0),
            Waypoint(30.0, 80.0, 0.0),
            Waypoint(55.0, 115.0, 0.0)
        )
        val obstacles = BiobuzzField.allObstacles(true) // autonomous: + midline

        val targetPlanner: FollowAlgorithm = TargetRoutePlanner()
        val targetDijkstra: FollowAlgorithm = TargetRoutePlanner(DijkstraParkAlgorithm())
        val weaver: FollowAlgorithm = WeaverRoutePlanner()
        val weaverTuned: FollowAlgorithm = WeaverRoutePlanner(2.0, 14.0)

        val targetRoute = targetPlanner.follow(config, start, targets, obstacles)
        val weaverRoute = weaver.follow(config, start, targets, obstacles)
        val dijkstraLegs =
            targetDijkstra.follow(config, start, targets, obstacles).visitedTargets.size
        val weaverTunedVisited =
            weaverTuned.follow(config, start, targets, obstacles).visitedTargets.size

        // Build a FollowResult by hand (both constructors): with and
        // without Bézier control points.
        val manual = FollowResult(targets, targets, listOf(targets[0]), listOf(targets[1]))
        val manualNoControl = FollowResult(targets, listOf(targets[0]), emptyList())

        // --- Intake route from detections ---------------------------
        // Lens 6 in up, pitched down 35 degrees, 8 in ahead of centre.
        val mount = IntakeBallPath.CameraMount(6.0, 35.0, 8.0, 0.0)
        val tunables = IntakeBallPath.Tunables().apply {
            areaDistanceScale = 3.1        // calibrate: distance ~= scale / sqrt(area)
            minConfidence = 0.35
            minTargetArea = 0.005
            minForwardDistanceInches = 1.0
            maxForwardDistanceInches = 48.0
            maxLateralOffsetInches = 10.0
            mergeDistanceInches = 2.5
            adaptiveHandleFraction = 1.0 / 3.0
            curveThroughMaxTurnRadians = Math.toRadians(70.0)
            curveThroughMaxSpacingRatio = 1.8
            scoreConfidenceWeight = 0.45
            scoreAreaWeight = 0.35
            scoreLateralWeight = 0.20
            scoreTurnWeight = 0.90
            scoreGapWeight = 0.01
            ballRadiusInches = 1.4         // 2.8 in pollen ball
            intakeOffsetInches = 0.0       // centre over ball; measure yours
            fieldMarginInches = 9.0
            acceptLabels = setOf("pollen")
        }

        val labeled = BallDetection(90.0, 2.0, -4.0, 6.0, "pollen")
        val unlabeled = BallDetection(85.0, 1.0, 5.0, 2.0)
        val detections = listOf(labeled, unlabeled)

        val intake = IntakeBallPath.generateIntakePath(start, detections, mount, 4, tunables)
        val intakeAvoiding = IntakeBallPath.generateIntakePath(
            start, detections, mount, 4, tunables, BiobuzzField.obstacles()
        )

        return "target ${targetRoute.path.size} pts visited " +
            "${targetRoute.visitedTargets.size}/${targetRoute.unvisitedTargets.size}, " +
            "weaver ${weaverRoute.path.size} pts ctrl ${weaverRoute.controlPoints.size}, " +
            "dijkstra legs $dijkstraLegs, weaver tuned $weaverTunedVisited, " +
            "manual ${manual.path.size}/${manualNoControl.controlPoints.size}, " +
            "intake ${intake.getPath().size} pts (${intakeAvoiding.getPath().size} avoiding), " +
            "mount h=${mount.lensHeightInches} pitch=${mount.pitchDownDegrees} " +
            "fwd=${mount.lensForwardInches} lat=${mount.lensLateralInches}, " +
            "det $labeled conf=${labeled.confidencePercent} area=${labeled.targetAreaPercent} " +
            "tx=${labeled.targetXDegrees} ty=${labeled.targetYDegrees} label=${labeled.label} " +
            "same=${labeled == unlabeled} hash=${labeled.hashCode()}"
    }
}
