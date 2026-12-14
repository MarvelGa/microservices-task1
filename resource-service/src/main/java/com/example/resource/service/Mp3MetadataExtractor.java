package com.example.resource.service;
import com.example.resource.dto.SongMetadata;
import com.example.resource.exception.ApiException;
import org.apache.tika.Tika;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.mp3.Mp3Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

@Component
public class Mp3MetadataExtractor {
    public SongMetadata extract(int id, byte[] audio) {
        if (audio == null || audio.length == 0 || !"audio/mpeg".equals(new Tika().detect(audio))) {
            throw ApiException.badRequest("Invalid MP3 file");
        }
        Metadata metadata = new Metadata();
        try (ByteArrayInputStream input = new ByteArrayInputStream(audio)) {
            new Mp3Parser().parse(input, new BodyContentHandler(-1), metadata, new ParseContext());
            String duration = formatDuration(metadata.get(XMPDM.DURATION));
            return new SongMetadata(id, metadata.get(TikaCoreProperties.TITLE), metadata.get(XMPDM.ARTIST),
                    metadata.get(XMPDM.ALBUM), duration, metadata.get(XMPDM.RELEASE_DATE));
        } catch (IOException | SAXException | TikaException exception) {
            throw ApiException.badRequest("Invalid MP3 file");
        }
    }
    private String formatDuration(String rawSeconds) {
        if (rawSeconds == null) throw ApiException.badRequest("Invalid MP3 file: duration is missing");
        try {
            double seconds = Double.parseDouble(rawSeconds);
            if (!Double.isFinite(seconds) || seconds <= 0) throw new NumberFormatException();
            long wholeSeconds = (long) seconds;
            return String.format(Locale.ROOT, "%02d:%02d", wholeSeconds / 60, wholeSeconds % 60);
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("Invalid MP3 file: duration is invalid");
        }
    }
}
