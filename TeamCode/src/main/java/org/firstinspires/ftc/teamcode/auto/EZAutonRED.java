package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.pedropathing.follower.Follower;
import static com.pedropathing.ivy.groups.Groups.parallel;
import org.firstinspires.ftc.teamcode.hardware.Robot;
import org.firstinspires.ftc.teamcode.hardware.Shooter;
import org.firstinspires.ftc.teamcode.hardware.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;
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
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous
public class EZAutonRED extends OpMode {
    private Follower follower;
    Robot robot = new Robot();
    ElapsedTime timer = new ElapsedTime();
    Shooter shooter = new Shooter();
    Turret turret = new Turret();
    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(39.6,6.6, 180);
    private final Pose pose1 = p.of(25.89,6.6, 180);
    private final Pose pose2 = p.of(9.67, 6.6, 180);
    private final Pose pose3 = p.of(39.6, 6.6, 180);
    private final Pose pose4 = p.of(27, 8, 180);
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
                    shooter.setMotorRPM(3120);

                }),
                waitMs(400),
                instant(() -> robot.intake.setPower(1)),
                waitMs(6000),
                instant(()-> shooter.stopShooter()),
                instant(()-> robot.intake.setPower(0))
        );
    }

    private Command autoRoutine() {
        return sequential(
                shoot(),
                follow(follower, uno()),
                parallel(
                        follow(follower, dos()),
                        intake()
                ),
                follow(follower, tres()),
                shoot(),
                follow(follower, cuatro()),
                follow(follower, cinco()),
                follow(follower, seis())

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
    }

    @Override
    public void start() {
        rampup();
        robot.ballStopper.setPosition(0.42);
        robot.pinion.setPosition(1);
        robot.hood.setPosition(0.5);
        turret.setTargetDegrees(-225);
        schedule(autoRoutine());
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

    }

}
