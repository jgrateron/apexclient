package com.apexclient.storage;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SyncStateRepository extends JpaRepository<SyncState, Long> {
    Optional<SyncState> findByEntityTypeAndEntityId(String entityType, Long entityId);
}
