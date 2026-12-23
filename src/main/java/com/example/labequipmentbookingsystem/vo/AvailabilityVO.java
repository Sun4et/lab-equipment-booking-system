package com.example.labequipmentbookingsystem.vo;

public record AvailabilityVO(
        Long equipmentId,
        Integer totalStock,
        long bookedQuantity,
        long availableQuantity,
        String status,
        boolean bookable) {
}
