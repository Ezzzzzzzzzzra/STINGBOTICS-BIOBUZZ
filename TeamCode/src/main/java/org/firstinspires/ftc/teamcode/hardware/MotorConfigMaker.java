package org.firstinspires.ftc.teamcode.hardware;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.ArrayList;
import java.util.List;

/*
 * Lookup table maker.
 * 1. Put the robot on its start pose (StartX/StartY/StartHeading), init + start.
 * 2. Push the robot to a shooting spot. Odometry tracks the distance to the goal.
 * 3. In Panels, change MotorRPM and HoodPos until shots go in.
 * 4. Press dpad up to save {distance, rpm, hood} as a row. Rows show on telemetry
 *    ready to copy into Shooter.lookup.
 *
 * Shooter and intake are set only from Panels (MotorRPM, IntakePower). 0 = off.
 * Controls: dpad up = save row, dpad down = reset pose to start pose, dpad left = clear rows
 */
@TeleOp
@Configurable
public class MotorConfigMaker extends OpMode {
    // ---- change these live in Panels ----
    public static double MotorRPM = 0;
    public static double HoodPos = 0.5;
    public static double IntakePower = 0;
    public static boolean BlueAlliance = true;
    // start pose, defaults are the same as DriveOpMode's blue start
    double StartX = 87.7;
    double StartY = 134.25;
    double StartHeading = 270;
    public static double camera_pos = 0.9;
    public static double rampPos = 0.6;

    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();


    Shooter shooter = new Shooter();
    Robot robot = new Robot();
    Turret turret = new Turret();
    ElapsedTime timer = new ElapsedTime();

    Gamepad previousGamepad1 = new Gamepad();
    Gamepad currentGamepad1 = new Gamepad();

    // saved rows: {distance, rpm, hood}
    List<double[]> rows = new ArrayList<>();

    @Override
    public void init() {
        shooter.init(hardwareMap);
        follower = Constants.create(hardwareMap);
        robot.init(hardwareMap, timer);
        turret.init(hardwareMap, timer);
        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
        follower.setPose(p.of(StartX, StartY, StartHeading));
    }

    @Override
    public void start() {
        follower.setPose(p.of(StartX, StartY, StartHeading));
    }

    @Override
    public void loop() {
        previousGamepad1.copy(currentGamepad1);
        currentGamepad1.copy(gamepad1);

        follower.update();

        // servos follow the Panels values every loop
        robot.hood.setPosition(HoodPos);
        robot.cameraTilt.setPosition(camera_pos);

        robot.ramp.setPosition(rampPos);

        // intake follows IntakePower from Panels. 0 = off, negative = reverse.
        robot.intake.setPower(IntakePower);

        // shooter always follows MotorRPM from Panels. 0 = off.
        // (setMotorRPM(0) would still send kS power, so stop it fully instead)
        if (MotorRPM > 0) {
            shooter.setMotorRPM(MotorRPM);
        } else {
            shooter.stopShooter();
        }

        if (gamepad1.x){
            IntakePower = 1;
        }else if (gamepad1.b){
            IntakePower = 0;
        }

        // distance to the goal the turret would aim at (same far/close rule as Turret)
        turret.changeTarget(BlueAlliance ? Turret.Alliance.BLUE : Turret.Alliance.RED, follower);
        Pose robotPose = follower.pose();
        double distance = Math.hypot(turret.targetGoal.x() - robotPose.x(),
                turret.targetGoal.y() - robotPose.y());


        telemetry.addData("Distance to goal (in)", "%.1f", distance);
        telemetry.addData("Target RPM", MotorRPM);
        telemetry.addData("Shooter RPM", "%.0f", shooter.getRPM());
        telemetry.addData("Hood pos", HoodPos);
        telemetry.addData("Pose", "x %.1f  y %.1f  h %.0f",
                robotPose.x(), robotPose.y(), Math.toDegrees(robotPose.heading()));
        telemetry.addLine("---- lookup rows (dpad up = save) ----");
        for (double[] r : rows) {
            telemetry.addLine(String.format("{%.1f, %.0f, %.3f},", r[0], r[1], r[2]));
        }
        telemetry.update();
    }
}
