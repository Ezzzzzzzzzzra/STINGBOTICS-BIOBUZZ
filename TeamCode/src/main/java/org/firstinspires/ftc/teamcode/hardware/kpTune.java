package org.firstinspires.ftc.teamcode.hardware;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp
@Configurable
public class kpTune extends OpMode {
    Shooter shooter = new Shooter();
    public static double kP = 0.000414;
    public double kS = 0.086; //SET WITH TUNED VALUE
    public double kV = 0.0001632; //SET WITH TUNED VALUE
    public double goalRPM = 3200; /*SHOULD BE GREATEST EXPECTED RPM
    FOR EXAMPLE SHOOTING LARGE BALL FROM FAR*/



    double[] increments = {0.000001, 0.00001, 0.0001, 0.001, 0.01};
    int incrementIdx = 0; // starts at 0.001

    @Override

    public void init() {
        shooter.init(hardwareMap);

        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
    }

    @Override
    public void loop(){
        if(gamepad1.dpadRightWasPressed() && incrementIdx < 4){
            incrementIdx++;
        }else if(gamepad1.dpadLeftWasPressed() && incrementIdx > 0){
            incrementIdx--;
        }
        double currentStep = increments[incrementIdx];

        if (gamepad1.triangle) {
            goalRPM = 3200;
        }    else if (gamepad1.circle) {
            goalRPM = 2900; /* SHOULD BE LOWEST REALISTIC VALUE
            FOR EXAMPLE SHOOTING SMALL BALL FROM CLOSE*/
        }   else if(gamepad1.cross) {
            goalRPM = 0;
        }

        if(gamepad1.dpadUpWasPressed()) {kP += currentStep; }
        if(gamepad1.dpadDownWasPressed()) {kP -= currentStep; }

        double feedForward = (kV * goalRPM) + kS;
        double error = goalRPM - shooter.getRPM();
        double feedBack = error * kP;

        shooter.setPower(feedForward + feedBack);

        telemetry.addData("Step", "%.6f", currentStep);
        telemetry.addData("kP", "%.6f", kP);
        telemetry.addData("Error", error);
        telemetry.addData("RPM", shooter.getRPM());

    }
}



