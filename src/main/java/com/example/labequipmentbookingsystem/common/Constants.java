package com.example.labequipmentbookingsystem.common;

/**
 * 业务常量：角色、预约状态、设备状态等。
 */
public final class Constants {

    private Constants() {
    }

    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_TEACHER = "TEACHER";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final String BOOKING_PENDING = "PENDING";
    public static final String BOOKING_APPROVED = "APPROVED";
    public static final String BOOKING_REJECTED = "REJECTED";
    public static final String BOOKING_CANCELLED = "CANCELLED";
    public static final String BOOKING_COMPLETED = "COMPLETED";

    public static final String EQUIPMENT_AVAILABLE = "AVAILABLE";
    public static final String EQUIPMENT_MAINTENANCE = "MAINTENANCE";
    public static final String EQUIPMENT_DISABLED = "DISABLED";

    public static boolean isAdmin(String role) {
        return ROLE_ADMIN.equals(role);
    }

    public static boolean isTeacherOrAdmin(String role) {
        return ROLE_TEACHER.equals(role) || ROLE_ADMIN.equals(role);
    }
}
