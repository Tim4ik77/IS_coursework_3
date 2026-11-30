package com.example.polyclinic.service;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@EnableScheduling
public class ScheduledTaskService {

    private final PlPgSqlService plPgSqlService;

    public ScheduledTaskService(PlPgSqlService plPgSqlService) {
        this.plPgSqlService = plPgSqlService;
    }

    @Scheduled(fixedRate = 60000)
    public void executeBackgroundTasks() {
        try {
            plPgSqlService.runScheduledTasks();
        } catch (Exception e) {
        }
    }
}
