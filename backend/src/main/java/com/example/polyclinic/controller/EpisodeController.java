package com.example.polyclinic.controller;

import com.example.polyclinic.model.Episode;
import com.example.polyclinic.repository.EpisodeRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/episodes")
@CrossOrigin(origins = "*")
public class EpisodeController {

    private final EpisodeRepository episodeRepository;
    private final com.example.polyclinic.service.PlPgSqlService plPgSqlService;

    public EpisodeController(EpisodeRepository episodeRepository, com.example.polyclinic.service.PlPgSqlService plPgSqlService) {
        this.episodeRepository = episodeRepository;
        this.plPgSqlService = plPgSqlService;
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<String> getEpisodeSummary(@PathVariable Long id) {
        try {
            String summary = plPgSqlService.getEpisodeSummary(id);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @GetMapping("/patient/{patientId}")
    public List<Episode> getPatientEpisodes(@PathVariable Long patientId) {
        return episodeRepository.findByPatientId(patientId);
    }

    @PostMapping
    public Episode createEpisode(@RequestBody Episode episode) {
        return episodeRepository.save(episode);
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<Episode> closeEpisode(@PathVariable Long id) {
        return episodeRepository.findById(id).map(episode -> {
            episode.setStatus("Закрыт");
            Episode updated = episodeRepository.save(episode);
            return ResponseEntity.ok(updated);
        }).orElse(ResponseEntity.notFound().build());
    }
}
