package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import java.util.List;




@Autonomous (name = "auto")
public class Auto extends LinearOpMode {
    Robot robot;
    Limelight limelight;

    private Thread limelightThread;


    boolean topHive = false;
    double lastHiveUpdateTime;

    //Poses
    private final Poses STARTING_POSE_D = new Poses(56,9,270);
    private final Poses BOTTOM_HIVE_SHOOTING = new Poses(56, 9, 270);
    private final Poses TOP_HIVE_SHOOTING = new Poses(56,134,0);
    private final Poses RED_GARDEN_START = new Poses(18,9,180);
    private final Poses RED_BOTTOM_CORNER = new Poses(10,8,180);
    private final Poses RED_FLOWER = new Poses(8,270,270);
    private final Poses PARKED = new Poses(8,105,90);

    public void runOpMode() throws InterruptedException {
        robot = new Robot(hardwareMap);
        limelight = new Limelight(hardwareMap);


        limelightThread = new Thread(() -> {
            List <int[]> aprilTags;
            int topUp;
            int top;

            boolean running =true;
            while (running) {
                topUp = 0;
                aprilTags = limelight.getAprilTags();

                for (int[] tag : aprilTags) {
                    top = -(((tag[0] - 30) / 4) * 2 + 1); //If top, its 1, if bottom its -1
                    topUp += top * -(tag[1] * 2 - 1);
                }

                if (topUp > 0) {
                    topHive = true;
                } else if (topUp < 0) {
                    topHive = false;
                }

                lastHiveUpdateTime = System.currentTimeMillis();
            }
        });

        limelightThread.setPriority(Thread.MIN_PRIORITY);

        waitForStart();
            limelightThread.start();


            moveCoords(STARTING_POSE_D.getPos(), BOTTOM_HIVE_SHOOTING.getPos(), .5);
            int SHOOTING_VELOCITY = 1815;
            robot.shooter.runShootingSequence(SHOOTING_VELOCITY);

            moveCoords(BOTTOM_HIVE_SHOOTING.getPos(), RED_GARDEN_START.getPos(), .5);
            robot.intake.setIntakePower(1.0);
            moveCoords(RED_GARDEN_START.getPos(), RED_BOTTOM_CORNER.getPos(), .5);
            sleep(50);
            robot.intake.setIntakePower(0);


            moveCoords(RED_BOTTOM_CORNER.getPos(), BOTTOM_HIVE_SHOOTING.getPos(), 1);
            robot.shooter.runShootingSequence(SHOOTING_VELOCITY);

            moveCoords(BOTTOM_HIVE_SHOOTING.getPos(), PARKED.getPos(), .5);

        robot.driveTrain.moveVector(15, Math.PI/2, .5, 0);

        while (opModeIsActive()) {


        }

        limelightThread.interrupt();
    }
    public void sleep(int milliseconds){
        try {
            sleep(milliseconds);
        }catch (Exception e){
            System.out.println(e);
        }
    }

    public void moveCoords(double[] currentPos, double[] newPos, double power){System.out.println("Gonna call move");robot.driveTrain.moveCoords(currentPos, newPos, power);}
}

