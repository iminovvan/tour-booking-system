package com.nargiza.tourbooking.dto;

import java.util.List;

// Holds one page of a larger list and the information needed to navigate it.
public class PageResult<T> {
    private final List<T> content;
    private final int page;
    private final int totalPages;

    public PageResult(List<T> content, int page, int totalPages) {
        this.content = content;
        this.page = page;
        this.totalPages = totalPages;
    }

    public List<T> getContent() {
        return content;
    }

    public int getPage() {
        return page;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasPrevious() {
        return page > 0;
    }

    public boolean isHasNext() {
        return page + 1 < totalPages;
    }
}
