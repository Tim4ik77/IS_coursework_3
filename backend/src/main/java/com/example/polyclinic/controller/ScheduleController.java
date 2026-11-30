package com.example.polyclinic.controller;

import com.example.polyclinic.model.DoctorSchedule;
import com.example.polyclinic.repository.DoctorScheduleRepository;
import com.example.polyclinic.service.ScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schedules")
@CrossOrigin(origins = "*")
public class ScheduleController {

    private final DoctorScheduleRepository scheduleRepository;
    private final ScheduleService scheduleService;

    public ScheduleController(DoctorScheduleRepository scheduleRepository, ScheduleService scheduleService) {
        this.scheduleRepository = scheduleRepository;
        this.scheduleService = scheduleService;
    }

    @PostMapping
    public DoctorSchedule createSchedule(@RequestBody DoctorSchedule schedule) {
        DoctorSchedule saved = scheduleRepository.save(schedule);
        scheduleService.generateSlotsForSchedule(saved.getId());
        return saved;
    }
}
