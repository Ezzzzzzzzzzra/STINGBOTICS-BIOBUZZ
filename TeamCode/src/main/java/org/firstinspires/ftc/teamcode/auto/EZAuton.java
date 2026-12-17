package org.firstinspires.ftc.teamcode.auto;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.pedropathing.follower.Follower;
import static com.pedropathing.ivy.groups.Groups.parallel;

import org.firstinspires.ftc.teamcode.hardware.AutonPosStorage;
import org.firstinspires.ftc.teamcode.hardware.Robot;
import org.firstinspires.ftc.teamcode.hardware.Shooter;
import org.firstinspires.ftc.teamcode.hardware.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.teleop.DriveOpMode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.instant;

import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous
public class EZAuton extends OpMode {
    private Follower follower;
    Robot robot = new Robot();
    ElapsedTime timer = new ElapsedTime();
    Gamepad previousGamepad1 = new Gamepad();
    Gamepad currentGamepad1 = new Gamepad();
    Drivetrain drivetrain;
    Gamepad previousGamepad2 = new Gamepad();
    Gamepad currentGamepad2 = new Gamepad();
    public DriveOpMode.team currentSide = DriveOpMode.team.UNKNOWN;
    Shooter shooter = new Shooter();
    Turret turret = new Turret();
    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(53.52932154271692,7.169171142578125, 90);
    private final Pose pose1 = p.of(53.52932154271692,15, 90);
    private final Pose pose2 = p.of(28, 15, 90);
    private final Pose pose3 = p.of(28, 98, 90);
    private final Pose pose4 = p.of(10.5, 98, 90);
    private final Pose pose5 = p.of(27, 103, 90);
    private final Pose pose6 = p.of(11, 105, 90);
    private final Pose controlPose1 = p.of(31.81, 48.92, 140);
    private final Pose controlPose2 = p.of(23.6, 24.6991614, 45);

    public Command intake(){
        return sequential(
                instant (() -> shooter.setMotorRPM(-500)),
                instant (() -> robot.intake.setPower(1)),
                waitMs(6000),
                instant (() -> shooter.stopShooter()),
                instant (() -> robot.intake.setPower(0))
        );
    }

    public Command rampdown(){
        return sequential(
                instant(() -> {
                    robot.ramp.setPosition(0.36);
                })
        );
    }
    public Command rampup(){
        return sequential(
                instant(() -> {
                    robot.ramp.setPosition(0.5);
                })
        );
    }
    public Command shoot(){
        return sequential(
                instant(() -> {
                    shooter.setPower(0.6);

                }),
                waitMs(2000),
                instant(() -> robot.intake.setPower(1)),
                waitMs(700),
                instant(()-> shooter.stopShooter()),
                instant(()-> robot.intake.setPower(0)),
                instant(()-> turret.setTargetDegrees(0))
        );
    }

    private Command autoRoutine() {
        return sequential(
                shoot(),
                follow(follower, uno()),
                follow(follower, dos()),
                follow(follower, tres()),
                follow(follower, cuatro())

        );
    }
    private Path uno() {
        return line(startPose, pose1).linear(startPose,pose1);


    }
    private Path dos(){

        return line(pose1, pose2).linear(pose1, pose2);
    }
    private Path tres(){

        return line(pose2, pose3).linear(pose2, pose3);
    }
    private Path cuatro(){
        return line(pose3, pose4).linear(pose3,pose4);
    }

    private Path cinco(){
        return line(pose4,pose5).linear(pose4,pose5);
    }
    private Path seis(){
        return line(pose5, pose6).linear(pose5,pose6);
    }

    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
        robot.init(hardwareMap, timer);;
        shooter.init(hardwareMap);
        turret.init(hardwareMap, timer);
        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
    }
    public void init_loop(){
        previousGamepad1.copy(currentGamepad1);
        currentGamepad1.copy(gamepad1);
        if (currentGamepad1.x && !previousGamepad1.x) {

            if (currentSide == DriveOpMode.team.RED) {
                currentSide = DriveOpMode.team.BLUE;
                follower.setPose(p.of(87.7, 134.25, 270));
            } else {
                currentSide = DriveOpMode.team.RED;
                follower.setPose(p.of(53.47728013029317, 7.231595614057394, 90));
            }


        }
        telemetry.addLine("INIT LOOP RUNNING");
        telemetry.addData("current side",currentSide);
        telemetry.update();
    }

    @Override
    public void start() {
        rampup();
        robot.ballStopper.setPosition(0.42);
        robot.pinion.setPosition(1);
        robot.hood.setPosition(0.5);
        turret.setTargetDegrees(-5);
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        AutonPosStorage.AutonChangePos = follower.pose();
        AutonPosStorage.AutonPosChanges = true;

    }

}
