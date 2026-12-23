package maraisaferreira.com.github.music_library_90s.repositories;

import maraisaferreira.com.github.music_library_90s.model.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SongRepository extends JpaRepository<Song, Long> {
    boolean existsByTrackAndAlbumName(String track, String album);

    Page<Song> findSongByAlbumId(Long id, Pageable pageable);

    Optional<Song> findByVideoUrl(String url);

}
