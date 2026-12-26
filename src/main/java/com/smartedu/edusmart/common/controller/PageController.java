package com.smartedu.edusmart.common.controller;

import com.smartedu.edusmart.common.dto.UserVO;
import com.smartedu.edusmart.common.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping({"/", "/home",
            "/home/admin.html", "/home/teacher.html", "/home/student.html"})
    public String index(HttpSession session) {
        UserVO user = SessionContext.currentUser(session);
        if (user == null) {
            return "redirect:/login.html";
        }
        return "redirect:" + UserVO.homePathOf(user.roleCode());
    }
}
