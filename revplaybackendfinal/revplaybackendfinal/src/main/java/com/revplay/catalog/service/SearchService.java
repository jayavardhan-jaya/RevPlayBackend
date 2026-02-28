package com.revplay.catalog.service;

import com.revplay.catalog.dto.request.SearchRequest;
import com.revplay.catalog.dto.response.SearchResultItemResponse;
import com.revplay.common.dto.PagedResponseDto;

public interface SearchService {

    PagedResponseDto<SearchResultItemResponse> search(SearchRequest request);
}


