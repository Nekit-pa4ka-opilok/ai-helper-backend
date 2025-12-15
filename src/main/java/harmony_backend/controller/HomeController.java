package harmony_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Harmony Backend is running! Available endpoints: " +
               "<br><a href='/api/test/hello'>/api/test/hello</a>" +
               "<br><a href='/api/psychologists'>/api/psychologists</a>" +
               "<br><a href='/api/clients'>/api/clients</a>" +
               "<br><a href='/api/appointments'>/api/appointments</a>" +
               "<br><a href='/h2-console'>/h2-console</a>";
    }
}