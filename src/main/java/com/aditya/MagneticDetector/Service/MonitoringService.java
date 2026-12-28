package com.aditya.MagneticDetector.Service;

import com.aditya.MagneticDetector.Entity.DetectionResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.awt.*;

@Service
public class MonitoringService {

    @Autowired
    private DetectionService detectionService;

    public void startMonitoring(){
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                while(true){
                    DetectionResult result = detectionService.detect();
                    System.out.println("Reading : "+ result.currentReading() + "| status : "+ result.status());

                    if((detectionService.Anomaly).equals(result.status())){
                        try {
                            Clip clip = AudioSystem.getClip();
                            clip.open(AudioSystem.getAudioInputStream(getClass().getResource("/beep.wav")));
                            clip.start();
                        } catch (Exception e) {
                            System.out.println("Sound error: " + e.getMessage());
                        }
                    }
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        };
        Thread thread = new Thread(runnable);
        thread.start();
    }


}
