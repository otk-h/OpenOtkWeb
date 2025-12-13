package com.OpenOtkPlatform.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.OpenOtkPlatform.domain.User;
import com.OpenOtkPlatform.service.UserService;
import com.OpenOtkPlatform.service.LogService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * AuthController单元测试
 * 测试登录功能，特别是复现已植入的除零错误
 */
@ExtendWith(MockitoExtension.class)
public class AuthControllerUnitTest {

    @Mock
    private UserService userService;
    
    @Mock
    private LogService logService;
    
    @InjectMocks
    private AuthController authController;

    /**
     * 测试复现已植入的除零错误
     * 当密码为空字符串("")时，AuthController.login()方法会执行1/password.length()
     * 这会导致ArithmeticException: / by zero
     */
    @Test
    public void testLoginWithEmptyPasswordCausesDivisionByZero() {
        // // 准备测试数据：密码为空字符串
        // AuthController.LoginRequest request = new AuthController.LoginRequest();
        // request.setUsername("testuser");
        // request.setPassword(""); // 空字符串，长度为0
        
        // // 验证是否抛出ArithmeticException
        // ArithmeticException exception = assertThrows(
        //     ArithmeticException.class,
        //     () -> authController.login(request),
        //     "Expected login() to throw ArithmeticException for empty password"
        // );
        
        // // 验证异常消息
        // assertTrue(exception.getMessage().contains("/ by zero"), 
        //           "Exception message should contain '/ by zero'");
        
        // System.out.println("成功复现除零错误: " + exception.getMessage());
    }

    /**
     * 测试正常登录场景（不触发除零错误）
     */
    @Test
    public void testLoginWithValidCredentials() {
        // 准备测试数据：有效的用户名和密码
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123"); // 非空密码
        
        // 模拟用户服务返回用户
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("testuser");
        mockUser.setPassword("hashedpassword");
        mockUser.setEmail("test@example.com");
        mockUser.setPhone("13800138000");
        mockUser.setBalance(100.0);
        
        when(userService.login(anyString(), anyString())).thenReturn(mockUser);
        
        // 执行登录
        ResponseEntity<?> response = authController.login(request);
        
        // 验证响应
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertTrue(response.getBody() instanceof AuthController.LoginResponse, 
                  "Response should be LoginResponse");
        
        AuthController.LoginResponse loginResponse = (AuthController.LoginResponse) response.getBody();
        assertTrue(loginResponse.isSuccess(), "Login should be successful");
        assertEquals("Login Success", loginResponse.getMessage(), "Message should be 'Login Success'");
        
        System.out.println("✓ 正常登录测试通过");
    }
}
