package com.apexclient.variable;

import java.util.Map;

/**
 * Resolves {{variable}} placeholders against the active environment.
 */
public interface VariableResolver {

    String resolve(String input);

    /**
     * Extracts all variable keys from a string for autocomplete.
     */
    Map<String, String> getActiveVariables();
}
