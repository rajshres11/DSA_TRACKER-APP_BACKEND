package com.dsatracker.repository;

import com.dsatracker.entity.Question;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByTopicTopicIdOrderBySequenceNumberAsc(Long topicId);
}
