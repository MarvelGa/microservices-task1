package com.example.song.controller;
import com.example.song.dto.IdResponse;
import com.example.song.dto.IdsResponse;
import com.example.song.dto.SongDto;
import com.example.song.service.SongService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/songs", produces = MediaType.APPLICATION_JSON_VALUE)
public class SongController {
    private final SongService service;
    public SongController(SongService service) { this.service = service; }
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IdResponse> create(@Valid @RequestBody SongDto dto) {
        return ResponseEntity.ok(service.create(dto));
    }
    @GetMapping("/{id}")
    public ResponseEntity<SongDto> get(@PathVariable("id") String id) {
        return ResponseEntity.ok(service.get(id));
    }
    @DeleteMapping
    public ResponseEntity<IdsResponse> delete(@RequestParam("id") String ids) {
        return ResponseEntity.ok(service.delete(ids));
    }
}
