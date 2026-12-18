package org.firstinspires.ftc.teamcode.hardware;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.teleop.DriveOpMode;

public class AutonPosStorage {

    public static boolean AutonPosChanges = false;

    public static com.pedropathing.math.Pose AutonChangePos = (new Pose(0,0,0));

    // Which alliance the last auto ran as. UNKNOWN = the auto didn't save a side.
    public static DriveOpMode.team AutonSide = DriveOpMode.team.UNKNOWN;

}
