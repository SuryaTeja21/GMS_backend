package com.gms.backend.mechanic.partsrequest.controller;

import com.gms.backend.mechanic.partsrequest.dto.ActiveJobAllocationsDto;
import com.gms.backend.mechanic.partsrequest.service.AllocatedPartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("mechanicPartsrequestAllocatedPartController")
@RequestMapping("/api/allocated-parts")
@RequiredArgsConstructor

public class AllocatedPartController {

    private final AllocatedPartService service;

    // "Allocated Parts (Active Jobs)" section

    @GetMapping
    public ResponseEntity<List<ActiveJobAllocationsDto>> getAllGrouped() {
        return ResponseEntity.ok(service.getAllGroupedByJobCard());
    }
}
