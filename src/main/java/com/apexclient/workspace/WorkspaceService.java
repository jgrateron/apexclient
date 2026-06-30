package com.apexclient.workspace;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;

    public WorkspaceService(WorkspaceRepository workspaceRepository) {
        this.workspaceRepository = workspaceRepository;
    }

    public List<Workspace> findAll() {
        return workspaceRepository.findAllByOrderBySortOrderAsc();
    }

    public Workspace getById(Long id) {
        return workspaceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workspace not found: " + id));
    }

    public Workspace create(Workspace workspace) {
        return workspaceRepository.save(workspace);
    }

    public Workspace update(Long id, Workspace updated) {
        Workspace existing = getById(id);
        if (updated.getName() != null) existing.setName(updated.getName());
        if (updated.getDescription() != null) existing.setDescription(updated.getDescription());
        if (updated.getSortOrder() != null) existing.setSortOrder(updated.getSortOrder());
        return workspaceRepository.save(existing);
    }

    public void delete(Long id) {
        workspaceRepository.deleteById(id);
    }
}
