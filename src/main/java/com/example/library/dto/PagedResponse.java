package com.example.library.dto;

import java.util.List;

public class PagedResponse<T> {
    private List<T> data;
    private Long nextCursor;
    private boolean hasMore;

    public PagedResponse() {}

    public PagedResponse(List<T> data, Long nextCursor, boolean hasMore) {
        this.data = data;
        this.nextCursor = nextCursor;
        this.hasMore = hasMore;
    }

    public List<T> getData() { return data; }
    public void setData(List<T> data) { this.data = data; }
    public Long getNextCursor() { return nextCursor; }
    public void setNextCursor(Long nextCursor) { this.nextCursor = nextCursor; }
    public boolean isHasMore() { return hasMore; }
    public void setHasMore(boolean hasMore) { this.hasMore = hasMore; }
}
