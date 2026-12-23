package maraisaferreira.com.github.music_library_90s.dto.response;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(
        List<T> content,
        Integer page,
        Integer size,
        Long totalElements,
        Integer totalPages,
        Boolean isFirst,
        Boolean isLast
) {
    public PageResponse(Page<T> page) {
        this(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    public static <T, R> PageResponse<R> from(Page<T> page, Function<T, R> mapper){
        Page<R> dtoPage = page.map(mapper); /* passa por map do pp Page do spring a func
																				q foi passada pra converter de entity pra dto */

        return new PageResponse<>(dtoPage);/* passa a page de dto (até então usando o
						Page do	spring) pro construtor do PageResponse pra q retorne um
						PageResponse de dtos */
    }
}
