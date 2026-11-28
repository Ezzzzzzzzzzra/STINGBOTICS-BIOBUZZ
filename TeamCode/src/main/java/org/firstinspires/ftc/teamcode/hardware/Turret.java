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

public class Turret {
    public final Pose farGoalBlue = new Pose(83.9,	90.2);
    public final Pose closeGoalBlue = new Pose(83.9, 51.3);

    // ---- TUNE THESE ----
    private static final double MOTOR_TICKS_PER_REV = 384.5;  // RPM
    private static final double GEAR_RATIO = 4;             // turret gear teeth / motor gear teeth
    private static final double TICKS_PER_TURRET_REV = MOTOR_TICKS_PER_REV * GEAR_RATIO;
    private static final double MIN_ANGLE = Math.toRadians(0); // TURRET LIMITS NEED TO FIND OR ELSE BAD>
    private static final double MAX_ANGLE = Math.toRadians(0);

    public void init(HardwareMap hardwareMap, ElapsedTime timer) {
        this.timer = timer;
        turret = hardwareMap.get(DcMotorEx.class, "turret");

        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); // current position = 0 = facing forward
        turret.setTargetPosition(0);
        turret.setMode(DcMotor.RunMode.RUN_TO_POSITION);

    }
    //Map variables to motors
    public void changeTarget(Turret.Alliance color, Follower follower){
        private double angleWrap(double angle) {
            while (angle > Math.PI)  angle -= 2 * Math.PI;
            while (angle < -Math.PI) angle += 2 * Math.PI;
            return angle;
        }
        public void changeTarget(Turret.Alliance color, Follower follower) {
            Pose robotPose = follower.pose();
            if (color == Alliance.BLUE){
                if(robotPose.y() > 70.75){
                    if (color == Alliance.BLUE) {
                        if (robotPose.y() > 70.75) {
                            targetGoal = farGoalBlue;
                        }else if(robotPose.y() < 70.75){
                        } else if (robotPose.y() <= 70.75) {
                            targetGoal = closeGoalBlue;
                        }
                    }else if(color == Alliance.RED) {
                    } else if (color == Alliance.RED) {
                        if (robotPose.y() > 70.75) {
                            targetGoal = farGoalRed;
                        } else if (robotPose.y() < 70.75) {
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
                        double turretAngle = angleWrap(angleToGoal - robot.heading());
                        turretAngle = Range.clip(turretAngle, MIN_ANGLE, MAX_ANGLE);

                        int targetTicks = (int) ((turretAngle / (2 * Math.PI)) * TICKS_PER_TURRET_REV);

                        turret.setTargetPosition(targetTicks);
                        turret.setPower(1.0);
                    }
                }
            }