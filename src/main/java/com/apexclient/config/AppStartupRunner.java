package com.apexclient.config;

import com.apexclient.collection.Collection;
import com.apexclient.collection.CollectionRepository;
import com.apexclient.workspace.Workspace;
import com.apexclient.workspace.WorkspaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.net.URI;

@Component
public class AppStartupRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AppStartupRunner.class);

    private final WorkspaceRepository workspaceRepository;
    private final CollectionRepository collectionRepository;

    public AppStartupRunner(WorkspaceRepository workspaceRepository,
                            CollectionRepository collectionRepository) {
        this.workspaceRepository = workspaceRepository;
        this.collectionRepository = collectionRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Ensure a default workspace exists
        Workspace defaultWs;
        if (workspaceRepository.count() == 0) {
            defaultWs = new Workspace();
            defaultWs.setName("My Workspace");
            defaultWs.setDescription("Default workspace");
            defaultWs.setSortOrder(0);
            defaultWs = workspaceRepository.save(defaultWs);
            log.info("Created default workspace");
        } else {
            defaultWs = workspaceRepository.findAllByOrderBySortOrderAsc().get(0);
        }

        // Ensure at least one collection exists so the sidebar isn't empty
        if (collectionRepository.count() == 0) {
            Collection defaultCol = new Collection();
            defaultCol.setWorkspaceId(defaultWs.getId());
            defaultCol.setName("My Collection");
            defaultCol.setDescription("Default collection for API requests");
            defaultCol.setIsFolder(false);
            defaultCol.setSortOrder(0);
            collectionRepository.save(defaultCol);
            log.info("Created default collection (id={})", defaultCol.getId());
        }

        // Open browser on desktop
        if (Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().browse(new URI("http://localhost:5400"));
                log.info("Launched browser to http://localhost:5400");
            } catch (Exception e) {
                log.info("Application started at http://localhost:5400");
            }
        } else {
            log.info("Application started at http://localhost:5400");
        }
    }
}
