package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

//import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name="Fixed", group="Linear OpMode")
public class Fixed extends LinearOpMode {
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
    @Override
    public void runOpMode() {

        motorLeft = hardwareMap.get(DcMotor.class, "driveLeft");
        motorRight = hardwareMap.get(DcMotor.class, "driveRight");
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        intake = hardwareMap.get(DcMotor.class, "intake");

        frontRight.setDirection(DcMotor.Direction.REVERSE);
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

            telemetry.addData("fl: ", frontLeft.getPower());
            telemetry.addData("fr: ", frontRight.getPower());
            telemetry.addData("bl: ", motorLeft.getPower());
            telemetry.addData("br: ", motorRight.getPower());
            telemetry.addData("intake: ", intake.getPower());
            telemetry.update();

        }
    }
}