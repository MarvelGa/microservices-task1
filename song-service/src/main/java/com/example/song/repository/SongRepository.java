package com.example.song.repository;
import com.example.song.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SongRepository extends JpaRepository<Song, Integer> {}
