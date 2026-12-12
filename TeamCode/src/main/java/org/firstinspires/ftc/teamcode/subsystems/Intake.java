package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.variables.Constants;
import org.firstinspires.ftc.teamcode.variables.RobotVariables;

public class Intake {
    Servo lis;
    Servo ris;
    DcMotorEx intakeMotor;

    public final double WIPER_OPEN = 0.334;
    public final double WIPER_CLOSED = 1;

    public Intake(HardwareMap hwMap){
        lis=hwMap.get(Servo.class,"LIS");
        ris=hwMap.get(Servo.class,"RIS");

        intakeMotor=hwMap.get(DcMotorEx.class, "intake");
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        intakeMotor.setPower(0.0);
    }

    public double ticksToInches(double ticks){return ticks/(Constants.TICKS_PER_REVOLUTION / RobotVariables.WHEEL_CIRCUMFERENCE);}
    public double inchesToTicks(double inches){return inches*(Constants.TICKS_PER_REVOLUTION / RobotVariables.WHEEL_CIRCUMFERENCE);}

    public void setIntakePower (double power) {
        intakeMotor.setPower(1*power);
    }
    public double getIntakePower() {return intakeMotor.getPower();}


    public void wiperDown(boolean down, double x, double l){

        if(down){
            lis.setPosition(.094 +  (.580-.111) - 0.05 +x);
            ris.setPosition(.111 + 0.05 - x);
        } else {
            lis.setPosition(.094 - .268 - l);
            ris.setPosition(.580 + .268 + l);
        }
    }

}
