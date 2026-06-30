package com.apexclient.environment;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class EnvironmentController {

    private final EnvironmentService environmentService;

    public EnvironmentController(EnvironmentService environmentService) {
        this.environmentService = environmentService;
    }

    @GetMapping("/workspaces/{workspaceId}/environments")
    public List<Environment> list(@PathVariable Long workspaceId) {
        return environmentService.findByWorkspaceId(workspaceId);
    }

    @GetMapping("/environments/active")
    public Map<String, Object> getActive() {
        var env = environmentService.getActive(1L);
        var vars = environmentService.getActiveVariables();
        return Map.of(
                "environment", env.orElse(null),
                "variables", vars
        );
    }

    @PostMapping("/workspaces/{workspaceId}/environments")
    public Environment create(@PathVariable Long workspaceId, @RequestBody Environment env) {
        return environmentService.create(workspaceId, env);
    }

    @GetMapping("/environments/{id}")
    public Environment get(@PathVariable Long id) {
        return environmentService.getById(id);
    }

    @PutMapping("/environments/{id}")
    public Environment update(@PathVariable Long id, @RequestBody Environment env) {
        return environmentService.update(id, env);
    }

    @DeleteMapping("/environments/{id}")
    public void delete(@PathVariable Long id) {
        environmentService.delete(id);
    }

    @PostMapping("/environments/{id}/activate")
    public Environment activate(@PathVariable Long id) {
        return environmentService.activate(id);
    }

    @PostMapping("/environments/{id}/variables")
    public EnvironmentVariable addVariable(@PathVariable Long id, @RequestBody EnvironmentVariable variable) {
        return environmentService.addVariable(id, variable);
    }

    @GetMapping("/environments/{id}/variables")
    public List<EnvironmentVariable> getVariables(@PathVariable Long id) {
        return environmentService.getVariables(id);
    }

    @PutMapping("/environments/variables/{varId}")
    public EnvironmentVariable updateVariable(@PathVariable Long varId, @RequestBody EnvironmentVariable variable) {
        return environmentService.updateVariable(varId, variable);
    }

    @DeleteMapping("/environments/variables/{varId}")
    public void deleteVariable(@PathVariable Long varId) {
        environmentService.deleteVariable(varId);
    }
}
