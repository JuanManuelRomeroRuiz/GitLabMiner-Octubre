package aiss.Integracion.GitLabMiner.controller;

import aiss.Integracion.GitLabMiner.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/gitlab")
public class GitLabController {

    private final ProjectService projectService;

    public GitLabController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/projects/{namespace}/{repo}/preview")
    public Map<String, Object> preview(@PathVariable String namespace, @PathVariable String repo) {
        Map<String, Object> gl = projectService.getGitLabProjectByPath(namespace, repo);
        if (gl == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        return gl;
    }

    // Push real a GitMiner
    @PostMapping("/projects/{namespace}/{repo}/push")
    public Map<String, Object> push(@PathVariable String namespace, @PathVariable String repo) {
        Map<String, Object> result = projectService.pushProjectToGitMiner(namespace, repo);
        if (result == null) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Cannot push to GitMiner");
        return result;
    }
}