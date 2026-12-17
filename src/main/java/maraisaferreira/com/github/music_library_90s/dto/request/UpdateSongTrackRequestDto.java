package maraisaferreira.com.github.music_library_90s.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.contants.IntConstantValues;

public record UpdateSongTrackRequestDto(
        @Min(value = IntConstantValues.TRACK_NUMBER_MIN, message = GlobalMessages.TRACK_NUMBER)
        @Max(value = IntConstantValues.TRACK_NUMBER_MAX, message = GlobalMessages.TRACK_NUMBER)
        @NotNull(message = GlobalMessages.NOT_NULL_FIELD)
        Integer track

) {
}
