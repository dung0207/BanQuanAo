package com.example.datnspct.Controller.login;

import com.example.datnspct.Service.login.AccountDetailService;
import com.example.datnspct.dto.login.LoginRequest;
import com.example.datnspct.dto.login.RegisterRequest;
import com.example.datnspct.dto.login.RegisterRequestKhachHang;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AccountDetailService accountDetailService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @PostMapping("/registerAdmin")
    public ResponseEntity<?> registerAdmin(@RequestBody RegisterRequest registerRequest) {
        logger.info("Nhận yêu cầu đăng ký admin: {}", registerRequest.getTaiKhoan());
        try {
            Map<String, Object> response = accountDetailService.registerAdmin(registerRequest);
            logger.info("Đăng ký admin thành công: {}", registerRequest.getTaiKhoan());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Lỗi khi đăng ký admin: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestKhachHang registerRequestKhachHang) {
        logger.info("Nhận yêu cầu đăng ký khách hàng: {}", registerRequestKhachHang.getTaiKhoan());
        try {
            Map<String, Object> response = accountDetailService.registerCustomer(registerRequestKhachHang);
            logger.info("Đăng ký khách hàng thành công: {}", registerRequestKhachHang.getTaiKhoan());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Lỗi khi đăng ký khách hàng: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        logger.info("Nhận yêu cầu đăng nhập: {}", loginRequest.getTaiKhoan());
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getTaiKhoan(),
                            loginRequest.getMatKhau()
                    )
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            Map<String, Object> response = accountDetailService.getUserInfo(loginRequest.getTaiKhoan());
            logger.info("Đăng nhập thành công: {}", loginRequest.getTaiKhoan());
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            logger.warn("Đăng nhập thất bại: Sai tài khoản hoặc mật khẩu cho taiKhoan={}", loginRequest.getTaiKhoan());
            return ResponseEntity.status(400).body(Map.of("error", "Sai tài khoản hoặc mật khẩu"));
        } catch (Exception e) {
            logger.error("Lỗi đăng nhập: {}", e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", "Lỗi server: " + e.getMessage()));
        }
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUserInfo(Authentication authentication) {
        logger.info("Nhận yêu cầu lấy thông tin người dùng");
        try {
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
                logger.warn("Truy cập /user: Chưa đăng nhập");
                return ResponseEntity.status(401).body(Map.of("error", "Chưa đăng nhập"));
            }
            String taiKhoan = authentication.getName();
            logger.info("Lấy thông tin người dùng cho taiKhoan: {}", taiKhoan);
            Map<String, Object> response = accountDetailService.getUserInfo(taiKhoan);
            logger.info("Lấy thông tin người dùng thành công: {}", taiKhoan);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Lỗi khi lấy thông tin người dùng: {}", e.getMessage());
            return ResponseEntity.status(401).body(Map.of("error", "Lỗi: " + e.getMessage()));
        }
    }
}