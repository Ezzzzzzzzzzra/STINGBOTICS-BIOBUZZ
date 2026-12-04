package org.firstinspires.ftc.teamcode.hardware;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

//combines two motors into one, for things like two motors driving a shooter or arm
public class Shooter{
    double power = 0;
    double velocity;
    DcMotorEx.RunMode mode;
    DcMotorEx m1, m2;

    private double encoderPPR = 28;
    private double gearRatio = 1;

    public double[][] lookup =  {
      //  {distance, shootervelocty, aim},
        //{22.5,,},
    };



    public double kS = 0.065249, kV = 0.000152, kP = 0.001; //SET WITH TUNED VALUES

    public void init(HardwareMap hwMap) {
        m1 = hwMap.get(DcMotorEx.class, "shootLeft");
        m2 = hwMap.get(DcMotorEx.class, "shootRight");
        m1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        m2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        m2.setDirection(DcMotorSimple.Direction.REVERSE);

    }

    public double getPower() {
        return power;
    }
    public void setPower(double power) {
        this.power = power;
        m1.setPower(power);
        m2.setPower(power);
    }
    public void setVelocity(double velocity){
        this.velocity = velocity;
        m1.setVelocity(velocity);
        m2.setVelocity(velocity);
    }
    public void stopShooter(){
        m1.setPower(0);
        m2.setPower(0);

    }
    public void setMotorRPM(double targetRpm){
        double error = targetRpm - getRPM();
        double ff = (kV + targetRpm + kS);
        double fb = error * kP;
        double power = ff + fb;
        setPower(power);
    }
    //gets whichever velocity is larger, in case one of them has no encoder
    public double getVelocity() {
        if (Math.abs(m1.getVelocity()) > Math.abs(m2.getVelocity())) {
            velocity = m1.getVelocity();
        } else {
            velocity = m2.getVelocity();
        }
        return velocity;
    }
    public double getLeftVel(){
        this.velocity
    }

    public double[] getBothVelocity() {
        double velocity1 = m1.getVelocity();
        double velocity2 = m2.getVelocity();

        return new double[]{velocity1,velocity2};
    }
        public double getRPM(){
        return ((getVelocity()/encoderPPR) * 60)/gearRatio;

    }
}
