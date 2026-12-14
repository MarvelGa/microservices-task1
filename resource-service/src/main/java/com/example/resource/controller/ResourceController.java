package com.example.resource.controller;
import com.example.resource.dto.IdResponse;
import com.example.resource.dto.IdsResponse;
import com.example.resource.service.ResourceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resources")
public class ResourceController {
    private final ResourceService service;
    public ResourceController(ResourceService service) { this.service = service; }
    // Do not set consumes=audio/mpeg: the contract requires 400, not Spring's default 415.
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IdResponse> upload(@RequestHeader(value = HttpHeaders.CONTENT_TYPE, required = false) String contentType,
                                              @RequestBody(required = false) byte[] audio) {
        return ResponseEntity.ok(service.upload(contentType, audio));
    }
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> get(@PathVariable("id") String id) {
        byte[] audio = service.get(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("audio/mpeg"))
                .contentLength(audio.length).body(audio);
    }
    @DeleteMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<IdsResponse> delete(@RequestParam("id") String ids) {
        return ResponseEntity.ok(service.delete(ids));
    }
}
