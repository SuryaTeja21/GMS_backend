package com.gms.backend.hr.training.controller;

import com.gms.backend.hr.training.dto.TrainingProgramDTO;
import com.gms.backend.hr.training.entity.TrainingProgram;
import com.gms.backend.hr.training.service.TrainingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@RestController("hrTrainingTrainingController")
@RequestMapping("/api/hr")
@RequiredArgsConstructor
public class TrainingController {

    private final TrainingService trainingService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/run-script")
    public ResponseEntity<String> runScript() {
        try {
            String sql = new String(Files.readAllBytes(Paths.get("d:/GMS Responsive/training_schema.sql")));
            String[] statements = sql.split(";");
            for (String statement : statements) {
                if (!statement.trim().isEmpty()) {
                    jdbcTemplate.execute(statement);
                }
            }
            return ResponseEntity.ok("Script executed successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/training-programs")
    public List<TrainingProgram> getAllTrainings() {
        return trainingService.getAllTrainings();
    }

    @GetMapping("/training-programs/{id}")
    public TrainingProgram getTrainingById(@PathVariable Long id) {
        return trainingService.getTrainingById(id);
    }

    @PostMapping("/training-programs")
    public TrainingProgram createTraining(@RequestBody TrainingProgramDTO dto) {
        return trainingService.createTraining(dto);
    }

    @PutMapping("/training-programs/{id}")
    public TrainingProgram updateTraining(@PathVariable Long id, @RequestBody TrainingProgramDTO dto) {
        return trainingService.updateTraining(id, dto);
    }

    @DeleteMapping("/training-programs/{id}")
    public void deleteTraining(@PathVariable Long id) {
        trainingService.deleteTraining(id);
    }

    @GetMapping("/training-programs/status/{status}")
    public List<TrainingProgram> getProgramsByStatus(@PathVariable String status) {
        return trainingService.getProgramsByStatus(status);
    }

    @GetMapping("/training-programs/type/{type}")
    public List<TrainingProgram> getProgramsByType(@PathVariable String type) {
        return trainingService.getProgramsByType(type);
    }

    @GetMapping("/training-analytics")
    public ResponseEntity<Object> getTrainingAnalytics() {
        return ResponseEntity.ok(trainingService.getAnalyticsDashboardData());
    }

    @GetMapping("/training-investments")
    public ResponseEntity<Object> getTrainingInvestments() {
        return ResponseEntity.ok(trainingService.getInvestmentReports());
    }

    @GetMapping("/training-calendar")
    public ResponseEntity<Object> getTrainingCalendar() {
        return ResponseEntity.ok(trainingService.getTrainingCalendarData());
    }

    @PostMapping("/training-notifications")
    public ResponseEntity<String> sendNotifications() {
        trainingService.sendTrainingNotifications();
        return ResponseEntity.ok("Training Notification Services Initiated Successfully.");
    }

    @DeleteMapping("/training-programs/clear-all")
    public ResponseEntity<String> clearAllTrainingData() {
        trainingService.clearAllTrainingData();
        return ResponseEntity.ok("All training data cleared.");
    }
}