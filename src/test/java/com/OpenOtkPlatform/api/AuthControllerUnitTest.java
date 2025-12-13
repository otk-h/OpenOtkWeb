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
        // 准备测试数据：密码为空字符串
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword(""); // 空字符串，长度为0
        
        // 验证是否抛出ArithmeticException
        ArithmeticException exception = assertThrows(
            ArithmeticException.class,
            () -> authController.login(request),
            "Expected login() to throw ArithmeticException for empty password"
        );
        
        // 验证异常消息
        assertTrue(exception.getMessage().contains("/ by zero"), 
                  "Exception message should contain '/ by zero'");
        
        System.out.println("成功复现除零错误: " + exception.getMessage());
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

    /**
     * 测试空用户名和密码（触发验证错误，不触发除零错误）
     */
    @Test
    public void testLoginWithNullCredentials() {
        // 准备测试数据：null用户名和密码
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername(null);
        request.setPassword(null);
        
        // 执行登录
        ResponseEntity<?> response = authController.login(request);
        
        // 验证响应
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertTrue(response.getBody() instanceof AuthController.ApiResponse, 
                  "Response should be ApiResponse for invalid credentials");
        
        AuthController.ApiResponse apiResponse = (AuthController.ApiResponse) response.getBody();
        assertFalse(apiResponse.isSuccess(), "Login should fail for null credentials");
        assertEquals("Please Enter Username and Password", apiResponse.getMessage(), 
                    "Error message should match");
        
        System.out.println("✓ 空凭证测试通过");
    }

    /**
     * 测试密码为null（不触发除零错误，因为password.length()会抛出NullPointerException）
     * 但我们的代码先检查password != null，所以不会执行到除零部分
     */
    @Test
    public void testLoginWithNullPassword() {
        // 准备测试数据：null密码
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword(null);
        
        // 执行登录
        ResponseEntity<?> response = authController.login(request);
        
        // 验证响应
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertTrue(response.getBody() instanceof AuthController.ApiResponse, 
                  "Response should be ApiResponse for null password");
        
        AuthController.ApiResponse apiResponse = (AuthController.ApiResponse) response.getBody();
        assertFalse(apiResponse.isSuccess(), "Login should fail for null password");
        
        System.out.println("✓ null密码测试通过");
    }

    /**
     * 测试密码为单个空格（trim后为空，触发验证错误，不触发除零错误）
     */
    @Test
    public void testLoginWithWhitespacePassword() {
        // 准备测试数据：空格密码
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword("   "); // 空格，trim后为空
        
        // 执行登录
        ResponseEntity<?> response = authController.login(request);
        
        // 验证响应
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertTrue(response.getBody() instanceof AuthController.ApiResponse, 
                  "Response should be ApiResponse for whitespace password");
        
        AuthController.ApiResponse apiResponse = (AuthController.ApiResponse) response.getBody();
        assertFalse(apiResponse.isSuccess(), "Login should fail for whitespace password");
        
        System.out.println("✓ 空格密码测试通过");
    }

    /**
     * 测试边界情况：密码长度为1（不触发除零错误）
     */
    @Test
    public void testLoginWithSingleCharacterPassword() {
        // 准备测试数据：单个字符密码
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword("a"); // 长度为1
        
        // 模拟用户服务返回null（登录失败）
        when(userService.login(anyString(), anyString())).thenReturn(null);
        
        // 执行登录
        ResponseEntity<?> response = authController.login(request);
        
        // 验证响应
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getBody(), "Response body should not be null");
        assertTrue(response.getBody() instanceof AuthController.ApiResponse, 
                  "Response should be ApiResponse for failed login");
        
        AuthController.ApiResponse apiResponse = (AuthController.ApiResponse) response.getBody();
        assertFalse(apiResponse.isSuccess(), "Login should fail with incorrect credentials");
        
        System.out.println("✓ 单字符密码测试通过");
    }
}
