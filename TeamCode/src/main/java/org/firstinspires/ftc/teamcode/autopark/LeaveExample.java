package org.firstinspires.ftc.teamcode.autopark;

import com.rmsftc.autopark.leave.FieldPerimeter;
import com.rmsftc.autopark.leave.algorithms.LeaveAlgorithm;
import com.rmsftc.autopark.leave.algorithms.LeaveZoneAlgorithm;
import com.rmsftc.autopark.sample.BiobuzzField;
import com.rmsftc.autopark.util.PathResult;
import com.rmsftc.autopark.util.RobotConfig;
import com.rmsftc.autopark.util.Waypoint;

/**
 * Leaving: drive clear of the field walls (for example so the robot
 * is not touching a wall at the end of autonomous).
 *
 * <p>{@link LeaveZoneAlgorithm} is the {@link LeaveAlgorithm}
 * implementation. It works against a {@link FieldPerimeter} — the
 * field rectangle plus a buffer: the robot counts as touching a wall
 * while its footprint edge is within the buffer of that wall.
 * {@code BiobuzzField.perimeter()} is the 141.5 in BIOBUZZ field with
 * a 3 in buffer; {@code perimeter(buffer)} picks your own buffer, and
 * you can build a {@code FieldPerimeter} directly for any field.
 */
public final class LeaveExample {

    private LeaveExample() {
    }

    public static String demo() {
        RobotConfig config = new RobotConfig();
        config.setBotWidth(17.0);
        config.setBotLength(17.0);

        // Robot centre 11 in from the west wall: its edge is 2.5 in
        // from the wall, inside the 3 in buffer, so it is "touching".
        Waypoint nearWall = new Waypoint(11.0, 70.0, 0.0);
        Waypoint midField = new Waypoint(70.75, 70.75, 0.0);

        FieldPerimeter biobuzz = BiobuzzField.perimeter();       // 3 in buffer
        FieldPerimeter roomy = BiobuzzField.perimeter(6.0);      // 6 in buffer
        FieldPerimeter custom = new FieldPerimeter(0.0, 0.0, 141.5, 141.5, 3.0);
        FieldPerimeter square = new FieldPerimeter(141.5, 3.0);  // size + buffer

        LeaveZoneAlgorithm leave = new LeaveZoneAlgorithm();
        LeaveAlgorithm asInterface = leave; // hold the interface in real code

        PathResult route = asInterface.calculatePathToLeave(config, nearWall, biobuzz);
        Waypoint target = leave.leaveTarget(config, nearWall, biobuzz);
        double wallDistance = leave.distanceToNearestWall(config, nearWall, biobuzz);
        boolean touching = leave.isTouchingWall(config, nearWall, biobuzz);
        boolean midTouching = leave.isTouchingWall(config, midField, roomy);

        return String.format(
                "leave %d pts to (%.1f,%.1f), wall %.1f in, touching=%s mid=%s, "
                        + "perimeter %.1fx%.1f buffer %.1f x %.1f-%.1f y %.1f-%.1f, "
                        + "custom max=(%.1f,%.1f), square min=(%.1f,%.1f)",
                route.getPath().size(), target.x, target.y, wallDistance, touching, midTouching,
                biobuzz.getWidth(), biobuzz.getHeight(), biobuzz.getBufferIn(),
                biobuzz.getMinX(), biobuzz.getMaxX(), biobuzz.getMinY(), biobuzz.getMaxY(),
                custom.getMaxX(), custom.getMaxY(), square.getMinX(), square.getMinY());
    }
}
