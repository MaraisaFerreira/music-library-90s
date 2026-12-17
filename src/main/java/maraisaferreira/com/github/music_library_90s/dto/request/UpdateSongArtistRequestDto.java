package maraisaferreira.com.github.music_library_90s.dto.request;

import jakarta.validation.constraints.NotBlank;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;

public record UpdateSongArtistRequestDto(
        @NotBlank(message = GlobalMessages.NOT_BLANK_FIELD)
        String artist
) {
}
