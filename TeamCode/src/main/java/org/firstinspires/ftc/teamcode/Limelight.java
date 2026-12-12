package org.firstinspires.ftc.teamcode;
import org.firstinspires.ftc.teamcode.variables.Constants;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import  com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

import java.util.List;

public class  Limelight {

    Limelight3A limelight;
    public Limelight(HardwareMap hwmap){
        this.limelight = hwmap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(30);
        limelight.pipelineSwitch(0);
        limelight.start();

    }

    public List<int[]> getAprilTags(){
        limelight.pipelineSwitch(0);

        LLResult result = limelight.getLatestResult();
        long start = System.currentTimeMillis();

        while (result.getPipelineIndex() != 0 || result == null){
            if (System.currentTimeMillis() - start > 200) return new java.util.ArrayList<>();
            result= limelight.getLatestResult();
        }

        List<LLResultTypes.FiducialResult> results = result.getFiducialResults();

        List <int[]> aprilTags = new java.util.ArrayList<>();
        for(LLResultTypes.FiducialResult tag : results) {
            int upsideDown = 0;

            Pose3D pose = tag.getTargetPoseCameraSpace();
            YawPitchRollAngles angles = pose.getOrientation();
            if (Math.abs(angles.getPitch()) > 90){
                upsideDown = 1;
            }
            aprilTags.add(new int[]{tag.getFiducialId(), upsideDown});
        }
        return aprilTags;
    }

    public List<double[]> updatePollenList(double posX, double posY, double heading, List<double[]> pollenList) {
        limelight.pipelineSwitch(1);


        double x;
        double y;

        List<Integer> toRemove = new java.util.ArrayList<>();
        for (int i = 0; i < pollenList.size(); i++) {
            double[] pollen = pollenList.get(i);
            x = (pollen[0] - posX) * Math.cos(Math.toRadians(heading)) + (pollen[1] - posY) * Math.sin(Math.toRadians(heading));
            y = -(pollen[0] - posX) * Math.sin(Math.toRadians(heading)) + (pollen[1] - posY) * Math.cos(Math.toRadians(heading));

            if (Math.abs(y + 1.5) < Math.tan(Math.toRadians(27.25)) * x) {
                toRemove.add(i);
            }
        }

        for (int i = toRemove.size() - 1; i >= 0; i--) {
            pollenList.remove((int) toRemove.get(i));
        }

        LLResult result = limelight.getLatestResult();
        long start = System.currentTimeMillis();


        while (result.getPipelineIndex() != 1 || result == null){
            if (System.currentTimeMillis() - start > 200) return pollenList;
            result = limelight.getLatestResult();
        }

        List<LLResultTypes.ColorResult> pollens = result.getColorResults();

        double d; //IN
        double flatD;

        double z;
        boolean duplicate;






        for (LLResultTypes.ColorResult pollen : pollens) {
            duplicate=false;
            final double CAM_FORWARD = 5.5;
            final double CAM_LEFT    = 1.0/8;



            double h = Math.toRadians(heading);
            double camX = posX + CAM_FORWARD * Math.cos(h) - CAM_LEFT * Math.sin(h);   // camera position on the field
            double camY = posY + CAM_FORWARD * Math.sin(h) + CAM_LEFT * Math.cos(h);

            d = (27.9) / Math.sqrt(pollen.getTargetArea());
            z = Math.cos(Math.toRadians(90 + pollen.getTargetYDegrees())) * d;
            flatD = Math.sqrt(Math.pow(d, 2.0) - Math.pow(z, 2.0));
            z += Constants.IN_PER_MM * 400;


            x = camX + posX + flatD * Math.cos(Math.toRadians(heading - pollen.getTargetXDegrees()));
            y = camY + posY + flatD * Math.sin(Math.toRadians(heading - pollen.getTargetXDegrees()));

            for (double[] p : pollenList) {
                if (Math.hypot(p[0] - x, p[1] - y) <= 1) {
                    duplicate = true;
                    break;
                }
            }

            if (!duplicate) {
                pollenList.add(new double[]{x, y, z});
            }
        }
        return pollenList;
    }
}
