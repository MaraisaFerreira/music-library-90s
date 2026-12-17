package maraisaferreira.com.github.music_library_90s.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.contants.IntConstantValues;

public record UpdateSongReleaseYearRequestDto(
        @NotNull(message = GlobalMessages.NOT_NULL_FIELD)
        @Min(value = IntConstantValues.RELEASE_YEAR_MIN, message = GlobalMessages.RELEASE_YEAR)
        @Max(value = IntConstantValues.RELEASE_YEAR_MAX, message = GlobalMessages.RELEASE_YEAR)
        Integer release
) {
}
