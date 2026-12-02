package com.dsatracker.service;

import com.dsatracker.dto.RunDtos.Request;
import com.dsatracker.entity.Question;
import com.dsatracker.repository.QuestionRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class Judge0Service {
    private static final int MAX_SOURCE_LENGTH = 50_000;
    private static final int MAX_INPUT_LENGTH = 10_000;

    private final QuestionRepository questions;
    private final RestClient client;
    private final String apiKey;

    public Judge0Service(QuestionRepository questions,
            @Value("${judge0.api-url:https://ce.judge0.com}") String apiUrl,
            @Value("${judge0.api-key:}") String apiKey) {
        this.questions = questions;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(15));
        this.client = RestClient.builder().requestFactory(requestFactory)
                .baseUrl(apiUrl.replaceAll("/+$", "")).build();
        this.apiKey = apiKey;
    }

    public String submit(Request request) {
        if (request.questionId() == null) throw badRequest("A question id is required.");
        if (request.code() == null || request.code().isBlank()) throw badRequest("Write a solution before running it.");
        if (request.code().length() > MAX_SOURCE_LENGTH) throw badRequest("The solution is too large (50 KB maximum).");
        String stdin = request.stdin() == null ? "" : request.stdin();
        if (stdin.length() > MAX_INPUT_LENGTH) throw badRequest("Test input is too large (10 KB maximum).");
        if (request.code().matches("(?is).*\\bmain\\s*\\(.*")) {
            throw badRequest("Remove main from your solution. The question's driver is provided automatically.");
        }

        Question question = questions.findById(request.questionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found."));
        String language = request.language() == null ? "" : request.language().toUpperCase();
        String driver;
        int languageId;
        if ("JAVA".equals(language)) {
            driver = question.getJavaHiddenMain();
            languageId = 91;
        } else if ("CPP".equals(language)) {
            driver = question.getCppHiddenMain();
            languageId = 105;
        } else if ("PYTHON".equals(language)) {
            driver = present(question.getPythonHiddenMain()) ? question.getPythonHiddenMain()
                    : defaultPythonDriver(question);
            languageId = 92;
        } else {
            throw badRequest("Choose Java, C++, or Python.");
        }
        if (driver == null || driver.isBlank()) {
            throw badRequest("An admin has not configured this question's hidden driver for " + language + ".");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        String source = request.code() + "\n\n" + driver;
        if ("JAVA".equals(language)) source = "import java.util.*;\nimport java.io.*;\n" + source;
        if ("PYTHON".equals(language)) source = "import sys, json, ast, math, heapq, bisect, itertools\n"
                + "from collections import *\nfrom typing import *\n" + source;
        if (source.length() > MAX_SOURCE_LENGTH) throw badRequest("The solution and driver are too large (50 KB maximum).");
        body.put("source_code", source);
        body.put("language_id", languageId);
        body.put("stdin", stdin);
        body.put("cpu_time_limit", 5);
        body.put("wall_time_limit", 10);
        body.put("memory_limit", 262144);

        Map<String, Object> response = exchangePost("/submissions?base64_encoded=false&wait=false", body);
        Object token = response.get("token");
        if (token == null || token.toString().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The code runner did not return a run token.");
        }
        return token.toString();
    }

    private boolean present(String value) {
        return value != null && !value.isBlank();
    }

    /** Provides a method-only Python adapter for existing Java/C++ configured questions.
     * Test inputs use the named assignments shown in the examples, such as
     * "nums = [1, 2], target = 3". */
    private String defaultPythonDriver(Question question) {
        String method = question.getMethodName();
        if (method == null || !method.matches("[A-Za-z_][A-Za-z0-9_]*")) return "";
        List<String> names = parameterNames(question.getJavaMethodSignature());
        String pythonNames = names.stream().map(n -> "\"" + n + "\"")
                .collect(java.util.stream.Collectors.joining(", "));
        return """
                import ast, json, re, sys
                _raw = sys.stdin.read().strip()
                _names = [%s]
                _matches = list(re.finditer(r'([A-Za-z_][A-Za-z0-9_]*)\\s*=\\s*', _raw))
                _values = {}
                for _i, _match in enumerate(_matches):
                    _end = _matches[_i + 1].start() if _i + 1 < len(_matches) else len(_raw)
                    _literal = _raw[_match.end():_end].strip().rstrip(',;').strip()
                    if _literal:
                        _values[_match.group(1)] = ast.literal_eval(_literal)
                if _values:
                    _args = [_values[n] for n in _names if n in _values]
                    if len(_args) != len(_names):
                        _args = list(_values.values())
                else:
                    try:
                        _value = ast.literal_eval(_raw)
                        _args = [_value] if len(_names) == 1 else list(_value) if isinstance(_value, (list, tuple)) else [_value]
                    except Exception:
                        _args = [ast.literal_eval(line.strip()) for line in _raw.splitlines() if line.strip()]
                _result = getattr(Solution(), '%s')(*_args)
                if _result is None and _args:
                    _result = _args[0]
                if isinstance(_result, bool):
                    print(str(_result).lower())
                elif isinstance(_result, (list, tuple, dict)):
                    print(json.dumps(_result, separators=(', ', ': ')))
                else:
                    print(_result if _result is not None else 'null')
                """.formatted(pythonNames, method);
    }

    private List<String> parameterNames(String signature) {
        if (signature == null) return List.of();
        int open = signature.indexOf('('), close = signature.lastIndexOf(')');
        if (open < 0 || close < open) return List.of();
        String params = signature.substring(open + 1, close);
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
        List<String> names = new ArrayList<>();
        for (String part : parts) {
            Matcher matcher = Pattern.compile("([A-Za-z_][A-Za-z0-9_]*)\\s*(?:\\[\\])?$").matcher(part.trim());
            if (matcher.find()) names.add(matcher.group(1));
        }
        return names;
    }

    public Map<String, Object> result(String token) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{16,128}")) throw badRequest("Invalid run token.");
        return exchangeGet("/submissions/" + token
                + "?base64_encoded=false&fields=stdout,stderr,compile_output,message,status,status_id,time,memory");
    }

    private Map<String, Object> exchangePost(String path, Map<String, Object> body) {
        try {
            return client.post().uri(path).contentType(MediaType.APPLICATION_JSON).headers(h -> addAuth(h))
                    .body(body).retrieve().body(new ParameterizedTypeReference<>() {});
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not submit code to the sandbox.");
        }
    }

    private Map<String, Object> exchangeGet(String path) {
        try {
            return client.get().uri(path).headers(h -> addAuth(h)).retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not retrieve the sandbox result.");
        }
    }

    private void addAuth(org.springframework.http.HttpHeaders headers) {
        if (apiKey != null && !apiKey.isBlank()) headers.set("X-Auth-Token", apiKey);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
