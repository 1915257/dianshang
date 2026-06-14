package com.md.basePlatform.service;

import com.md.basePlatform.dto.LoginDTO;
import com.md.basePlatform.dto.LoginVO;
import com.md.basePlatform.dto.RegisterDTO;
import com.md.basePlatform.domain.User;

public interface AuthService {

    LoginVO login(LoginDTO loginDTO);

    User register(RegisterDTO registerDTO);

    User getCurrentUser(String token);

    boolean validateToken(String token);
}