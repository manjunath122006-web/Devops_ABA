package com.devops.attendance.controller;

import com.devops.attendance.model.Student;
import com.devops.attendance.service.AttendanceService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP routing for the dashboard and the small JSON REST API.
 * Uses the JDK's embedded HTTP server so the demo needs no web framework.
 */
public class AttendanceController implements HttpHandler {

    private static final Pattern STUDENT_ACTION =
            Pattern.compile("^/api/students/(\\d+)/(present|absent)$");

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if ("GET".equals(method) && ("/".equals(path) || "/index.html".equals(path))) {
                serveIndex(exchange);
            } else if ("GET".equals(method) && "/api/health".equals(path)) {
                sendJson(exchange, 200, "{\"status\":\"UP\"}");
            } else if ("GET".equals(method) && "/api/students".equals(path)) {
                sendJson(exchange, 200, studentsToJson(service.getAllStudents()));
            } else if ("GET".equals(method) && "/api/students/low-attendance".equals(path)) {
                sendJson(exchange, 200, studentsToJson(service.getLowAttendanceStudents()));
            } else if ("POST".equals(method) && "/api/students".equals(path)) {
                createStudent(exchange);
            } else if ("POST".equals(method) && STUDENT_ACTION.matcher(path).matches()) {
                markAttendance(exchange, path);
            } else {
                sendJson(exchange, 404, "{\"error\":\"Not found\"}");
            }
        } catch (NoSuchElementException e) {
            sendJson(exchange, 404, errorJson(e.getMessage()));
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    private void serveIndex(HttpExchange exchange) throws IOException {
        try (InputStream input = getClass().getResourceAsStream("/static/index.html")) {
            if (input == null) {
                sendJson(exchange, 500, "{\"error\":\"Dashboard resource is missing\"}");
                return;
            }
            byte[] body = input.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
        } finally {
            exchange.close();
        }
    }

    private void createStudent(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String name = extractString(body, "name");
        String department = extractString(body, "department");
        int totalClasses = extractInt(body, "totalClasses", 0);
        int classesAttended = extractInt(body, "classesAttended", 0);

        Student created = service.addStudent(name, department, totalClasses, classesAttended);
        sendJson(exchange, 201, studentToJson(created));
    }

    private void markAttendance(HttpExchange exchange, String path) throws IOException {
        Matcher matcher = STUDENT_ACTION.matcher(path);
        if (!matcher.matches()) {
            sendJson(exchange, 404, "{\"error\":\"Not found\"}");
            return;
        }
        long id = Long.parseLong(matcher.group(1));
        Student updated = "present".equals(matcher.group(2))
                ? service.markPresent(id)
                : service.markAbsent(id);
        sendJson(exchange, 200, studentToJson(updated));
    }

    private static String extractString(String json, String field) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(field) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return matcher.group(1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    private static int extractInt(String json, String field, int defaultValue) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(field) + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : defaultValue;
    }

    static String studentsToJson(List<Student> students) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < students.size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append(studentToJson(students.get(i)));
        }
        return json.append(']').toString();
    }

    static String studentToJson(Student student) {
        return String.format(Locale.ROOT,
                "{\"id\":%d,\"name\":\"%s\",\"department\":\"%s\","
                        + "\"totalClasses\":%d,\"classesAttended\":%d,"
                        + "\"attendancePercentage\":%.2f,\"lowAttendance\":%s}",
                student.getId(),
                escapeJson(student.getName()),
                escapeJson(student.getDepartment()),
                student.getTotalClasses(),
                student.getClassesAttended(),
                student.getAttendancePercentage(),
                student.isBelowThreshold());
    }

    private static String errorJson(String message) {
        return "{\"error\":\"" + escapeJson(message == null ? "Request failed" : message) + "\"}";
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
