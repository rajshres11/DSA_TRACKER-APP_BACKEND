package com.dsatracker.service;

import com.dsatracker.dto.QuestionDtos.*;
import java.util.*;

public interface QuestionService {
    List<Response> byTopic(Long topicId);

    List<AdminResponse> adminByTopic(Long topicId);

    Response get(Long id);

    AdminResponse adminGet(Long id);

    Response create(Request r);

    Response update(Long id, Request r);

    void delete(Long id);
}
