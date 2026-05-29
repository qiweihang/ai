package com.school.auth.controller;

import com.school.auth.dto.LoginDTO;
import com.school.auth.dto.RegisterDTO;
import com.school.auth.service.AuthService;
import com.school.auth.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginVO login(@RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    @PostMapping("/register")
    public void register(@RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
    }

    @PostMapping("/logout")
    public void logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        authService.logout(token);
    }

    @GetMapping("/validate")
    public ValidateVO validate(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (!authService.validateToken(token)) {
            return new ValidateVO(false, null, null);
        }

        Long userId = authService.getUserIdFromToken(token);
        String username = authService.getUsernameFromToken(token);
        return new ValidateVO(true, userId, username);
    }

    public record ValidateVO(boolean valid, Long userId, String username) {}
}
