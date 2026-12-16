package com.news.system.controller;

import com.news.system.common.BusinessException;
import com.news.system.common.SessionKeys;
import com.news.system.dto.LoginUser;
import com.news.system.dto.RegisterForm;
import com.news.system.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 登录页、注册页。
 * 登录提交由 Spring Security 的过滤器处理；本类只负责页面展示与读者注册。
 * @author lzlzlxlxl
 */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String registered,
                            @RequestParam(required = false) String oauth2error,
                            @RequestParam(required = false) String redirect,
                            HttpSession session, Model model) {
        LoginUser current = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (current != null) {
            return "redirect:" + roleHome(current);
        }
        if (error != null) {
            model.addAttribute("error", "用户名或密码错误，请重试");
        }
        if (logout != null) {
            model.addAttribute("message", "您已安全退出");
        }
        if (registered != null) {
            model.addAttribute("message", "注册成功，请使用新账号登录");
        }
        if (oauth2error != null) {
            model.addAttribute("error", "第三方账号登录失败，请重试");
        }
        model.addAttribute("redirect", redirect);
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        LoginUser current = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (current != null) {
            return "redirect:" + roleHome(current);
        }
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            model.addAttribute("error", "两次输入的密码不一致");
            return "auth/register";
        }
        try {
            authService.register(form);
            return "redirect:/login?registered";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        }
    }

    private String roleHome(LoginUser user) {
        if (user.isAdmin()) {
            return "/admin";
        }
        if (user.isEditor()) {
            return "/editor/news";
        }
        return "/";
    }
}
