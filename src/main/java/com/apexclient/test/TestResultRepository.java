package com.apexclient.test;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByHistoryIdOrderByExecutedAtAsc(Long historyId);
}
