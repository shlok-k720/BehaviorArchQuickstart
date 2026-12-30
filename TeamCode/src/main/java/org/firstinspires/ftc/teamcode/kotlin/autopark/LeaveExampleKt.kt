package org.firstinspires.ftc.teamcode.kotlin.autopark

import com.rmsftc.autopark.leave.FieldPerimeter
import com.rmsftc.autopark.leave.algorithms.LeaveAlgorithm
import com.rmsftc.autopark.leave.algorithms.LeaveZoneAlgorithm
import com.rmsftc.autopark.sample.BiobuzzField
import com.rmsftc.autopark.util.RobotConfig
import com.rmsftc.autopark.util.Waypoint

/**
 * Leaving, from Kotlin: drive clear of the field walls. Twin of
 * `autopark.LeaveExample`.
 *
 * [LeaveZoneAlgorithm] is the [LeaveAlgorithm] implementation. It
 * works against a [FieldPerimeter] — the field rectangle plus a
 * buffer: the robot counts as touching a wall while its footprint
 * edge is within the buffer of that wall. `BiobuzzField.perimeter()`
 * is the 141.5 in BIOBUZZ field with a 3 in buffer;
 * `perimeter(buffer)` picks your own buffer, and you can build a
 * [FieldPerimeter] directly for any field.
 */
object LeaveExampleKt {

    fun demo(): String {
        val config = RobotConfig()
        config.setBotWidth(17.0)
        config.setBotLength(17.0)

        // Centre 11 in from the west wall: edge 2.5 in from the wall,
        // inside the 3 in buffer, so it is "touching".
        val nearWall = Waypoint(11.0, 70.0, 0.0)
        val midField = Waypoint(70.75, 70.75, 0.0)

        val biobuzz = BiobuzzField.perimeter()        // 3 in buffer
        val roomy = BiobuzzField.perimeter(6.0)       // 6 in buffer
        val custom = FieldPerimeter(0.0, 0.0, 141.5, 141.5, 3.0)
        val square = FieldPerimeter(141.5, 3.0)       // size + buffer

        val leave = LeaveZoneAlgorithm()
        val asInterface: LeaveAlgorithm = leave // hold the interface in real code

        val route = asInterface.calculatePathToLeave(config, nearWall, biobuzz)
        val target = leave.leaveTarget(config, nearWall, biobuzz)
        val wallDistance = leave.distanceToNearestWall(config, nearWall, biobuzz)
        val touching = leave.isTouchingWall(config, nearWall, biobuzz)
        val midTouching = leave.isTouchingWall(config, midField, roomy)

        return "leave ${route.getPath().size} pts to (${target.x},${target.y}), " +
            "wall $wallDistance in, touching=$touching mid=$midTouching, " +
            "perimeter ${biobuzz.width}x${biobuzz.height} buffer ${biobuzz.bufferIn} " +
            "x ${biobuzz.minX}-${biobuzz.maxX} y ${biobuzz.minY}-${biobuzz.maxY}, " +
            "custom max=(${custom.maxX},${custom.maxY}), square min=(${square.minX},${square.minY})"
    }
}
