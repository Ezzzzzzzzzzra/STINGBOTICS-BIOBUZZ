package org.firstinspires.ftc.teamcode.hardware;

import android.util.Size;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.ExposureControl;
import org.firstinspires.ftc.robotcore.external.hardware.camera.controls.GainControl;
import org.firstinspires.ftc.robotcore.external.matrices.VectorF;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Quaternion;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterMemberMetadata;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterMetadata;
import org.firstinspires.ftc.vision.apriltag.AprilTagLibrary;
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

public class
AprilTag {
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
            136.73, 140.81, 164.6, 0);
    private YawPitchRollAngles cameraOrientation = new YawPitchRollAngles(AngleUnit.DEGREES,
            0, -53, 90, 0);

    private static final double MAX_ABS_ROLL_DEG = 90.0;
    private static final double MIN_PERCENT_FOUND = 50.0;


    // constructor
    public AprilTag(HardwareMap hardwareMap, Telemetry telemetry) {
        init(hardwareMap, telemetry);
    }


    public void init(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        aprilTagProcessor = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .setDrawCubeProjection(true)
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .setTagLibrary(upCellLibrary())
                .setCameraPose(cameraPosition, cameraOrientation)
                .build();

        VisionPortal.Builder builder = new VisionPortal.Builder();
        builder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));
        builder.setCameraResolution(new Size(640, 480));
        builder.addProcessor(aprilTagProcessor);

        visionPortal = builder.build();
    }

    // Quaternions for each CELL when it is UP (manual TU12 section 9.6, worked out by hand)
    private static final Quaternion SCORING_UP  = new Quaternion(0f, 0f, -0.2588f, 0.9659f, 0);
    private static final Quaternion AUDIENCE_UP = new Quaternion(0.9659f, -0.2588f, 0f, 0f, 0);

    // The 4 tags of one CELL, offset from the center of the opening (same numbers as the SDK)
    private static ArrayList<AprilTagClusterMemberMetadata> cellTags(int firstId) {
        float y = 7.1874f, z = -5.622f;
        double size = 3.25;
        ArrayList<AprilTagClusterMemberMetadata> m = new ArrayList<>();
        m.add(new AprilTagClusterMemberMetadata(firstId,     new VectorF(-6.50f, y, z), size));
        m.add(new AprilTagClusterMemberMetadata(firstId + 1, new VectorF(-2.75f, y, z), size));
        m.add(new AprilTagClusterMemberMetadata(firstId + 2, new VectorF( 2.75f, y, z), size));
        m.add(new AprilTagClusterMemberMetadata(firstId + 3, new VectorF( 6.50f, y, z), size));
        return m;
    }

    private static AprilTagClusterMetadata cell(int firstId, String name, float x, float y, Quaternion q) {
        return new AprilTagClusterMetadata(cellTags(firstId), name, name,
                new VectorF(x, y, 58.37f), DistanceUnit.INCH, q);
    }

    public static AprilTagLibrary upCellLibrary() {
        return new AprilTagLibrary.Builder()
                .addCluster(cell(30, "RED SCORING",   58.0f, 87.21f, SCORING_UP))
                .addCluster(cell(34, "RED AUDIENCE",  58.0f, 54.29f, AUDIENCE_UP))
                .addCluster(cell(38, "BLUE AUDIENCE", 83.5f, 54.29f, AUDIENCE_UP))
                .addCluster(cell(42, "BLUE SCORING",  83.5f, 87.21f, SCORING_UP))
                .build();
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
        telemetry.addLine(String.format("CELL %s (%d%% of tags)", c.metadata.name, c.percentClusterFound));
        telemetry.addLine(String.format("Range %.1f  in Bearing %.1f deg  Yaw %.1f deg", c.ftcPose.range, c.ftcPose.bearing, c.ftcPose.yaw));
        telemetry.addLine(String.format("Roll %.1f deg (|roll| <90 = scorable)",
                c.ftcPose.roll));
    }

    public Pose3D correctRobotPosition() {
        AprilTagClusterDetection best = null;
        for (AprilTagDetection d : detectedTags) {
            if (!(d instanceof AprilTagClusterDetection)) continue;
            AprilTagClusterDetection c = (AprilTagClusterDetection) d;
            if (c.ftcPose == null || c.robotPose == null) continue;
            if (Math.abs(c.ftcPose.roll) >= MAX_ABS_ROLL_DEG) continue;
            if (c.percentClusterFound < MIN_PERCENT_FOUND) continue;
            if (best == null || c.ftcPose.range < best.ftcPose.range) best = c;
        }
        return best == null ? null : best.robotPose;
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


