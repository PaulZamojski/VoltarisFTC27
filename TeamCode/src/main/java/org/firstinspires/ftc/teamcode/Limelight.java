package org.firstinspires.ftc.teamcode;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import  com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

import java.util.List;

public class Limelight {

    Limelight3A limelight;
    public Limelight(HardwareMap hwmap){
        this.limelight = hwmap.get(Limelight3A.class, "limelight");
        limelight.setPollRateHz(30);
        limelight.pipelineSwitch(0);
        limelight.start();

    }

    public List<int[]> getAprilTags(){
        LLResult result = limelight.getLatestResult();
        if(result == null || !result.isValid()){return null;}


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
}
