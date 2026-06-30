package com.apexclient.collection;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CollectionRepository extends JpaRepository<Collection, Long> {
    List<Collection> findByWorkspaceIdOrderBySortOrderAsc(Long workspaceId);
    List<Collection> findByWorkspaceIdAndParentIdOrderBySortOrderAsc(Long workspaceId, Long parentId);
    List<Collection> findByWorkspaceIdAndParentIdIsNullOrderBySortOrderAsc(Long workspaceId);
    List<Collection> findByParentIdOrderBySortOrderAsc(Long parentId);
}
