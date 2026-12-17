package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

//import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name="Auto", group="Linear OpMode")
public class Auto extends LinearOpMode {
    private DcMotor motorLeft;
    private DcMotor motorRight;
    private DcMotor frontLeft;
    private DcMotor frontRight;

    @Override
    public void runOpMode() {
        motorLeft = hardwareMap.get(DcMotor.class, "driveLeft");
        motorRight = hardwareMap.get(DcMotor.class, "driveRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        motorLeft.setDirection(DcMotor.Direction.REVERSE);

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
        final int TIME = 500;
        double SPEED = 0.5;

        forward(SPEED);
        sleep(TIME);
        for (int i = 0; i < 20; i++) {
            SPEED -= 0.05;
            forward(SPEED);
            sleep(5);
        }
        forward(SPEED);
        sleep(TIME);
        for (int i = 0; i < 10; i++) {
            SPEED += 0.05;
            forward(SPEED);
            sleep(5);
        }
        forward(0);
    }
    private void forward(double S) {
        frontLeft.setPower(S);
        motorLeft.setPower(S);
        frontRight.setPower(S);
        motorRight.setPower(S);
    }
}