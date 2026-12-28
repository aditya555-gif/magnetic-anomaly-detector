package com.aditya.MagneticDetector.Service;

import com.aditya.MagneticDetector.Entity.CalibrationProfile;
import com.aditya.MagneticDetector.Entity.SensorReading;
import com.aditya.MagneticDetector.Repository.CalibrationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CalibrationService {
    @Autowired
    private CalibrationRepo calibrationRepo;
    @Autowired
    private SensorService sensorService;

    public CalibrationProfile calibrate(){

        List<Double> readings = new ArrayList<>();

        for(int i = 0; i<50; i++){
            SensorReading reading = sensorService.getLatestReading();
            readings.add(reading.magnitude());

            try {
                Thread.sleep(100);
            }catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }


        double sum = 0;
        for(double i : readings) sum += i;

        double baseline = sum/readings.size();

        double squaredDifferenceSum = 0;

        for (double n : readings) {
            double difference = n - baseline;
            squaredDifferenceSum += difference * difference;
        }

        double variance = squaredDifferenceSum / readings.size();

        double standardDeviation = Math.sqrt(variance);

        CalibrationProfile profile = new CalibrationProfile();

        profile.setBaseline(baseline);
        profile.setSd(standardDeviation);
        return calibrationRepo.save(profile);
    }

}
