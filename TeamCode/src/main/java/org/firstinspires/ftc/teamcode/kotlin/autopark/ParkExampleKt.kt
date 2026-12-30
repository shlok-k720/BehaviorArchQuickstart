package org.firstinspires.ftc.teamcode.kotlin.autopark

import com.rmsftc.autopark.algorithms.AStarParkAlgorithm
import com.rmsftc.autopark.algorithms.DijkstraParkAlgorithm
import com.rmsftc.autopark.algorithms.ParkAlgorithm
import com.rmsftc.autopark.sample.BiobuzzField
import com.rmsftc.autopark.util.Obstacle
import com.rmsftc.autopark.util.RobotConfig
import com.rmsftc.autopark.util.Waypoint

/**
 * Parking with FtcAutoPark's core planners, from Kotlin: plan a
 * body-clear route from where the robot is to where it should park,
 * around obstacles. Twin of `autopark.ParkExample`.
 *
 * Both planners implement [ParkAlgorithm], so the rest of your code
 * can hold the interface and swap the implementation:
 * [AStarParkAlgorithm] searches a grid over the field;
 * [DijkstraParkAlgorithm] searches a visibility graph. The optional
 * constructor argument is extra clearance in inches around
 * obstacles, on top of the robot's own size from [RobotConfig].
 * Coordinates are field inches from one corner, heading radians.
 * A result with fewer than 2 waypoints means no route exists.
 */
object ParkExampleKt {

    fun demo(): String {
        val config = RobotConfig()
        config.setBotWidth(17.0)   // inches; each dimension can be set once
        config.setBotLength(17.0)

        val start = Waypoint(60.0, 24.0, 0.0)
        val parkSpot = Waypoint(24.0, 108.0, 0.0)
        val obstacles = BiobuzzField.obstacles()

        // Hold the interface; pick the implementation in one place.
        val astar: ParkAlgorithm = AStarParkAlgorithm()            // default clearance
        val dijkstra: ParkAlgorithm = DijkstraParkAlgorithm(2.0)   // 2 in extra clearance
        val astarTight: ParkAlgorithm = AStarParkAlgorithm(0.5)
        val dijkstraDefault: ParkAlgorithm = DijkstraParkAlgorithm()

        val astarRoute = astar.calculatePathToPark(config, start, parkSpot, obstacles)
        val dijkstraRoute = dijkstra.calculatePathToPark(config, start, parkSpot, obstacles)
        val tightPoints =
            astarTight.calculatePathToPark(config, start, parkSpot, obstacles).getPath().size
        val dijkstraDefaultPoints =
            dijkstraDefault.calculatePathToPark(config, start, parkSpot, obstacles).getPath().size

        // findPath is the lower-level entry point: you supply the
        // forbidden space (obstacles already grown by robot size +
        // clearance) as a JTS Geometry instead of Obstacle[].
        // calculatePathToPark above is what normal code calls.
        val forbidden = Obstacle.rect(20.0, 60.0, 28.0, 68.0).geometry()
        val astarRaw = AStarParkAlgorithm().findPath(start, parkSpot, forbidden)
        val dijkstraRaw = DijkstraParkAlgorithm().findPath(start, parkSpot, forbidden)

        return "A* ${astarRoute.getPath().size} pts, Dijkstra ${dijkstraRoute.getPath().size} pts, " +
            "tight A* $tightPoints, default Dijkstra $dijkstraDefaultPoints, " +
            "raw findPath ${astarRaw.size}/${dijkstraRaw.size}"
    }
}
