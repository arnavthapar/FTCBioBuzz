package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

//import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name="AutoTimer", group="Linear OpMode")
public class AutoTimer extends LinearOpMode {
    DcMotor motorLeft;
    DcMotor motorRight;
    DcMotor frontLeft;
    DcMotor frontRight;


    @Override
    public void runOpMode() {

        motorLeft = hardwareMap.get(DcMotor.class, "driveLeft");
        motorRight = hardwareMap.get(DcMotor.class, "driveRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        motorLeft.setDirection(DcMotor.Direction.REVERSE);

        final int sleepTime = 500; // ms
        waitForStart();
        /*
         * Control Hub
         * 0: intake
         * 1: driveRight
         * 2: frontRight
         * Expansion Hub
         * 0: driveLeft
         * 1: frontLeft
         */

        frontLeft.setPower(-0.5);
        motorLeft.setPower(-0.5);
        frontRight.setPower(0.5);
        motorRight.setPower(0.5);
        sleep(sleepTime);
        // Prevent gliding
        frontLeft.setPower(-0.3);
        motorLeft.setPower(-0.3);
        frontRight.setPower(0.3);
        motorRight.setPower(0.3);
        sleep(50);

        frontLeft.setPower(0);
        motorLeft.setPower(0);
        frontRight.setPower(0);
        motorRight.setPower(0);

    }
}