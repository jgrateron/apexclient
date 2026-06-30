package com.apexclient.environment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnvironmentVariableRepository extends JpaRepository<EnvironmentVariable, Long> {
    List<EnvironmentVariable> findByEnvironmentIdOrderBySortOrderAsc(Long environmentId);
    Optional<EnvironmentVariable> findByEnvironmentIdAndVariableKey(Long environmentId, String variableKey);
    List<EnvironmentVariable> findByEnvironmentIdAndEnabledTrueOrderBySortOrderAsc(Long environmentId);
}
