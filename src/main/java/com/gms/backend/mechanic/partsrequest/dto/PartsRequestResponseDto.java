package com.gms.backend.mechanic.partsrequest.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PartsRequestResponseDto {
    private Long id;
    private String requestId;
    private String jobCardId;
    private String partName;
    private Integer quantity;
    private String status;
    private String reason;
    private LocalDateTime requestedAt;
}