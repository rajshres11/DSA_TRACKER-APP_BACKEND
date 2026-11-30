package com.dsatracker.service.impl;

import com.dsatracker.service.TopicService;
import com.dsatracker.dto.TopicDtos.*;
import com.dsatracker.entity.Topic;
import com.dsatracker.repository.TopicRepository;
import com.dsatracker.repository.QuestionRepository;
import com.dsatracker.repository.ProgressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Comparator;
import java.util.List;

@Service
public class TopicServiceImpl implements TopicService {
    private final TopicRepository repo;
    private final QuestionRepository questions;
    private final ProgressRepository progress;

    public TopicServiceImpl(TopicRepository repo, QuestionRepository questions,
                            ProgressRepository progress) {
        this.repo = repo;
        this.questions = questions;
        this.progress = progress;
    }

    private Response map(Topic t) {
        return new Response(t.getTopicId(), t.getTitle(), t.getDescription(), t.getSequenceNumber());
    }

    public List<Response> all() {
        return repo.findAll().stream()
                .sorted(Comparator.comparing(t -> t.getSequenceNumber() == null ? 0 : t.getSequenceNumber()))
                .map(this::map).toList();
    }

    public Response get(Long id) { return map(repo.findById(id).orElseThrow()); }

    public Response create(Request r) {
        return map(repo.save(new Topic(r.title(), r.description(), r.sequenceNumber())));
    }

    public Response update(Long id, Request r) {
        Topic t = repo.findById(id).orElseThrow();
        t.setTitle(r.title());
        t.setDescription(r.description());
        t.setSequenceNumber(r.sequenceNumber());
        return map(repo.save(t));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found");
        }

        // Delete every learner's linked progress and saved answers first.
        progress.deleteAllByTopicId(id);
        questions.deleteAll(questions.findByTopicTopicIdOrderBySequenceNumberAsc(id));
        questions.flush();

        // Flush ordering prevents topic/question foreign-key violations.
        repo.deleteById(id);
        repo.flush();
    }
}
