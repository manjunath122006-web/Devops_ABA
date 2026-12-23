package com.devops.attendance;

import com.devops.attendance.model.Student;
import com.devops.attendance.service.AttendanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttendanceServiceTest {

    private AttendanceService service;

    @BeforeEach
    void setUp() {
        service = new AttendanceService(false);
    }

    @Test
    void markingPresentIncrementsTotalAndAttended() {
        Student student = service.addStudent("Test Student", "Computer Science", 10, 8);

        Student updated = service.markPresent(student.getId());

        assertEquals(11, updated.getTotalClasses());
        assertEquals(9, updated.getClassesAttended());
    }

    @Test
    void markingAbsentIncrementsOnlyTotal() {
        Student student = service.addStudent("Test Student", "Electronics", 10, 8);

        Student updated = service.markAbsent(student.getId());

        assertEquals(11, updated.getTotalClasses());
        assertEquals(8, updated.getClassesAttended());
    }

    @Test
    void calculatesAttendancePercentage() {
        Student student = service.addStudent("Test Student", "Mechanical", 40, 30);

        assertEquals(75.0, service.calculateAttendancePercentage(student.getId()), 0.001);
        assertFalse(student.isBelowThreshold(), "Exactly 75% should not be flagged");
    }

    @Test
    void newStudentWithNoClassesIsAtOneHundredPercent() {
        Student student = service.addStudent("New Student", "Civil", 0, 0);

        assertEquals(100.0, student.getAttendancePercentage(), 0.001);
        assertFalse(student.isBelowThreshold());
    }

    @Test
    void flagsStudentsBelowSeventyFivePercent() {
        service.addStudent("Safe Student", "Computer Science", 40, 36);
        Student low = service.addStudent("Low Student", "Computer Science", 40, 24);

        List<Student> flagged = service.getLowAttendanceStudents();

        assertEquals(1, flagged.size());
        assertEquals(low.getId(), flagged.get(0).getId());
        assertTrue(flagged.get(0).isBelowThreshold());
    }

    @Test
    void seededDataContainsLowAttendanceExamplesForTheDemo() {
        AttendanceService seeded = new AttendanceService();

        assertEquals(6, seeded.getAllStudents().size());
        assertFalse(seeded.getLowAttendanceStudents().isEmpty());
    }

    @Test
    void rejectsAttendedGreaterThanTotal() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addStudent("Invalid", "Civil", 10, 11));
    }

    @Test
    void unknownStudentThrows() {
        assertThrows(NoSuchElementException.class, () -> service.markPresent(9999L));
    }
}
