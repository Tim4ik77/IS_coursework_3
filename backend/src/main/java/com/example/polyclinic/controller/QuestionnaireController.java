package com.example.polyclinic.controller;

import com.example.polyclinic.model.Question;
import com.example.polyclinic.model.QuestionAnswer;
import com.example.polyclinic.model.Questionnaire;
import com.example.polyclinic.repository.QuestionAnswerRepository;
import com.example.polyclinic.repository.QuestionRepository;
import com.example.polyclinic.repository.QuestionnaireRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questionnaires")
@CrossOrigin(origins = "*")
public class QuestionnaireController {

    private final QuestionnaireRepository questionnaireRepository;
    private final QuestionRepository questionRepository;
    private final QuestionAnswerRepository answerRepository;

    public QuestionnaireController(QuestionnaireRepository questionnaireRepository,
                                   QuestionRepository questionRepository,
                                   QuestionAnswerRepository answerRepository) {
        this.questionnaireRepository = questionnaireRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
    }

    @GetMapping("/doctor/{doctorId}")
    public List<Questionnaire> getDoctorQuestionnaires(@PathVariable Long doctorId) {
        return questionnaireRepository.findByDoctorId(doctorId);
    }

    @PostMapping
    public Questionnaire createQuestionnaire(@RequestBody Questionnaire questionnaire) {
        return questionnaireRepository.save(questionnaire);
    }

    @GetMapping("/{questionnaireId}/questions")
    public List<Question> getQuestions(@PathVariable Long questionnaireId) {
        return questionRepository.findByQuestionnaireId(questionnaireId);
    }

    @PostMapping("/questions")
    public Question addQuestion(@RequestBody Question question) {
        return questionRepository.save(question);
    }

    @PostMapping("/answers")
    public QuestionAnswer submitAnswer(@RequestBody QuestionAnswer answer) {
        return answerRepository.save(answer);
    }

    @GetMapping("/answers/appointment/{appointmentId}")
    public List<QuestionAnswer> getAppointmentAnswers(@PathVariable Long appointmentId) {
        return answerRepository.findByAppointmentId(appointmentId);
    }
}
