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

        while (result.getPipelineIndex() != 0 || result == null || !result.isValid()){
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

        LLResult result = limelight.getLatestResult();

        while (result.getPipelineIndex() != 1 || result == null || !result.isValid()) {
            result = limelight.getLatestResult();
        }

        List<LLResultTypes.ColorResult> pollens = result.getColorResults();

        double d; //IN
        double flatD;
        double x;
        double y;

        for (double[] pollen : pollenList) {
            x = (pollen[0] - posX) * Math.cos(-heading) + (pollen[1] - posY) * Math.sin(-heading);
            y = -(pollen[0] - posX) * Math.sin(-heading) + (pollen[1] - posY) * Math.cos(-heading);

            if (Math.abs(y + 1.5) < Math.tan(27.25) * x) {
                pollenList.remove(pollen);
            }
        }


        for (LLResultTypes.ColorResult pollen : pollens) {
            d = (2) / Math.sqrt(pollen.getTargetArea());
            flatD = Math.sqrt(Math.pow(d, 2.0) - Math.pow(Constants.IN_PER_MM * 400, 2.0));

            x = posX + d * Math.cos(Math.toRadians(pollen.getTargetXDegrees()) + heading);
            y = posY + d * Math.sin(-Math.toRadians(pollen.getTargetXDegrees()) + heading);

            pollenList.add(new double[]{x, y});
        }
        return pollenList;
    }
}
