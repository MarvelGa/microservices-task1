package com.example.resource.dto;
/** The outgoing Song Service API contract; no JPA entity crosses service boundaries. */
public record SongMetadata(Integer id, String name, String artist, String album, String duration, String year) {}
