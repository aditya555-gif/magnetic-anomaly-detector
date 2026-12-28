package com.aditya.MagneticDetector;

import com.aditya.MagneticDetector.Entity.CalibrationProfile;
import com.aditya.MagneticDetector.Service.CalibrationService;
import com.aditya.MagneticDetector.Service.MonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements ApplicationRunner {

    @Autowired
    private CalibrationService calibrationService;
    @Autowired
    private MonitoringService monitoringService;

    @Override
    public void run(ApplicationArguments args) {

        System.out.println("Calibration started...");

        CalibrationProfile profile = calibrationService.calibrate();

        System.out.println("Calibration completed!");
        System.out.println("Baseline: " + profile.getBaseline());
        System.out.println("Sd: "+profile.getSd());

        monitoringService.startMonitoring();
    }
}
