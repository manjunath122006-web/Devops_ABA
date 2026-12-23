package com.devops.attendance.model;

import java.util.Objects;

/**
 * A student and their aggregate attendance record.
 */
public class Student {

    public static final double LOW_ATTENDANCE_THRESHOLD = 75.0;

    private final long id;
    private final String name;
    private final String department;
    private int totalClasses;
    private int classesAttended;

    public Student(long id, String name, String department, int totalClasses, int classesAttended) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student id must be positive");
        }
        this.id = id;
        this.name = requireText(name, "name");
        this.department = requireText(department, "department");
        validateCounts(totalClasses, classesAttended);
        this.totalClasses = totalClasses;
        this.classesAttended = classesAttended;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return trimmed;
    }

    private static void validateCounts(int totalClasses, int classesAttended) {
        if (totalClasses < 0 || classesAttended < 0) {
            throw new IllegalArgumentException("Class counts must not be negative");
        }
        if (classesAttended > totalClasses) {
            throw new IllegalArgumentException("Classes attended cannot exceed total classes");
        }
    }

    public synchronized void markPresent() {
        totalClasses++;
        classesAttended++;
    }

    public synchronized void markAbsent() {
        totalClasses++;
    }

    public synchronized double getAttendancePercentage() {
        if (totalClasses == 0) {
            return 100.0;
        }
        return (classesAttended * 100.0) / totalClasses;
    }

    public boolean isBelowThreshold() {
        return getAttendancePercentage() < LOW_ATTENDANCE_THRESHOLD;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public synchronized int getTotalClasses() {
        return totalClasses;
    }

    public synchronized int getClassesAttended() {
        return classesAttended;
    }
}
