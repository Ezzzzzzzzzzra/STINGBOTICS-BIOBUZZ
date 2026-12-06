package org.firstinspires.ftc.teamcode.hardware;



import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;

public class Turret {
    public DcMotorEx turret;
    ElapsedTime timer;


    public enum Alliance {BLUE, RED};

    public double turretAngle;
    public int targetTicks;


    Pose targetGoal;
    public final Pose farGoalRed = new Pose(58., 90);
    public final Pose closeGoalRed = new Pose(58, 51);
    public final Pose farGoalBlue = new Pose(84,90 );
    public final Pose closeGoalBlue = new Pose(84, 51);

    // ---- TUNE THESE ----
    private static final double MOTOR_TICKS_PER_REV = 384.5;  // RPM
    private static final double GEAR_RATIO = 4;             // turret gear teeth / motor gear teeth
    private static final double TICKS_PER_TURRET_REV = MOTOR_TICKS_PER_REV * GEAR_RATIO;
    private static final double MIN_ANGLE = Math.toRadians(-135); //
    private static final double MAX_ANGLE = Math.toRadians(225); //

    public void init(HardwareMap hardwareMap, ElapsedTime timer) {
        this.timer = timer;
        turret = hardwareMap.get(DcMotorEx.class, "turret");

        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // current position = 0 = facing forward
        turret.setTargetPosition(0);
        turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);

    }

    private double angleWrap(double angle) {
        while (angle > Math.PI)  angle -= 2 * Math.PI;
        while (angle < -Math.PI) angle += 2 * Math.PI;
        return angle;
    }
    public int degreesToTicks(double degrees){
        return (int) ((degrees / 360) * TICKS_PER_TURRET_REV);
    }
    public void setTargetDegrees(double degrees) {
        double radians = Math.toRadians(degrees);
        radians = Range.clip(radians, MIN_ANGLE, MAX_ANGLE);
        targetTicks = (int) ((radians / (2 * Math.PI)) * TICKS_PER_TURRET_REV);
        turret.setTargetPosition(targetTicks);
        turret.setPower(0.8);
    }
    //Map variables to motors
    public void changeTarget(Turret.Alliance color, Follower follower) {
        Pose robotPose = follower.pose();
        if (color == Alliance.BLUE) {
            if (robotPose.y() > 70.75) {
                targetGoal = farGoalBlue;
            } else if (robotPose.y() <= 70.75) {
                targetGoal = closeGoalBlue;
            }
        } else if (color == Alliance.RED) {
            if (robotPose.y() > 70.75) {
                targetGoal = farGoalRed;
            } else if (robotPose.y() <= 70.75) {
                targetGoal = closeGoalRed;
            }
        }
    }

    public void autoAim(Follower follower){
        if(targetGoal!= null){
            Pose robot = follower.pose();
            double dx = targetGoal.x() - robot.x();
            double dy = targetGoal.y()- robot.y();
            double angleToGoal = Math.atan2(dy, dx);
            double turretAngle = angleToGoal - robot.heading();
            // Normalize turretAngle into turret's full 360° operational range [MIN_ANGLE, MIN_ANGLE + 2*PI]
            while (turretAngle < MIN_ANGLE) turretAngle += 2 * Math.PI;
            while (turretAngle > MIN_ANGLE + 2 * Math.PI) turretAngle -= 2 * Math.PI;

            turretAngle = Range.clip(turretAngle, MIN_ANGLE, MAX_ANGLE);

            this.turretAngle = turretAngle;
            targetTicks = (int) ((turretAngle / (2 * Math.PI)) * TICKS_PER_TURRET_REV);
            turret.setTargetPosition(targetTicks);
            turret.setPower(0.8);
        }
    }
}
