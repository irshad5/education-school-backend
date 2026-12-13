package com.edumanage.transport;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

public final class TransportDtos {
    private TransportDtos() {}

    public record CreateRouteRequest(
            @NotBlank @Size(max = 150) String routeName,
            @NotBlank @Size(max = 50) String vehicleNumber,
            @NotBlank @Size(max = 120) String driverName,
            @NotBlank @Size(max = 40) String driverPhone,
            @NotNull @DecimalMin("0.00") BigDecimal monthlyFee,
            @Min(1) int capacity
    ) {}

    public record RouteResponse(
            UUID id,
            String routeName,
            String vehicleNumber,
            String driverName,
            String driverPhone,
            BigDecimal monthlyFee,
            int capacity,
            long assignedCount
    ) {}

    public record AssignStudentRequest(
            @NotNull UUID routeId,
            @NotNull UUID studentId,
            @NotBlank @Size(max = 150) String pickupStop
    ) {}

    public record AssignmentResponse(
            UUID id,
            UUID routeId,
            String routeName,
            String vehicleNumber,
            UUID studentId,
            String studentName,
            String admissionNumber,
            String className,
            String pickupStop,
            String status
    ) {}
}