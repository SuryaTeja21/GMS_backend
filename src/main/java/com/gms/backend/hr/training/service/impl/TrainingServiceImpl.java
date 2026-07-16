package com.gms.backend.hr.training.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gms.backend.hr.training.dto.TrainingProgramDTO;
import com.gms.backend.hr.training.entity.TrainingProgram;
import com.gms.backend.hr.training.exception.ResourceNotFoundException;
import com.gms.backend.hr.training.repository.TrainingRepository;
import com.gms.backend.hr.training.service.TrainingService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("hrServiceTrainingServiceImpl")
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private final TrainingRepository trainingRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public TrainingProgram createTraining(TrainingProgramDTO dto) {
        TrainingProgram program = new TrainingProgram();
        mapDtoToEntity(dto, program);
        return trainingRepository.save(program);
    }

    @Override
    public List<TrainingProgram> getAllTrainings() {
        return trainingRepository.findAll();
    }

    @Override
    public TrainingProgram getTrainingById(Long id) {
        return trainingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Training Program Not Found with ID: " + id));
    }

    @Override
    public TrainingProgram updateTraining(Long id, TrainingProgramDTO dto) {
        TrainingProgram program = trainingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Training Program Not Found with ID: " + id));

        mapDtoToEntity(dto, program);
        return trainingRepository.save(program);
    }

    @Override
    public void deleteTraining(Long id) {
        TrainingProgram program = trainingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Training Program Not Found with ID: " + id));

        trainingRepository.delete(program);
    }

    @Override
    public void sendTrainingNotifications() {
        System.out.println("Dispatched notification updates.");
    }

    @Override
    public Object getTrainingCalendarData() {
        return trainingRepository.findAll();
    }

    @Override
    public Object getInvestmentReports() {
        return trainingRepository.findAll().stream()
                .mapToDouble(p -> p.getCost() != null ? p.getCost() : 0.0)
                .sum();
    }

    @Override
    public Object getAnalyticsDashboardData() {
        Map<String, Long> metrics = new HashMap<>();
        metrics.put("totalPrograms", trainingRepository.count());
        return metrics;
    }

    @Override
    public List<TrainingProgram> getProgramsByType(String type) {
        return trainingRepository.findByTrainingType(type);
    }

    @Override
    public List<TrainingProgram> getProgramsByStatus(String status) {
        return trainingRepository.findByStatus(status);
    }

    @Override
    public void clearAllTrainingData() {
        trainingRepository.deleteAll();
    }

    private void mapDtoToEntity(TrainingProgramDTO dto, TrainingProgram program) {
        program.setProgramName(dto.getProgramName());
        program.setTrainingType(dto.getTrainingType());
        program.setTrainerName(dto.getTrainerName());
        program.setStartDate(dto.getStartDate());
        program.setEndDate(dto.getEndDate());
        program.setCost(dto.getCost());
        program.setLocation(dto.getLocation());
        program.setStatus(dto.getStatus());

        try {
            if (dto.getParticipantIds() != null && !dto.getParticipantIds().isEmpty()) {
                program.setParticipantsJson(objectMapper.writeValueAsString(dto.getParticipantIds()));
            } else {
                program.setParticipantsJson("[]");
            }
        } catch (JsonProcessingException e) {
            program.setParticipantsJson("[]");
        }
    }
}
