package com.apexclient.collection;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HxRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/api/v1")
public class CollectionController {

    private final CollectionService collectionService;

    public CollectionController(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    /**
     * Returns the collection tree as an HTML fragment (HTMX).
     */
    @HxRequest
    @GetMapping("/workspaces/{workspaceId}/collections")
    public String getTree(@PathVariable Long workspaceId, Model model) {
        List<CollectionService.CollectionTreeNode> tree = collectionService.getTree(workspaceId);
        model.addAttribute("tree", tree);
        return "layout/fragments/sidebar :: sidebar-tree";
    }

    @GetMapping("/workspaces/{workspaceId}/collections/json")
    @ResponseBody
    public List<CollectionService.CollectionTreeNode> getTreeJson(@PathVariable Long workspaceId) {
        return collectionService.getTree(workspaceId);
    }

    @PostMapping("/workspaces/{workspaceId}/collections")
    @ResponseBody
    public Collection create(@PathVariable Long workspaceId, @RequestBody Collection collection) {
        return collectionService.create(workspaceId, collection);
    }

    @GetMapping("/collections/{id}")
    @ResponseBody
    public Collection get(@PathVariable Long id) {
        return collectionService.getById(id);
    }

    @PutMapping("/collections/{id}")
    @ResponseBody
    public Collection update(@PathVariable Long id, @RequestBody Map<String, Object> fields) {
        return collectionService.updatePartial(id, fields);
    }

    @DeleteMapping("/collections/{id}")
    @ResponseBody
    public void delete(@PathVariable Long id) {
        collectionService.delete(id);
    }

    @PostMapping("/collections/{id}/duplicate")
    @ResponseBody
    public Collection duplicate(@PathVariable Long id) {
        return collectionService.duplicate(id);
    }
}
