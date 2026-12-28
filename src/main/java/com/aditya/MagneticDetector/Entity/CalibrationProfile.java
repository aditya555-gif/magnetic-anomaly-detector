package com.aditya.MagneticDetector.Entity;


import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "calibration_profiles")
public class CalibrationProfile {
    @Id
    private String id;
    private double baseline;
    private double sd;

}
