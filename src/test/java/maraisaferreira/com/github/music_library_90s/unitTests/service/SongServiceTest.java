package maraisaferreira.com.github.music_library_90s.unitTests.service;

import maraisaferreira.com.github.music_library_90s.contants.GlobalMessages;
import maraisaferreira.com.github.music_library_90s.dto.request.*;
import maraisaferreira.com.github.music_library_90s.dto.response.PageResponseDto;
import maraisaferreira.com.github.music_library_90s.dto.response.SongResponseDto;
import maraisaferreira.com.github.music_library_90s.exceptions.BadRequestException;
import maraisaferreira.com.github.music_library_90s.exceptions.ResourceNotFoundException;
import maraisaferreira.com.github.music_library_90s.model.Song;
import maraisaferreira.com.github.music_library_90s.repositories.SongRepository;
import maraisaferreira.com.github.music_library_90s.service.SongService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SongServiceTest {

    @Mock
    private SongRepository songRepository;

    @InjectMocks
    private SongService songService;

    private static final String UUID_STR = "00cca7f6-43eb-4e28-aefa-ae45e92e88a4";
    private UUID uuidTest;

    @BeforeEach
    void setUp() {
        uuidTest = UUID.fromString(UUID_STR);
    }

    @Test
    void findAllSongsTest() {
        Pageable pageable = PageRequest.of(0, 4);
        Page<Song> songPage = new PageImpl<>(getSongList(), pageable, pageable.getPageSize());

        when(songRepository.findAll(pageable)).thenReturn(songPage);

        PageResponseDto<SongResponseDto> pageResponseDto = songService.findAllSongs(pageable);

        List<SongResponseDto> expectedList = getSongList().stream()
                .map(SongResponseDto::new).toList();

        assertNotNull(pageResponseDto);
        assertEquals(expectedList.size(), pageResponseDto.content().size());
        assertEquals(expectedList, pageResponseDto.content());
    }

    @Test
    void findSongByIdTest() {
        UUID uuid = UUID.fromString(UUID_STR);
        when(songRepository.findById(uuid)).thenReturn(Optional.of(getSingleSong()));

        SongResponseDto responseDto = songService.findSongById(uuid);

        assertNotNull(responseDto);
        assertEquals("Song", responseDto.name());
        assertEquals(1994, responseDto.release());
        assertEquals("Artist", responseDto.artist());
        assertEquals("Album", responseDto.album());
        assertEquals((short) 2, responseDto.track());
    }

    @Test
    void findSongByIdExceptionTest() {
        Exception ex = assertThrows(ResourceNotFoundException.class, () -> {
            when(songRepository.findById(any())).thenReturn(Optional.empty());
            songService.findSongById(uuidTest);
        });

        assertEquals(GlobalMessages.RESOURCE_NOT_FOUND + UUID_STR, ex.getMessage());

        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);
    }

    @Test
    void findSongByArtistTest() {
        Pageable pageable = PageRequest.of(0, 2);
        List<Song> songList = List.of(
                new Song(UUID.randomUUID(), "Song_1", 1994, "Artist", "Album", "video url", null, 2, null),
                new Song(UUID.randomUUID(), "Song_2", 1994, "Artist", "Album", "video url", null, 1, null));
        Page<Song> songPage = new PageImpl<>(songList, pageable, pageable.getPageSize());
        when(songRepository.findSongByArtist("Artist", pageable))
                .thenReturn(songPage);

        PageResponseDto<SongResponseDto> responseDtoPage = songService.findSongsByArtist("Artist", pageable);

        assertNotNull(responseDtoPage);
        assertEquals(songList.size(), responseDtoPage.content().size());

        assertEquals(songList.stream().map(SongResponseDto::new).toList(),
                responseDtoPage.content());
    }

    @Test
    void findSongByAlbumTest() {
        Pageable pageable = PageRequest.of(0, 2);
        List<Song> songList = List.of(
                new Song(UUID.randomUUID(), "Song_1", 1994, "Artist", "Album", "video url", null, 2, null),
                new Song(UUID.randomUUID(), "Song_2", 1994, "Artist", "Album", "video url", null, 9, null));
        Page<Song> songPage = new PageImpl<>(songList, pageable, pageable.getPageSize());
        when(songRepository.findSongByAlbum("Album", pageable))
                .thenReturn(songPage);

        PageResponseDto<SongResponseDto> responseDtoPage = songService.findSongsByAlbum("Album", pageable);

        assertNotNull(responseDtoPage);
        assertEquals(songList.size(), responseDtoPage.content().size());

        assertEquals(songList.stream().map(SongResponseDto::new).toList(),
                responseDtoPage.content());
    }

    @Test
    void saveNewSongTest() {
        Song saved = getSingleSong();
        UUID uuid = UUID.randomUUID();
        saved.setId(uuid);
        when(songRepository.save(getSingleSong())).thenReturn(saved);

        SongResponseDto responseDto = songService.saveNewSong(getSaveRequest());

        assertNotNull(responseDto);
        assertEquals(uuid, responseDto.id());
        assertEquals("Song", responseDto.name());
        assertEquals(1994, responseDto.release());
        assertEquals("Artist", responseDto.artist());
        assertEquals("Album", responseDto.album());
        assertEquals("https://youtu.be/video", responseDto.videoUrl());
        assertEquals(2, responseDto.track());
    }

    @Test
    void saveNewSongAlreadyExistExceptionTest() {
        when(songRepository.existsByNameAndAlbum("Song", "Album")).thenReturn(true);

        Exception ex = assertThrows(BadRequestException.class, () -> {
            songService.saveNewSong(getSaveRequest());
        });

        assertInstanceOf(BadRequestException.class, ex);
        assertEquals(GlobalMessages.RESOURCE_ALREADY_EXIST, ex.getMessage());

        verify(songRepository, times(1))
                .existsByNameAndAlbum(anyString(), anyString());
        verifyNoMoreInteractions(songRepository);
    }

    @Test
    void saveNewSongURLExistsExceptionTest() {

        when(songRepository.findByVideoUrl(getSaveRequest().videoUrl()))
                .thenReturn(Optional.of(getSingleSong()));

        Exception ex = assertThrows(BadRequestException.class, () -> {
            songService.saveNewSong(getSaveRequest());
        });

        assertEquals(GlobalMessages.URL_ALREADY_TAKEN, ex.getMessage());

        verify(songRepository, times(1))
                .existsByNameAndAlbum(anyString(), anyString());

        verify(songRepository, times(1))
                .findByVideoUrl(anyString());
        verifyNoMoreInteractions(songRepository);
    }

    @Test
    void saveNewSongInvalidURLExceptionTest() {
        String url = "https://other_url";
        var newSongReq = new SaveNewSongRequestDto(
                "Song", 1994, "Artist", "Album", url, 1
        );

        Exception ex = assertThrows(BadRequestException.class, () -> {
            songService.saveNewSong(newSongReq);
        });

        assertEquals(GlobalMessages.ONLY_YT_VIDEOS, ex.getMessage());

        verifyNoInteractions(songRepository);
    }

    @Test
    void updateSongNameTest() {
        var updateDto = new UpdateSongNameRequestDto("name");
        Song saved = getSingleSong();
        UUID id = UUID.fromString(UUID_STR);
        saved.setId(id);

        when(songRepository.findById(id))
                .thenReturn(Optional.of(saved));

        when(songRepository.findByNameAndAlbum(updateDto.name(), saved.getAlbum()))
                .thenReturn(Optional.empty());

        SongResponseDto responseDto = songService.updateSongName(id, updateDto);

        assertNotNull(responseDto);
        assertEquals(id, saved.getId());
        assertEquals("name", saved.getName());
        assertEquals(1994, saved.getRelease_year());
        assertEquals("Artist", saved.getArtist());
        assertEquals("Album", saved.getAlbum());
        assertEquals("https://youtu.be/video", saved.getVideoUrl());
        assertEquals(2, saved.getTrack());

        verify(songRepository, times(1)).findById(any());
        verify(songRepository, times(1))
                .findByNameAndAlbum(any(), any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongNameIDNoFoundTest() {
        var updateDto = new UpdateSongNameRequestDto("name");
        UUID id = UUID.fromString(UUID_STR);

        when(songRepository.findById(id))
                .thenReturn(Optional.empty());

        Exception ex = assertThrows(ResourceNotFoundException.class, () -> {
            songService.updateSongName(id, updateDto);
        });

        assertNotNull(ex);
        assertEquals(GlobalMessages.RESOURCE_NOT_FOUND + ": "
                + id, ex.getMessage());
        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongInvalidNameTest() {
        var updateDto = new UpdateSongNameRequestDto("name");
        Song saved = getSingleSong();
        UUID id = UUID.fromString(UUID_STR);
        saved.setId(id);

        when(songRepository.findById(id))
                .thenReturn(Optional.of(saved));

        when(songRepository.findByNameAndAlbum(updateDto.name(), saved.getAlbum()))
                .thenThrow(new BadRequestException(GlobalMessages.RESOURCE_ALREADY_EXIST));

        Exception ex = assertThrows(BadRequestException.class, () -> {
            songService.updateSongName(id, updateDto);
        });

        assertNotNull(ex);
        assertEquals(GlobalMessages.RESOURCE_ALREADY_EXIST, ex.getMessage());

        verify(songRepository, times(1)).findById(any());
        verify(songRepository, times(1))
                .findByNameAndAlbum(any(), any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongAlbumTest() {
        var updateDto = new UpdateSongAlbumRequestDto("Album 2");
        Song saved = getSingleSong();
        UUID id = UUID.fromString(UUID_STR);
        saved.setId(id);

        when(songRepository.findById(id))
                .thenReturn(Optional.of(saved));

        when(songRepository.findByNameAndAlbum(saved.getName(), updateDto.album()))
                .thenReturn(Optional.empty());

        SongResponseDto responseDto = songService.updateSongAlbum(id, updateDto);

        assertNotNull(responseDto);
        assertEquals(id, saved.getId());
        assertEquals("Song", saved.getName());
        assertEquals(1994, saved.getRelease_year());
        assertEquals("Artist", saved.getArtist());
        assertEquals("Album 2", saved.getAlbum());
        assertEquals("https://youtu.be/video", saved.getVideoUrl());
        assertEquals(2, saved.getTrack());

        verify(songRepository, times(1)).findById(any());
        verify(songRepository, times(1))
                .findByNameAndAlbum(any(), any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongAlbumIDNoFoundTest() {
        var updateDto = new UpdateSongAlbumRequestDto("Album 2");
        UUID id = UUID.fromString(UUID_STR);

        when(songRepository.findById(id))
                .thenReturn(Optional.empty());

        Exception ex = assertThrows(ResourceNotFoundException.class, () -> {
            songService.updateSongAlbum(id, updateDto);
        });

        assertNotNull(ex);
        assertEquals(GlobalMessages.RESOURCE_NOT_FOUND + ": "
                + id, ex.getMessage());
        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongInvalidAlbumTest() {
        var updateDto = new UpdateSongAlbumRequestDto("Album 2");
        Song saved = getSingleSong();
        UUID id = UUID.fromString(UUID_STR);
        saved.setId(id);

        when(songRepository.findById(id))
                .thenReturn(Optional.of(saved));

        when(songRepository.findByNameAndAlbum(saved.getName(), updateDto.album()))
                .thenThrow(new BadRequestException(GlobalMessages.RESOURCE_ALREADY_EXIST));

        Exception ex = assertThrows(BadRequestException.class, () -> {
            songService.updateSongAlbum(id, updateDto);
        });

        assertNotNull(ex);
        assertEquals(GlobalMessages.RESOURCE_ALREADY_EXIST, ex.getMessage());

        verify(songRepository, times(1)).findById(any());
        verify(songRepository, times(1))
                .findByNameAndAlbum(any(), any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongArtistTest() {
        var updateDto = new UpdateSongArtistRequestDto("Artist 2");
        Song saved = getSingleSong();
        UUID id = UUID.fromString(UUID_STR);
        saved.setId(id);

        when(songRepository.findById(id))
                .thenReturn(Optional.of(saved));

        SongResponseDto responseDto = songService.updateSongArtist(id, updateDto);

        assertNotNull(responseDto);
        assertEquals(id, saved.getId());
        assertEquals("Song", saved.getName());
        assertEquals(1994, saved.getRelease_year());
        assertEquals("Artist 2", saved.getArtist());
        assertEquals("Album", saved.getAlbum());
        assertEquals("https://youtu.be/video", saved.getVideoUrl());
        assertEquals(2, saved.getTrack());

        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);
    }

    @Test
    void updateSongArtistIDNoFoundTest() {
        var updateDto = new UpdateSongArtistRequestDto("Artist 2");
        UUID id = UUID.fromString(UUID_STR);

        when(songRepository.findById(id))
                .thenReturn(Optional.empty());

        Exception ex = assertThrows(ResourceNotFoundException.class, () -> {
            songService.updateSongArtist(id, updateDto);
        });

        assertNotNull(ex);
        assertEquals(GlobalMessages.RESOURCE_NOT_FOUND + ": "
                + id, ex.getMessage());
        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongReleaseYearTest() {
        var updateDto = new UpdateSongReleaseYearRequestDto(1995);
        Song saved = getSingleSong();
        UUID id = UUID.fromString(UUID_STR);
        saved.setId(id);

        when(songRepository.findById(id))
                .thenReturn(Optional.of(saved));

        SongResponseDto responseDto = songService.updateSongReleaseYear(id, updateDto);

        assertNotNull(responseDto);
        assertEquals(id, saved.getId());
        assertEquals("Song", saved.getName());
        assertEquals(1995, saved.getRelease_year());
        assertEquals("Artist", saved.getArtist());
        assertEquals("Album", saved.getAlbum());
        assertEquals("https://youtu.be/video", saved.getVideoUrl());
        assertEquals(2, saved.getTrack());

        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongReleaseYearIDNoFoundTest() {
        var updateDto = new UpdateSongReleaseYearRequestDto(1995);
        UUID id = UUID.fromString(UUID_STR);

        when(songRepository.findById(id))
                .thenReturn(Optional.empty());

        Exception ex = assertThrows(ResourceNotFoundException.class, () -> {
            songService.updateSongReleaseYear(id, updateDto);
        });

        assertNotNull(ex);
        assertEquals(GlobalMessages.RESOURCE_NOT_FOUND + ": "
                + id, ex.getMessage());
        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongTrackTest() {
        var updateDto = new UpdateSongTrackRequestDto(1);
        Song saved = getSingleSong();
        UUID id = UUID.fromString(UUID_STR);
        saved.setId(id);

        when(songRepository.findById(id))
                .thenReturn(Optional.of(saved));

        SongResponseDto responseDto = songService.updateSongTrack(id, updateDto);

        assertNotNull(responseDto);
        assertEquals(id, saved.getId());
        assertEquals("Song", saved.getName());
        assertEquals(1994, saved.getRelease_year());
        assertEquals("Artist", saved.getArtist());
        assertEquals("Album", saved.getAlbum());
        assertEquals("https://youtu.be/video", saved.getVideoUrl());
        assertEquals(1, saved.getTrack());

        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void updateSongTrackIDNoFoundTest() {
        var updateDto = new UpdateSongTrackRequestDto(1);
        UUID id = UUID.fromString(UUID_STR);

        when(songRepository.findById(id))
                .thenReturn(Optional.empty());

        Exception ex = assertThrows(ResourceNotFoundException.class, () -> {
            songService.updateSongTrack(id, updateDto);
        });

        assertNotNull(ex);
        assertEquals(GlobalMessages.RESOURCE_NOT_FOUND + ": "
                + id, ex.getMessage());
        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);

    }

    @Test
    void deleteSongTest() {

        when(songRepository.findById(uuidTest)).thenReturn(Optional.of(getSingleSong()));

        songService.deleteSong(uuidTest);

        verify(songRepository, times(1)).findById(any());
        verify(songRepository, times(1)).delete(any(Song.class));
        verifyNoMoreInteractions(songRepository);
    }

    @Test
    void deleteSongExceptionTest() {
        Exception ex = assertThrows(ResourceNotFoundException.class, () -> {
            when(songRepository.findById(any())).thenReturn(Optional.empty());
            songService.findSongById(uuidTest);
        });

        assertEquals(GlobalMessages.RESOURCE_NOT_FOUND + UUID_STR, ex.getMessage());

        verify(songRepository, times(1)).findById(any());
        verifyNoMoreInteractions(songRepository);
    }

    private Song getSingleSong(){
        return new Song(
                "Song",
                1994,
                "Artist",
                "Album",
                "https://youtu.be/video",
                2);
    }

    private SaveNewSongRequestDto getSaveRequest() {
        return new SaveNewSongRequestDto(
                "Song",
                1994,
                "Artist",
                "Album",
                "https://youtu.be/video",
                2
        );

    }

    private List<Song> getSongList() {
        List<Song> songList = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            int number = i + 1;
            songList.add(new Song(
                    "Song_" + number,
                    1994,
                    "Artist",
                    "Album",
                    "https://youtu.be/video_" + number,
                    number)
            );
        }

        return songList;
    }
}