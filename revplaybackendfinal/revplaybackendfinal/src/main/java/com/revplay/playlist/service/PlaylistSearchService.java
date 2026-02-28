package com.revplay.playlist.service;

import com.revplay.common.dto.PagedResponseDto;
import com.revplay.playlist.dto.response.PlaylistResponse;

public interface PlaylistSearchService {

    PagedResponseDto<PlaylistResponse> searchPublicPlaylists(String keyword, int page, int size);
}

