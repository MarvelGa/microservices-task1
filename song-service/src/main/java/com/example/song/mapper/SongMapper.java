package com.example.song.mapper;
import com.example.song.dto.SongDto;
import com.example.song.entity.Song;
public final class SongMapper {
    private SongMapper() {}
    public static Song toEntity(SongDto dto) {
        return new Song(dto.id(), dto.name(), dto.artist(), dto.album(), dto.duration(), dto.year());
    }
    public static SongDto toDto(Song song) {
        return new SongDto(song.getId(), song.getName(), song.getArtist(), song.getAlbum(), song.getDuration(), song.getYear());
    }
}
