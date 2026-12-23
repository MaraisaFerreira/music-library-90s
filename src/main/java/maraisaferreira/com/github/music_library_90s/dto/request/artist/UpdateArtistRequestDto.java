package maraisaferreira.com.github.music_library_90s.dto.request.artist;

import jakarta.validation.constraints.AssertTrue;
import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import org.apache.logging.log4j.util.Strings;

public record UpdateArtistRequestDto(
        String name,
        String pictureUrl
) {
    @AssertTrue(message = GlobalMessages.AT_LEAST_ONE_FIELD)
    boolean hasAnyField() {
        return Strings.isNotBlank(name) || Strings.isNotBlank(pictureUrl);
    }
}
