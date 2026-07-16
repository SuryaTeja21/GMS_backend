package com.gms.backend.hr.training.service;

import com.gms.backend.hr.training.dto.TrainingProgramDTO;
import com.gms.backend.hr.training.entity.TrainingProgram;

import java.util.List;

public interface TrainingService {

    TrainingProgram createTraining(TrainingProgramDTO dto);

    List<TrainingProgram> getAllTrainings();

    TrainingProgram getTrainingById(Long id);

    TrainingProgram updateTraining(Long id, TrainingProgramDTO dto);

    void deleteTraining(Long id);

    void sendTrainingNotifications();

    Object getTrainingCalendarData();

    Object getInvestmentReports();

    Object getAnalyticsDashboardData();

    List<TrainingProgram> getProgramsByType(String type);

    List<TrainingProgram> getProgramsByStatus(String status);
    
    void clearAllTrainingData();
}