package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

//import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

@TeleOp(name="Main", group="Linear OpMode")
public class Main extends LinearOpMode {

    final private double MAX_DRIVE_POWER = 0.5;
    final private double OUTTAKE_SPEED = 0.8;
    //final private double HEADING_THRESHOLD = 1;
    //final private double Kp = 0.015;
    //boolean private turning = false;

    @Override
    public void runOpMode() {

        DcMotor motorLeft = hardwareMap.get(DcMotor.class, "driveLeft");
        DcMotor motorRight = hardwareMap.get(DcMotor.class, "driveRight");
        DcMotor frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        DcMotor frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");
        DcMotor outtake = hardwareMap.get(DcMotor.class, "outtake");
        Servo ramp = hardwareMap.get(Servo.class, "ramp");
        IMU imu = hardwareMap.get(IMU.class, "imu");

        outtake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        outtake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorRight.setDirection(DcMotor.Direction.REVERSE);

        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.FORWARD;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.UP;
        RevHubOrientationOnRobot orientationOnRobot =
                new RevHubOrientationOnRobot(logoDirection, usbDirection);
        imu.initialize(new IMU.Parameters(orientationOnRobot));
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
            //double horizontalInput = 0.0;
            double strafe = MAX_DRIVE_POWER * gamepad1.left_stick_x;
            double vertical = MAX_DRIVE_POWER * gamepad1.left_stick_y;
            double turn = MAX_DRIVE_POWER * gamepad1.right_stick_x;

            /*if (Math.abs(turn) < 0.25) {
                turn = 0;
            }*/
            /*if (!turning) {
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
            }*/

            if (gamepad1.right_trigger >= 0.02) {
                intake.setPower(MAX_DRIVE_POWER);
            } else if (gamepad1.left_trigger >= 0.02) {
                intake.setPower(-MAX_DRIVE_POWER);
            } else {
                intake.setPower(0);
            }
            double outtakePower = 0;
            if (gamepad1.left_bumper) {
                outtake.setPower(OUTTAKE_SPEED);
                ramp.setPosition(0.5);
            } else if (gamepad1.right_bumper) {
                outtake.setPower(-OUTTAKE_SPEED);
                ramp.setPosition(-0.5);
            } else {
                outtake.setPower(outtakePower);
            }

            double[] motors = normalize(vertical, strafe, turn);
            frontLeft.setPower(motors[0]);
            motorLeft.setPower(motors[1]);
            frontRight.setPower(motors[2]);
            motorRight.setPower(motors[3]);

            YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
            double heading = orientation.getYaw(AngleUnit.DEGREES);
            double pitch = orientation.getPitch(AngleUnit.DEGREES);
            double roll = orientation.getRoll(AngleUnit.DEGREES);

            telemetry.addData("heading", (int)heading);
            telemetry.addData("pitch", (int)pitch);
            telemetry.addData("roll", (int)roll);
            telemetry.addData("v", vertical);
            telemetry.addData("s", strafe);
            telemetry.addData("t", turn);
            int ticks = outtake.getCurrentPosition();
            telemetry.addData("Ticks", ticks);
            telemetry.update();
            telemetry.update();

        }
    }
    private double[] normalize(double y, double x, double r) {
        double fl = y - x - r;
        double bl = y + x - r;
        double fr = y + x + r;
        double br = y - x + r;

        double mv = Math.max(Math.max(Math.abs(fl), Math.max(Math.abs(bl), Math.abs(fr))), Math.max(Math.abs(br), 1.0));
        fl /= mv;
        bl /= mv;
        fr /= mv;
        br /= mv;
        return new double[]{fl, bl, fr, br};
    }
    /*public void turnToAbsoluteHeading(double targetHeading) {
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
    }*/
}