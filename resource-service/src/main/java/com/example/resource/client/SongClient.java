package com.example.resource.client;
import com.example.resource.dto.IdResponse;
import com.example.resource.dto.IdsResponse;
import com.example.resource.dto.SongMetadata;
import com.example.resource.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;

@Component
public class SongClient {
    private final RestClient client;
    public SongClient(@LoadBalanced RestClient.Builder builder,
                      @Value("${song.service.url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(10));
        client = builder.baseUrl(baseUrl).requestFactory(factory).build();
    }
    public void create(SongMetadata metadata) {
        try {
            IdResponse response = client.post().uri("/songs").contentType(MediaType.APPLICATION_JSON)
                    .body(metadata).retrieve().body(IdResponse.class);
            if (response == null || !metadata.id().equals(response.id())) {
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Song Service returned an unexpected response");
            }
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 400) {
                throw ApiException.badRequest("MP3 file contains missing or invalid song metadata");
            }
            throw downstreamFailure(exception);
        } catch (RestClientException exception) { throw downstreamFailure(exception); }
    }
    public void delete(List<Integer> ids) {
        if (ids.isEmpty()) return;
        String csv = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        try {
            IdsResponse response = client.delete().uri(builder -> builder.path("/songs").queryParam("id", csv).build())
                    .retrieve().body(IdsResponse.class);
            if (response == null || response.ids() == null || !ids.containsAll(response.ids())) {
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Song Service returned an unexpected response");
            }
        } catch (RestClientException exception) { throw downstreamFailure(exception); }
    }
    private ApiException downstreamFailure(RestClientException exception) {
        return new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to complete operation with Song Service", exception);
    }
}
