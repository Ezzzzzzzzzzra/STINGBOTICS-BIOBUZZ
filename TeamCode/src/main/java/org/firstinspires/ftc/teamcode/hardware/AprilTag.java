package org.firstinspires.ftc.teamcode.hardware;

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.ExposureControl;
import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.GainControl;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterMetadata;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class AprilTag {
    public AprilTagProcessor aprilTagProcessor;
    public VisionPortal visionPortal;
    public List<AprilTagDetection> detectedTags = new ArrayList<>();
    public Telemetry telemetry;

    /**
     * Variables to store the position and orientation of the camera on the robot. Setting these
     * values requires a definition of the axes of the camera and robot:
     * <p>
     * Camera axes:
     * Origin location: Center of the lens
     * Axes orientation: +x right, +y down, +z forward (from camera's perspective)
     * <p>
     * Robot axes (this is typical, but you can define this however you want):
     * Origin location: Center of the robot at field height
     * Axes orientation: +x right, +y forward, +z upward
     * <p>
     * Position:
     * If all values are zero (no translation), that implies the camera is at the center of the
     * robot. Suppose your camera is positioned 5 inches to the left, 7 inches forward, and 12
     * inches above the ground - you would need to set the position to (-5, 7, 12).
     * <p>
     * Orientation:
     * If all values are zero (no rotation), that implies the camera is pointing straight up. In
     * most cases, you'll need to set the pitch to -90 degrees (rotation about the x-axis), meaning
     * the camera is horizontal. Use a yaw of 0 if the camera is pointing forwards, +90 degrees if
     * it's pointing straight left, -90 degrees for straight right, etc. You can also set the roll
     * to +/-90 degrees if it's vertical, or 180 degrees if it's upside-down.
     */
    private final Position cameraPosition = new Position(DistanceUnit.MM,
            136.73, 140.81, 330, 0);
    private YawPitchRollAngles cameraOrientation = new YawPitchRollAngles(AngleUnit.DEGREES,
            0, -60, 90, 0);

    private static final double MAX_ABS_ROLL_DEG = 90.0;
    private static final double MIN_PERCENT_FOUND = 50.0;


    public void init(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        aprilTagProcessor = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setOutputUnits(DistanceUnit.CM, AngleUnit.DEGREES)
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .setCameraPose(cameraPosition, cameraOrientation)
                .build();

        VisionPortal.Builder builder = new VisionPortal.Builder();
        builder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));
        builder.setCameraResolution(new Size(640, 480));
        builder.addProcessor(aprilTagProcessor);

        visionPortal = builder.build();
    }

    public void update() {

        detectedTags = aprilTagProcessor.getDetections();
    }

    public AprilTagClusterDetection getBestCell(boolean isRedAlliance) {
        char want = isRedAlliance ? 'R' : 'B';
        AprilTagClusterDetection best = null;


        for (AprilTagDetection d : detectedTags) {
            if (!(d instanceof AprilTagClusterDetection)) continue;
            AprilTagClusterDetection c = (AprilTagClusterDetection) d;


            if (c.metadata == null || c.metadata.name == null) continue;

            if (c.metadata.name.charAt(0) != want) continue;

            if (c.ftcPose == null) continue;
            if (Math.abs(c.ftcPose.roll) >= MAX_ABS_ROLL_DEG) continue;

            if (c.percentClusterFound < MIN_PERCENT_FOUND) continue;


            if (best == null || c.ftcPose.range < best.ftcPose.range) best = c;
        }
        return best;
    }

    public void displayCellTelemetry(AprilTagClusterDetection c) {
        if (c == null) {
            telemetry.addLine("No scorable CELL in view");
            return;
        }
        telemetry.addLine(String.format("CELL %s (%.0f%% of tags)", c.metadata.name, c.percentClusterFound));
        telemetry.addLine(String.format("Range %.1f  in Bearing %.1f deg  Yaw n%.1f deg", c.ftcPose.range, c.ftcPose.bearing, c.ftcPose.yaw));
        telemetry.addLine(String.format("Roll %.1f deg (|roll| <90 = scorable)",
                c.ftcPose.roll));
    }

    public boolean setManualExposure(int exposureMS, int gain) {
        if (visionPortal == null) return false;
        if (visionPortal.getCameraState() != VisionPortal.CameraState.STREAMING)
            return false;

        try {
            ExposureControl exposure = visionPortal.getCameraControl(ExposureControl.class);
            if (exposure != null) {
                if (exposure.getMode() != ExposureControl.Mode.Manual) {
                    exposure.setMode(ExposureControl.Mode.Manual);
                }
                exposure.setExposure(exposureMS, TimeUnit.MILLISECONDS);
            }
            GainControl gainControl = visionPortal.getCameraControl(GainControl.class);
            if (gainControl != null) {
                gainControl.setGain(gain);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }


        public void stop() {
            if (visionPortal != null) visionPortal.close();
        }
    }

