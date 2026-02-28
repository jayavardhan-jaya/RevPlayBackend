package org.revature.revplaydupe.service.impl;

import org.revature.revplaydupe.common.event.AlbumDeletedEvent;
import org.revature.revplaydupe.common.exception.BadRequestException;
import org.revature.revplaydupe.common.exception.ResourceNotFoundException;
import org.revature.revplaydupe.dto.request.AlbumCreateRequest;
import org.revature.revplaydupe.dto.request.AlbumUpdateRequest;
import org.revature.revplaydupe.dto.response.AlbumResponse;
import org.revature.revplaydupe.entity.Album;
import org.revature.revplaydupe.entity.Artist;
import org.revature.revplaydupe.entity.Song;
import org.revature.revplaydupe.mapper.AlbumMapper;
import org.revature.revplaydupe.repository.AlbumRepository;
import org.revature.revplaydupe.repository.ArtistRepository;
import org.revature.revplaydupe.repository.SongRepository;
import org.revature.revplaydupe.service.AlbumService;
import org.revature.revplaydupe.util.AccessValidator;
import org.revature.revplaydupe.util.SecurityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AlbumServiceImpl implements AlbumService {
    private static final Logger log = LoggerFactory.getLogger(AlbumServiceImpl.class);
    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;
    private final SongRepository songRepository;
    private final AlbumMapper mapper;
    private final SecurityUtil securityUtil;
    private final AccessValidator accessValidator;
    private final ApplicationEventPublisher eventPublisher;

    public AlbumServiceImpl(AlbumRepository albumRepository, ArtistRepository artistRepository,
                            SongRepository songRepository, AlbumMapper mapper,
                            SecurityUtil securityUtil, AccessValidator accessValidator,
                            ApplicationEventPublisher eventPublisher) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
        this.songRepository = songRepository;
        this.mapper = mapper;
        this.securityUtil = securityUtil;
        this.accessValidator = accessValidator;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public AlbumResponse create(AlbumCreateRequest request) {
        Long currentUserId = securityUtil.getUserId();
        log.info("Creating album for currentUserId={}", currentUserId);
        accessValidator.requireArtistOrAdmin(securityUtil.getUserRole());
        Artist artist = getOwnedArtistByUserId();
        Album album = mapper.toEntity(request, artist.getArtistId());
        return mapper.toResponse(albumRepository.save(album));
    }

    @Override
    @Transactional
    public AlbumResponse update(Long albumId, AlbumUpdateRequest request) {
        log.info("Updating albumId={}", albumId);
        accessValidator.requireArtistOrAdmin(securityUtil.getUserRole());
        Album album = getOwnedAlbum(albumId);
        mapper.updateEntity(album, request);
        return mapper.toResponse(albumRepository.save(album));
    }

    @Override
    public AlbumResponse get(Long albumId) {
        log.info("Fetching albumId={}", albumId);
        Album album = albumRepository.findById(albumId)
            .orElseThrow(() -> new ResourceNotFoundException("Album not found"));
        if (Boolean.FALSE.equals(album.getIsActive())) {
            throw new ResourceNotFoundException("Album not found");
        }
        return mapper.toResponse(album);
    }

    @Override
    @Transactional
    public void delete(Long albumId) {
        log.info("Deleting albumId={}", albumId);
        accessValidator.requireArtistOrAdmin(securityUtil.getUserRole());
        Album album = getOwnedAlbum(albumId);
        long count = songRepository.countByAlbumId(album.getAlbumId());
        if (count > 0) {
            throw new BadRequestException("Cannot delete album with songs");
        }
        album.setIsActive(Boolean.FALSE);
        albumRepository.save(album);
        eventPublisher.publishEvent(new AlbumDeletedEvent(album.getAlbumId()));
    }

    @Override
    public Page<AlbumResponse> listByArtist(Long artistId, Pageable pageable) {
        log.info("Listing albums for artistId={} page={}", artistId, pageable.getPageNumber());
        return albumRepository.findByArtistIdAndIsActiveTrue(artistId, pageable)
            .map(mapper::toResponse);
    }

    @Override
    @Transactional
    public void addSongToAlbum(Long albumId, Long songId) {
        log.info("Adding songId={} to albumId={}", songId, albumId);
        accessValidator.requireArtistOrAdmin(securityUtil.getUserRole());
        Album album = getOwnedAlbum(albumId);
        Song song = songRepository.findById(songId)
            .orElseThrow(() -> new ResourceNotFoundException("Song not found"));
        if (!song.getArtistId().equals(album.getArtistId())) {
            throw new BadRequestException("Song artist mismatch");
        }
        song.setAlbumId(albumId);
        songRepository.save(song);
    }

    @Override
    @Transactional
    public void removeSongFromAlbum(Long albumId, Long songId) {
        log.info("Removing songId={} from albumId={}", songId, albumId);
        accessValidator.requireArtistOrAdmin(securityUtil.getUserRole());
        Album album = getOwnedAlbum(albumId);
        Song song = songRepository.findById(songId)
            .orElseThrow(() -> new ResourceNotFoundException("Song not found"));
        if (song.getAlbumId() == null || !song.getAlbumId().equals(album.getAlbumId())) {
            throw new BadRequestException("Song not in album");
        }
        song.setAlbumId(null);
        songRepository.save(song);
    }

    private void ensureOwnership(Long artistId) {
        Artist artist = artistRepository.findById(artistId)
            .orElseThrow(() -> new ResourceNotFoundException("Artist not found"));
        String role = securityUtil.getUserRole();
        if (!"ADMIN".equalsIgnoreCase(role) && !artist.getUserId().equals(securityUtil.getUserId())) {
            throw new ResourceNotFoundException("Artist not found");
        }
    }

    private Artist getOwnedArtistByUserId() {
        return artistRepository.findByUserId(securityUtil.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("Artist profile not found"));
    }

    private Album getOwnedAlbum(Long albumId) {
        Album album = albumRepository.findById(albumId)
            .orElseThrow(() -> new ResourceNotFoundException("Album not found"));
        if (Boolean.FALSE.equals(album.getIsActive())) {
            throw new ResourceNotFoundException("Album not found");
        }
        ensureOwnership(album.getArtistId());
        return album;
    }
}
