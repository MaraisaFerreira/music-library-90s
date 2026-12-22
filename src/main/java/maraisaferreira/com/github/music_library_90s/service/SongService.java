package maraisaferreira.com.github.music_library_90s.service;

import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.dto.request.*;
import maraisaferreira.com.github.music_library_90s.dto.response.CoverImgResponseDto;
import maraisaferreira.com.github.music_library_90s.dto.response.LrclibResponseDto;
import maraisaferreira.com.github.music_library_90s.dto.response.PageResponseDto;
import maraisaferreira.com.github.music_library_90s.dto.response.SongResponseDto;
import maraisaferreira.com.github.music_library_90s.exceptions.BadRequestException;
import maraisaferreira.com.github.music_library_90s.exceptions.ResourceNotFoundException;
import maraisaferreira.com.github.music_library_90s.model.Song;
import maraisaferreira.com.github.music_library_90s.repositories.SongRepository;
import org.apache.logging.log4j.util.Strings;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SongService {

    private final SongRepository songRepository;
    private final RestClient restClient;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
        this.restClient = RestClient.create("https://lrclib.net");
    }

    @Transactional(readOnly = true)
    public PageResponseDto<SongResponseDto> findAllSongs(Pageable pageable){
        Page<Song> songPage = songRepository.findAll(pageable);
        Page<SongResponseDto> dtoPage = songPage.map(SongResponseDto::new);
        return new PageResponseDto<>(dtoPage);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<SongResponseDto> findSongsByArtist(String artist, Pageable pageable){
        Page<Song> songPage = songRepository.findSongByArtist(artist, pageable);
        Page<SongResponseDto> dtoPage = songPage.map(SongResponseDto::new);
        return new PageResponseDto<>(dtoPage);
    }

    @Transactional(readOnly = true)
    public PageResponseDto<SongResponseDto> findSongsByAlbum(String album, Pageable pageable){
        Page<Song> songPage = songRepository.findSongByAlbum(album, pageable);
        Page<SongResponseDto> dtoPage = songPage.map(SongResponseDto::new);
        return new PageResponseDto<>(dtoPage);
    }

    @Transactional(readOnly = true)
    public SongResponseDto findSongById(UUID id) {
        return new SongResponseDto(songRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND + id)));
    }

    @Transactional
    public SongResponseDto saveNewSong(SaveNewSongRequestDto requestDto) {
        if (!requestDto.videoUrl().startsWith("https://youtu.be/")){
            throw new BadRequestException(GlobalMessages.ONLY_YT_VIDEOS);
        }

        boolean alreadyExist  = songRepository.existsByNameAndAlbum(requestDto.name(), requestDto.album());
        if (alreadyExist) {
            throw new BadRequestException(GlobalMessages.RESOURCE_ALREADY_EXIST);
        }

        songRepository.findByVideoUrl(requestDto.videoUrl())
                .ifPresent(pres -> {
                    throw new BadRequestException(GlobalMessages.URL_ALREADY_TAKEN);
                });

        String lyric = getLyric(requestDto.name(), requestDto.artist(), requestDto.album());


        CoverImgResponseDto coverArtDto = getCoverArt(
                requestDto.name(), 
                requestDto.album(), 
                requestDto.artist());

        Song toSave = new Song(
                requestDto.name(),
                requestDto.releaseYear(),
                requestDto.artist(),
                requestDto.album(),
                requestDto.videoUrl(),
                requestDto.track()
                );

        toSave.setLyrics(lyric);
        toSave.setCoverAlbumUrl(coverArtDto.coverImg());

        Song saved = songRepository.save(toSave);
        return new SongResponseDto(saved);
    }

    @Transactional
    public SongResponseDto updateSongName(UUID id, UpdateSongNameRequestDto dto){
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND
                        +": " + id));

        validateUpdate(id, dto.name(), song.getAlbum());

        song.setName(dto.name());

        return new SongResponseDto(song);
    }

    @Transactional
    public SongResponseDto updateSongAlbum(UUID id, UpdateSongAlbumRequestDto dto){
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND
                        +": " + id));

        validateUpdate(id, song.getName(), dto.album());

        song.setAlbum(dto.album());

        return new SongResponseDto(song);
    }

    @Transactional
    public SongResponseDto updateSongArtist(UUID id, UpdateSongArtistRequestDto dto){
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND
                        +": " + id));

        song.setArtist(dto.artist());

        return new SongResponseDto(song);
    }

    @Transactional
    public SongResponseDto updateSongReleaseYear(UUID id, UpdateSongReleaseYearRequestDto dto) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND
                        +": " + id));

        song.setRelease_year(dto.release());

        return new SongResponseDto(song);
    }

    @Transactional
    public SongResponseDto updateSongTrack(UUID id, UpdateSongTrackRequestDto dto) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND
                        +": " + id));

        song.setTrack(dto.track());

        return new SongResponseDto(song);
    }

    @Transactional
    public void deleteSong(UUID id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(GlobalMessages.RESOURCE_NOT_FOUND + id));

        songRepository.delete(song);
    }

    private String getLyric(String name, String artist, String album) {
        RestClient client = RestClient.create("https://lrclib.net");
        int maxAttempts = 3;
        int attempts = 0;

        LrclibResponseDto lrclibResponseDto = null;
        while (attempts < maxAttempts){
            try {
                lrclibResponseDto = client.get().uri(uriBuilder ->
                                uriBuilder.path("/api/get")
                                        .queryParam("track_name", name.replace(" ", "+"))
                                        .queryParam("artist_name", artist.replace(" ", "+"))
                                        .queryParam("album_name", album.replace(" ", "+"))
                                        .build())
                        .retrieve().body(LrclibResponseDto.class);
                if (lrclibResponseDto != null) return lrclibResponseDto.plainLyrics();
            } catch (Exception ex) {
                attempts++;
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return null;
    }

    private CoverImgResponseDto getCoverArt(String name, String album, String artist) {
        CoverImgResponseDto coverImgDto;

        coverImgDto = getImgURIFromSavedSongs(album, artist);
        System.out.println("=========== coverImgDto = " + coverImgDto);
        if (coverImgDto != null) return coverImgDto;


        coverImgDto = getImgFromDeezer(name, artist);
        System.out.println("=========== coverImgDto = " + coverImgDto);
        if (coverImgDto != null) return coverImgDto;

        List<Song> sameAlbum = songRepository.findSongByAlbumAndArtist(album, artist, PageRequest.of(0, 20))
                .getContent();

        for (Song song : sameAlbum) {
            coverImgDto = getImgFromDeezer(song.getName(), song.getArtist());
            if (coverImgDto != null) break;
        }

        return coverImgDto;
    }

    private CoverImgResponseDto getImgFromDeezer(String name, String artist) {
        RestClient client = RestClient.create("https://api.deezer.com/search");

        String json = client.get().uri(uriBuilder -> uriBuilder
                        .queryParam("q", String.format("track:\"%s\" artist:\"%s\"", name, artist))
                        .queryParam("limit", 1)
                        .build()
                )
                .retrieve().body(String.class);

        JsonNode node = new ObjectMapper().readTree(json)
                .path("data").path(0);

        String artistURI = node.path("artist").path("picture_xl").asString();
        String coverURI = node.path("album").path("cover_xl").asString();

        if (Strings.isNotBlank(artistURI) && Strings.isNotBlank(coverURI)) {
            return new CoverImgResponseDto(artistURI, coverURI);
        }

        return null;
    }

    private CoverImgResponseDto getImgURIFromSavedSongs(String album, String artist) {
        List<Song> savedSongList = songRepository.findSongByAlbumAndArtist(
                        album, artist, PageRequest.of(0, 10))
                .getContent();

        CoverImgResponseDto coverImgDto = null;
        for (Song song : savedSongList) {
            if (Strings.isNotBlank(song.getCoverAlbumUrl())) {
                coverImgDto = new CoverImgResponseDto(null, song.getCoverAlbumUrl());
                break;
            }
        }

        return coverImgDto;
    }

    private void validateUpdate(UUID id, String name, String album) {
        songRepository.findByNameAndAlbum(name, album)
                .filter(song -> !song.getId().equals(id))
                .ifPresent(found -> {
                    throw new BadRequestException(GlobalMessages.RESOURCE_ALREADY_EXIST);
                });
    }
}
