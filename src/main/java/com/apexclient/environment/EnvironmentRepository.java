package com.apexclient.environment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface EnvironmentRepository extends JpaRepository<Environment, Long> {
    List<Environment> findByWorkspaceIdOrderByNameAsc(Long workspaceId);
    Optional<Environment> findByWorkspaceIdAndIsActiveTrue(Long workspaceId);

    @Modifying
    @Query("UPDATE Environment e SET e.isActive = false WHERE e.workspaceId = ?1")
    void deactivateAllForWorkspace(Long workspaceId);
}
