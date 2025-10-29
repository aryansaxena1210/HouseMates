package com.example.backend.websocket;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/system")
public class SystemAdminController {
    private final MaintenanceState ms;
    public SystemAdminController(MaintenanceState ms) { this.ms = ms; }

    @PostMapping("/maintenance/on")
    public ResponseEntity<Void> maintenanceOn(
            @RequestParam(defaultValue = "Maintenance") String reason) {
        ms.enable();
        // Optionally broadcast a JSON first (clients might not see it if we close instantly).
        // SystemEndpoint.broadcast("{\"type\":\"MAINTENANCE\",\"status\":\"ON\"}");
        ChatServer.disconnectAll(reason);
        // If you have SystemEndpoint: SystemEndpoint.disconnectAll(reason);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/maintenance/off")
    public ResponseEntity<Void> maintenanceOff() {
        ms.disable();
        // Optionally notify: SystemEndpoint.broadcast("{\"type\":\"MAINTENANCE\",\"status\":\"OFF\"}");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/maintenance")
    public String status() { return ms.isOn() ? "ON" : "OFF"; }
}
