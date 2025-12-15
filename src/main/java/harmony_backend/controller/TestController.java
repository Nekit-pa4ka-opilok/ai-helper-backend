package harmony_backend.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "http://localhost:3000")
public class TestController {
    
    @GetMapping("/hello")
    public String hello() {
        return "Hello from Harmony Backend! Server is running successfully!";
    }
    
    @GetMapping("/status")
    public String status() {
        return "{\"status\": \"OK\", \"message\": \"Harmony Backend is running\"}";
    }
}