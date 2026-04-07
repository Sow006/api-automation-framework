package com.saisowmya.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * UserListResponse — wraps paginated list response from GET /users.
 *
 * Author: Sai Sowmya Bhogavilli
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserListResponse {

    @JsonProperty("page")
    private int page;

    @JsonProperty("per_page")
    private int perPage;

    @JsonProperty("total")
    private int total;

    @JsonProperty("total_pages")
    private int totalPages;

    @JsonProperty("data")
    private List<User> data;

    public int          getPage()       { return page; }
    public int          getPerPage()    { return perPage; }
    public int          getTotal()      { return total; }
    public int          getTotalPages() { return totalPages; }
    public List<User>   getData()       { return data; }

    public void setPage(int page)               { this.page = page; }
    public void setPerPage(int perPage)         { this.perPage = perPage; }
    public void setTotal(int total)             { this.total = total; }
    public void setTotalPages(int totalPages)   { this.totalPages = totalPages; }
    public void setData(List<User> data)        { this.data = data; }
}
