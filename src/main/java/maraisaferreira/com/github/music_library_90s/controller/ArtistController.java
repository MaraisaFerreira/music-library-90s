package maraisaferreira.com.github.music_library_90s.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import maraisaferreira.com.github.music_library_90s.dto.request.artist.UpdateArtistRequestDto;
import maraisaferreira.com.github.music_library_90s.dto.response.ArtistResponseDto;
import maraisaferreira.com.github.music_library_90s.dto.response.PageResponse;
import maraisaferreira.com.github.music_library_90s.service.ArtistService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/artists")
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping
    public ResponseEntity<PageResponse<ArtistResponseDto>> findAllArtists(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(artistService.findAllArtists(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArtistResponseDto> findArtistById(@PathVariable Long id){
        return ResponseEntity.ok(artistService.findArtistById(id));
    }

    @GetMapping("/search/by-name")
    public ResponseEntity<ArtistResponseDto> findArtistByName(
            @RequestParam("name") String name
    ){
        return ResponseEntity.ok(artistService.findByArtistName(name));
    }

    @PatchMapping("/update/{id}")
    public ResponseEntity<ArtistResponseDto> updateArtist(
            @PathVariable Long id,
            @Valid @RequestBody UpdateArtistRequestDto requestDto
    ) {
        return ResponseEntity.ok(artistService.updateArtist(id, requestDto));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteArtistByName(@PathVariable Long id){
        artistService.deleteArtistById(id);
        return ResponseEntity.noContent().build();
    }
}
