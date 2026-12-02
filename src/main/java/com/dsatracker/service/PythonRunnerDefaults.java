package com.dsatracker.service;

import com.dsatracker.entity.Question;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Builds and stores a question-specific Python signature and hidden stdin driver. */
public final class PythonRunnerDefaults {
    private PythonRunnerDefaults() {}

    public static boolean canGenerate(Question question) {
        if (!present(question.getMethodName())) return false;
        boolean javaRunner = present(question.getJavaMethodSignature()) && present(question.getJavaHiddenMain());
        boolean cppRunner = present(question.getCppMethodSignature()) && present(question.getCppHiddenMain());
        return (javaRunner || cppRunner) && !parameterNames(signatureSource(question)).isEmpty();
    }

    public static String signatureFor(Question question) {
        if (present(question.getPythonMethodSignature())) return question.getPythonMethodSignature();
        if (!canGenerate(question)) return "";
        List<String> names = parameterNames(signatureSource(question));
        return "def " + question.getMethodName() + "(self" + (names.isEmpty() ? "" : ", " + String.join(", ", names))
                + "):";
    }

    public static String driverFor(Question question) {
        String method = question.getMethodName();
        if (!canGenerate(question) || method == null || !method.matches("[A-Za-z_][A-Za-z0-9_]*")) return "";
        String names = parameterNames(signatureSource(question)).stream()
                .map(name -> "\"" + name + "\"")
                .collect(java.util.stream.Collectors.joining(", "));
        return """
                import ast, json, re, sys
                def main():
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
                        _args = [_values[name] for name in _names if name in _values]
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

                if __name__ == "__main__":
                    main()
                """.formatted(names, method);
    }

    private static String signatureSource(Question question) {
        return present(question.getJavaMethodSignature())
                ? question.getJavaMethodSignature()
                : question.getCppMethodSignature();
    }

    private static List<String> parameterNames(String signature) {
        List<String> names = new ArrayList<>();
        if (signature == null) return names;
        int open = signature.indexOf('('), close = signature.lastIndexOf(')');
        if (open < 0 || close < open) return names;
        String params = signature.substring(open + 1, close);
        int depth = 0, start = 0;
        List<String> parts = new ArrayList<>();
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
        for (String part : parts) {
            Matcher matcher = Pattern.compile("([A-Za-z_][A-Za-z0-9_]*)\\s*(?:\\[\\])?$").matcher(part.trim());
            if (matcher.find()) names.add(matcher.group(1));
        }
        return names;
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
