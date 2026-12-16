package com.news.system.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 明确的 403 页面入口。
 * @author lzlzlxlxl
 */
@Controller
public class ErrorPageController {

    @GetMapping("/403")
    public String forbidden(HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("status", 403);
        model.addAttribute("message", "当前账号没有访问该页面的权限");
        return "error";
    }
}
