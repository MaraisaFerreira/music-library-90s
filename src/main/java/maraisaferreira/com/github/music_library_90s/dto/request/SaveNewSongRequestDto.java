package maraisaferreira.com.github.music_library_90s.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.contants.IntConstantValues;

public record SaveNewSongRequestDto(
        @NotBlank(message = GlobalMessages.NOT_BLANK_FIELD)
        String name,

        @NotNull(message = GlobalMessages.NOT_NULL_FIELD)
        @Min(value = IntConstantValues.RELEASE_YEAR_MIN, message = GlobalMessages.RELEASE_YEAR)
        @Max(value = IntConstantValues.RELEASE_YEAR_MAX, message = GlobalMessages.RELEASE_YEAR)
        Integer releaseYear,

        @NotBlank(message = GlobalMessages.NOT_BLANK_FIELD)
        String artist,

        @NotBlank(message = GlobalMessages.NOT_BLANK_FIELD)
        String album,

        @NotBlank(message = GlobalMessages.NOT_BLANK_FIELD)
        String videoUrl,

        @Min(value = IntConstantValues.TRACK_NUMBER_MIN, message = GlobalMessages.TRACK_NUMBER)
        @Max(value = IntConstantValues.TRACK_NUMBER_MAX, message = GlobalMessages.TRACK_NUMBER)
        @NotNull(message = GlobalMessages.NOT_NULL_FIELD)
        Integer track

) {
}
