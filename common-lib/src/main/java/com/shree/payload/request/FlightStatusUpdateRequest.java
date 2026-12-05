package com.shree.payload.request;

import com.shree.enums.FlightStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlightStatusUpdateRequest {
    @NotNull(message = "status is mandatory")
    private FlightStatus status;
}
