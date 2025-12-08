package com.example.backend.test_controller;

import com.example.backend.websocket.ChatServer;
import com.example.backend.websocket.MaintenanceState;
import com.example.backend.websocket.SystemAdminController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SystemAdminControllerTest {

    private MaintenanceState maintenanceState;
    private SystemAdminController controller;

    @BeforeEach
    void setup() {
        maintenanceState = Mockito.spy(new MaintenanceState());
        controller = new SystemAdminController(maintenanceState);
    }

    // ------------------ maintenance ON ------------------

    @Test
    void maintenanceOn_success_callsEnable_andDisconnectAll() {
        // Reason input
        String reason = "TestingReason";

        try (MockedStatic<ChatServer> mockStatic = Mockito.mockStatic(ChatServer.class)) {
            ResponseEntity<Void> response = controller.maintenanceOn(reason);

            assertEquals(200, response.getStatusCodeValue());

            // MaintenanceState should be enabled
            verify(maintenanceState).enable();

            // Static method called
            mockStatic.verify(() -> ChatServer.disconnectAll(reason));
        }
    }

    // ------------------ maintenance OFF ------------------

    @Test
    void maintenanceOff_success_callsDisable() {
        ResponseEntity<Void> response = controller.maintenanceOff();

        assertEquals(200, response.getStatusCodeValue());
        verify(maintenanceState).disable();
    }

    // ------------------ getStatus() ------------------

    @Test
    void getStatus_returns_ON_whenStateEnabled() {
        maintenanceState.enable();

        ResponseEntity<Map<String, Object>> response = controller.getStatus();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("ON", response.getBody().get("status"));
    }

    @Test
    void getStatus_returns_OFF_whenStateDisabled() {
        maintenanceState.disable();

        ResponseEntity<Map<String, Object>> response = controller.getStatus();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("OFF", response.getBody().get("status"));
    }
}
