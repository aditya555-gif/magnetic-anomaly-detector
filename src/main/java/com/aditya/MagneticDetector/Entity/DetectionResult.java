package com.aditya.MagneticDetector.Entity;

public record DetectionResult(double currentReading,double baseline,double alertBoundary,String status) {

}
