package com.apexclient.environment;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class EnvironmentService {

    private final EnvironmentRepository environmentRepository;
    private final EnvironmentVariableRepository variableRepository;

    public EnvironmentService(EnvironmentRepository environmentRepository,
                              EnvironmentVariableRepository variableRepository) {
        this.environmentRepository = environmentRepository;
        this.variableRepository = variableRepository;
    }

    public List<Environment> findByWorkspaceId(Long workspaceId) {
        return environmentRepository.findByWorkspaceIdOrderByNameAsc(workspaceId);
    }

    public Optional<Environment> getActive(Long workspaceId) {
        return environmentRepository.findByWorkspaceIdAndIsActiveTrue(workspaceId);
    }

    public Environment getById(Long id) {
        return environmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Environment not found: " + id));
    }

    public Environment create(Long workspaceId, Environment env) {
        env.setWorkspaceId(workspaceId);
        return environmentRepository.save(env);
    }

    public Environment update(Long id, Environment updated) {
        Environment existing = getById(id);
        if (updated.getName() != null) existing.setName(updated.getName());
        if (updated.getColor() != null) existing.setColor(updated.getColor());
        return environmentRepository.save(existing);
    }

    public void delete(Long id) {
        variableRepository.deleteAll(variableRepository.findByEnvironmentIdOrderBySortOrderAsc(id));
        environmentRepository.deleteById(id);
    }

    @Transactional
    public Environment activate(Long id) {
        Environment env = getById(id);
        environmentRepository.deactivateAllForWorkspace(env.getWorkspaceId());
        env.setIsActive(true);
        return environmentRepository.save(env);
    }

    public EnvironmentVariable addVariable(Long environmentId, EnvironmentVariable variable) {
        variable.setEnvironmentId(environmentId);
        return variableRepository.save(variable);
    }

    public EnvironmentVariable updateVariable(Long varId, EnvironmentVariable updated) {
        EnvironmentVariable existing = variableRepository.findById(varId)
                .orElseThrow(() -> new RuntimeException("Variable not found: " + varId));
        if (updated.getVariableKey() != null) existing.setVariableKey(updated.getVariableKey());
        if (updated.getVariableValue() != null) existing.setVariableValue(updated.getVariableValue());
        if (updated.getVariableType() != null) existing.setVariableType(updated.getVariableType());
        if (updated.getIsSecret() != null) existing.setIsSecret(updated.getIsSecret());
        if (updated.getEnabled() != null) existing.setEnabled(updated.getEnabled());
        return variableRepository.save(existing);
    }

    public void deleteVariable(Long varId) {
        variableRepository.deleteById(varId);
    }

    public List<EnvironmentVariable> getVariables(Long environmentId) {
        return variableRepository.findByEnvironmentIdOrderBySortOrderAsc(environmentId);
    }

    public Map<String, String> getActiveVariables() {
        Optional<Environment> active = environmentRepository.findByWorkspaceIdAndIsActiveTrue(1L);
        if (active.isEmpty()) return Collections.emptyMap();

        Map<String, String> vars = new LinkedHashMap<>();
        variableRepository.findByEnvironmentIdAndEnabledTrueOrderBySortOrderAsc(active.get().getId())
                .forEach(v -> vars.put(v.getVariableKey(), v.getVariableValue()));
        return vars;
    }
}
