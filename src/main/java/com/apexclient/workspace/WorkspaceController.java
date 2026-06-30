package com.apexclient.workspace;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @GetMapping
    public List<Workspace> list() {
        return workspaceService.findAll();
    }

    @GetMapping("/{id}")
    public Workspace get(@PathVariable Long id) {
        return workspaceService.getById(id);
    }

    @PostMapping
    public Workspace create(@RequestBody Workspace workspace) {
        return workspaceService.create(workspace);
    }

    @PutMapping("/{id}")
    public Workspace update(@PathVariable Long id, @RequestBody Workspace workspace) {
        return workspaceService.update(id, workspace);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        workspaceService.delete(id);
    }
}
