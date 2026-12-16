package com.news.system.controller;

import com.news.system.common.SessionKeys;
import com.news.system.dto.LoginUser;
import com.news.system.entity.SocialAccount;
import com.news.system.entity.User;
import com.news.system.service.SocialAccountService;
import com.news.system.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * 第三方账号绑定与账号中心控制器
 * <p>
 * 绑定流程：当前用户先以账号密码登录，在账号中心点击“绑定第三方账号”，
 * 完成 OAuth2 授权后回到绑定结果页，恢复原账号会话并回到账号中心。
 * @author NakikaML
 */
@Controller
public class OAuth2BindingController {

    /** 会话中暂存原账号密码登录的安全上下文 */
    static final String SAVED_CONTEXT = "oauth2.bind.savedContext";
    /** 会话中暂存当前绑定模式的系统用户 ID */
    static final String BIND_USER_ID = "oauth2.bind.userId";

    private final SocialAccountService socialAccountService;
    private final UserService userService;

    public OAuth2BindingController(SocialAccountService socialAccountService, UserService userService) {
        this.socialAccountService = socialAccountService;
        this.userService = userService;
    }

    /**
     * 当前登录用户发起“绑定第三方账号”：记录绑定模式并保存当前安全上下文，
     * 然后跳转到 OAuth2 授权流程。
     */
    @GetMapping("/oauth2/bind/{registrationId}")
    public String bindStart(@PathVariable String registrationId,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication instanceof OAuth2AuthenticationToken) {
            redirectAttributes.addFlashAttribute("error", "当前已是第三方登录状态，请先用账号密码登录后再绑定");
            return "redirect:/account";
        }
        Long userId = currentManualUserId(authentication);
        if (userId == null) {
            return "redirect:/login";
        }
        session.setAttribute(BIND_USER_ID, userId);
        session.setAttribute(SAVED_CONTEXT, SecurityContextHolder.getContext());
        return "redirect:/oauth2/authorization/" + registrationId;
    }

    /**
     * 绑定结果页：恢复原账号登录会话，返回账号中心。
     * 支持 result=success / error。
     */
    @GetMapping("/oauth2/bind/result")
    public String bindResult(@RequestParam(required = false) String result,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Object saved = session.getAttribute(SAVED_CONTEXT);
        if (saved instanceof SecurityContext ctx) {
            SecurityContextHolder.setContext(ctx);
            session.setAttribute("SPRING_SECURITY_CONTEXT", ctx);
            session.removeAttribute(SAVED_CONTEXT);
            syncLoginUser(session, ctx.getAuthentication());
        }
        if ("error".equals(result)) {
            redirectAttributes.addFlashAttribute("error", "第三方账号绑定失败或该账号已绑定其他用户");
        } else {
            redirectAttributes.addFlashAttribute("success", "第三方账号绑定成功");
        }
        return "redirect:/account";
    }

    /** 根据原账号认证信息同步模板使用的 LoginUser */
    private void syncLoginUser(HttpSession session, Authentication authentication) {
        Long userId = resolveCurrentUserId(authentication);
        if (userId == null) {
            return;
        }
        User currentUser = userService.getById(userId);
        if (currentUser != null) {
            session.setAttribute(SessionKeys.CURRENT_USER,
                    new LoginUser(currentUser.getId(), currentUser.getUsername(),
                            currentUser.getNickname(), currentUser.getRole()));
        }
    }

    /** 绑定/授权完成后如果 OAuth2 认证替换了原会话，允许重新恢复原账号登录 */
    @GetMapping("/oauth2/bind/recover")
    public String recoverSession(HttpSession session) {
        Object saved = session.getAttribute(SAVED_CONTEXT);
        if (saved instanceof SecurityContext ctx) {
            SecurityContextHolder.setContext(ctx);
            session.setAttribute("SPRING_SECURITY_CONTEXT", ctx);
            session.removeAttribute(SAVED_CONTEXT);
        }
        return "redirect:/account";
    }

    /** 账号中心：查看和管理已绑定的第三方账号 */
    @GetMapping("/account")
    public String account(Model model, HttpSession session) {
        // 先尝试从会话恢复原账号（绑定流程中 OAuth2 认证可能替换了会话）
        if (session != null) {
            Object saved = session.getAttribute(SAVED_CONTEXT);
            if (saved instanceof SecurityContext ctx) {
                SecurityContextHolder.setContext(ctx);
                session.setAttribute("SPRING_SECURITY_CONTEXT", ctx);
                session.removeAttribute(SAVED_CONTEXT);
            }
        }
        Long userId = resolveCurrentUserId(SecurityContextHolder.getContext().getAuthentication());
        if (userId == null) {
            return "redirect:/login";
        }
        // 同步模板使用的 LoginUser（第三方登录时 Security 可能没有 username）
        User currentUser = userService.getById(userId);
        if (currentUser != null) {
            session.setAttribute(SessionKeys.CURRENT_USER,
                    new LoginUser(currentUser.getId(), currentUser.getUsername(),
                            currentUser.getNickname(), currentUser.getRole()));
        }
        List<SocialAccount> accounts = socialAccountService.listByUserId(userId);
        model.addAttribute("socialAccounts", accounts);
        model.addAttribute("registrationId", "demo");
        return "account";
    }

    /** 解绑第三方账号 */
    @PostMapping("/account/unbind/{id}")
    public String unbind(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            socialAccountService.unbind(id);
            redirectAttributes.addFlashAttribute("success", "已解除第三方账号绑定");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "解绑失败：" + e.getMessage());
        }
        return "redirect:/account";
    }

    /** 解析当前登录的系统用户 ID（同时支持账号密码登录和 OAuth2 第三方登录） */
    private Long resolveCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof com.news.system.entity.User user) {
            return user.getId();
        }
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails details) {
            com.news.system.entity.User user = userService.getByUsername(details.getUsername());
            return user == null ? null : user.getId();
        }
        if (authentication instanceof OAuth2AuthenticationToken) {
            try {
                return Long.valueOf(authentication.getName());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /** 账号密码登录用户的 ID（用于绑定流程） */
    private Long currentManualUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof OAuth2AuthenticationToken) {
            return null;
        }
        return resolveCurrentUserId(authentication);
    }
}
