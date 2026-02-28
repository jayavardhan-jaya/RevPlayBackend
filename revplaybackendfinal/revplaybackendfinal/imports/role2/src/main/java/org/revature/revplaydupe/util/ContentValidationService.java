package org.revature.revplaydupe.util;

import org.revature.revplaydupe.common.exception.BadRequestException;
import org.revature.revplaydupe.common.exception.ResourceNotFoundException;
import org.revature.revplaydupe.entity.Album;
import org.revature.revplaydupe.repository.AlbumRepository;
import org.revature.revplaydupe.repository.SongRepository;
import org.springframework.stereotype.Service;

@Service
public class ContentValidationService {
    private static final int MAX_SONG_DURATION_SECONDS = 60 * 60;
    private static final int MAX_PODCAST_EPISODE_DURATION_SECONDS = 3 * 60 * 60;

    private final AlbumRepository albumRepository;
    private final SongRepository songRepository;

    public ContentValidationService(AlbumRepository albumRepository, SongRepository songRepository) {
        this.albumRepository = albumRepository;
        this.songRepository = songRepository;
    }

    public void validateSongDuration(Integer durationSeconds) {
        validateDuration(durationSeconds, MAX_SONG_DURATION_SECONDS, "song");
    }

    public void validatePodcastEpisodeDuration(Integer durationSeconds) {
        validateDuration(durationSeconds, MAX_PODCAST_EPISODE_DURATION_SECONDS, "podcast episode");
    }

    public void validateAlbumBelongsToArtist(Long albumId, Long artistId) {
        if (albumId == null) {
            return;
        }
        Album album = albumRepository.findById(albumId)
            .orElseThrow(() -> new ResourceNotFoundException("Album not found"));
        if (!album.getArtistId().equals(artistId)) {
            throw new BadRequestException("Album does not belong to the song artist");
        }
    }

    public void validateUniqueSongTitleWithinAlbum(Long albumId, String title) {
        if (albumId == null || title == null || title.isBlank()) {
            return;
        }
        if (songRepository.existsByAlbumIdAndTitleIgnoreCaseAndIsActiveTrue(albumId, title.trim())) {
            throw new BadRequestException("Duplicate song title exists in album");
        }
    }

    public void validateUniqueSongTitleWithinAlbumForUpdate(Long albumId, String title, Long songId) {
        if (albumId == null || title == null || title.isBlank() || songId == null) {
            return;
        }
        if (songRepository.existsByAlbumIdAndTitleIgnoreCaseAndIsActiveTrueAndSongIdNot(albumId, title.trim(), songId)) {
            throw new BadRequestException("Duplicate song title exists in album");
        }
    }

    private void validateDuration(Integer durationSeconds, int maxSeconds, String contentLabel) {
        if (durationSeconds == null || durationSeconds <= 0) {
            throw new BadRequestException("Invalid " + contentLabel + " duration");
        }
        if (durationSeconds > maxSeconds) {
            throw new BadRequestException(contentLabel + " duration exceeds allowed limit");
        }
    }
}
