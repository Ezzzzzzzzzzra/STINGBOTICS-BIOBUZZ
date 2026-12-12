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
                Controller primaryTranslationalForward = Controller.proportional(0.3567681876869704);
                Controller secondaryTranslationalForward = Controller.proportional(0.13181631232878838);
                Controller primaryTranslationalLateral = Controller.proportional(0.41340060349175356);
                Controller secondaryTranslationalLateral = Controller.proportional(0.1527404767226356);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.014554953967287164));
                c.brake.set(Controller.proportionalFeedforward(0.012371710872194089));

                c.headingFeedback.set(Controller.proportional(6.392230395304632));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06109293829639983, 0.004209291801752452));

                c.linearBrakeCoefficients.set(Matrix.diag(0.11971281760427127, 0.0574638554622626));
                c.quadraticBrakeCoefficients.set(Matrix.diag(6.51870921047498E-4, 0.0018437551658004518));

                c.maxAchievableForwardVelocity.set(74.43090238825184);
                c.maxAchievableStrafeVelocity.set(56.74149647476249);
                c.naturalForwardDeceleration.set(41.1028229322228);
                c.naturalStrafeDeceleration.set(53.115756712588286);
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