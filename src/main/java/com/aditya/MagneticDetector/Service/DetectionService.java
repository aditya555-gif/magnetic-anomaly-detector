package com.aditya.MagneticDetector.Service;

import com.aditya.MagneticDetector.Entity.CalibrationProfile;
import com.aditya.MagneticDetector.Entity.DetectionResult;
import com.aditya.MagneticDetector.Entity.SensorReading;
import com.aditya.MagneticDetector.Repository.CalibrationRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



@Service
public class DetectionService {

    @Autowired
    private CalibrationRepo calibrationRepo;
    @Autowired
    private SensorService sensorService;

    public String Anomaly;
    public DetectionResult detect(){

        CalibrationProfile profile = calibrationRepo
                .findTopByOrderByIdDesc()
                .orElseThrow(() ->
                        new RuntimeException("Calibration profile not found"));

        SensorReading newReading = sensorService.getLatestReading();

        double baseline = profile.getBaseline();
        double currentReading = newReading.magnitude();
        double sd = profile.getSd();

        double alertBoundry = baseline + (20*sd);

        String status;
        Anomaly = "Alert ! Magnetic anomaly detected.";
        if(currentReading>alertBoundry){
            status = Anomaly;
        }
        else{
            status = "Normal";
        }


        return new DetectionResult(currentReading, baseline,alertBoundry,status);
    }

}
