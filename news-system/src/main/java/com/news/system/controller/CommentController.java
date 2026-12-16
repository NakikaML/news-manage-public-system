package com.news.system.controller;

import com.news.system.common.BusinessException;
import com.news.system.common.ForbiddenException;
import com.news.system.common.NotFoundException;
import com.news.system.common.SessionKeys;
import com.news.system.dto.CommentForm;
import com.news.system.dto.LoginUser;
import com.news.system.service.CommentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 评论发表与取消。
 * @author lzlzlxlxl
 */
@Controller
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/news/{newsId}/comments")
    public String addComment(@PathVariable Long newsId, @Valid @ModelAttribute CommentForm commentForm,
                             BindingResult bindingResult, HttpSession session,
                             RedirectAttributes redirectAttributes) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("commentError",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/news/" + newsId + "#comments";
        }
        try {
            commentService.addComment(newsId, commentForm, user);
            redirectAttributes.addFlashAttribute("success", "评论发表成功");
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            redirectAttributes.addFlashAttribute("commentError", ex.getMessage());
        }
        return "redirect:/news/" + newsId + "#comments";
    }

    @PostMapping("/comments/{id}/delete")
    public String deleteComment(@PathVariable Long id, HttpSession session,
                                RedirectAttributes redirectAttributes) {
        LoginUser user = (LoginUser) session.getAttribute(SessionKeys.CURRENT_USER);
        try {
            Long newsId = commentService.deleteComment(id, user);
            redirectAttributes.addFlashAttribute("success", "评论已取消");
            return "redirect:/news/" + newsId + "#comments";
        } catch (BusinessException | ForbiddenException | NotFoundException ex) {
            redirectAttributes.addFlashAttribute("commentError", ex.getMessage());
            return "redirect:/news/list";
        }
    }
}
