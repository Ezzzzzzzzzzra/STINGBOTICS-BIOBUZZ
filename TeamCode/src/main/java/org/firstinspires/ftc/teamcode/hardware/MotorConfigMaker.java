package org.firstinspires.ftc.teamcode.hardware;





import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp
@Configurable
public class MotorConfigMaker extends OpMode {
    private Follower follower;
    public static double MotorRPM= 0;
    /*
    public static double hood_angle = 0.65;
    public static double pinion_pos = 1;
    public static double stopper_pos = 0.425;*/
    public static double ramp_pos = 0.5;
    public static double camera_pos;

    boolean shitza = false;
    boolean shooterRunning = false;

    Shooter shooter = new Shooter();
    Robot robot = new Robot();
    ElapsedTime timer = new ElapsedTime();

    Gamepad previousGamepad1 = new Gamepad();
    Gamepad currentGamepad1 = new Gamepad();

    Gamepad previousGamepad2 = new Gamepad();
    Gamepad currentGamepad2 = new Gamepad();




    public void init() {
        shooter.init(hardwareMap);
        follower = Constants.create(hardwareMap);
        robot.init(hardwareMap, timer);
        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
    }

    @Override
    public void loop() {
        previousGamepad1.copy(currentGamepad1);
        currentGamepad1.copy(gamepad1);
        previousGamepad2.copy(currentGamepad2);
        currentGamepad2.copy(gamepad2);

        /*robot.rightHood.setPosition(hood_angle);
        robot.pinion.setPosition(pinion_pos);
        robot.ballStopper.setPosition(stopper_pos);
        robot.ramp.setPosition(ramp_pos);*/

        robot.cameraTilt.setPosition(camera_pos);

        if(gamepad1.rightTriggerWasPressed()) {
            if (shitza) {
                robot.intake.setPower(0);
                shitza = false;
            } else {
                robot.intake.setPower(1);
                shitza = true;
            }
        }
            if(gamepad1.leftTriggerWasPressed()) {
                if (shitza) {
                    robot.intake.setPower(0);
                    shitza = false;
                } else {
                    robot.intake.setPower(-1);
                    shitza = true;
                }
            }
            if(gamepad1.b && !previousGamepad1.b){
                shooterRunning = !shooterRunning;
            }
            if(gamepad1.aWasPressed()){
                shooterRunning = false;
                shooter.stopShooter();
            }

            if (shooterRunning) {
                shooter.setMotorRPM(MotorRPM);
            } else {
                shooter.stopShooter();
            }
        /*ManualDrive.driveOrHold(
                follower,
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                -gamepad1.right_stick_x

        );*/

        if(gamepad1.square && !previousGamepad1.square ) {
            robot.intake.setPower(1);
        }else if (gamepad1.cross && !previousGamepad1.cross){
                robot.intake.setPower(0);
            }





        follower.update();
        telemetry.addLine("----------------");
        telemetry.addData("Shooter RPM", shooter.getRPM());
        telemetry.addData("Camara Position" , robot.cameraTilt.getPosition());
        telemetry.addLine("----------------");
       // telemetry.addData("Hood" , hood_angle);
        //telemetry.addData("leftHood pos", robot.leftHood.getPosition());
        telemetry.addData("righthood pos", robot.rightHood.getPosition());
        telemetry.addData("lefthood pos", robot.leftHood.getPosition());
        telemetry.addData("pinion position", robot.pinion.getPosition());
        telemetry.addData("camara tilt" , robot.cameraTilt.getPosition());

        telemetry.update();

    }}



