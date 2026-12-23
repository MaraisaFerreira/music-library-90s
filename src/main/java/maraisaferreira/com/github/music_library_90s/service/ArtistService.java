package maraisaferreira.com.github.music_library_90s.service;

import lombok.RequiredArgsConstructor;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.dto.request.artist.UpdateArtistRequestDto;
import maraisaferreira.com.github.music_library_90s.dto.response.ArtistResponseDto;
import maraisaferreira.com.github.music_library_90s.dto.response.PageResponse;
import maraisaferreira.com.github.music_library_90s.exceptions.BadRequestException;
import maraisaferreira.com.github.music_library_90s.exceptions.ResourceNotFoundException;
import maraisaferreira.com.github.music_library_90s.model.Artist;
import maraisaferreira.com.github.music_library_90s.repositories.ArtistRepository;
import org.apache.logging.log4j.util.Strings;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class ArtistService {
    private final ArtistRepository artistRepository;

    @Transactional(readOnly = true)
    public PageResponse<ArtistResponseDto> findAllArtists(Pageable pageable) {
        return new PageResponse<>(artistRepository.findAll(pageable).map(ArtistResponseDto::new));
    }

    @Transactional(readOnly = true)
    public ArtistResponseDto findArtistById(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND));

        return new ArtistResponseDto(artist);
    }

    @Transactional(readOnly = true)
    public ArtistResponseDto findByArtistName(String name) {
        Artist artist = artistRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND));

        return new ArtistResponseDto(artist);
    }

    @Transactional
    public ArtistResponseDto updateArtist(Long id, UpdateArtistRequestDto requestDto) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND + id));

        if (Strings.isNotBlank(requestDto.name())) {
            artistRepository.findByNameIgnoreCase(requestDto.name())
                    .filter(found -> !found.getId().equals(artist.getId()))
                    .ifPresent(pres -> {
                        throw new BadRequestException(GlobalMessages.ARTIST_NAME_ALREADY_SAVE);
                    });

            artist.setName(requestDto.name());
        }

        if (Strings.isNotBlank(requestDto.pictureUrl())) {
            artist.setPictureUrl(requestDto.pictureUrl());
        }

        return new ArtistResponseDto(artist);
    }

    @Transactional
    public void deleteArtistById(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND + id));

        artistRepository.delete(artist);
    }
}
