package harmony_backend.controller;

import harmony_backend.entity.Appointment;
import harmony_backend.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:3000")
public class AppointmentController {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @GetMapping
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
    
    @GetMapping("/client/{clientId}")
    public List<Appointment> getAppointmentsByClient(@PathVariable Long clientId) {
        return appointmentRepository.findByClientId(clientId);
    }
    
    @GetMapping("/psychologist/{psychologistId}")
    public List<Appointment> getAppointmentsByPsychologist(@PathVariable Long psychologistId) {
        return appointmentRepository.findByPsychologistId(psychologistId);
    }
    
    @PostMapping
    public Appointment createAppointment(@RequestBody Appointment appointment) {
        return appointmentRepository.save(appointment);
    }
}