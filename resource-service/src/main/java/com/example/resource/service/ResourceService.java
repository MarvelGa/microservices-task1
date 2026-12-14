package com.example.resource.service;
import com.example.resource.client.SongClient;
import com.example.resource.dto.IdResponse;
import com.example.resource.dto.IdsResponse;
import com.example.resource.dto.SongMetadata;
import com.example.resource.entity.Resource;
import com.example.resource.exception.ApiException;
import com.example.resource.repository.ResourceRepository;
import com.example.resource.validation.IdParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class ResourceService {
    private final ResourceRepository repository;
    private final Mp3MetadataExtractor extractor;
    private final SongClient songClient;
    public ResourceService(ResourceRepository repository, Mp3MetadataExtractor extractor, SongClient songClient) {
        this.repository = repository; this.extractor = extractor; this.songClient = songClient;
    }
    @Transactional
    public IdResponse upload(String contentType, byte[] audio) {
        if (!"audio/mpeg".equalsIgnoreCase(contentType)) {
            throw ApiException.badRequest("Invalid file format: " + contentType + ". Only MP3 files are allowed");
        }
        if (audio == null || audio.length == 0) throw ApiException.badRequest("Invalid MP3 file");
        Resource saved = repository.saveAndFlush(new Resource(audio));
        SongMetadata metadata = extractor.extract(saved.getId(), audio);
        // If parsing or the REST call fails, the local database transaction is rolled back.
        songClient.create(metadata);
        return new IdResponse(saved.getId());
    }
    @Transactional(readOnly = true)
    public byte[] get(String rawId) {
        int id = IdParser.pathId(rawId);
        return repository.findById(id).map(Resource::getAudioData)
                .orElseThrow(() -> ApiException.notFound("Resource with ID=" + id + " not found"));
    }
    @Transactional
    public IdsResponse delete(String csv) {
        List<Integer> ids = IdParser.csvIds(csv);
        List<Integer> deleted = new ArrayList<>();
        for (int id : ids) repository.findById(id).ifPresent(resource -> {
            repository.delete(resource); deleted.add(id);
        });
        repository.flush();
        // Never send IDs of nonexistent resources: standalone metadata must remain untouched.
        songClient.delete(deleted);
        return new IdsResponse(deleted);
    }
}
