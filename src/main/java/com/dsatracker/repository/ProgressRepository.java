package com.dsatracker.repository;

import com.dsatracker.entity.UserQuestionProgress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProgressRepository extends JpaRepository<UserQuestionProgress, Long> {
    Optional<UserQuestionProgress> findByUserUserIdAndQuestionQuestionId(Long userId, Long questionId);
    List<UserQuestionProgress> findByUserUserId(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from UserQuestionProgress p where p.question.questionId in "
            + "(select q.questionId from Question q where q.topic.topicId = :topicId)")
    int deleteAllByTopicId(@Param("topicId") Long topicId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from UserQuestionProgress p where p.question.questionId = :questionId")
    int deleteAllByQuestionId(@Param("questionId") Long questionId);
}
