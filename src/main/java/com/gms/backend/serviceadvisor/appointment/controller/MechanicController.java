package com.gms.backend.serviceadvisor.appointment.controller;

import com.gms.backend.serviceadvisor.appointment.model.Mechanic;
import com.gms.backend.serviceadvisor.appointment.repository.MechanicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("saAppointmentMechanicController")
@RequestMapping("/api/mechanics")
public class MechanicController {
    @Autowired
    private MechanicRepository repository;

    @GetMapping
    public List<Mechanic> getAll() {
        return repository.findAll();
    }
}