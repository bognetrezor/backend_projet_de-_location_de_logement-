package cm.monlogement.backend.dto.common;

import java.util.List;

/**
 * DTO pour les réponses paginées
 */
public class PageResponse<T> {
    
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private boolean empty;

    public PageResponse() {}

    public PageResponse(List<T> content, int page, int size, long totalElements, int totalPages) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = page == 0;
        this.last = page == totalPages - 1;
        this.empty = content == null || content.isEmpty();
    }

    // Getters et Setters
    public List<T> getContent() { return content; }
    public void setContent(List<T> content) { 
        this.content = content; 
        this.empty = content == null || content.isEmpty();
    }

    public int getPage() { return page; }
    public void setPage(int page) { 
        this.page = page;
        this.first = page == 0;
    }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public long getTotalElements() { return totalElements; }
    public void setTotalElements(long totalElements) { this.totalElements = totalElements; }

    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { 
        this.totalPages = totalPages;
        this.last = page == totalPages - 1;
    }

    public boolean isFirst() { return first; }
    public void setFirst(boolean first) { this.first = first; }

    public boolean isLast() { return last; }
    public void setLast(boolean last) { this.last = last; }

    public boolean isEmpty() { return empty; }
    public void setEmpty(boolean empty) { this.empty = empty; }

    // Méthodes utilitaires
    public boolean hasContent() {
        return !empty;
    }

    public boolean hasNext() {
        return !last;
    }

    public boolean hasPrevious() {
        return !first;
    }

    public int getNumberOfElements() {
        return content != null ? content.size() : 0;
    }

    @Override
    public String toString() {
        return "PageResponse{" +
                "page=" + page +
                ", size=" + size +
                ", totalElements=" + totalElements +
                ", totalPages=" + totalPages +
                ", numberOfElements=" + getNumberOfElements() +
                ", first=" + first +
                ", last=" + last +
                ", empty=" + empty +
                '}';
    }
}
