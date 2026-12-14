package com.example.song.service;
import com.example.song.dto.IdResponse;
import com.example.song.dto.IdsResponse;
import com.example.song.dto.SongDto;
import com.example.song.entity.Song;
import com.example.song.exception.ApiException;
import com.example.song.mapper.SongMapper;
import com.example.song.repository.SongRepository;
import com.example.song.validation.IdParser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class SongService {
    private final SongRepository repository;
    private final EntityManager entityManager;
    public SongService(SongRepository repository, EntityManager entityManager) {
        this.repository = repository; this.entityManager = entityManager;
    }
    @Transactional
    public IdResponse create(SongDto dto) {
        if (repository.existsById(dto.id())) throw duplicate(dto.id());
        // persist rather than merge: a duplicate must never overwrite the existing row.
        try {
            entityManager.persist(SongMapper.toEntity(dto));
            entityManager.flush();
        } catch (PersistenceException exception) {
            for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) throw duplicate(dto.id());
            }
            throw exception;
        }
        return new IdResponse(dto.id());
    }
    @Transactional(readOnly = true)
    public SongDto get(String rawId) {
        int id = IdParser.pathId(rawId);
        return repository.findById(id).map(SongMapper::toDto)
                .orElseThrow(() -> ApiException.notFound("Song metadata for ID=" + id + " not found"));
    }
    @Transactional
    public IdsResponse delete(String csv) {
        List<Integer> ids = IdParser.csvIds(csv);
        List<Integer> deleted = new ArrayList<>();
        for (int id : ids) repository.findById(id).ifPresent(song -> {
            repository.delete(song); deleted.add(id);
        });
        return new IdsResponse(deleted);
    }
    private ApiException duplicate(int id) {
        return ApiException.conflict("Metadata for resource ID=" + id + " already exists");
    }
}
