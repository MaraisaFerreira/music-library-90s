package maraisaferreira.com.github.music_library_90s.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import maraisaferreira.com.github.music_library_90s.dto.request.*;
import maraisaferreira.com.github.music_library_90s.dto.response.PageResponseDto;
import maraisaferreira.com.github.music_library_90s.dto.response.SongResponseDto;
import maraisaferreira.com.github.music_library_90s.service.SongService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/songs")
public class SongController {

    private final SongService songService;

    @GetMapping
    public ResponseEntity<PageResponseDto<SongResponseDto>> findAllSongs(
            @PageableDefault(sort = {"name"}) Pageable pageable
    ) {
        return ResponseEntity.ok(songService.findAllSongs(pageable));
    }

    @GetMapping("/artist/{artist}")
    public ResponseEntity<PageResponseDto<SongResponseDto>> findSongsByArtist(
            @PathVariable String artist,
            @PageableDefault(sort = {"name"}) Pageable pageable
    ) {
        return ResponseEntity.ok(songService.findSongsByArtist(artist, pageable));
    }

    @GetMapping("/album/{album}")
    public ResponseEntity<PageResponseDto<SongResponseDto>> findSongsByAlbum(
            @PathVariable String album,
            @PageableDefault(sort = {"artist"}) Pageable pageable
    ) {
        return ResponseEntity.ok(songService.findSongsByAlbum(album, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongResponseDto> findSongById(@PathVariable UUID id){
        return ResponseEntity.ok(songService.findSongById(id));
    }

    @PostMapping
    public ResponseEntity<SongResponseDto> saveNewSong(@Valid @RequestBody SaveNewSongRequestDto requestDto){
        return ResponseEntity.status(HttpStatus.CREATED).body(songService.saveNewSong(requestDto));
    }

    @PatchMapping("/update-name/{id}")
    public ResponseEntity<SongResponseDto> updateSongName(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSongNameRequestDto dto
    ) {
        return ResponseEntity.ok(songService.updateSongName(id, dto));
    }

    @PatchMapping("/update-album/{id}")
    public ResponseEntity<SongResponseDto> updateSongAlbum(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSongAlbumRequestDto dto
    ) {
        return ResponseEntity.ok(songService.updateSongAlbum(id, dto));
    }

    @PatchMapping("/update-artist/{id}")
    public ResponseEntity<SongResponseDto> updateSongArtist(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSongArtistRequestDto dto
    ) {
        return ResponseEntity.ok(songService.updateSongArtist(id, dto));
    }

    @PatchMapping("/update-release-year/{id}")
    public ResponseEntity<SongResponseDto> updateSongReleaseYear(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSongReleaseYearRequestDto dto
    ) {
        return ResponseEntity.ok(songService.updateSongReleaseYear(id, dto));
    }

    @PatchMapping("/update-track/{id}")
    public ResponseEntity<SongResponseDto> updateSongTrack(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSongTrackRequestDto dto
    ) {
        return ResponseEntity.ok(songService.updateSongTrack(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSong(@PathVariable UUID id){
        songService.deleteSong(id);
        return ResponseEntity.noContent().build();
    }
}
