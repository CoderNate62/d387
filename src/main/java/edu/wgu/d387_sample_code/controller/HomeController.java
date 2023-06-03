package edu.wgu.d387_sample_code.controller;

import edu.wgu.d387_sample_code.service.LocalizationService;
import org.hibernate.mapping.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@RestController
public class HomeController {

    private final LocalizationService localizationService;

    public HomeController(LocalizationService localizationService) {
        this.localizationService = localizationService;
    }

    @GetMapping("/")
    public ConcurrentMap<String, String> displayWelcomeMessage() throws InterruptedException {
        // Create a map to store the messages
        ConcurrentMap<String, String> messages = new ConcurrentHashMap<>();

        // Create threads for English and French
        Thread thread1 = new Thread(() -> {
            String message = localizationService.getWelcomeMessage(Locale.ENGLISH);
            System.out.println("English Message: " + message);
            messages.put("English", message);
        });

        Thread thread2 = new Thread(() -> {
            String message = localizationService.getWelcomeMessage(Locale.FRENCH);
            System.out.println("French Message: " + message);
            messages.put("French", message);
        });

        // Start the threads
        thread1.start();
        thread2.start();

        // Wait for both threads to finish
        thread1.join();
        thread2.join();

        // Return the messages
        return messages;
    }
}