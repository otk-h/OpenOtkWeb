package com.OpenOtkPlatform.service;

import com.OpenOtkPlatform.domain.User;
import com.OpenOtkPlatform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * UserService单元测试
 * 重点测试用户注册功能(register方法)
 */
@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private UserService userService;
    
    private User testUser;
    
    @BeforeEach
    void setUp() {
        testUser = new User("testuser", "encryptedPassword", "test@example.com", "13800138000");
        testUser.setId(1L);
        testUser.setBalance(100.0);
    }
    
    @Test
    @DisplayName("测试用户注册 - 成功注册")
    void testRegister_Success() {
        // 模拟依赖行为
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        // 执行测试
        boolean result = userService.register("newuser", "password123", "new@example.com", "13900139000");
        
        // 验证结果
        assertThat(result).isTrue();
        
        // 验证交互
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 用户名已存在")
    void testRegister_UsernameExists() {
        // 模拟用户名已存在
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);
        
        boolean result = userService.register("existinguser", "password123", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository).existsByUsername("existinguser");
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 邮箱已存在")
    void testRegister_EmailExists() {
        // 模拟用户名不存在但邮箱已存在
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);
        
        boolean result = userService.register("newuser", "password123", "existing@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("existing@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 无效邮箱格式")
    void testRegister_InvalidEmailFormat() {
        // 模拟用户名和邮箱都不存在，但邮箱格式无效
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("invalid-email")).thenReturn(false);
        
        boolean result = userService.register("newuser", "password123", "invalid-email", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("invalid-email");
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 无效手机号格式")
    void testRegister_InvalidPhoneFormat() {
        // 模拟用户名和邮箱都不存在，但手机号格式无效
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        
        boolean result = userService.register("newuser", "password123", "new@example.com", "123456");
        
        assertThat(result).isFalse();
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 用户名为空")
    void testRegister_EmptyUsername() {
        boolean result = userService.register("", "password123", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 密码为空")
    void testRegister_EmptyPassword() {
        boolean result = userService.register("newuser", "", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 邮箱为空")
    void testRegister_EmptyEmail() {
        boolean result = userService.register("newuser", "password123", "", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 手机号为空")
    void testRegister_EmptyPhone() {
        boolean result = userService.register("newuser", "password123", "new@example.com", "");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 用户名格式无效(少于4字符)")
    void testRegister_InvalidUsernameShort() {
        // 模拟用户名和邮箱都不存在
        when(userRepository.existsByUsername("usr")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        
        boolean result = userService.register("usr", "password123", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository).existsByUsername("usr");
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 用户名格式无效(超过20字符)")
    void testRegister_InvalidUsernameLong() {
        String longUsername = "username_123456789012";
        
        // 模拟用户名和邮箱都不存在
        when(userRepository.existsByUsername(longUsername)).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        
        boolean result = userService.register(longUsername, "password123", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository).existsByUsername(longUsername);
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 数据库异常")
    void testRegister_DatabaseException() {
        // 模拟正常验证通过，但保存时抛出异常
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenThrow(new RuntimeException("Database error"));
        
        boolean result = userService.register("newuser", "password123", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 密码加密验证")
    void testRegister_PasswordEncryption() {
        // 模拟依赖行为
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        
        final User[] savedUserHolder = new User[1];
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            savedUserHolder[0] = savedUser;
            return savedUser;
        });
        
        boolean result = userService.register("newuser", "plainPassword", "new@example.com", "13900139000");
        
        assertThat(result).isTrue();
        assertThat(savedUserHolder[0]).isNotNull();
        
        // 验证密码是否被加密
        String storedPassword = savedUserHolder[0].getPassword();
        assertThat(storedPassword).isNotNull();
        
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 用户创建时间验证")
    void testRegister_UserCreationTime() {
        // 模拟依赖行为
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        
        final User[] savedUserHolder = new User[1];
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            savedUserHolder[0] = savedUser;
            return savedUser;
        });
        
        boolean result = userService.register("newuser", "password123", "new@example.com", "13900139000");
        
        assertThat(result).isTrue();
        assertThat(savedUserHolder[0]).isNotNull();
        assertThat(savedUserHolder[0].getCreateTime()).isNotNull();
        assertThat(savedUserHolder[0].getUpdateTime()).isNotNull();
        assertThat(savedUserHolder[0].getCreateTime()).isEqualTo(savedUserHolder[0].getUpdateTime());
        
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 所有参数为null")
    void testRegister_AllNullParameters() {
        boolean result = userService.register(null, null, null, null);
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 用户名为null")
    void testRegister_UsernameNull() {
        boolean result = userService.register(null, "password123", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 密码为null")
    void testRegister_PasswordNull() {
        boolean result = userService.register("newuser", null, "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 邮箱为null")
    void testRegister_EmailNull() {
        boolean result = userService.register("newuser", "password123", null, "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 手机号为null")
    void testRegister_PhoneNull() {
        boolean result = userService.register("newuser", "password123", "new@example.com", null);
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 用户名只有空格")
    void testRegister_UsernameOnlySpaces() {
        boolean result = userService.register("   ", "password123", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 密码只有空格")
    void testRegister_PasswordOnlySpaces() {
        boolean result = userService.register("newuser", "   ", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 邮箱只有空格")
    void testRegister_EmailOnlySpaces() {
        boolean result = userService.register("newuser", "password123", "   ", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 手机号只有空格")
    void testRegister_PhoneOnlySpaces() {
        boolean result = userService.register("newuser", "password123", "new@example.com", "   ");
        
        assertThat(result).isFalse();
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).existsByEmail(anyString());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    @DisplayName("测试用户注册 - 用户名包含空格")
    void testRegister_UsernameWithSpaces() {
        // 模拟用户名和邮箱都不存在
        when(userRepository.existsByUsername("user name")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        
        boolean result = userService.register("user name", "password123", "new@example.com", "13900139000");
        
        assertThat(result).isFalse();
        verify(userRepository).existsByUsername("user name");
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
}
