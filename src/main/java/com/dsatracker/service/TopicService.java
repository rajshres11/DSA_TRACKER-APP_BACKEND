package com.dsatracker.service;

import com.dsatracker.dto.TopicDtos.*;
import java.util.*;

public interface TopicService {
    List<Response> all();

    Response get(Long id);

    Response create(Request r);

    Response update(Long id, Request r);

    void delete(Long id);
}