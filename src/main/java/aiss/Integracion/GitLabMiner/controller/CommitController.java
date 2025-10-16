package aiss.Integracion.GitLabMiner.controller;

import aiss.Integracion.GitLabMiner.model.Commit;
import aiss.Integracion.GitLabMiner.service.CommitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gitlab/projects/{projectId}/commits")
public class CommitController {

    @Autowired
    private CommitService commitService;

    @GetMapping
    public List<Commit> getAllCommitsFromProject(@PathVariable Integer projectId) {
        return commitService.getCommitsFromProject(projectId);
    }

    @GetMapping("/{commitId}")
    public Commit getCommitByIdFromProject(@PathVariable String commitId,
                                           @PathVariable Integer projectId) {
        return commitService.getCommitByIdFromProject(commitId, projectId);
    }

    @PostMapping
    public Commit createCommit(@RequestBody Commit commit,
                               @PathVariable Integer projectId) {
        return commitService.createCommit(commit, projectId);
    }
}
