package com.example.polyclinic.service;

import com.example.polyclinic.model.DoctorSchedule;
import com.example.polyclinic.model.Slot;
import com.example.polyclinic.repository.DoctorScheduleRepository;
import com.example.polyclinic.repository.SlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ScheduleService {

    private final DoctorScheduleRepository scheduleRepository;
    private final SlotRepository slotRepository;

    public ScheduleService(DoctorScheduleRepository scheduleRepository, SlotRepository slotRepository) {
        this.scheduleRepository = scheduleRepository;
        this.slotRepository = slotRepository;
    }

    @Transactional
    public void generateSlotsForSchedule(Long scheduleId) {
        DoctorSchedule schedule = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new RuntimeException("Расписание врача не найдено"));

        LocalTime currentStart = schedule.getStartTime();
        LocalTime dayEnd = schedule.getEndTime();
        int duration = schedule.getSlotDurationMinutes();

        while (currentStart.plusMinutes(duration).compareTo(dayEnd) <= 0) {
            LocalTime currentEnd = currentStart.plusMinutes(duration);

            Slot slot = new Slot();
            slot.setDoctorId(schedule.getDoctorId());
            slot.setStartTime(LocalDateTime.of(schedule.getWorkDate(), currentStart));
            slot.setEndTime(LocalDateTime.of(schedule.getWorkDate(), currentEnd));
            slot.setIsBooked(false);

            slotRepository.save(slot);
            currentStart = currentEnd;
        }
    }
}
