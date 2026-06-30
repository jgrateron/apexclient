package com.apexclient.collection;

import com.apexclient.request.RequestRepository;
import com.apexclient.request.SavedRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final RequestRepository requestRepository;

    public CollectionService(CollectionRepository collectionRepository,
                             RequestRepository requestRepository) {
        this.collectionRepository = collectionRepository;
        this.requestRepository = requestRepository;
    }

    /**
     * Builds the full collection tree for the sidebar.
     */
    public List<CollectionTreeNode> getTree(Long workspaceId) {
        List<Collection> all = collectionRepository.findByWorkspaceIdOrderBySortOrderAsc(workspaceId);
        Map<Long, List<Collection>> byParent = all.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() != null ? c.getParentId() : 0L));

        List<CollectionTreeNode> roots = new ArrayList<>();
        for (Collection c : all) {
            if (c.getParentId() == null) {
                roots.add(buildNode(c, byParent, 0));
            }
        }
        return roots;
    }

    private CollectionTreeNode buildNode(Collection c, Map<Long, List<Collection>> byParent, int depth) {
        CollectionTreeNode node = new CollectionTreeNode();
        node.setId(c.getId());
        node.setName(c.getName());
        node.setType("collection");
        node.setIsFolder(c.getIsFolder() != null && c.getIsFolder());
        node.setDepth(depth);
        node.setExpanded(depth == 0); // top-level expanded by default

        // Add children (sub-collections)
        List<CollectionTreeNode> children = new ArrayList<>();
        List<Collection> subCollections = byParent.getOrDefault(c.getId(), List.of());
        for (Collection sub : subCollections) {
            children.add(buildNode(sub, byParent, depth + 1));
        }

        // Add requests in this collection
        List<SavedRequest> requests = requestRepository.findByCollectionIdOrderBySortOrderAsc(c.getId());
        for (SavedRequest r : requests) {
            CollectionTreeNode reqNode = new CollectionTreeNode();
            reqNode.setId(r.getId());
            reqNode.setName(r.getName());
            reqNode.setType("request");
            reqNode.setMethod(r.getMethod());
            reqNode.setUrl(r.getUrl());
            reqNode.setDepth(depth + 1);
            reqNode.setIsFolder(false);
            children.add(reqNode);
        }

        node.setChildren(children);
        return node;
    }

    public Collection getById(Long id) {
        return collectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Collection not found: " + id));
    }

    public Collection create(Long workspaceId, Collection collection) {
        collection.setWorkspaceId(workspaceId);
        return collectionRepository.save(collection);
    }

    public Collection update(Long id, Collection updated) {
        Collection existing = getById(id);
        if (updated.getName() != null) existing.setName(updated.getName());
        if (updated.getDescription() != null) existing.setDescription(updated.getDescription());
        if (updated.getParentId() != null) existing.setParentId(updated.getParentId());
        if (updated.getSortOrder() != null) existing.setSortOrder(updated.getSortOrder());
        return collectionRepository.save(existing);
    }

    public Collection updatePartial(Long id, Map<String, Object> fields) {
        Collection existing = getById(id);
        if (fields.containsKey("name")) existing.setName((String) fields.get("name"));
        if (fields.containsKey("description")) existing.setDescription((String) fields.get("description"));
        return collectionRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        // Delete all requests in this collection and all sub-collections
        List<Collection> children = collectionRepository.findByParentIdOrderBySortOrderAsc(id);
        for (Collection child : children) {
            delete(child.getId());
        }
        requestRepository.findByCollectionIdOrderBySortOrderAsc(id)
                .forEach(r -> requestRepository.deleteById(r.getId()));
        collectionRepository.deleteById(id);
    }

    public Collection duplicate(Long id) {
        Collection original = getById(id);
        Collection copy = new Collection();
        copy.setWorkspaceId(original.getWorkspaceId());
        copy.setParentId(original.getParentId());
        copy.setName(original.getName() + " (copy)");
        copy.setDescription(original.getDescription());
        copy.setIsFolder(original.getIsFolder());
        copy.setSortOrder(original.getSortOrder() + 1);
        return collectionRepository.save(copy);
    }

    /**
     * DTO for the sidebar tree. Non-entity, built in-memory.
     */
    public static class CollectionTreeNode {
        private Long id;
        private String name;
        private String type;      // "collection" or "request"
        private String method;    // for requests
        private String url;       // for requests
        private boolean isFolder;
        private int depth;
        private boolean expanded;
        private boolean active;   // currently selected item
        private List<CollectionTreeNode> children = new ArrayList<>();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
        public boolean getIsFolder() { return isFolder; }
        public void setIsFolder(boolean isFolder) { this.isFolder = isFolder; }
        public int getDepth() { return depth; }
        public void setDepth(int depth) { this.depth = depth; }
        public boolean getExpanded() { return expanded; }
        public void setExpanded(boolean expanded) { this.expanded = expanded; }
        public boolean getActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public List<CollectionTreeNode> getChildren() { return children; }
        public void setChildren(List<CollectionTreeNode> children) { this.children = children; }
    }
}
