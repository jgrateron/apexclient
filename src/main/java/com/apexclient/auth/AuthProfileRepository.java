package com.apexclient.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuthProfileRepository extends JpaRepository<AuthProfile, Long> {
    List<AuthProfile> findByWorkspaceIdOrderByNameAsc(Long workspaceId);
}
