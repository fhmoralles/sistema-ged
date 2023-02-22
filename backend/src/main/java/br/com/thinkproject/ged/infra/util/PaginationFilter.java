package br.com.thinkproject.ged.infra.util;

import javax.ws.rs.QueryParam;

public class PaginationFilter {

    @QueryParam("pageIndex")
    private Long pageIndex;

    @QueryParam("pageSize")
    private Long pageSize;

    @QueryParam("pageTotal")
    private Long pageTotal;

    public Long getPageIndex() {
        return pageIndex;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public Long getPageTotal() {
        return pageTotal;
    }

}
