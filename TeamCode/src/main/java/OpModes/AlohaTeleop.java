package OpModes;


import com.acmerobotics.dashboard.config.Config;
import com.arcrobotics.ftclib.drivebase.MecanumDrive;
import com.arcrobotics.ftclib.gamepad.GamepadEx;
import com.arcrobotics.ftclib.gamepad.GamepadKeys;
import com.arcrobotics.ftclib.hardware.motors.Motor;

import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareDevice;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import Controllers.ActionsController;
import Controllers.BaseController;
import Controllers.ExtendController;

@Config
@TeleOp(name = "Main Teleop",group = "Competition")
public class AlohaTeleop extends LinearOpMode {
    private ActionsController actionsController;
    private BaseController baseController;

    private GamepadEx driver1;
    private GamepadEx driver2;

    private boolean isIntakeTaken = false;
    private boolean isExtended = false;
    private boolean isIntakeOpen = false;

    public static double liftChangeSpeed = 3000;

    public double extendLenght = 0f;
    public static double extendSpeed = 7;

    private boolean isFieldCentric = false;

    ElapsedTime elapsedTimer = new ElapsedTime();


    @Override
    public void runOpMode(){
        driver1 = new GamepadEx(gamepad1);
        driver2 = new GamepadEx(gamepad2);


        actionsController = new ActionsController(hardwareMap);
        baseController = new BaseController();
        baseController.initialize(hardwareMap);


        telemetry.addData("Status, ","Initialized");
        elapsedTimer.reset();
        waitForStart();

        while (opModeIsActive()){

            if (isExtended){baseController.update(driver1.getLeftX(),driver1.getLeftY(),driver1.getRightX(),2.5,true,isFieldCentric);}
            else{baseController.update(driver1.getLeftX(),driver1.getLeftY(),driver1.getRightX(),1,true,isFieldCentric);}

            driver1.readButtons();
            driver2.readButtons();

            if (driver2.isDown(GamepadKeys.Button.X)){
                actionsController.onKozel();
            }

            if (driver2.wasJustPressed(GamepadKeys.Button.START)){
                isFieldCentric = !isFieldCentric;
            }

            if (driver2.wasJustPressed(GamepadKeys.Button.RIGHT_BUMPER))     { //TAKE THIS SHIT
                actionsController.toTakeSpecimen();}


            if (driver2.wasJustPressed(GamepadKeys.Button.LEFT_BUMPER)){
                actionsController.toIntakeLow();
                actionsController.toPushSpecimen();}


            if (gamepad1.left_trigger > 0 && elapsedTimer.milliseconds() > 600){
                if (!isExtended){
                    elapsedTimer.reset();
                    actionsController.toIntakeAim();
                    extendLenght = ExtendController.Positions.EXTEND_MAX.getPos();
                    isExtended = true;
                    actionsController.setLiftToTransfer();
                }else{
                    elapsedTimer.reset();
                    isExtended = false;
                    actionsController.setRotateClaw(4);
                    actionsController.setIntakeToStandard();

                    extendLenght = 0;
                }
            }else if (gamepad1.right_trigger > 0 && isExtended && elapsedTimer.milliseconds() > 600){
                if(!isIntakeTaken){
                    elapsedTimer.reset();
                    actionsController.toIntakeTake();
                    isIntakeTaken = true;
                    isIntakeOpen = false;
                }else{
                    elapsedTimer.reset();
                    actionsController.setIntakeClaw(true);
                    isIntakeTaken = false;
                    isIntakeOpen = true;
                }
            }

            if (driver2.wasJustPressed(GamepadKeys.Button.DPAD_UP)){
                isExtended = false;
                isIntakeOpen = true;
                actionsController.setTransferNBusket();
                extendLenght = 0;
            }else if(driver2.wasJustPressed(GamepadKeys.Button.A) || driver1.wasJustPressed(GamepadKeys.Button.DPAD_DOWN) ){
                actionsController.setLiftToTransfer();
            }

            if (gamepad2.left_trigger > 0 && isExtended && extendLenght > 0){
                extendLenght -= extendSpeed;}


            if(gamepad2.right_trigger > 0 && isExtended && extendLenght < ExtendController.Positions.EXTEND_MAX.getPos()){
                extendLenght += extendSpeed;}


            if (driver2.wasJustPressed(GamepadKeys.Button.B) ){
                isIntakeOpen = !isIntakeOpen;
                actionsController.setClaws(isIntakeOpen);}

            if (driver2.wasJustPressed(GamepadKeys.Button.DPAD_RIGHT)){
                actionsController.toTehnoZ();
                isIntakeOpen = false;

            }

            if (driver1.wasJustPressed(GamepadKeys.Button.DPAD_UP)){
                actionsController.setLiftUp();
            }


            if (driver1.wasJustPressed(GamepadKeys.Button.LEFT_BUMPER)){
                actionsController.clawRotate(true);
            }else if (driver1.wasJustPressed(GamepadKeys.Button.RIGHT_BUMPER)){
                actionsController.clawRotate(false);}

            if (driver2.wasJustPressed(GamepadKeys.Button.A)){
                actionsController.liftManual(false,liftChangeSpeed);}
            else if (driver2.wasJustPressed(GamepadKeys.Button.Y)){
                actionsController.liftManual(true,liftChangeSpeed);}

            actionsController.setExtendTarget(extendLenght);
            actionsController.update(gamepad2.back);

            telemetry.addData("Status", "Running");
            telemetry.addData("isTaken",isIntakeTaken);
            telemetry.addData("Action Busy", actionsController.isBusy() ? "YES" : "NO");
            telemetry.addData("extendlength",extendLenght);

            telemetry.update();
        }
    }

}
