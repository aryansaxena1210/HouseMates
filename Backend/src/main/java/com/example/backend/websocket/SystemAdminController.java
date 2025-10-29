package com.example.backend.websocket;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/system")
public class SystemAdminController {

    // POST /admin/system/ping?message=Hello
    @PostMapping("/ping")
    public ResponseEntity<Void> ping(@RequestParam(defaultValue = "Ping") String message) {
        long ts = System.currentTimeMillis();
        String payload = """
            {"type":"PING","message":"%s","ts":%d}
            """.formatted(escape(message), ts);
        SystemEndpoint.broadcast(payload);
        return ResponseEntity.ok().build();
    }

    // POST /admin/system/maintenance/on?message=We%E2%80%99ll%20be%20back%20soon
    @PostMapping("/maintenance/on")
    public ResponseEntity<Void> maintenanceOn(
            @RequestParam(defaultValue = "The app is under maintenance.") String message) {
        String payload = """
            {"type":"MAINTENANCE","status":"ON","message":"%s"}
            """.formatted(escape(message));
        SystemEndpoint.broadcast(payload);
        return ResponseEntity.ok().build();
    }

    // POST /admin/system/maintenance/off
    @PostMapping("/maintenance/off")
    public ResponseEntity<Void> maintenanceOff() {
        SystemEndpoint.broadcast("{\"type\":\"MAINTENANCE\",\"status\":\"OFF\"}");
        return ResponseEntity.ok().build();
    }

    private String escape(String s){ return s.replace("\"","\\\""); }
}
