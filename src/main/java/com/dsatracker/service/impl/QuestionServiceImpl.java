package com.dsatracker.service.impl;

import com.dsatracker.service.*;
import com.dsatracker.dto.QuestionDtos.*;
import com.dsatracker.entity.*;
import com.dsatracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
public class QuestionServiceImpl implements QuestionService {
    private final QuestionRepository q;
    private final TopicRepository t;
    private final ProgressRepository progress;

    public QuestionServiceImpl(QuestionRepository q, TopicRepository t, ProgressRepository progress) {
        this.q = q; this.t = t; this.progress = progress;
    }

    private Response map(Question x) {
        return new Response(x.getQuestionId(), x.getTitle(), x.getProblemStatement(), x.getVideoUrl(),
                x.getSequenceNumber(), x.getTopic().getTopicId(), x.getTopic().getTitle(), x.getMethodName(),
                x.getJavaMethodSignature(), x.getCppMethodSignature(), pythonSignature(x), configured(x),
                javaConfigured(x), cppConfigured(x), pythonConfigured(x));
    }

    private AdminResponse adminMap(Question x) {
        return new AdminResponse(x.getQuestionId(), x.getTitle(), x.getProblemStatement(), x.getVideoUrl(),
                x.getSequenceNumber(), x.getTopic().getTopicId(), x.getTopic().getTitle(), x.getMethodName(),
                x.getJavaMethodSignature(), x.getCppMethodSignature(), x.getJavaHiddenMain(),
                x.getCppHiddenMain(), pythonSignature(x), x.getPythonHiddenMain(), configured(x),
                javaConfigured(x), cppConfigured(x), pythonConfigured(x));
    }

    private boolean configured(Question x) {
        return javaConfigured(x) || cppConfigured(x) || pythonConfigured(x);
    }

    private boolean javaConfigured(Question x) {
        return present(x.getMethodName()) && present(x.getJavaMethodSignature()) && present(x.getJavaHiddenMain());
    }

    private boolean cppConfigured(Question x) {
        return present(x.getMethodName()) && present(x.getCppMethodSignature()) && present(x.getCppHiddenMain());
    }

    private boolean pythonConfigured(Question x) {
        boolean explicitConfig = present(x.getMethodName()) && present(x.getPythonMethodSignature())
                && present(x.getPythonHiddenMain());
        boolean canUseSharedDriver = present(x.getMethodName()) && present(x.getJavaMethodSignature())
                && (javaConfigured(x) || cppConfigured(x));
        return explicitConfig || canUseSharedDriver;
    }

    private String pythonSignature(Question x) {
        if (present(x.getPythonMethodSignature())) return x.getPythonMethodSignature();
        if (!pythonConfigured(x)) return "";
        int open = x.getJavaMethodSignature().indexOf('(');
        int close = x.getJavaMethodSignature().lastIndexOf(')');
        if (open < 0 || close < open) return "";
        List<String> names = new ArrayList<>();
        for (String part : splitParameters(x.getJavaMethodSignature().substring(open + 1, close))) {
            java.util.regex.Matcher matcher = java.util.regex.Pattern
                    .compile("([A-Za-z_][A-Za-z0-9_]*)\\s*(?:\\[\\])?$").matcher(part.trim());
            if (matcher.find()) names.add(matcher.group(1));
        }
        return "def " + x.getMethodName() + "(self" + (names.isEmpty() ? "" : ", " + String.join(", ", names))
                + "):";
    }

    private List<String> splitParameters(String params) {
        List<String> parts = new ArrayList<>();
        int depth = 0, start = 0;
        for (int i = 0; i < params.length(); i++) {
            char ch = params.charAt(i);
            if (ch == '<') depth++;
            else if (ch == '>') depth--;
            else if (ch == ',' && depth == 0) {
                parts.add(params.substring(start, i));
                start = i + 1;
            }
        }
        if (start < params.length()) parts.add(params.substring(start));
        return parts;
    }

    private boolean present(String value) { return value != null && !value.isBlank(); }

    private void setRunnerConfig(Question x, Request r) {
        x.setMethodName(r.methodName());
        x.setJavaMethodSignature(r.javaMethodSignature());
        x.setCppMethodSignature(r.cppMethodSignature());
        x.setPythonMethodSignature(r.pythonMethodSignature());
        x.setJavaHiddenMain(r.javaHiddenMain());
        x.setCppHiddenMain(r.cppHiddenMain());
        x.setPythonHiddenMain(r.pythonHiddenMain());
    }

    public List<Response> byTopic(Long id) {
        return q.findByTopicTopicIdOrderBySequenceNumberAsc(id).stream().map(this::map).toList();
    }

    public List<AdminResponse> adminByTopic(Long id) {
        return q.findByTopicTopicIdOrderBySequenceNumberAsc(id).stream().map(this::adminMap).toList();
    }

    public Response get(Long id) { return map(q.findById(id).orElseThrow()); }

    public AdminResponse adminGet(Long id) { return adminMap(q.findById(id).orElseThrow()); }

    public Response create(Request r) {
        Topic topic = t.findById(r.topicId()).orElseThrow();
        Question x = new Question(r.title(), r.problemStatement(), r.videoUrl(), r.sequenceNumber(), topic);
        setRunnerConfig(x, r);
        return map(q.save(x));
    }

    public Response update(Long id, Request r) {
        Question x = q.findById(id).orElseThrow();
        x.setTitle(r.title());
        x.setProblemStatement(r.problemStatement());
        x.setVideoUrl(r.videoUrl());
        x.setSequenceNumber(r.sequenceNumber());
        setRunnerConfig(x, r);
        x.setTopic(t.findById(r.topicId()).orElseThrow());
        return map(q.save(x));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (!q.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found");
        }
        // Remove learners' progress and saved Java/C++ code first.
        progress.deleteAllByQuestionId(id);
        q.deleteById(id);
        q.flush();
    }
}
