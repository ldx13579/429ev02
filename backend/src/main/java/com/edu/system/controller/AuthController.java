package com.edu.system.controller;

import com.edu.system.common.Result;
import com.edu.system.dto.LoginDTO;
import com.edu.system.dto.LoginResultDTO;
import com.edu.system.entity.User;
import com.edu.system.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Result<LoginResultDTO> login(@RequestBody LoginDTO loginDTO) {
        try {
            LoginResultDTO result = authService.login(loginDTO);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/info")
    public Result<User> getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getDetails() instanceof Long) {
            Long userId = (Long) authentication.getDetails();
            User user = authService.getUserInfo(userId);
            return Result.success(user);
        }
        return Result.error("用户未登录");
    }
}
