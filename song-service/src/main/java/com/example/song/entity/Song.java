package com.example.song.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "songs")
public class Song {
    // Assigned by Resource Service: no @GeneratedValue and no second identifier.
    @Id private Integer id;
    @Column(nullable = false, length = 100) private String name;
    @Column(nullable = false, length = 100) private String artist;
    @Column(nullable = false, length = 100) private String album;
    @Column(nullable = false, length = 5) private String duration;
    @Column(nullable = false, length = 4) private String year;
    protected Song() {}
    public Song(Integer id, String name, String artist, String album, String duration, String year) {
        this.id = id; this.name = name; this.artist = artist; this.album = album; this.duration = duration; this.year = year;
    }
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getArtist() { return artist; }
    public String getAlbum() { return album; }
    public String getDuration() { return duration; }
    public String getYear() { return year; }
}
