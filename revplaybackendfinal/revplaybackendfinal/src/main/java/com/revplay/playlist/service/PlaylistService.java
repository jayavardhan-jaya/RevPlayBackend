package com.revplay.playlist.service;

import com.revplay.common.dto.PagedResponseDto;
import com.revplay.playlist.dto.request.AddSongToPlaylistRequest;
import com.revplay.playlist.dto.request.CreatePlaylistRequest;
import com.revplay.playlist.dto.request.ReorderPlaylistSongsRequest;
import com.revplay.playlist.dto.request.UpdatePlaylistRequest;
import com.revplay.playlist.dto.response.PlaylistDetailResponse;
import com.revplay.playlist.dto.response.PlaylistFollowResponse;
import com.revplay.playlist.dto.response.PlaylistResponse;
import com.revplay.playlist.dto.response.PlaylistSongResponse;
import java.util.List;

public interface PlaylistService {

    PlaylistResponse createPlaylist(CreatePlaylistRequest request);

    PlaylistDetailResponse getPlaylistById(Long playlistId);

    PlaylistResponse updatePlaylist(Long playlistId, UpdatePlaylistRequest request);

    void deletePlaylist(Long playlistId);

    PagedResponseDto<PlaylistResponse> getPublicPlaylists(int page, int size);

    PagedResponseDto<PlaylistResponse> getMyPlaylists(int page, int size);

    PlaylistSongResponse addSongToPlaylist(Long playlistId, AddSongToPlaylistRequest request);

    void removeSongFromPlaylist(Long playlistId, Long songId);

    List<PlaylistSongResponse> reorderPlaylistSongs(Long playlistId, ReorderPlaylistSongsRequest request);

    PlaylistFollowResponse followPlaylist(Long playlistId);

    void unfollowPlaylist(Long playlistId);
}


