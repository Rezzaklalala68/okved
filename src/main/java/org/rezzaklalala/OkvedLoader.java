package org.rezzaklalala;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public final class OkvedLoader {

    private OkvedLoader() {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OkvedNode {
        public String code;
        public String name;
        public List<OkvedNode> items;
    }

    public static List<OkvedNode> loadOkvedTree(String githubUrl) throws IOException, InterruptedException {
        String rawUrl = toRawGithubUrl(githubUrl);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest req = HttpRequest.newBuilder(URI.create(rawUrl))
                .GET()
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() / 100 != 2) {
            throw new IOException("Не удалось скачать okved.json. HTTP " + resp.statusCode());
        }

        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(resp.body(),
                mapper.getTypeFactory().constructCollectionType(List.class, OkvedNode.class));
    }

    private static String toRawGithubUrl(String url) {
        String prefix = "https://github.com/";
        if (url == null || !url.startsWith(prefix) || !url.contains("/blob/")) {
            return url;
        }

        String rest = url.substring(prefix.length());
        String[] parts = rest.split("/", 5);
        if (parts.length < 5 || !"blob".equals(parts[2])) {
            return url;
        }

        String owner = parts[0];
        String repo = parts[1];
        String branch = parts[3];
        String path = parts[4];

        return "https://raw.githubusercontent.com/" + owner + "/" + repo + "/" + branch + "/" + path;
    }
}
