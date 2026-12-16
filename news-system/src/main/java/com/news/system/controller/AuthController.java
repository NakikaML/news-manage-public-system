package com.news.system.controller;

import com.news.system.entity.User;
import com.news.system.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 登录与注册页面控制器
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** 登录页面 */
    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        @RequestParam(required = false) String registered,
                        @RequestParam(required = false) String oauth2error,
                        Model model) {
        if (error != null) {
            model.addAttribute("error", "用户名或密码错误，请重试");
        }
        if (logout != null) {
            model.addAttribute("message", "您已安全退出登录");
        }
        if (registered != null) {
            model.addAttribute("message", "注册成功，请使用新账号登录");
        }
        if (oauth2error != null) {
            model.addAttribute("error", "第三方账号登录失败，请重试");
        }
        return "login";
    }

    /** 注册页面 */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /** 注册提交 */
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) String confirmPassword,
                           @RequestParam(required = false) String nickname,
                           Model model) {
        if (username == null || username.trim().length() < 3) {
            model.addAttribute("error", "用户名至少需要 3 个字符");
            model.addAttribute("username", username);
            return "register";
        }
        if (password == null || password.length() < 6) {
            model.addAttribute("error", "密码至少需要 6 个字符");
            model.addAttribute("username", username);
            return "register";
        }
        if (confirmPassword != null && !password.equals(confirmPassword)) {
            model.addAttribute("error", "两次输入的密码不一致");
            model.addAttribute("username", username);
            return "register";
        }
        try {
            userService.register(username.trim(), password,
                    nickname == null || nickname.isBlank() ? username.trim() : nickname.trim());
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return "register";
        }
        return "redirect:/login?registered";
    }
}
