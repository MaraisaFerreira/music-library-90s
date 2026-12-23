package maraisaferreira.com.github.music_library_90s.dto.response;

import maraisaferreira.com.github.music_library_90s.model.Artist;

public record ArtistResponseDto(
        String name,
        String pictureURL
) {
    public ArtistResponseDto(Artist artist) {
        this(
                artist.getName(),
                artist.getPictureUrl()
        );
    }
}
