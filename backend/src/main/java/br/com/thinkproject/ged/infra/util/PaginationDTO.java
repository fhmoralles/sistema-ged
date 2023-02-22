package br.com.thinkproject.ged.infra.util;

import java.util.List;

public class PaginationDTO<T> {

    private final Long pageIndex;
    private final Long pageSize;
    private final Long pageTotal;
    private final List<T> rows;

    public PaginationDTO(Long pageIndex, Long pageSize, Long totalRows, List rows) {
        super();
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
        this.pageTotal = totalRows;
        this.rows = rows;
    }

    public Long getPageIndex() {
        return pageIndex;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public Long getPageTotal() {
        return pageTotal;
    }

    public List<T> getRows() {
        return rows;
    }

    @Override
    public String toString() {
        return "PaginationDTO [pageIndex=" + pageIndex +
                ", pageSize=" + pageSize + ", pageTotal=" + pageTotal +
                ", rows=" + rows.size() + "]";
    }

}
