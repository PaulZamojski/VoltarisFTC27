package org.firstinspires.ftc.teamcode;

public class AprilTag {
    double xDeg;
    double yDeg;
    double height;
    int data;

    public AprilTag(double xDeg, double yDeg, double height, int data) {
        this.xDeg = xDeg;
        this.yDeg = yDeg;
        this.height = height;
        this.data = data;
    }

    public double getElevation(){
        double distance = 1/height;
        return Math.sin(yDeg)*distance;
    }

    public int getData(){
        return data;
    }
}
