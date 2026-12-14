package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;


import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;

@TeleOp(name = "AprilTag Test", group = "Test")
public class AprilTagTest extends LinearOpMode {
    Robot robot = new Robot();
    private static final boolean IS_RED_ALLIANCE = false; // change for blue

    @Override
    public void runOpMode() {
        robot.init(hardwareMap, new ElapsedTime());
        AprilTag tags = new AprilTag(hardwareMap, telemetry);   // 1. set up camera + detector
        robot.cameraTilt.setPosition(0.848);
        // 2. During init, keep trying to lock exposure until the camera is streaming.
        //    These numbers are starting guesses; check your camera's real limits.
        boolean exposureSet = false;
        while (!isStarted() && !isStopRequested()) {
            if (!exposureSet) exposureSet = tags.setManualExposure(6, 250);
            telemetry.addData("Camera", exposureSet ? "Ready" : "Starting...");
            telemetry.update();
        }

        waitForStart();

        while (opModeIsActive()) {
            tags.update();                                                    // 3. refresh detections
            AprilTagClusterDetection cell = tags.getBestCell(IS_RED_ALLIANCE); // 4. pick target (or null)
            tags.displayCellTelemetry(cell);                                  // 5. show it
            telemetry.update();
        }

        tags.stop();                                                          // 6. release camera
    }
}