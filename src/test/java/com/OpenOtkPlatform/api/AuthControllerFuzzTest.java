package com.OpenOtkPlatform.api;

import edu.berkeley.cs.jqf.fuzz.Fuzz;
import edu.berkeley.cs.jqf.fuzz.JQF;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.OpenOtkPlatform.service.UserService;
import com.OpenOtkPlatform.service.LogService;

/**
 * AuthController登录功能模糊测试
 * 测试登录接口对异常输入的处理
 */
@RunWith(JQF.class)
public class AuthControllerFuzzTest {

    @Mock
    private UserService userService;
    
    @Mock
    private LogService logService;
    
    private AuthController authController;
    
    public AuthControllerFuzzTest() {
        MockitoAnnotations.openMocks(this);
        authController = new AuthController();
        
        // 使用反射设置mock对象
        try {
            java.lang.reflect.Field userServiceField = AuthController.class.getDeclaredField("userService");
            userServiceField.setAccessible(true);
            userServiceField.set(authController, userService);
            
            java.lang.reflect.Field logServiceField = AuthController.class.getDeclaredField("logService");
            logServiceField.setAccessible(true);
            logServiceField.set(authController, logService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set mock fields", e);
        }
    }

    @Fuzz
    public void testLoginInputValidation(String username, String password) {
        // 创建登录请求
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        
        try {
            // 调用登录方法
            ResponseEntity<?> response = authController.login(request);
            
            // 验证响应不为null
            if (response == null) {
                throw new AssertionError("FAILURE: login response should not be null. Input: username='" + username + "', password='" + password + "'");
            }
            
            // 获取响应体
            Object responseBody = response.getBody();
            if (responseBody == null) {
                throw new AssertionError("FAILURE: login response body should not be null. Input: username='" + username + "', password='" + password + "'");
            }
            
            // 验证响应类型
            if (responseBody instanceof AuthController.ApiResponse) {
                AuthController.ApiResponse apiResponse = (AuthController.ApiResponse) responseBody;
                
                // 属性1：如果用户名或密码为null或空，应该返回false
                if (username == null || username.trim().isEmpty() || 
                    password == null || password.trim().isEmpty()
                ) {
                    if (apiResponse.isSuccess()) {
                        throw new AssertionError("FAILURE: login should return false for null or empty credentials. " +
                                               "Input: username='" + username + "', password='" + password + "', " +
                                               "Response: success=" + apiResponse.isSuccess() + ", message=" + apiResponse.getMessage());
                    }
                }
                
                // 属性2：响应应该包含消息
                if (apiResponse.getMessage() == null || apiResponse.getMessage().trim().isEmpty()) {
                    throw new AssertionError("FAILURE: login response message should not be null or empty. " +
                                           "Input: username='" + username + "', password='" + password + "'");
                }
                
            } else if (responseBody instanceof AuthController.LoginResponse) {
                AuthController.LoginResponse loginResponse = (AuthController.LoginResponse) responseBody;
                
                // 属性3：如果返回LoginResponse，success应该为true
                if (!loginResponse.isSuccess()) {
                    throw new AssertionError("FAILURE: LoginResponse should have success=true. " +
                                           "Input: username='" + username + "', password='" + password + "', " +
                                           "Response: success=" + loginResponse.isSuccess() + ", message=" + loginResponse.getMessage());
                }
                
                // 属性4：消息不应为空
                if (loginResponse.getMessage() == null || loginResponse.getMessage().trim().isEmpty()) {
                    throw new AssertionError("FAILURE: LoginResponse message should not be null or empty. " +
                                           "Input: username='" + username + "', password='" + password + "'");
                }
                
            } else {
                throw new AssertionError("FAILURE: Unexpected response type: " + responseBody.getClass().getName() + 
                                       ". Input: username='" + username + "', password='" + password + "'");
            }
            
        } catch (Exception e) {
            // 如果控制器抛出异常，包装并重新抛出
            throw new AssertionError("FAILURE: login threw exception for input: username='" + username + 
                                   "', password='" + password + "'. Error: " + e.getMessage(), e);
        }
    }
}
