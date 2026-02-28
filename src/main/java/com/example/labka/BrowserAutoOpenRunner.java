package com.example.labka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.net.URI;

@Component
public class BrowserAutoOpenRunner {
    @Value("${app.browser.auto-open:false}")
    private boolean autoOpen;

    @Value("${server.port:8080}")
    private int serverPort;

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {
        if (!autoOpen || !Desktop.isDesktopSupported()) {
            return;
        }

        try {
            Desktop.getDesktop().browse(new URI("http://localhost:" + serverPort));
        } catch (Exception ignored) {
        }
    }
}
