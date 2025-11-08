package com.example.backend.websocket;

import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Service;

@Service
public class MaintenanceState {
    private final AtomicBoolean on = new AtomicBoolean(false);
    public boolean isOn() { return on.get(); }
    public void enable()  { on.set(true); }
    public void disable() { on.set(false); }
}
