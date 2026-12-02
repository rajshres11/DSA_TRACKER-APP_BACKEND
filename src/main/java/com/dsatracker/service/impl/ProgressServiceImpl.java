package com.dsatracker.service.impl;

import com.dsatracker.service.*;
import com.dsatracker.dto.ProgressDtos.*;
import com.dsatracker.entity.*;
import com.dsatracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class ProgressServiceImpl implements ProgressService {
    private final ProgressRepository p;
    private final UserRepository u;
    private final QuestionRepository q;

    public ProgressServiceImpl(ProgressRepository p, UserRepository u, QuestionRepository q) {
        this.p = p;
        this.u = u;
        this.q = q;
    }

    private User user(String e) {
        return u.findByEmail(e).orElseThrow();
    }

    private UserQuestionProgress get(User x, Question y) {
        return p.findByUserUserIdAndQuestionQuestionId(x.getUserId(), y.getQuestionId())
                .orElseGet(() -> p.save(new UserQuestionProgress(x, y)));
    }

    private Response map(UserQuestionProgress x) {
        return new Response(x.getQuestion().getQuestionId(), x.getQuestion().getTitle(), x.getCompleted(),
                x.getJavaCode(), x.getCppCode(), x.getPythonCode(), x.getFailedAttempts(), x.getLastFailureType(),
                x.getLastFailedLanguage(), x.getLastFailedAt());
    }

    public List<Response> all(String e) {
        return p.findByUserUserId(user(e).getUserId()).stream().map(this::map).toList();
    }

    public Response one(Long id, String e) {
        return map(get(user(e), q.findById(id).orElseThrow()));
    }

    public Response saveCode(Long id, CodeRequest r, String e) {
        if (!"JAVA".equalsIgnoreCase(r.language()) && !"CPP".equalsIgnoreCase(r.language())
                && !"PYTHON".equalsIgnoreCase(r.language())
                && !"C++".equalsIgnoreCase(r.language()))
            throw new IllegalArgumentException("language must be JAVA, CPP, or PYTHON");
        UserQuestionProgress x = get(user(e), q.findById(id).orElseThrow());
        if ("JAVA".equalsIgnoreCase(r.language()))
            x.setJavaCode(r.code());
        else if ("PYTHON".equalsIgnoreCase(r.language()))
            x.setPythonCode(r.code());
        else
            x.setCppCode(r.code());
        return map(p.save(x));
    }

    public Response recordFailedAttempt(Long id, FailedAttemptRequest r, String e) {
        String language = r.language() == null ? "" : r.language().trim().toUpperCase(Locale.ROOT);
        if ("C++".equals(language)) language = "CPP";
        if (!"JAVA".equals(language) && !"CPP".equals(language) && !"PYTHON".equals(language))
            throw new IllegalArgumentException("language must be JAVA, CPP, or PYTHON");

        String failureType = r.failureType() == null ? "WRONG_ANSWER"
                : r.failureType().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("COMPILE_ERROR", "RUNTIME_ERROR", "TIME_LIMIT", "WRONG_ANSWER", "EXECUTION_ERROR")
                .contains(failureType))
            throw new IllegalArgumentException("unsupported failure type");

        UserQuestionProgress x = get(user(e), q.findById(id).orElseThrow());
        x.recordFailedAttempt(failureType, language);
        return map(p.save(x));
    }

    @Transactional
    public Response completion(Long id, CompletionRequest r, String e) {
        User account = u.findByEmailForUpdate(e).orElseThrow();
        UserQuestionProgress x = get(account, q.findById(id).orElseThrow());
        boolean completed = Boolean.TRUE.equals(r.completed());
        boolean awardCredits = completed && !x.isCreditAwarded();
        x.setCompleted(completed);
        if (awardCredits) {
            x.setCreditAwarded(true);
        }
        UserQuestionProgress saved = p.save(x);
        if (awardCredits) {
            u.addCredits(account.getUserId(), 10);
        }
        return map(saved);
    }

    @Transactional(readOnly = true)
    public CreditSummary credits(String e) {
        User account = user(e);
        long communityCredits = Optional.ofNullable(u.sumCreditsByRole(Role.USER)).orElse(0L);
        long milestoneCredits = 10_000L;
        return new CreditSummary(account.getCredits(), communityCredits, milestoneCredits,
                communityCredits >= milestoneCredits);
    }

    public List<Response> topic(Long id, String e) {
        User x = user(e);
        return q.findByTopicTopicIdOrderBySequenceNumberAsc(id).stream()
                .map(z -> p.findByUserUserIdAndQuestionQuestionId(x.getUserId(), z.getQuestionId()).map(this::map)
                        .orElse(new Response(z.getQuestionId(), z.getTitle(), false, null, null, null,
                                0, null, null, null)))
                .toList();
    }
}
