package org.firstinspires.ftc.teamcode;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;


import org.firstinspires.ftc.teamcode.pedro.Constants;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;


import java.util.List;




@Autonomous (name = "auto")
public class Auto extends LinearOpMode {
    Robot robot;
    //Limelight limelight;

    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();

    private Thread limelightThread;


    boolean topHive = false;
    double lastHiveUpdateTime;

    //Poses
    private final Pose STARTING_POSE_D = p.of(56,9,270);
    private final Pose BOTTOM_HIVE_SHOOTING = p.of(56, 9, 270);
    private final Pose TOP_HIVE_SHOOTING = p.of(56,134,0);
    private final Pose RED_GARDEN_START = p.of(18,9,180);
    private final Pose RED_BOTTOM_CORNER = p.of(10,8,180);
    private final Pose RED_FLOWER = p.of(8,270,270);
    private final Pose PARKED = p.of(8,105,90);

    private Path park() {return line(STARTING_POSE_D, PARKED).linear(STARTING_POSE_D, PARKED);}



    public void runOpMode() throws InterruptedException {
        robot = new Robot(hardwareMap);
        //limelight = new Limelight(hardwareMap);

        Scheduler.reset();
        follower = Constants.create(hardwareMap);

        assert follower != null;
        follower.setPose(STARTING_POSE_D);


        limelightThread = new Thread(() -> {
            /**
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

                **/
                follower.update();
                Scheduler.execute();
            //}
        });

        limelightThread.setPriority(Thread.MIN_PRIORITY);

        waitForStart();
            limelightThread.start();
            schedule(follow(follower, park()));




/**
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
        **/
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

