package com.gms.backend.mechanic.partsrequest.dto;


import lombok.Builder;
import lombok.Data;



@Data
@Builder
public class AllocatedPartResponseDto {
    private Long id;
    private String jobCardId;
    private String partName;
    private Integer quantity;
    private String status;

//    @JsonFormat(pattern = "dd/MM/yyyy, HH:mm:ss")
//    private LocalDateTime allocatedAt;
}