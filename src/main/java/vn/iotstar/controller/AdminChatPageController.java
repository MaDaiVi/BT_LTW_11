package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
public class AdminChatPageController {

    @GetMapping("/admin/chat")
    @PreAuthorize("hasRole('ADMIN')")
    public String chatPage() {
        return "admin/chat";
    }
}