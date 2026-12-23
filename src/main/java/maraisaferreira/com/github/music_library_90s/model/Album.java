package maraisaferreira.com.github.music_library_90s.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.contants.IntConstantValues;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "name")
@Entity
@Table(
        name = "albums",
        uniqueConstraints = @UniqueConstraint(
                name = "unique_name_and_artist",
                columnNames = { "name", "artist_id"}
        )
)
public class Album {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String name;

    @Min(value = IntConstantValues.RELEASE_YEAR_MIN, message = GlobalMessages.RELEASE_YEAR)
    @Max(value = IntConstantValues.RELEASE_YEAR_MAX, message = GlobalMessages.RELEASE_YEAR)
    @Column(nullable = false)
    private Integer releaseYear;

    @Column(nullable = false, unique = true)
    private String coverUrl;

    @ManyToOne
    @JoinColumn(name = "artist_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Artist artist;

    @OneToMany(mappedBy = "album")
    private Set<Song> songs;
}
