package maraisaferreira.com.github.music_library_90s.controller;

import lombok.RequiredArgsConstructor;
import maraisaferreira.com.github.music_library_90s.dto.response.ArtistResponseDto;
import maraisaferreira.com.github.music_library_90s.service.ArtistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/artists")
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping("/search/by-name")
    public ResponseEntity<ArtistResponseDto> findArtistByName(
            @RequestParam("name") String name
    ){
        return ResponseEntity.ok(artistService.findByArtistName(name));
    }

    @DeleteMapping("/delete/{name}")
    public ResponseEntity<Void> deleteArtistByName(@PathVariable String name){
        artistService.deleteArtistByName(name);
        return ResponseEntity.noContent().build();
    }
}
