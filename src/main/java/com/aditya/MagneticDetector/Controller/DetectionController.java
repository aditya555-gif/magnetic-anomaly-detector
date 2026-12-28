package com.aditya.MagneticDetector.Controller;

import com.aditya.MagneticDetector.Entity.DetectionResult;
import com.aditya.MagneticDetector.Service.DetectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/detection")
public class DetectionController {

    @Autowired
    private DetectionService detectionService;

    @GetMapping("/check")
    public DetectionResult check() {
        return detectionService.detect();
    }


}
