package com.aditya.MagneticDetector.Controller;

import com.aditya.MagneticDetector.Entity.SensorReading;
import com.aditya.MagneticDetector.Service.SensorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sensor")
public class SensorController {

    @Autowired
    private SensorService sensorService;

    @GetMapping("/readings")
    public SensorReading sensorReading(){
        return sensorService.getLatestReading();
    }



}
