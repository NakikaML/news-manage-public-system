package com.news.system.common;

/**
 * 已登录但无权执行当前操作。
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
