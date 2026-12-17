package maraisaferreira.com.github.music_library_90s.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.contants.IntConstantValues;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = {"name", "album"})
@Entity
@Table(
        name = "songs",
        uniqueConstraints = @UniqueConstraint(name = "unq_name_and_album", columnNames = {
                "name", "album"
        })
)
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Min(value = IntConstantValues.RELEASE_YEAR_MIN, message = GlobalMessages.RELEASE_YEAR)
    @Max(value = IntConstantValues.RELEASE_YEAR_MAX, message = GlobalMessages.RELEASE_YEAR)
    @Column(nullable = false)
    private Integer release_year;

    @Column(nullable = false, length = 150)
    private String artist;

    @Column(nullable = false, length = 150)
    private String album;

    @Column(nullable = false, length = 500)
    private String videoUrl;

    @Column(length = 500)
    private String coverAlbumUrl;

    @Min(value = IntConstantValues.TRACK_NUMBER_MIN, message = GlobalMessages.TRACK_NUMBER)
    @Max(value = IntConstantValues.TRACK_NUMBER_MAX, message = GlobalMessages.TRACK_NUMBER)
    private Integer track;

    @Column(columnDefinition = "TEXT")
    private String lyrics;

    public Song(String name, Integer release_year, String artist, String album, String videoUrl, Integer track) {
        this.name = name;
        this.release_year = release_year;
        this.artist = artist;
        this.album = album;
        this.videoUrl = videoUrl;
        this.track = track;
    }
}
