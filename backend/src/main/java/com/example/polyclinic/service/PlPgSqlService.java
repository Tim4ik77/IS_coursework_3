package com.example.polyclinic.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class PlPgSqlService {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public Long registerPatient(String login, String passwordHash, String name, LocalDate birthDate, String oms) {
        Query query = entityManager.createNativeQuery(
                "SELECT clinic.register_patient(:login, :hash, :name, :birth, :oms)"
        );
        query.setParameter("login", login);
        query.setParameter("hash", passwordHash);
        query.setParameter("name", name);
        query.setParameter("birth", birthDate);
        query.setParameter("oms", oms);
        return ((Number) query.getSingleResult()).longValue();
    }

    @Transactional
    public Long bookAppointment(Long patientId, Long slotId, String bookingType, Long actorUserId, Long careActionId, Boolean held) {
        Query query = entityManager.createNativeQuery(
                "SELECT clinic.book_appointment(:patient, :slot, :type, :actor, :action, :held)"
        );
        query.setParameter("patient", patientId);
        query.setParameter("slot", slotId);
        query.setParameter("type", bookingType);
        query.setParameter("actor", actorUserId);
        query.setParameter("action", careActionId);
        query.setParameter("held", held != null ? held : false);
        return ((Number) query.getSingleResult()).longValue();
    }

    @Transactional
    public void cancelAppointment(Long appointmentId) {
        Query query = entityManager.createNativeQuery("CALL clinic.cancel_appointment(:app)");
        query.setParameter("app", appointmentId);
        query.executeUpdate();
    }

    @Transactional
    public void completeAppointment(Long appointmentId, Long episodeId, Long doctorId,
                                    String complaints, String examination, String diagnosis, String recommendations) {
        Query query = entityManager.createNativeQuery(
                "CALL clinic.complete_appointment(:app, :episode, :doc, :comp, :exam, :diag, :rec)"
        );
        query.setParameter("app", appointmentId);
        query.setParameter("episode", episodeId);
        query.setParameter("doc", doctorId);
        query.setParameter("comp", complaints);
        query.setParameter("exam", examination);
        query.setParameter("diag", diagnosis);
        query.setParameter("rec", recommendations);
        query.executeUpdate();
    }

    @Transactional
    public String getEpisodeSummary(Long episodeId) {
        Query query = entityManager.createNativeQuery("SELECT clinic.episode_summary(:episode)");
        query.setParameter("episode", episodeId);
        Object result = query.getSingleResult();
        return result != null ? result.toString() : "{}";
    }

    @Transactional
    public Long moveAppointment(Long appointmentId, Long slotId, Long actorUserId) {
        Query query = entityManager.createNativeQuery(
                "SELECT clinic.move_appointment(:app, :slot, :actor)"
        );
        query.setParameter("app", appointmentId);
        query.setParameter("slot", slotId);
        query.setParameter("actor", actorUserId);
        return ((Number) query.getSingleResult()).longValue();
    }

    @Transactional
    public Long offerSlot(Long slotId, Long actorUserId) {
        Query query = entityManager.createNativeQuery(
                "SELECT clinic.offer_slot(:slot, :actor)"
        );
        query.setParameter("slot", slotId);
        query.setParameter("actor", actorUserId);
        Object res = query.getSingleResult();
        return res != null ? ((Number) res).longValue() : null;
    }

    @Transactional
    public Long confirmHold(Long holdId, Long patientId) {
        Query query = entityManager.createNativeQuery(
                "SELECT clinic.confirm_hold(:hold, :patient)"
        );
        query.setParameter("hold", holdId);
        query.setParameter("patient", patientId);
        return ((Number) query.getSingleResult()).longValue();
    }

    @Transactional
    public void declineHold(Long holdId, Long patientId) {
        Query query = entityManager.createNativeQuery(
                "CALL clinic.decline_hold(:hold, :patient)"
        );
        query.setParameter("hold", holdId);
        query.setParameter("patient", patientId);
        query.executeUpdate();
    }

    @Transactional
    public void addNoteAddendum(Long medicalNoteId, Long doctorId, String content) {
        Query query = entityManager.createNativeQuery(
                "INSERT INTO clinic.note_addenda(medical_note_id, doctor_id, content) VALUES(:note, :doc, :content)"
        );
        query.setParameter("note", medicalNoteId);
        query.setParameter("doc", doctorId);
        query.setParameter("content", content);
        query.executeUpdate();
    }

    @Transactional
    public void runScheduledTasks() {
        entityManager.createNativeQuery("CALL clinic.expire_holds()").executeUpdate();
        entityManager.createNativeQuery("CALL clinic.close_inactive_episodes()").executeUpdate();
    }
}
