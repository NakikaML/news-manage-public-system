package com.news.system.common;

/**
 * 可预期的业务异常，例如状态冲突、参数不合法。
 * @author lzlzlxlxl
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
