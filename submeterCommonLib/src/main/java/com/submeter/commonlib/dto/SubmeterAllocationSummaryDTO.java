package com.submeter.commonlib.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmeterAllocationSummaryDTO {
    private long roomId;
    private String roomNumber;
    private String roomType;

    // Submeter Details
    private int submeterId;
    private String submeterSerial;
    private long latestReading;
    private String readingDate;

    // Tenant Details
    private String tenantName;
    private boolean isOccupied;
}
