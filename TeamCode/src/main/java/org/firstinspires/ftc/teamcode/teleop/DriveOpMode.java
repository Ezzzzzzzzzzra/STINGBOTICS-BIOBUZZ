// Import FTC package
package org.firstinspires.ftc.teamcode.teleop;
// Import FTC classes
import static org.firstinspires.ftc.teamcode.hardware.MathFunctions.toInt;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.hardware.AprilTag;
import org.firstinspires.ftc.teamcode.hardware.AutonPosStorage;
import org.firstinspires.ftc.teamcode.hardware.MecanumKinematics;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;
// Import custom-made classes/methods
import org.firstinspires.ftc.robotcore.external.matrices.VectorF;
//import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
//import org.firstinspires.ftc.teamcode.hardware.AprilTag;
import org.firstinspires.ftc.teamcode.hardware.MotionProfile1D;
import org.firstinspires.ftc.teamcode.hardware.Robot;
import org.firstinspires.ftc.teamcode.hardware.Shooter;
import org.firstinspires.ftc.teamcode.hardware.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.pedro.procedures.Tests;

import java.util.function.Function;

@TeleOp
@Configurable
public class DriveOpMode extends OpMode{
    // Create variables
    double[] motorPowers;
    Robot robot = new Robot();

    Shooter shooter = new Shooter();
    public static double shooterRPM = 2700;

    boolean exposureSet = false;

    Turret turret = new Turret();

    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();

    ElapsedTime timer = new ElapsedTime();
    Gamepad previousGamepad1 = new Gamepad();
    Gamepad currentGamepad1 = new Gamepad();
    Drivetrain drivetrain;
    Gamepad previousGamepad2 = new Gamepad();
    Gamepad currentGamepad2 = new Gamepad();

    MotionProfile1D rampFunction = new MotionProfile1D(0.8, 1, 0.4, timer);

    // list of colors and variables
    public enum colors {YELLOW, RED, BLUE, UNKNOWN}

    public enum team {BLUE, RED, UNKNOWN}

    public team currentSide = team.UNKNOWN;

    public enum state {
        ON,
        OFF,
        REVERSE
    }

    //I am NOT unemployed

    colors detectedColor = colors.UNKNOWN;
    state shooterState = state.OFF;
    state intakeState = state.OFF;
    state aimState = state.ON;
    state rampState = state.OFF;

    AprilTag tags;

    boolean atTop = false;

    // ramp is a 5-turn servo: position 0-1 = 5 * 360 = 1800 degrees
    double RAMP_SERVO_RANGE_DEG = 1800;
    double WIGGLE_DEG = 20;   // how far up the wiggle goes
    double LOW_POS = 0.55;    // park position (normal value) and bottom of the wiggle
    double HIGH_POS = 0.612;

    double WIGGLE_Low = HIGH_POS - 0.01388888888 ;
    double SWITCH_TIME = 0.4;

    state pollenState = state.ON;
    public double blueVal;
    public double greenVal;
    public double redVal;
    public double position = 0;

    ElapsedTime wiggleTimer = new ElapsedTime();
    VectorF targetAprilTagPos;
    @Override
    public void init() {
        robot.init(hardwareMap, timer);;
        shooter.init(hardwareMap);
        tags = new AprilTag(hardwareMap, telemetry);
        follower = Constants.create(hardwareMap);
        turret.init(hardwareMap, timer);
        telemetry.addLine("Initialized!");
        telemetry.update();
        follower.setPose(p.of(53.47728013029317,7.231595614057394, 90));
        robot.cameraTilt.setPosition(0.9);
        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);

        // If an auto just ran and saved its side, start teleop on that side.
        // X in init_loop can still change it.
        if (AutonPosStorage.AutonPosChanges && AutonPosStorage.AutonSide != team.UNKNOWN) {
            currentSide = AutonPosStorage.AutonSide;
        }

    }
    @Override
    public void init_loop(){
        previousGamepad1.copy(currentGamepad1);
        currentGamepad1.copy(gamepad1);
        if (currentGamepad1.x && !previousGamepad1.x) {
            if (currentSide == team.RED) {
                currentSide = team.BLUE;

            } else {
                currentSide = team.RED;
            }
        }

        telemetry.addLine("INIT LOOP RUNNING");
        telemetry.addData("current side",currentSide);
        telemetry.update();


    }
    public void start(){
        robot.ramp.setPosition(0.55);
        aimState = state.ON;

        if (AutonPosStorage.AutonPosChanges == true){
            AutonPosStorage.AutonPosChanges = false;

            follower.setPose(AutonPosStorage.AutonChangePos);
            follower.hold(AutonPosStorage.AutonChangePos);


        }else{if (currentSide == team.BLUE) {
            //blue starting pos
            follower.setPose(p.of(87.7, 134.25, 270));
        } else {
            //red starting pos
            follower.setPose(p.of(53.47728013029317, 7.231595614057394, 90));
        }

        }
    }
    @Override
    public void loop(){
        previousGamepad1.copy(currentGamepad1);
        currentGamepad1.copy(gamepad1);
        previousGamepad2.copy(currentGamepad2);
        currentGamepad2.copy(gamepad2);


        tags.update();
        Pose3D tagPose = tags.correctRobotPosition();


        //driving controls
        ManualDrive.driveOrHold(
                follower,
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x

        );
        follower.update();
        if(currentSide == team.BLUE) {
            turret.changeTarget(Turret.Alliance.BLUE, follower);
        }else {
            turret.changeTarget(Turret.Alliance.RED, follower);
        }
        if(currentGamepad1.dpad_down && !previousGamepad1.dpad_down){
            if(currentSide == team.BLUE){
                Pose freshPOS = p.of(134, 104.6, 180);

                follower.setPose(freshPOS);
                follower.hold(freshPOS);
            }else{
                Pose freshPOS = p.of(7.3, 37, 0);

                follower.setPose(freshPOS);
                follower.hold(freshPOS);

            }

        }
        if (currentGamepad1.dpad_up && !previousGamepad1.dpad_up){
            if (pollenState == state.ON){
                pollenState = state.OFF;
            }else{
                pollenState = state.ON;
            }

        }
        if(pollenState == state.ON){
            robot.ballStopper.setPosition(0.42);
            robot.hood.setPosition(0.5);
            robot.pinion.setPosition(1);
        }else{
            robot.ballStopper.setPosition(0.45);
            robot.hood.setPosition(0.52);
            robot.pinion.setPosition(0.67);
        }


        if(shooterState == state.ON){
            if(pollenState == state.ON){
                shooter.setMotorRPM(shooterRPM);//SET
            }else{
                shooter.setMotorRPM(shooterRPM + 50);
            }
            if(aimState == state.ON){
                turret.autoAim(follower);
            }else{
                turret.setTargetDegrees(0);
            }

        }else if(shooterState == state.REVERSE){
             shooter.setPower(-0.3);
        }else{
            shooter.stopShooter();
        }

        if (rampState == state.ON) {
            if (wiggleTimer.seconds() > SWITCH_TIME) {    // time to flip
                atTop = !atTop;
                wiggleTimer.reset();
            }
            robot.ramp.setPosition(atTop ? HIGH_POS : WIGGLE_Low);
        } else {
            robot.ramp.setPosition(LOW_POS);           // parked when off
        }

        if(intakeState == state.ON){
            robot.intake.setPower(1);
            if(shooterState != state.ON){
                shooterState = state.REVERSE;
            }


        }else if(intakeState == state.REVERSE){
            robot.intake.setPower(-.5);
        }else{
            robot.intake.setPower(0);

        }
        // Robot.odometry.update();
        //  pose = Robot.odometry.getPosition();
        if (!exposureSet) exposureSet = tags.setManualExposure(6, 250);

        if (tagPose != null && currentGamepad1.dpad_right && !previousGamepad1.dpad_right){
            double tagX = tagPose.getPosition().x;
            double tagY = tagPose.getPosition().y;
            double heading = Math.toDegrees(follower.pose().heading());
            Pose corrected = p.of(tagX, tagY, heading);
            follower.setPose(corrected);
            follower.hold(corrected);
            telemetry.addLine(" odomtry corrected from April tag");
        }
        redVal = robot.achintaSensor.red()+0.0000000000000001;
        blueVal = robot.achintaSensor.blue()/redVal;
        greenVal = robot.achintaSensor.green()/redVal;

        if ((Math.abs(currentGamepad1.left_stick_x) > 0.05 || Math.abs(currentGamepad1.left_stick_y) > 0.05) && !(Math.abs(previousGamepad1.left_stick_x) > 0.05 || Math.abs(previousGamepad1.left_stick_y) > 0.05)) {
            rampFunction.reset();
        }
        // Vector2Dim fieldVelocity = new Vector2Dim(robot.odometry.getVelX(DistanceUnit.INCH), robot.odometry.getVelY(DistanceUnit.INCH));
        //Vector2Dim goalVelocity = fieldVelocity.rotateBy((currentSide==side.BLUE ? 1:-1) * (Math.PI - robotToGoalAngle));
        if (blueVal>0.2 && blueVal<0.9 && greenVal > 1.4 && greenVal < 1.6){
            detectedColor = colors.YELLOW;
        } else if (greenVal > 1.5 && greenVal < 2.5 && blueVal > 4 && blueVal < 10) {
            detectedColor = colors.BLUE;

        } else if (greenVal > 0.4 && greenVal < 1.2 && blueVal > 0.2 && blueVal < 0.6)  {
            detectedColor = colors.RED;
        }else{
            detectedColor = colors.UNKNOWN;

        }
        if (currentGamepad1.a && !previousGamepad1.a){
            rampState = state.ON;
            wiggleTimer.reset();
        }
        if(currentGamepad1.y && !previousGamepad1.y){
            rampState = state.OFF;
        }

        if(gamepad1.leftTriggerWasPressed()) {
            shooterState = state.ON;
        }
        if(gamepad1.leftTriggerWasReleased()){
            shooterState = state.OFF;
        }
        if(gamepad1.leftBumperWasPressed()){
            shooterState = state.REVERSE;
            }
        if(gamepad1.rightBumperWasReleased()){
            intakeState = state.OFF;
            shooterState =state.OFF;
        }
        if(gamepad1.rightTriggerWasPressed()) {
            intakeState = state.ON;
        }
        if(gamepad1.rightTriggerWasReleased()){
            intakeState = state.OFF;
        }
        if(gamepad1.rightBumperWasPressed()){
            intakeState = state.REVERSE;
        }

        if(currentGamepad1.x && !previousGamepad1.x){
            if(aimState == state.ON){
                aimState = state.OFF;
            }else{
                aimState = state.ON;
            }


        }
        telemetry.addData("team", currentSide);

        telemetry.addData("gamepadx", currentGamepad1.left_stick_x);
        telemetry.addData("gamepady", currentGamepad1.left_stick_y);


        // Sets power levels
        // Works because each index corresponds with the same wheel in both array

        /*telemetry.addData("frontLeft", robot.frontLeft.getPower());
        telemetry.addData("backLeft", robot.backLeft.getPower());
        telemetry.addData("frontRight", robot.frontRight.getPower());
        telemetry.addData("backRight", robot.backRight.getPower());
        telemetry.addData("blue#", robot.achintaSensor.blue());
        telemetry.addData("red#", robot.achintaSensor.red());
        telemetry.addData("green#", robot.achintaSensor.green());
        telemetry.addData("Detected Color: ", detectedColor);*/

        // telemetryA.addData("x-encoder", robot.odometry.getEncoderX());
        // telemetryA.addData("y-encoder", robot.odometry.getEncoderY());

        telemetry.addData("robot x" , follower.pose().x());
        telemetry.addData("robot y" , follower.pose().y());
        telemetry.addData("heading" , follower.pose().heading());
        telemetry.addData("shooterRPM", shooter.getRPM());
        telemetry.addData("turret angle" , turret.turretAngle);
        telemetry.addData("turret actual ticks" , turret.turret.getCurrentPosition());
        //These things MUST be at the end of each loop. DO NOT MOVE
        telemetry.addLine("---------------------------");
        if (tagPose != null) {
            telemetry.addLine("Tag: VISIBLE");
            telemetry.addData("Tag X", tagPose.getPosition().x);
            telemetry.addData("Tag Y", tagPose.getPosition().y);
        } else {
            telemetry.addLine("Tag: not visible");
        }
        telemetry.update();


    }

    @Override
    public void stop() {
        tags.stop();
        super.stop();

    }
}

