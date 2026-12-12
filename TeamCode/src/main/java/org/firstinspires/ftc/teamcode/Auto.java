package org.firstinspires.ftc.teamcode;
import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;


import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DriveTrain;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.subsystems.Intake;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;

import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;


import java.util.List;




@Autonomous (name = "auto")
public class Auto extends LinearOpMode {
    Robot robot;
    Intake intake;
    Shooter shooter;
    DriveTrain driveTrain;
    Limelight limelight;

    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();

    private Thread limelightThread;


    boolean topHive = false;
    double lastHiveUpdateTime;

    List<double[]> pollenList = new java.util.concurrent.CopyOnWriteArrayList<>();

    final int SHOOTING_VELOCITY = 3360;

    //Poses
    private final Pose STARTING_POSE_D = p.of(56,9,270);
    private final Pose BOTTOM_HIVE_SHOOTING = p.of(56, 9, 270);
    private final Pose TOP_HIVE_SHOOTING = p.of(56,135,90);
    private final Pose RED_GARDEN_START = p.of(18,9,180);
    private final Pose RED_BOTTOM_CORNER = p.of(10,8,180);
    private final Pose RED_FLOWER = p.of(9,48,270);
    private final Pose RED_FLOWER_TOP = p.of(48,144-10,90);
    private final Pose PARKED = p.of(9,105,90);

    private final Pose LEFT_CONTROL = p.of(10, 72, 0);

    private Path park() {return line(STARTING_POSE_D, PARKED).linear(STARTING_POSE_D, PARKED);}



    private void runPath(Path path) {
        follower.follow(path);
        while (opModeIsActive() && !follower.atParametricEnd() && (getRuntime() < 25)) {
            follower.update();
        }
    }

    private void runPathNoDeadline(Path path) {
        follower.follow(path);
        while (opModeIsActive() && !follower.atParametricEnd()) {
            follower.update();
        }
    }

    // Straight line from wherever the robot is right now to the target pose
    private Path pathTo(Pose target) {
        Pose pos = follower.pose();
        return line(pos, target).linear(pos, target);
    }


    public void runOpMode() throws InterruptedException {
        robot = new Robot(hardwareMap);
        intake = robot.intake;
        shooter = robot.shooter;
        driveTrain = robot.driveTrain;

        limelight = new Limelight(hardwareMap);

        Scheduler.reset();
        follower = Constants.create(hardwareMap);

        assert follower != null;
        follower.setPose(STARTING_POSE_D);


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

                pollenList=limelight.updatePollenList(follower.pose().x(),follower.pose().y(),Math.toDegrees(follower.pose().heading()),pollenList);



                Scheduler.execute();
            }
        });

        limelightThread.setPriority(Thread.MIN_PRIORITY);

        waitForStart();
        resetRuntime();

        limelightThread.start();

        shooter.setShooterRPM(SHOOTING_VELOCITY);
        intake.setIntakePower(1);

        // Start pose and BOTTOM_HIVE_SHOOTING are the same spot, so no drive is needed here
        shoot4x();

        intake.wiperDown(true);

        runPath(pathTo(RED_FLOWER));

        sleep2(1000);

        if (topHive){
            runPath(pathTo(TOP_HIVE_SHOOTING));
        } else {
            runPath(pathTo(BOTTOM_HIVE_SHOOTING));
        }

        shoot4x();

        int count = 0;
        for (double[] pollen : pollenList){
            if (55<=pollen[0] && pollen[0] <=60.2){
                if (142 <= pollen[1] && pollen[1] <= 147){
                    count++;
                }
            }
        }

        if (count >= 2){
            Pose control = p.of(48, 120, 90);
            runPath(curve(follower.pose(), control, RED_FLOWER_TOP).tangent());

            if (topHive) {
                runPath(pathTo(TOP_HIVE_SHOOTING));
            } else {
                runPath(curve(follower.pose(), LEFT_CONTROL, BOTTOM_HIVE_SHOOTING).tangent());
            }
        }

        while (opModeIsActive() && getRuntime() < 25) {
            collectPollen();
            if (topHive) {
                if (follower.pose().x() > 58){
                    runPath(pathTo(TOP_HIVE_SHOOTING));
                } else {
                    runPath(curve(follower.pose(), LEFT_CONTROL, TOP_HIVE_SHOOTING).tangent());
                }
            } else {
                if (follower.pose().x() > 58){
                    runPath(pathTo(BOTTOM_HIVE_SHOOTING));
                } else {
                    runPath(curve(follower.pose(), LEFT_CONTROL, BOTTOM_HIVE_SHOOTING).tangent());
                }
            }
            shoot4x();
        }

        runPathNoDeadline(pathTo(PARKED));

        limelightThread.interrupt();
    }
    public void sleep2(int milliseconds){
        try {
            sleep(milliseconds);
        }catch (Exception e){
            System.out.println(e);
        }
    }

    public void shoot4x() {
        for (int i = 0; i < 4; i++) {
            if (getRuntime() >= 25) break;
            while (Math.abs(SHOOTING_VELOCITY - shooter.getShooterRPM()) > 10) {if (getRuntime() >= 25) break;}
            if (getRuntime() >= 25) break;
            shooter.allowBalls();
        }

    }


    public void collectPollen() {
        final double INTAKE_REACH = 8;
        final double CUTOFF_SECONDS = 20;
        final int MAX_PICKUPS = 4;

        List<double[]> visited = new java.util.ArrayList<>();

        for (int i = 0; i < MAX_PICKUPS && opModeIsActive() && getRuntime() < CUTOFF_SECONDS; i++) {
            if (pollenList == null) return;

            List<double[]> snapshot;
            try {
                snapshot = new java.util.ArrayList<>(pollenList);
            } catch (java.util.ConcurrentModificationException e) {
                return;
            }

            Pose now = follower.pose();
            double best = Double.MAX_VALUE;
            double[] target = null;

            for (double[] pollen : snapshot) {
                if (pollen[0] < 6 || pollen[0] > 138 || pollen[1] < 6 || pollen[1] > 138) continue;

                boolean alreadyDone = false;
                for (double[] v : visited) {
                    if (Math.hypot(pollen[0] - v[0], pollen[1] - v[1]) < 6) { alreadyDone = true; break; }
                }
                if (alreadyDone) continue;

                double dist = Math.hypot(pollen[0] - now.x(), pollen[1] - now.y());
                if (dist < best) {
                    best = dist;
                    target = pollen;
                }
            }

            if (target == null) return;       // nothing new to go after
            visited.add(new double[]{target[0], target[1]});

            double angle = Math.atan2(target[1] - now.y(), target[0] - now.x());
            double stopX = target[0] - INTAKE_REACH * Math.cos(angle);
            double stopY = target[1] - INTAKE_REACH * Math.sin(angle);

            runPath(pathTo(p.of(stopX, stopY, Math.toDegrees(angle))));
        }
    }

    public void moveCoords(double[] currentPos, double[] newPos, double power){System.out.println("Gonna call move");driveTrain.moveCoords(currentPos, newPos, power);}
}