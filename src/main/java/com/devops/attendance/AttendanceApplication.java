package com.devops.attendance;

import com.devops.attendance.controller.AttendanceController;
import com.devops.attendance.service.AttendanceService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Entry point. Port resolution order: first CLI argument, PORT environment
 * variable, then 8080.
 */
public final class AttendanceApplication {

    private AttendanceApplication() {
    }

    public static void main(String[] args) throws IOException {
        int port = resolvePort(args);
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new AttendanceController(new AttendanceService()));
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        System.out.println("College Attendance Management running at http://localhost:" + port);
    }

    static int resolvePort(String[] args) {
        String value = null;
        if (args != null && args.length > 0 && !args[0].isBlank()) {
            value = args[0];
        } else {
            value = System.getenv("PORT");
        }
        if (value == null || value.isBlank()) {
            return 8080;
        }
        int port = Integer.parseInt(value.trim());
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port must be between 1 and 65535");
        }
        return port;
    }
}
