package com.news.system.common;

/**
 * 资源不存在。
 * @author lzlzlxlxl
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
