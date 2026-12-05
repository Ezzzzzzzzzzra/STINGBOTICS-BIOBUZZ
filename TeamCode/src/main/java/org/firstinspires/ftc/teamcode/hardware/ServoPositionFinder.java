package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

@TeleOp
public class ServoPositionFinder extends LinearOpMode {

    @Override
    public void runOpMode() {
        // 5-turn servo: 0 -> 1 is 1800 degrees, so keep steps small
        final double FINE_STEP = 0.001;   // ~1.8 degrees  (D-pad up/down)
        final double COARSE_STEP = 0.01;  // ~18 degrees   (bumpers)

        ServoImplEx myServo = hardwareMap.get(ServoImplEx.class, "ballStopper");
        // goBILDA 5-turn servos use 500-2500 us; the hub default (600-2400) cuts off part of the travel
        myServo.setPwmRange(new PwmControl.PwmRange(500, 2500));

        // Start in the middle and DON'T move the servo until Start is pressed,
        // so it doesn't spin several turns into the mechanism on Init
        double servoPosition = 0.5;

        telemetry.addLine("D-pad up/down = small step, bumpers = big step");
        telemetry.addLine("Servo will go to 0.5 when you press Start");
        telemetry.update();

        waitForStart();

        boolean upWas = false, downWas = false, rbWas = false, lbWas = false;

        while (opModeIsActive()) {
            // Only move once per press (not every loop while held)
            if (gamepad1.dpad_up && !upWas)         servoPosition += FINE_STEP;
            if (gamepad1.dpad_down && !downWas)     servoPosition -= FINE_STEP;
            if (gamepad1.right_bumper && !rbWas)    servoPosition += COARSE_STEP;
            if (gamepad1.left_bumper && !lbWas)     servoPosition -= COARSE_STEP;

            upWas = gamepad1.dpad_up;
            downWas = gamepad1.dpad_down;
            rbWas = gamepad1.right_bumper;
            lbWas = gamepad1.left_bumper;

            servoPosition = Range.clip(servoPosition, 0, 1);
            myServo.setPosition(servoPosition);

            telemetry.addData("Servo position", "%.3f", servoPosition);
            telemetry.addData("Approx degrees from 0", "%.0f", servoPosition * 1800);
            telemetry.update();
        }
    }
}
