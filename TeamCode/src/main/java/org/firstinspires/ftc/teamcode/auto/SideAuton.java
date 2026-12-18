package org.firstinspires.ftc.teamcode.auto;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.hardware.AutonPosStorage;
import org.firstinspires.ftc.teamcode.hardware.Robot;
import org.firstinspires.ftc.teamcode.hardware.Shooter;
import org.firstinspires.ftc.teamcode.hardware.Turret;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.teleop.DriveOpMode;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

/**
 * Same route as EZAuton, but works from either alliance.
 *
 * The route is written ONCE, in red field coordinates. When the auto starts,
 * every red pose is converted into "how far forward / left / turned is this
 * from the red start?" and that same offset is applied to the chosen side's
 * start pose. So blue drives the identical route, just from its own corner.
 *
 * Press X during init to switch side. Default is RED.
 */
@Autonomous(name = "Side Auton (Red/Blue)")
public class SideAuton extends OpMode {
    private Follower follower;
    Robot robot = new Robot();
    ElapsedTime timer = new ElapsedTime();
    Shooter shooter = new Shooter();
    Turret turret = new Turret();
    Gamepad previousGamepad1 = new Gamepad();
    Gamepad currentGamepad1 = new Gamepad();

    private final PoseFactory p = PoseFactory.degrees();

    // ---- Start poses for each side ----
    private final Pose RED_START = p.of(53.47728013029317, 7.231595614057394, 90);
    private final Pose BLUE_START = p.of(87.7, 134.25, 270);

    // ---- The route, written in RED field coordinates (same as EZAuton) ----
    private final Pose redPose1 = p.of(53.52932154271692, 15, 90);
    private final Pose redPose2 = p.of(28, 15, 90);
    private final Pose redPose3 = p.of(28, 98, 90);
    private final Pose redPose4 = p.of(10.5, 98, 90);

    public DriveOpMode.team currentSide = DriveOpMode.team.RED;

    // ---- Converting a red pose to the chosen side ----

    private Pose sideStart() {
        return currentSide == DriveOpMode.team.BLUE ? BLUE_START : RED_START;
    }

    /** Takes a pose from the red route and returns the matching pose for the chosen side. */
    private Pose forSide(Pose redPose) {
        // 1. Offset from the red start, measured in the robot's own frame
        //    (forward = the way the robot faces at the start, left = to its left).
        double dx = redPose.x() - RED_START.x();
        double dy = redPose.y() - RED_START.y();
        double cosR = Math.cos(RED_START.heading());
        double sinR = Math.sin(RED_START.heading());
        double forward = dx * cosR + dy * sinR;
        double left = -dx * sinR + dy * cosR;
        double turn = redPose.heading() - RED_START.heading();

        // 2. Apply that same forward / left / turn from the chosen side's start.
        Pose start = sideStart();
        double cosS = Math.cos(start.heading());
        double sinS = Math.sin(start.heading());
        double x = start.x() + forward * cosS - left * sinS;
        double y = start.y() + forward * sinS + left * cosS;
        double heading = wrap(start.heading() + turn);

        return new Pose(x, y, heading);
    }

    /** Keeps a heading (radians) between 0 and 2*PI, like p.of() gives for 0-360 degrees. */
    private double wrap(double radians) {
        double full = 2 * Math.PI;
        return ((radians % full) + full) % full;
    }

    // ---- Mechanism commands (same as EZAuton) ----

    public Command intake() {
        return sequential(
                instant(() -> shooter.setMotorRPM(-500)),
                instant(() -> robot.intake.setPower(1)),
                waitMs(6000),
                instant(() -> shooter.stopShooter()),
                instant(() -> robot.intake.setPower(0))
        );
    }

    public Command rampup() {
        return instant(() -> robot.ramp.setPosition(0.5));
    }

    public Command shoot() {
        return sequential(
                instant(() -> shooter.setPower(0.6)),
                waitMs(2000),
                instant(() -> robot.intake.setPower(1)),
                waitMs(700),
                instant(() -> shooter.stopShooter()),
                instant(() -> robot.intake.setPower(0)),
                instant(() -> turret.setTargetDegrees(0))
        );
    }

    // ---- Route ----

    private Command autoRoutine() {
        // Paths are built here (in start), after the side has been chosen in init.
        Pose start = sideStart();
        Pose pose1 = forSide(redPose1);
        Pose pose2 = forSide(redPose2);
        Pose pose3 = forSide(redPose3);
        Pose pose4 = forSide(redPose4);

        Path uno = line(start, pose1).linear(start, pose1);
        Path dos = line(pose1, pose2).linear(pose1, pose2);
        Path tres = line(pose2, pose3).linear(pose2, pose3);
        Path cuatro = line(pose3, pose4).linear(pose3, pose4);

        return sequential(
                rampup(),
                shoot(),
                follow(follower, uno),
                follow(follower, dos),
                follow(follower, tres),
                follow(follower, cuatro)
        );
    }

    // ---- OpMode ----

    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(sideStart());
        follower.update();
        robot.init(hardwareMap, timer);
        shooter.init(hardwareMap);
        turret.init(hardwareMap, timer);
        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
    }

    @Override
    public void init_loop() {
        previousGamepad1.copy(currentGamepad1);
        currentGamepad1.copy(gamepad1);

        if (currentGamepad1.x && !previousGamepad1.x) {
            if (currentSide == DriveOpMode.team.RED) {
                currentSide = DriveOpMode.team.BLUE;
            } else {
                currentSide = DriveOpMode.team.RED;
            }
            follower.setPose(sideStart());
        }

        follower.update();
        Pose cur = follower.pose();
        telemetry.addLine("Press X to switch side");
        telemetry.addData("side", currentSide);
        telemetry.addData("x", cur.x());
        telemetry.addData("y", cur.y());
        telemetry.addData("heading (deg)", Math.toDegrees(cur.heading()));
        telemetry.update();
    }

    @Override
    public void start() {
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
        AutonPosStorage.AutonSide = currentSide;

        Pose cur = follower.pose();
        telemetry.addData("side", currentSide);
        telemetry.addData("x", cur.x());
        telemetry.addData("y", cur.y());
        telemetry.addData("heading (deg)", Math.toDegrees(cur.heading()));
        telemetry.update();
    }
}
