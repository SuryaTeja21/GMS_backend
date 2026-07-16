package com.gms.backend.admin.branchManagement.controller;

import com.gms.backend.admin.branchManagement.entity.BranchDocument;
import com.gms.backend.admin.branchManagement.repository.BranchDocumentRepository;
import com.gms.backend.superadmin.organizations.repository.BranchRepository;
import com.gms.backend.superadmin.organizations.repository.ComplianceRepository;
import com.gms.backend.superadmin.organizations.entity.Branch;
import com.gms.backend.superadmin.organizations.entity.Compliance;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class BranchDocumentController {

    @Autowired
    private BranchDocumentRepository branchDocumentRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private ComplianceRepository complianceRepository;

    // 1. Get documents for a specific branch
    @GetMapping("/api/admin/branches/{branchId}/documents")
    public ResponseEntity<List<BranchDocument>> getBranchDocuments(@PathVariable Long branchId) {
        List<BranchDocument> docs = branchDocumentRepository.findByBranchId(branchId);
        return ResponseEntity.ok(docs);
    }

    // 2. Upload legal document for a specific branch
    @PostMapping("/api/admin/branches/{branchId}/documents")
    public ResponseEntity<?> uploadBranchDocument(
            @PathVariable Long branchId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") String documentType) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "File is empty"));
        }

        try {
            // Path setup
            Path uploadDir = Paths.get("uploads/branch-docs");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Save file
            String originalFileName = file.getOriginalFilename();
            String cleanFileName = originalFileName != null ? originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_") : "doc";
            String savedFileName = branchId + "_" + System.currentTimeMillis() + "_" + cleanFileName;
            Path filePath = uploadDir.resolve(savedFileName);
            file.transferTo(filePath.toAbsolutePath().toFile());

            String fileUrl = "/uploads/branch-docs/" + savedFileName;

            // Save metadata. If document of this type already exists for this branch, update it.
            List<BranchDocument> existingDocs = branchDocumentRepository.findByBranchId(branchId);
            Optional<BranchDocument> existingDocOpt = existingDocs.stream()
                    .filter(d -> d.getDocumentType().equalsIgnoreCase(documentType))
                    .findFirst();

            BranchDocument doc;
            if (existingDocOpt.isPresent()) {
                doc = existingDocOpt.get();
                doc.setFileUrl(fileUrl);
                doc.setFileName(originalFileName);
                doc.setStatus("PENDING_REVIEW");
            } else {
                doc = BranchDocument.builder()
                        .branchId(branchId)
                        .documentType(documentType.toUpperCase())
                        .fileUrl(fileUrl)
                        .fileName(originalFileName)
                        .build();
            }

            BranchDocument saved = branchDocumentRepository.save(doc);
            recalculateOrganizationCompliance(branchId);
            return ResponseEntity.ok(saved);

        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Failed to store file: " + e.getMessage()));
        }
    }

    // 3. Update document verification status (Super Admin endpoint)
    @PutMapping("/api/super-admin/documents/{docId}/status")
    public ResponseEntity<?> updateDocumentStatus(
            @PathVariable Long docId,
            @RequestParam("status") String status) {

        Optional<BranchDocument> opt = branchDocumentRepository.findById(docId);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        BranchDocument doc = opt.get();
        doc.setStatus(status.toUpperCase());
        BranchDocument updated = branchDocumentRepository.save(doc);
        recalculateOrganizationCompliance(updated.getBranchId());

        return ResponseEntity.ok(updated);
    }

    private void recalculateOrganizationCompliance(Long branchId) {
        try {
            Optional<Branch> branchOpt = branchRepository.findById(branchId);
            if (branchOpt.isEmpty()) return;
            Long orgId = branchOpt.get().getOrganizationId();
            if (orgId == null) return;

            List<Branch> orgBranches = branchRepository.findByOrganizationId(orgId);
            if (orgBranches.isEmpty()) return;

            double totalScore = 0.0;
            for (Branch b : orgBranches) {
                long approvedCount = branchDocumentRepository.countByBranchIdAndStatus(b.getBranchId(), "APPROVED");
                // 6 document types: GST, PAN, TAN, TRADE_LICENSE, POLLUTION_CERT, FIRE_NOC
                double branchScore = (approvedCount / 6.0) * 100.0;
                totalScore += branchScore;
            }

            double averageScore = totalScore / orgBranches.size();
            // Round to 2 decimal places
            averageScore = Math.round(averageScore * 100.0) / 100.0;

            String status = "Non-Compliant";
            if (averageScore == 100.0) {
                status = "Compliant";
            } else if (averageScore > 50.0) {
                status = "Warning";
            }

            Compliance compliance = complianceRepository.findByOrganizationId(orgId)
                    .orElse(new Compliance());
            
            compliance.setOrganizationId(orgId);
            compliance.setCompliancePercentage(averageScore);
            compliance.setAuditStatus(status);
            compliance.setLastAuditDate(LocalDate.now());

            complianceRepository.save(compliance);
            System.out.println("Recalculated compliance for Org ID " + orgId + ": " + averageScore + "% (" + status + ")");
        } catch (Exception e) {
            System.err.println("Failed to recalculate compliance: " + e.getMessage());
        }
    }
}
