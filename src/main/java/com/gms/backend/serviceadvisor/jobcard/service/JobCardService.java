package com.gms.backend.serviceadvisor.jobcard.service;

import com.gms.backend.serviceadvisor.jobcard.dto.*;
import com.gms.backend.serviceadvisor.jobcard.entity.JobCardEntity;
import com.gms.backend.serviceadvisor.jobcard.repository.JobCardRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;

@Service("saJobcardJobCardService")
@SuppressWarnings("null")
public class JobCardService {

    @Autowired
    private JobCardRepository jobRepo;

    private String getBranchCode(String branchName) {
        if (branchName == null || branchName.isEmpty()) return "GEN";
        String lower = branchName.toLowerCase();
        if (lower.contains("hyderabad")) return "HYD";
        if (lower.contains("mumbai")) return "MUM";
        if (lower.contains("delhi")) return "DEL";
        if (lower.contains("bangalore")) return "BLR";
        if (lower.contains("chennai")) return "CHE";
        return branchName.substring(0, Math.min(branchName.length(), 3)).toUpperCase();
    }

    private String generateJobCardId(String branch) {
        Long lastId = jobRepo.findTopByOrderByIdDesc()
                .map(JobCardEntity::getId)
                .orElse(0L);

        long next = lastId + 1;
        String year = String.valueOf(LocalDateTime.now().getYear());
        String branchCode = getBranchCode(branch);
        return "JC/" + branchCode + "/" + year + "/" + String.format("%04d", next);
    }

    private int mechanicIndex = 0;

    private String assignMechanic() {
        List<String> mechanics = Arrays.asList(
                "Ravi",
                "Kiran",
                "Suresh",
                "Mahesh"
        );
        String mechanic = mechanics.get(mechanicIndex);
        mechanicIndex = (mechanicIndex + 1) % mechanics.size();
        return mechanic;
    }

    // ENTITY -> RESPONSE DTO
    private JobCardResponseDto map(JobCardEntity job) {
        return new JobCardResponseDto(
                job.getId(),
                job.getJobCardId(),
                job.getCustomerId(),
                job.getCustomerName(),
                job.getVehicle(),
                job.getCustomerComplaints(),
                job.getOdometerReading(),
                job.getPriority(),
                job.getMechanicName(),
                job.getStatus(),
                job.getProgress(),
                job.getServiceRequirements(),
                job.getExpectedTime(),
                job.getActualTime(),
                job.getStartedAt(),
                job.getCompletedOn(),
                job.getAssignedDate(),
                job.getQcStatus(),
                job.getCreatedAt()
        );
    }

    // CREATE
    public JobCardResponseDto create(JobCardRequestDto dto) {
        List<String> valid = List.of("Normal", "High", "Urgent", "VIP");
        if (!valid.contains(dto.getPriority())) {
            throw new RuntimeException("Invalid priority");
        }

        JobCardEntity job = new JobCardEntity();
        job.setJobCardId(generateJobCardId(dto.getBranch()));
        job.setCustomerId(dto.getCustomerId());
        job.setCustomerName(dto.getCustomerName());
        job.setVehicle(dto.getVehicle());
        job.setCustomerComplaints(dto.getCustomerComplaints());
        job.setOdometerReading(dto.getOdometerReading());
        job.setPriority(dto.getPriority());

        if (dto.getMechanicName() == null ||
                dto.getMechanicName().equalsIgnoreCase("Auto-assign")) {
            job.setMechanicName(assignMechanic());
        } else {
            job.setMechanicName(dto.getMechanicName());
        }

        job.setServiceRequirements(dto.getServiceRequirements());
        job.setExpectedTime(dto.getExpectedTime() != null ? dto.getExpectedTime() : "3 hours");
        job.setActualTime(dto.getActualTime());
        job.setStartedAt(dto.getStartedAt());
        job.setCompletedOn(dto.getCompletedOn());
        job.setAssignedDate(dto.getAssignedDate() != null ? dto.getAssignedDate() : LocalDate.now().toString());
        job.setQcStatus(dto.getQcStatus() != null ? dto.getQcStatus() : "Pending");

        job.setStatus("Assigned");
        job.setProgress(0);

        return map(jobRepo.save(job));
    }

    // GET ALL
    public List<JobCardResponseDto> getAll() {
        return jobRepo.findAll().stream().map(this::map).toList();
    }

    // GET BY MECHANIC NAME
    public List<JobCardResponseDto> getByMechanicName(String mechanicName) {
        return jobRepo.findByMechanicName(mechanicName).stream().map(this::map).toList();
    }

    // GET BY ID
    public JobCardResponseDto getById(Long id) {
        return map(jobRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found")));
    }

    // UPDATE
    public JobCardResponseDto update(Long id, JobCardRequestDto dto) {
        JobCardEntity job = jobRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

        List<String> valid = List.of("Normal", "High", "Urgent", "VIP");
        if (!valid.contains(dto.getPriority())) {
            throw new RuntimeException("Invalid priority");
        }

        job.setCustomerId(dto.getCustomerId());
        job.setCustomerName(dto.getCustomerName());
        job.setVehicle(dto.getVehicle());
        job.setCustomerComplaints(dto.getCustomerComplaints());
        job.setOdometerReading(dto.getOdometerReading());
        job.setPriority(dto.getPriority());
        job.setMechanicName(dto.getMechanicName());
        job.setServiceRequirements(dto.getServiceRequirements());
        job.setExpectedTime(dto.getExpectedTime());
        job.setActualTime(dto.getActualTime());
        job.setStartedAt(dto.getStartedAt());
        job.setCompletedOn(dto.getCompletedOn());
        job.setAssignedDate(dto.getAssignedDate());
        job.setQcStatus(dto.getQcStatus());

        return map(jobRepo.save(job));
    }

    // DELETE
    public void delete(Long id) {
        jobRepo.deleteById(id);
    }

    // STATUS UPDATE
    public JobCardResponseDto updateStatus(Long id, Map<String, Object> body) {
        JobCardEntity job = jobRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

        if (body.get("status") != null) {
            String newStatus = body.get("status").toString();
            job.setStatus(newStatus);
            if ("In-Progress".equalsIgnoreCase(newStatus)) {
                if (job.getStartedAt() == null) {
                    job.setStartedAt(LocalDateTime.now());
                }
                if (job.getAssignedDate() == null) {
                    job.setAssignedDate(LocalDate.now().toString());
                }
            } else if ("Completed".equalsIgnoreCase(newStatus)) {
                job.setCompletedOn(LocalDateTime.now());
                job.setProgress(100);
                if (job.getStartedAt() != null) {
                    long mins = java.time.Duration.between(job.getStartedAt(), LocalDateTime.now()).toMinutes();
                    double hrs = mins / 60.0;
                    job.setActualTime(String.format("%.1f hours", hrs));
                } else {
                    job.setActualTime("1.0 hours");
                }
                job.setQcStatus("Pending");
            }
        }

        if (body.get("progress") != null) {
            int progress = Integer.parseInt(body.get("progress").toString());
            job.setProgress(Math.max(0, Math.min(100, progress)));
        }

        if (body.get("qcStatus") != null) {
            job.setQcStatus(body.get("qcStatus").toString());
        }

        if (body.get("actualTime") != null) {
            job.setActualTime(body.get("actualTime").toString());
        }

        if (body.get("expectedTime") != null) {
            job.setExpectedTime(body.get("expectedTime").toString());
        }

        return map(jobRepo.save(job));
    }

    public Map<String, Long> getDashboard() {
        List<JobCardEntity> list = jobRepo.findAll();
        Map<String, Long> data = new HashMap<>();

        data.put("totalJobCards", (long) list.size());
        data.put("inProgress",
                list.stream()
                        .filter(j -> "In-Progress".equalsIgnoreCase(j.getStatus()))
                        .count());
        data.put("vipPriority",
                list.stream()
                        .filter(j -> "VIP".equalsIgnoreCase(j.getPriority()))
                        .count());
        data.put("completedToday",
                list.stream()
                        .filter(j -> "Completed".equalsIgnoreCase(j.getStatus()))
                        .filter(j -> j.getCreatedAt() != null)
                        .filter(j -> j.getCreatedAt().toLocalDate()
                                .equals(LocalDate.now()))
                        .count());

        return data;
    }
}