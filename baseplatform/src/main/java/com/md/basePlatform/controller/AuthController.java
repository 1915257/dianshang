package com.md.basePlatform.controller;

import com.md.basePlatform.common.Result;
import com.md.basePlatform.dto.LoginDTO;
import com.md.basePlatform.dto.LoginVO;
import com.md.basePlatform.dto.RegisterDTO;
import com.md.basePlatform.domain.User;
import com.md.basePlatform.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("用户登录请求: {}", loginDTO.getUsername());
        LoginVO loginVO = authService.login(loginDTO);
        return Result.success(loginVO, "登录成功");
    }

    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterDTO registerDTO) {
        log.info("用户注册请求: {}", registerDTO.getUsername());
        User user = authService.register(registerDTO);
        return Result.success(user, "注册成功");
    }

    @GetMapping("/current")
    public Result<User> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String token) {
        String actualToken = token != null && token.startsWith("Bearer ") ? token.substring(7) : token;
        User user = authService.getCurrentUser(actualToken);
        return Result.success(user, "查询成功");
    }

    @GetMapping("/validate")
    public Result<Boolean> validateToken(@RequestHeader(value = "Authorization", required = false) String token) {
        String actualToken = token != null && token.startsWith("Bearer ") ? token.substring(7) : token;
        boolean valid = authService.validateToken(actualToken);
        return Result.success(valid);
    }
}