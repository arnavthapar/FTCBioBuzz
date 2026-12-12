package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

//import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

@TeleOp(name="Main", group="Linear OpMode")
public class Main extends LinearOpMode {
    DcMotor motorLeft;
    DcMotor motorRight;
    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor intake;

    final double maxDrivePower = 0.5;
    double verticalInput = 0.0;
    //double horizontalInput = 0.0;
    double strafe = 0.0;
    double turn = 0.0;
    IMU imu;
    final double HEADING_THRESHOLD = 1;
    final double Kp = 0.015;
    boolean turning = false;

    @Override
    public void runOpMode() {

        motorLeft = hardwareMap.get(DcMotor.class, "driveLeft");
        motorRight = hardwareMap.get(DcMotor.class, "driveRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        intake = hardwareMap.get(DcMotor.class, "intake");

        frontRight.setDirection(DcMotor.Direction.REVERSE);
        imu = hardwareMap.get(IMU.class, "imu");

        // Adjust UP and FORWARD to match how your Control Hub is mounted
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.FORWARD;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.UP;

        RevHubOrientationOnRobot orientationOnRobot =
                new RevHubOrientationOnRobot(logoDirection, usbDirection);

        imu.initialize(new IMU.Parameters(orientationOnRobot));
        // Optional: Reset yaw to 0 before starting
        imu.resetYaw();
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
            strafe = maxDrivePower * gamepad1.left_stick_x;
            verticalInput = maxDrivePower * gamepad1.left_stick_y;
            turn = maxDrivePower * gamepad1.right_stick_x;
            if (!turning) {
                if (gamepad1.a) {
                    turning = true;
                    turnToAbsoluteHeading(0);
                } else if (gamepad1.b) {
                    turning = true;
                    turnToAbsoluteHeading(90);
                } else if (gamepad1.y) {
                    turning = true;
                    turnToAbsoluteHeading(180);
                } else if (gamepad1.x) {
                    turning = true;
                    turnToAbsoluteHeading(270);
                }
            }
            if (gamepad1.right_trigger >= 0.02) {
                intake.setPower(maxDrivePower);
            } else if (gamepad1.left_trigger >= 0.02) {
                intake.setPower(-maxDrivePower);
            } else {
                intake.setPower(0);
            }

            frontLeft.setPower(Math.max(-1, verticalInput - strafe - turn));
            motorLeft.setPower(Math.max(-1, verticalInput + strafe - turn));
            frontRight.setPower(Math.min(1,verticalInput + strafe + turn));
            motorRight.setPower(Math.min(1, verticalInput - strafe + turn));

            YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
            double heading = orientation.getYaw(AngleUnit.DEGREES);
            double pitch = orientation.getPitch(AngleUnit.DEGREES);
            double roll = orientation.getRoll(AngleUnit.DEGREES);
            telemetry.addData("heading", (int)heading);
            telemetry.addData("pitch", (int)pitch);
            telemetry.addData("roll", (int)roll);
            telemetry.update();

        }
    }
    public void turnToAbsoluteHeading(double targetHeading) {
        double power = 0;
        while (opModeIsActive()) {
            double currentHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            double error = targetHeading - currentHeading;

            while (error > 180)  error -= 360;
            while (error <= -180) error += 360;

            if (Math.abs(error) <= HEADING_THRESHOLD) {
                break;
            }

            power = Math.max(-0.5, Math.min(0.5, error * Kp));

            frontLeft.setPower(power);
            motorLeft.setPower(power);
            frontRight.setPower(-power);
            motorRight.setPower(-power);
        }

        frontLeft.setPower(0);
        motorLeft.setPower(0);
        frontRight.setPower(0);
        motorRight.setPower(0 );
        turning = false;
    }
}