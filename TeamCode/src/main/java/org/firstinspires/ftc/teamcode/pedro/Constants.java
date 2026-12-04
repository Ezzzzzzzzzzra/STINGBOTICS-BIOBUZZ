package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import java.util.OptionalDouble;

public class Constants {
    public static MecanumConfig driveConfig = new MecanumConfig(
            config ->{
                config.frontLeftName.set("motor_fl");
                config.backLeftName.set("motor_bl");
                config.frontRightName.set("motor_fr");
                config.backRightName.set("motor_br");
                config.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                config.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                config.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
                config.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
            }
    );
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.ticksPerUnit.set(OptionalDouble.of(924));
        c.xPodOffset.set(3.59251969);
        c.yPodOffset.set(6.21377953);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });
    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3301693176776395);
                Controller secondaryTranslationalForward = Controller.proportional(0.1219887405952371);
                Controller primaryTranslationalLateral = Controller.proportional(0.5132571566853846);
                Controller secondaryTranslationalLateral = Controller.proportional(0.18963480491143975);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01624257415189365));
                c.brake.set(Controller.proportionalFeedforward(0.013806188029109602));

                c.headingFeedback.set(Controller.proportional(5.993133477950489));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06727713346412328, 0.0035683511185560773));

                c.linearBrakeCoefficients.set(Matrix.diag(0.05961192943280712, 0.06746908087956552));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0022378688381964017, 0.0017425929578310055));

                c.maxAchievableForwardVelocity.set(74.85038529722974);
                c.maxAchievableStrafeVelocity.set(57.933695586713796);
                c.naturalForwardDeceleration.set(34.273444521825354);
                c.naturalStrafeDeceleration.set(55.98552022222264);
            }
    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, driveConfig),
                new Foresight(foresightConfig)
        );
    }
}