package com.aditya.MagneticDetector.Controller;

import com.aditya.MagneticDetector.Entity.CalibrationProfile;
import com.aditya.MagneticDetector.Service.CalibrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calibration")
public class CalibrationController {

    @Autowired
    private CalibrationService calibrationService;

    @PostMapping("/simulate")
    public CalibrationProfile calibrate(){
        return calibrationService.calibrate();
    }


}
