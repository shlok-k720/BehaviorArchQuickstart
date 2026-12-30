package org.firstinspires.ftc.teamcode.autopark;

import com.rmsftc.autopark.algorithms.AStarParkAlgorithm;
import com.rmsftc.autopark.algorithms.DijkstraParkAlgorithm;
import com.rmsftc.autopark.algorithms.ParkAlgorithm;
import com.rmsftc.autopark.sample.BiobuzzField;
import com.rmsftc.autopark.util.Obstacle;
import com.rmsftc.autopark.util.PathResult;
import com.rmsftc.autopark.util.RobotConfig;
import com.rmsftc.autopark.util.Waypoint;
import org.locationtech.jts.geom.Geometry;

import java.util.List;

/**
 * Parking with FtcAutoPark's core planners (no Pedro, no FTC SDK):
 * plan a body-clear route from where the robot is to where it should
 * park, around obstacles.
 *
 * <p>Both planners implement {@link ParkAlgorithm}, so the rest of
 * your code can hold the interface and swap the implementation:
 * {@link AStarParkAlgorithm} searches a grid over the field;
 * {@link DijkstraParkAlgorithm} searches a visibility graph (straight
 * lines between obstacle corners). The optional constructor argument
 * is extra clearance in inches kept around obstacles, on top of the
 * robot's own size from {@link RobotConfig}.
 *
 * <p>Coordinates are field inches from one corner, heading radians —
 * the same frame Pedro uses. A result with fewer than 2 waypoints
 * means no body-clear route exists; check before driving it.
 */
public final class ParkExample {

    private ParkExample() {
    }

    public static String demo() {
        RobotConfig config = new RobotConfig();
        config.setBotWidth(17.0);   // inches; each dimension can be set once
        config.setBotLength(17.0);

        Waypoint start = new Waypoint(60.0, 24.0, 0.0);
        Waypoint parkSpot = new Waypoint(24.0, 108.0, 0.0);
        Obstacle[] obstacles = BiobuzzField.obstacles();

        // Hold the interface; pick the implementation in one place.
        ParkAlgorithm astar = new AStarParkAlgorithm();          // default clearance
        ParkAlgorithm dijkstra = new DijkstraParkAlgorithm(2.0); // 2 in extra clearance
        ParkAlgorithm astarTight = new AStarParkAlgorithm(0.5);
        ParkAlgorithm dijkstraDefault = new DijkstraParkAlgorithm();

        PathResult astarRoute = astar.calculatePathToPark(config, start, parkSpot, obstacles);
        PathResult dijkstraRoute =
                dijkstra.calculatePathToPark(config, start, parkSpot, obstacles);
        int tightPoints =
                astarTight.calculatePathToPark(config, start, parkSpot, obstacles).getPath().size();
        int dijkstraDefaultPoints = dijkstraDefault
                .calculatePathToPark(config, start, parkSpot, obstacles).getPath().size();

        // findPath is the lower-level entry point: you supply the
        // forbidden space (obstacles already grown by the robot size +
        // clearance) as a JTS Geometry instead of Obstacle[]. Passing
        // one obstacle's geometry shows the shape; calculatePathToPark
        // above is what normal code calls.
        Geometry forbidden = Obstacle.rect(20.0, 60.0, 28.0, 68.0).geometry();
        List<Waypoint> astarRaw = new AStarParkAlgorithm().findPath(start, parkSpot, forbidden);
        List<Waypoint> dijkstraRaw =
                new DijkstraParkAlgorithm().findPath(start, parkSpot, forbidden);

        return String.format(
                "A* %d pts, Dijkstra %d pts, tight A* %d, default Dijkstra %d, raw findPath %d/%d",
                astarRoute.getPath().size(), dijkstraRoute.getPath().size(),
                tightPoints, dijkstraDefaultPoints, astarRaw.size(), dijkstraRaw.size());
    }
}
