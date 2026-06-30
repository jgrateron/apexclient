package com.apexclient.proxy;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProxyConfigRepository extends JpaRepository<ProxyConfig, Long> {
    List<ProxyConfig> findByWorkspaceIdOrderByNameAsc(Long workspaceId);
    Optional<ProxyConfig> findByEnabledTrue();
}
