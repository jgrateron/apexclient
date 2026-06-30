package com.apexclient.request;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RequestRepository extends JpaRepository<SavedRequest, Long> {
    List<SavedRequest> findByCollectionIdOrderBySortOrderAsc(Long collectionId);
    List<SavedRequest> findByCollectionIdInOrderBySortOrderAsc(List<Long> collectionIds);
    long countByCollectionId(Long collectionId);
}
