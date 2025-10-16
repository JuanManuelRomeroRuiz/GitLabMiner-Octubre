package aiss.Integracion.GitLabMiner.service;

import aiss.Integracion.GitLabMiner.model.Project;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

@Service
public class ProjectService {

    @Value("${gitlab.token}")
    private String token;

    @Value("${gitlab.api.url}")
    private String apiUrl;

    @Value("${gitminer.projects.url}")
    private String gitMinerProjectsUrl;

    @Autowired
    RestTemplate restTemplate;

    public List<Project> getAllProjects() {
        String url = apiUrl + "/projects";
        HttpHeaders headers = new HttpHeaders();
        headers.set("PRIVATE-TOKEN", token);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<List<Project>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<List<Project>>() {}
        );
        return response.getBody();
    }

    public Project getProjectById(Integer id) {
        String url = apiUrl + "/projects/" + id;
        HttpHeaders headers = new HttpHeaders();
        headers.set("PRIVATE-TOKEN", token);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<Project> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                Project.class
        );
        return response.getBody();
    }

    public Project createProject(Project project) {
        String url = apiUrl + "/projects";
        HttpHeaders headers = new HttpHeaders();
        headers.set("PRIVATE-TOKEN", token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Project> request = new HttpEntity<>(project, headers);

        ResponseEntity<Project> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                request,
                Project.class
        );
        return response.getBody();
    }

    public Map<String, Object> getGitLabProjectByPath(String namespace, String repo) {
        String url = UriComponentsBuilder
                .fromHttpUrl(apiUrl)               // p.ej. https://gitlab.com/api/v4
                .path("/projects/{path}")          // GitLab espera un único {id} que puede ser path URL-encoded
                .buildAndExpand(namespace + "/" + repo) // NO codifiques a mano
                .encode()                          // Spring hace %2F UNA sola vez
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.set("PRIVATE-TOKEN", token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
        return response.getBody(); // { id, name, web_url, ... }
    }
    public Map<String, Object> pushProjectToGitMiner(String namespace, String repo) {
        Map<String, Object> gl = getGitLabProjectByPath(namespace, repo);
        if (gl == null) return null;

        // Payload compatible con el Project de GitMiner (mínimo)
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", namespace + "/" + repo);                    // mismo criterio que GitHubMiner
        payload.put("name", gl.getOrDefault("name", repo));           // GitLab -> "name"
        payload.put("web_url", gl.getOrDefault("web_url", ""));       // GitLab -> "web_url"
        payload.put("commits", Collections.emptyList());              // por ahora vacíos
        payload.put("issues", Collections.emptyList());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        ResponseEntity<Map> response =
                restTemplate.exchange(gitMinerProjectsUrl, HttpMethod.POST, request, Map.class);

        return response.getBody();
    }
}