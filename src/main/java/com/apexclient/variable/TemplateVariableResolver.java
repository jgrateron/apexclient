package com.apexclient.variable;

import com.apexclient.environment.Environment;
import com.apexclient.environment.EnvironmentRepository;
import com.apexclient.environment.EnvironmentVariable;
import com.apexclient.environment.EnvironmentVariableRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class TemplateVariableResolver implements VariableResolver {

    private static final Pattern VAR_PATTERN = Pattern.compile("\\{\\{\\s*(\\w+(?:\\.\\w+)*)\\s*\\}\\}");

    private final EnvironmentRepository environmentRepository;
    private final EnvironmentVariableRepository variableRepository;

    public TemplateVariableResolver(EnvironmentRepository environmentRepository,
                                     EnvironmentVariableRepository variableRepository) {
        this.environmentRepository = environmentRepository;
        this.variableRepository = variableRepository;
    }

    @Override
    public String resolve(String input) {
        if (input == null || input.isEmpty()) return input;

        Map<String, String> vars = getActiveVariables();
        if (vars.isEmpty()) return input;

        StringBuilder sb = new StringBuilder();
        Matcher matcher = VAR_PATTERN.matcher(input);
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = vars.getOrDefault(key, matcher.group(0));
            matcher.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public String resolveDeep(String json) {
        if (json == null || json.isEmpty()) return json;
        String result = resolve(json);
        // Resolve up to 5 levels of nesting
        for (int i = 0; i < 5; i++) {
            String next = resolve(result);
            if (next.equals(result)) break;
            result = next;
        }
        return result;
    }

    @Override
    public Map<String, String> getActiveVariables() {
        Optional<Environment> active = environmentRepository.findByWorkspaceIdAndIsActiveTrue(1L);
        if (active.isEmpty()) return Collections.emptyMap();

        return variableRepository.findByEnvironmentIdAndEnabledTrueOrderBySortOrderAsc(active.get().getId())
                .stream()
                .collect(Collectors.toMap(
                        EnvironmentVariable::getVariableKey,
                        EnvironmentVariable::getVariableValue,
                        (a, b) -> b,
                        LinkedHashMap::new
                ));
    }
}
