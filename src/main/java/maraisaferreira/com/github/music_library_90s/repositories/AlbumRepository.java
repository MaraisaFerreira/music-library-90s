package maraisaferreira.com.github.music_library_90s.repositories;

import maraisaferreira.com.github.music_library_90s.model.Album;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlbumRepository extends JpaRepository<Album, Long> {
    Optional<Album> findByName(String name);
}
