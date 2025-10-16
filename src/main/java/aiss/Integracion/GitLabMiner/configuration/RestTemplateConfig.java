package aiss.Integracion.GitLabMiner.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(@Value("${gitlab.token:}") String token) {
        RestTemplate rt = new RestTemplate();

        ClientHttpRequestInterceptor auth = (req, body, ex) -> {
            req.getHeaders().set("Accept", "application/json");
            req.getHeaders().set("User-Agent", "GitLabMiner/1.0");

            if (token != null && !token.isBlank()) {
                req.getHeaders().set("PRIVATE-TOKEN", token);
            }

            return ex.execute(req, body);
        };

        rt.getInterceptors().add(auth);
        return rt;
    }
}
