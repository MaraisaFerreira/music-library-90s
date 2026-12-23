package maraisaferreira.com.github.music_library_90s.service;

import lombok.RequiredArgsConstructor;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.dto.response.ArtistResponseDto;
import maraisaferreira.com.github.music_library_90s.dto.response.PageResponse;
import maraisaferreira.com.github.music_library_90s.exceptions.ResourceNotFoundException;
import maraisaferreira.com.github.music_library_90s.model.Artist;
import maraisaferreira.com.github.music_library_90s.repositories.ArtistRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class ArtistService {
    private final ArtistRepository artistRepository;

    public PageResponse<ArtistResponseDto> findAllArtists(Pageable pageable) {
        return new PageResponse<>(artistRepository.findAll(pageable).map(ArtistResponseDto::new));
    }

    public ArtistResponseDto findByArtistName(String name) {
        Artist artist = artistRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND));

        return new ArtistResponseDto(artist);
    }

    public void deleteArtistByName(String name) {
        Artist artist = artistRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND));

        artistRepository.delete(artist);
    }
}
