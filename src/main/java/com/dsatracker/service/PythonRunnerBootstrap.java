package com.dsatracker.service;

import com.dsatracker.entity.Question;
import com.dsatracker.repository.QuestionRepository;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Backfills Python templates for existing questions after Flyway has prepared the columns. */
@Component
public class PythonRunnerBootstrap implements ApplicationRunner {
    private final QuestionRepository questions;

    public PythonRunnerBootstrap(QuestionRepository questions) {
        this.questions = questions;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Question> updates = questions.findAll().stream()
                .filter(PythonRunnerDefaults::canGenerate)
                .filter(question -> blank(question.getPythonMethodSignature()) || blank(question.getPythonHiddenMain()))
                .toList();

        for (Question question : updates) {
            if (blank(question.getPythonMethodSignature())) {
                question.setPythonMethodSignature(PythonRunnerDefaults.signatureFor(question));
            }
            if (blank(question.getPythonHiddenMain())) {
                question.setPythonHiddenMain(PythonRunnerDefaults.driverFor(question));
            }
        }
        questions.saveAll(updates);
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
