package com.apexclient.config;

import com.apexclient.environment.Environment;
import com.apexclient.environment.EnvironmentService;
import com.apexclient.workspace.Workspace;
import com.apexclient.workspace.WorkspaceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class HomeController {

    private final WorkspaceService workspaceService;
    private final EnvironmentService environmentService;

    public HomeController(WorkspaceService workspaceService, EnvironmentService environmentService) {
        this.workspaceService = workspaceService;
        this.environmentService = environmentService;
    }

    @GetMapping("/")
    public String index(Model model) {
        // Add active workspace
        var workspaces = workspaceService.findAll();
        if (!workspaces.isEmpty()) {
            model.addAttribute("activeWorkspace", workspaces.get(0));
        }

        // Add active environment
        Optional<Environment> activeEnv = environmentService.getActive(1L);
        activeEnv.ifPresent(env -> model.addAttribute("activeEnvironment", env));

        return "pages/index";
    }
}
