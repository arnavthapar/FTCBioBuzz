package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

//import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name="Main", group="Linear OpMode")
public class Main extends LinearOpMode {
    DcMotor motorLeft;
    DcMotor motorRight;
    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor intake;

    double maxDrivePower = 0.5;
    double verticalInput = 0.0;
    double horizontalInput = 0.0;
    double strafe = 0.0;

    @Override
    public void runOpMode() {

        motorLeft = hardwareMap.get(DcMotor.class, "driveLeft");
        motorRight = hardwareMap.get(DcMotor.class, "driveRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        intake = hardwareMap.get(DcMotor.class, "intake");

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

        while (opModeIsActive()) {
            verticalInput = maxDrivePower * gamepad1.left_stick_y;
            strafe = maxDrivePower * gamepad1.left_stick_x;
            horizontalInput = maxDrivePower * -gamepad1.right_stick_x;
            if (gamepad1.right_trigger >= 0.1) {
                intake.setPower(maxDrivePower);
            } else if (gamepad1.left_trigger >= 0.1) {
                intake.setPower(-maxDrivePower);
            } else {
                intake.setPower(0);
            }

            frontLeft.setPower(Math.min(1, horizontalInput + strafe + verticalInput));
            motorLeft.setPower(Math.min(1, horizontalInput - strafe + verticalInput));
            frontRight.setPower(Math.min(1, horizontalInput - strafe + verticalInput));
            motorRight.setPower(Math.min(1, horizontalInput + strafe - verticalInput));

        }
    }
}