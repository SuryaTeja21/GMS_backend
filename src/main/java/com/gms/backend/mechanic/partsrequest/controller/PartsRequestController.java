package com.gms.backend.mechanic.partsrequest.controller;

import com.gms.backend.mechanic.partsrequest.dto.*;
import com.gms.backend.mechanic.partsrequest.service.PartsRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("mechanicPartsrequestPartsRequestController")
@RequestMapping("/api/parts-requests")

@RequiredArgsConstructor
public class PartsRequestController {

    private final PartsRequestService service;

    // GET /api/parts-requests/summary

    @GetMapping("/summary")
    public ResponseEntity<PartsRequestSummaryDto> getSummary() {
        return ResponseEntity.ok(service.getSummary());
    }

    // GET /api/parts-requests

    @GetMapping
    public ResponseEntity<List<PartsRequestResponseDto>> getAll() {
        return ResponseEntity.ok(service.getAllRequests());
    }

    // POST /api/parts-requests

    @PostMapping
    public ResponseEntity<PartsRequestResponseDto> create(
            @Valid @RequestBody PartsRequestCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createRequest(dto));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PartsRequestResponseDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateDto dto) {
        return ResponseEntity.ok(service.updateStatus(id, dto));
    }

    // PUT /api/parts-requests/{id}

    @PutMapping("/{id}")
    public ResponseEntity<PartsRequestResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody PartsRequestCreateDto dto) {
        return ResponseEntity.ok(service.updateRequest(id, dto));
    }

    // DELETE /api/parts-requests/{id}

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }
}
