package com.devops.attendance.service;

import com.devops.attendance.model.Student;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory attendance store. No external database is required for the demo;
 * restarting the application restores the seeded sample data.
 */
public class AttendanceService {

    private final Map<Long, Student> students = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public AttendanceService() {
        seed();
    }

    /** Constructor used by tests that want an empty store. */
    public AttendanceService(boolean seedSampleData) {
        if (seedSampleData) {
            seed();
        }
    }

    private void seed() {
        addStudent("Aarav Sharma", "Computer Science", 40, 36);
        addStudent("Priya Nair", "Computer Science", 40, 28);
        addStudent("Rohan Mehta", "Electronics", 40, 31);
        addStudent("Sneha Reddy", "Mechanical", 40, 24);
        addStudent("Kiran Patel", "Civil", 40, 38);
        addStudent("Ananya Iyer", "Information Technology", 40, 34);
    }

    public List<Student> getAllStudents() {
        return students.values().stream()
                .sorted(Comparator.comparingLong(Student::getId))
                .toList();
    }

    public Student getStudent(long id) {
        Student student = students.get(id);
        if (student == null) {
            throw new NoSuchElementException("No student found with id " + id);
        }
        return student;
    }

    public Student addStudent(String name, String department, int totalClasses, int classesAttended) {
        long id = nextId.getAndIncrement();
        Student student = new Student(id, name, department, totalClasses, classesAttended);
        students.put(id, student);
        return student;
    }

    public Student markPresent(long id) {
        Student student = getStudent(id);
        student.markPresent();
        return student;
    }

    public Student markAbsent(long id) {
        Student student = getStudent(id);
        student.markAbsent();
        return student;
    }

    public double calculateAttendancePercentage(long id) {
        return getStudent(id).getAttendancePercentage();
    }

    public List<Student> getLowAttendanceStudents() {
        return getAllStudents().stream()
                .filter(Student::isBelowThreshold)
                .toList();
    }
}
