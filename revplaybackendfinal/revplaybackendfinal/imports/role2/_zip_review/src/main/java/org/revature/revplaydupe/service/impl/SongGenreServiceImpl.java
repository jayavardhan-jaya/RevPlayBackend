package org.revature.revplaydupe.service.impl;

import java.util.List;

import org.revature.revplaydupe.common.exception.BadRequestException;
import org.revature.revplaydupe.common.exception.ResourceNotFoundException;
import org.revature.revplaydupe.entity.Song;
import org.revature.revplaydupe.entity.SongGenre;
import org.revature.revplaydupe.repository.ArtistRepository;
import org.revature.revplaydupe.repository.SongGenreRepository;
import org.revature.revplaydupe.repository.SongRepository;
import org.revature.revplaydupe.service.SongGenreService;
import org.revature.revplaydupe.util.GenreLookupRepository;
import org.revature.revplaydupe.util.SecurityUtil;
import org.revature.revplaydupe.util.AccessValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SongGenreServiceImpl implements SongGenreService {
    private static final Logger log = LoggerFactory.getLogger(SongGenreServiceImpl.class);
    private final SongGenreRepository songGenreRepository;
    private final SongRepository songRepository;
    private final GenreLookupRepository genreLookupRepository;
    private final SecurityUtil securityUtil;
    private final AccessValidator accessValidator;
    private final ArtistRepository artistRepository;

    public SongGenreServiceImpl(SongGenreRepository songGenreRepository, SongRepository songRepository,
                                GenreLookupRepository genreLookupRepository, SecurityUtil securityUtil,
                                AccessValidator accessValidator, ArtistRepository artistRepository) {
        this.songGenreRepository = songGenreRepository;
        this.songRepository = songRepository;
        this.genreLookupRepository = genreLookupRepository;
        this.securityUtil = securityUtil;
        this.accessValidator = accessValidator;
        this.artistRepository = artistRepository;
    }

    @Override
    @Transactional
    public void replaceGenres(Long songId, List<Long> genreIds) {
        log.info("Replacing genres for songId={} with {} genres", songId, genreIds.size());
        accessValidator.requireArtistOrAdmin(securityUtil.getUserRole());
        Song song = songRepository.findById(songId)
            .orElseThrow(() -> new ResourceNotFoundException("Song not found"));
        String role = securityUtil.getUserRole();
        if (!"ADMIN".equalsIgnoreCase(role)) {
            artistRepository.findById(song.getArtistId())
                .filter(a -> a.getUserId().equals(securityUtil.getUserId()))
                .orElseThrow(() -> new ResourceNotFoundException("Song not found"));
        }
        int count = genreLookupRepository.countExistingGenres(genreIds);
        if (count != genreIds.size()) {
            throw new BadRequestException("Invalid genre ids");
        }
        songGenreRepository.deleteBySongId(songId);
        for (Long genreId : genreIds) {
            SongGenre sg = new SongGenre();
            sg.setSongId(song.getSongId());
            sg.setGenreId(genreId);
            songGenreRepository.save(sg);
        }
    }
}
