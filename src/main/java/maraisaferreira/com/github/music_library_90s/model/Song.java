package maraisaferreira.com.github.music_library_90s.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.contants.IntConstantValues;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = {"track", "album_id"})
@Entity
@Table(
        name = "songs",
        uniqueConstraints = @UniqueConstraint(
                name = "unq_track_and_album", columnNames = {
                "track", "album"}
        )
)
public class Song {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String track;

    @Column(nullable = false, length = 500)
    private String videoUrl;

    @Min(value = IntConstantValues.TRACK_NUMBER_MIN, message = GlobalMessages.TRACK_NUMBER)
    @Max(value = IntConstantValues.TRACK_NUMBER_MAX, message = GlobalMessages.TRACK_NUMBER)
    private Integer trackNumber;

    @Column(columnDefinition = "TEXT")
    private String lyrics;

    @ManyToOne
    @JoinColumn(name = "album_id")
    private Album album;
}
