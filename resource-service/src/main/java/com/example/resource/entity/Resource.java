package com.example.resource.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "resources")
public class Resource {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    // PostgreSQL bytea, not a JDBC large-object/OID reference.
    @Column(name = "audio_data", nullable = false, columnDefinition = "bytea")
    private byte[] audioData;
    protected Resource() {}
    public Resource(byte[] audioData) { this.audioData = audioData; }
    public Integer getId() { return id; }
    public byte[] getAudioData() { return audioData; }
}
