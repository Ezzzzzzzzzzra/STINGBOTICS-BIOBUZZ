package org.firstinspires.ftc.teamcode.hardware;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.math.Pose;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;

// Push-test for the odometry pods. No motors are powered.
// Push forward -> x goes up. Push left -> y goes up. Turn counterclockwise -> heading goes up.
@TeleOp(name = "Odo Test", group = "Test")
public class OdoTest extends OpMode {
    PinpointLocalizer localizer;

    @Override
    public void init() {
        // Same config as the real robot, so this tests what DriveOpMode uses
        localizer = new PinpointLocalizer(hardwareMap, Constants.localizerConfig);
        telemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
    }

    @Override
    public void start() {
        localizer.setPose(Pose.zero());
    }

    @Override
    public void loop() {
        // press A to reset back to 0,0,0
        if (gamepad1.aWasPressed()) {
            localizer.setPose(Pose.zero());
        }

        localizer.update();
        Pose pose = localizer.pose();

        telemetry.addData("x (in)", "%.2f", pose.x());
        telemetry.addData("y (in)", "%.2f", pose.y());
        telemetry.addData("heading (deg)", "%.1f", Math.toDegrees(pose.heading()));
        telemetry.addLine("A = reset to 0,0,0");
    }
}
