package com.school.auth.service;

import com.school.auth.dto.LoginDTO;
import com.school.auth.dto.RegisterDTO;
import com.school.auth.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);

    void logout(String token);

    boolean validateToken(String token);

    Long getUserIdFromToken(String token);

    String getUsernameFromToken(String token);
}
