package com.example.manage.controller.dto;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private List<T> content;
    private int total;
    private int page;
    private int size;
    
    public PageResult(List<T> content, int total, int page, int size) {
        this.content = content;
        this.total = total;
        this.page = page;
        this.size = size;
    }
}
