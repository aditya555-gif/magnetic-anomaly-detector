# Magnetic Anomaly Detector

<div align="center">

<h1>Magnetic Anomaly Detector</h1>

<p>Real-time magnetic field monitoring using a smartphone sensor and Spring Boot</p>

<p>
  <img src="https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot_4.1.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 4.1.2">
  <img src="https://img.shields.io/badge/MongoDB-47A248?style=for-the-badge&logo=mongodb&logoColor=white" alt="MongoDB">
  <img src="https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven">
</p>

</div>

## Project Overview

This project uses a smartphone as a magnetic field sensor. The phone runs the phyphox app, which reads its built-in magnetometer and makes the values available over the local network. A Spring Boot application on the computer reads those values continuously and raises an alert when something magnetic comes close to the phone.

The magnetic field is not the same everywhere. It changes from one place to another, and laptops, speakers and metal furniture all affect it. Because of this, a fixed limit would not work well. So when the application starts, it first takes 50 readings to learn what the field normally looks like around the phone. It saves the average and the standard deviation of those readings in MongoDB and uses them to set the alert limit.

After calibration, the application keeps checking new readings in the background. If a reading goes above the limit, for example when a magnet is brought near the phone, it prints a warning in the console and plays a beep. There are also REST endpoints to view the current reading, run a check manually or calibrate again.

I built it to work with real sensor data in a Java backend without needing any extra hardware.

## Key Features

- **Wireless sensing:** reads a phone's magnetometer through the phyphox remote access interface
- **Adaptive calibration:** computes the mean and standard deviation from 50 samples at startup
- **Statistical thresholding:** derives the alert boundary from the measured noise level
- **Continuous monitoring:** evaluates a new reading roughly every 500 ms on a dedicated thread
- **Audible alerting:** plays a sound when an anomaly is detected
- **Persistent calibration:** stores each calibration profile in MongoDB
- **REST interface:** exposes sensor data, detection and recalibration

## System Architecture

```mermaid
flowchart LR
    P[Smartphone<br/>phyphox] -->|HTTP over local network| S[SensorService]
    S --> C[CalibrationService]
    S --> D[DetectionService]
    C -->|Save profile| M[(MongoDB)]
    M -->|Latest profile| D
    D --> N[MonitoringService]
    N --> A[Console log and audio alert]
    API[REST Controllers] --> S
    API --> C
    API --> D
```

**Runtime sequence**

1. The application starts and `StartupRunner` triggers calibration.
2. The calibration profile is saved to MongoDB.
3. `MonitoringService` starts a background thread.
4. Each cycle fetches a reading, compares it with the latest profile and raises an alert if required.

### Sensor source

The phone runs the phyphox Magnetometer experiment with remote access enabled, which makes its live measurements available to the backend over the local network.

<img width="540" height="1200" alt="phyphox screenshot" src="https://github.com/user-attachments/assets/d0bd1be2-326a-4660-857b-46ca2562e08f" />



## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1.2 (Web MVC) |
| Persistence | MongoDB, Spring Data MongoDB |
| HTTP client | Spring `RestClient` |
| JSON processing | Jackson |
| Boilerplate reduction | Lombok, Java records |
| Sensor interface | phyphox |
| Build tool | Maven Wrapper |

## Backend Design

The application follows a layered architecture that separates request handling, business logic and data access.

| Layer | Component | Responsibility |
|---|---|---|
| Controller | `SensorController` | Serves live sensor readings |
| Controller | `CalibrationController` | Triggers calibration |
| Controller | `DetectionController` | Runs an on-demand detection check |
| Service | `SensorService` | Retrieves and parses data from phyphox |
| Service | `CalibrationService` | Samples readings and computes statistics |
| Service | `DetectionService` | Classifies a reading against the latest profile |
| Service | `MonitoringService` | Runs the monitoring loop and audio alert |
| Repository | `CalibrationRepo` | Reads and writes calibration profiles |
| Entity | `CalibrationProfile` | Stored document: `id`, `baseline`, `sd` |
| Entity | `SensorReading` | Record: `magnitude`, `timeStamp` |
| Entity | `DetectionResult` | Record: `currentReading`, `baseline`, `alertBoundary`, `status` |

### Stored calibration profiles

Every calibration is saved as a new document in the `calibration_profiles` collection, holding its baseline and standard deviation. Detection always uses the most recent one.

<img width="1917" height="1021" alt="mongodb screenshot" src="https://github.com/user-attachments/assets/965db7b2-4d42-4d27-9017-7bec1ebf4da2" />


## API Documentation

Base URL: `http://localhost:8080`. None of the endpoints require a request body.

### Get the latest sensor reading

`GET /api/sensor/readings`

```json
{
  "magnitude": 48.534557,
  "timeStamp": 12.48
}
```

### Check for an anomaly

`GET /api/detection/check`

```json
{
  "currentReading": 48.534557,
  "baseline": 48.53403688,
  "alertBoundary": 54.48736912,
  "status": "Normal"
}
```

The `status` field is either `Normal` or `Alert ! Magnetic anomaly detected.`

### Recalibrate

`POST /api/calibration/simulate`

Collects 50 live readings and saves a new profile. The request takes at least 5 seconds.

```json
{
  "id": "<generated-id>",
  "baseline": 48.53403688,
  "sd": 0.29766661
}
```

_Response values are examples._

## Detection Methodology

Detection is based on the **magnitude** of the magnetic field, a single value that combines the three sensor axes:

$$B = \sqrt{B_x^2 + B_y^2 + B_z^2}$$

phyphox supplies this value in microtesla (µT).

### 1. Data acquisition

`SensorService` requests the latest magnitude and its timestamp from the phone, extracts them from the JSON response and returns them as a `SensorReading`.

### 2. Calibration sampling

`CalibrationService` collects _N_ = 50 readings, pausing 100 ms after each. Including network time, this takes at least 5 seconds. The phone should be kept still and away from magnets during this window.

### 3. Baseline estimation

The baseline is the arithmetic mean of the samples and represents the normal field strength at that location:

$$\mu = \frac{1}{N}\sum_{i=1}^{N} x_i$$

### 4. Noise estimation

The population standard deviation measures how much readings fluctuate when nothing unusual is happening:

$$\sigma = \sqrt{\frac{1}{N}\sum_{i=1}^{N}(x_i-\mu)^2}$$

A small value indicates a stable environment, and a large value indicates a noisy one.

### 5. Alert boundary

$$T = \mu + 20\sigma$$

The multiplier of 20 places the boundary well above ordinary sensor noise. Because the boundary scales with the measured noise, it is tighter in quiet surroundings and wider in noisy ones.

### 6. Classification

Each live reading _x_ is compared with the boundary from the most recent profile:

| Condition | Status | Action |
|---|---|---|
| _x_ > _T_ | `Alert ! Magnetic anomaly detected.` | Log and play alert sound |
| _x_ ≤ _T_ | `Normal` | Log only |

### 7. Continuous monitoring

`MonitoringService` repeats the check on a background thread, pausing 500 ms between cycles.

### Worked example

Values from a real calibration run:

| Quantity | Value |
|---|---|
| Baseline (μ) | 48.53 µT |
| Standard deviation (σ) | 0.30 µT |
| Alert boundary (μ + 20σ) | 54.49 µT |

With this profile, a reading of 48.84 µT is classified as normal, while a reading of 63.46 µT would be flagged as an anomaly.

### Calibration output

On startup, the console shows the calculated baseline and standard deviation before monitoring begins.

<img width="1916" height="971" alt="calibration screenshot" src="https://github.com/user-attachments/assets/45f3f309-1df5-4665-9524-df53744e818d" />


### Live anomaly detection

During monitoring, each reading is printed with its status. When a magnet is brought near the phone, the readings rise above the limit and are reported as anomalies.

<img width="1897" height="977" alt="Backend screenshot" src="https://github.com/user-attachments/assets/41222aa0-37c0-4025-a089-240cb275ac6d" />


### Scope of detection

The method detects increases in field strength only. A disturbance that lowers the total magnitude is not flagged, and a noisy calibration produces a less sensitive boundary.

## Configuration

Settings live in `src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: MagneticDetector

  mongodb:
    uri: mongodb://localhost:27017/magneticdetector

phyphox:
  url: http://<phone-ip>:8080/get
```

| Property | Description |
|---|---|
| `spring.mongodb.uri` | MongoDB connection string |
| `phyphox.url` | phyphox data endpoint on the phone |

## Installation and Setup

### Prerequisites

- JDK 21
- A running MongoDB instance
- A smartphone with [phyphox](https://phyphox.org/) installed
- Phone and computer connected to the same network

### Steps

1. Clone the repository:
   ```bash
   git clone https://github.com/aditya555-gif/magnetic-anomaly-detector.git
   cd magnetic-anomaly-detector
   ```
2. In phyphox, open the **Magnetometer** experiment, enable **Allow remote access** and start the measurement.
3. Enter the address shown by phyphox, followed by `/get`, as `phyphox.url`.
4. Run the application:
   ```bash
   mvnw.cmd spring-boot:run    # Windows
   sh mvnw spring-boot:run     # macOS / Linux
   ```

Keep magnets and metal objects away from the phone while calibration is running.

## Project Structure

```
magnetic-anomaly-detector
├── src/main/java/com/aditya/MagneticDetector
│   ├── Controller/                      REST endpoints
│   ├── Service/                         Business logic
│   ├── Repository/                      Data access
│   ├── Entity/                          Domain models
│   ├── StartupRunner.java               Calibrates and starts monitoring
│   └── MagneticDetectorApplication.java Application entry point
├── src/main/resources
│   ├── application.yml                  Configuration
│   └── beep.wav                         Alert sound
└── pom.xml                              Dependencies and build
```

## Future Improvements

- Detect decreases in field strength in addition to increases
- Recover automatically from sensor disconnections
- Make sample count and sensitivity configurable
- Add a live visualization dashboard
- Add unit and integration tests
