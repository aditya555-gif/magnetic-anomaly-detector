package com.aditya.MagneticDetector.Repository;

import com.aditya.MagneticDetector.Entity.CalibrationProfile;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CalibrationRepo extends MongoRepository<CalibrationProfile, String> {
    Optional<CalibrationProfile> findTopByOrderByIdDesc();
}
