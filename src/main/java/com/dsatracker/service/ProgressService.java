package com.dsatracker.service;

import com.dsatracker.dto.ProgressDtos.*;
import java.util.*;

public interface ProgressService {
    List<Response> all(String email);

    Response one(Long id, String email);

    Response saveCode(Long id, CodeRequest r, String email);

    Response recordFailedAttempt(Long id, FailedAttemptRequest r, String email);

    Response completion(Long id, CompletionRequest r, String email);

    List<Response> topic(Long topicId, String email);

    CreditSummary credits(String email);
}
