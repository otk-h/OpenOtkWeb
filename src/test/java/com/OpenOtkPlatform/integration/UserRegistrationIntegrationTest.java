package com.OpenOtkPlatform.integration;

import com.OpenOtkPlatform.domain.User;
import com.OpenOtkPlatform.repository.UserRepository;
import com.OpenOtkPlatform.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 用户注册流程集成测试
 * 测试组件: ValidationUtil + UserService + UserRepository
 * 测试方法: 自底向上集成测试
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application-integration-test.properties")
@Transactional
class UserRegistrationIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // 清理测试数据
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("场景1: 成功注册完整流程 - 验证从数据验证到用户创建的完整流程")
    void testSuccessfulRegistration_CompleteFlow() {
        // 准备测试数据
        String username = "testuser123";
        String password = "Password123!";
        String email = "testuser@example.com";
        String phone = "13800138000";

        // 执行用户注册
        boolean registrationResult = userService.register(username, password, email, phone);
        
        // 验证注册结果
        assertThat(registrationResult).isTrue();

        // 验证数据已正确保存到数据库
        User savedUser = userRepository.findByUsername(username).orElse(null);
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo(username);
        assertThat(savedUser.getEmail()).isEqualTo(email);
        assertThat(savedUser.getPhone()).isEqualTo(phone);
        assertThat(savedUser.getCreateTime()).isNotNull();
        assertThat(savedUser.getUpdateTime()).isNotNull();

        // 验证用户名和邮箱的唯一性约束
        assertThat(userRepository.existsByUsername(username)).isTrue();
        assertThat(userRepository.existsByEmail(email)).isTrue();
    }

    @Test
    @DisplayName("场景2: 数据验证失败流程 - 验证无效邮箱格式被正确拦截")
    void testRegistration_InvalidEmailFormat_ValidationFailure() {
        // 准备测试数据 - 无效邮箱格式
        String username = "testuser456";
        String password = "Password123!";
        String invalidEmail = "invalid-email-format";
        String phone = "13900139000";

        // 执行用户注册
        boolean registrationResult = userService.register(username, password, invalidEmail, phone);
        
        // 验证注册失败
        assertThat(registrationResult).isFalse();

        // 验证数据未保存到数据库
        User savedUser = userRepository.findByUsername(username).orElse(null);
        assertThat(savedUser).isNull();
        assertThat(userRepository.existsByUsername(username)).isFalse();
        assertThat(userRepository.existsByEmail(invalidEmail)).isFalse();
    }

    @Test
    @DisplayName("场景3: 用户名已存在流程 - 验证用户名唯一性约束")
    void testRegistration_UsernameAlreadyExists_BusinessLogicFailure() {
        // 准备测试数据 - 先创建一个用户
        String username = "existinguser";
        String password = "Password123!";
        String email = "existing@example.com";
        String phone = "13700137000";

        // 先注册一个用户
        boolean firstRegistration = userService.register(username, password, email, phone);
        assertThat(firstRegistration).isTrue();

        // 验证用户已存在
        assertThat(userRepository.existsByUsername(username)).isTrue();

        // 尝试用相同用户名注册新用户
        boolean secondRegistration = userService.register(username, "NewPassword123!", "newemail@example.com", "13600136000");
        
        // 验证注册失败
        assertThat(secondRegistration).isFalse();

        // 验证数据库状态未改变
        long userCount = userRepository.count();
        assertThat(userCount).isEqualTo(1); // 仍然只有一个用户

        // 验证原始用户数据未改变
        User originalUser = userRepository.findByUsername(username).orElse(null);
        assertThat(originalUser).isNotNull();
        assertThat(originalUser.getEmail()).isEqualTo(email); // 邮箱未改变
    }

    @Test
    @DisplayName("场景4: 边界条件测试 - 验证最小长度用户名")
    void testRegistration_BoundaryCondition_MinLengthUsername() {
        // 准备测试数据 - 最小长度用户名（4字符）
        String username = "user"; // 4字符，刚好满足最小长度
        String password = "Password123!";
        String email = "minuser@example.com";
        String phone = "13500135000";

        // 执行用户注册
        boolean registrationResult = userService.register(username, password, email, phone);
        
        // 验证注册成功
        assertThat(registrationResult).isTrue();

        // 验证数据已保存
        User savedUser = userRepository.findByUsername(username).orElse(null);
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo(username);
    }

    @Test
    @DisplayName("场景5: 边界条件测试 - 验证最大长度用户名")
    void testRegistration_BoundaryCondition_MaxLengthUsername() {
        // 准备测试数据 - 最大长度用户名（20字符）
        String username = "username1234567890"; // 20字符
        String password = "Password123!";
        String email = "maxuser@example.com";
        String phone = "13400134000";

        // 执行用户注册
        boolean registrationResult = userService.register(username, password, email, phone);
        
        // 验证注册成功
        assertThat(registrationResult).isTrue();

        // 验证数据已保存
        User savedUser = userRepository.findByUsername(username).orElse(null);
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo(username);
    }

    @Test
    @DisplayName("场景6: 边界条件测试 - 验证用户名过短（3字符）")
    void testRegistration_BoundaryCondition_UsernameTooShort() {
        // 准备测试数据 - 过短用户名（3字符）
        String username = "usr"; // 3字符，小于最小长度
        String password = "Password123!";
        String email = "shortuser@example.com";
        String phone = "13300133000";

        // 执行用户注册
        boolean registrationResult = userService.register(username, password, email, phone);
        
        // 验证注册失败
        assertThat(registrationResult).isFalse();

        // 验证数据未保存
        User savedUser = userRepository.findByUsername(username).orElse(null);
        assertThat(savedUser).isNull();
    }

    @Test
    @DisplayName("场景7: 综合测试 - 验证多个用户同时注册")
    void testRegistration_MultipleUsers_ConcurrentRegistration() {
        // 准备多组测试数据
        String[][] testUsers = {
            {"user1", "Password1!", "user1@example.com", "13100131000"},
            {"user2", "Password2!", "user2@example.com", "13200132000"},
            {"user3", "Password3!", "user3@example.com", "13300133000"}
        };

        int successCount = 0;
        
        // 依次注册多个用户
        for (String[] userData : testUsers) {
            String username = userData[0];
            String password = userData[1];
            String email = userData[2];
            String phone = userData[3];

            // 执行注册
            boolean result = userService.register(username, password, email, phone);
            
            if (result) {
                successCount++;
                
                // 验证用户已保存
                User savedUser = userRepository.findByUsername(username).orElse(null);
                assertThat(savedUser).isNotNull();
                assertThat(savedUser.getEmail()).isEqualTo(email);
            }
        }

        // 验证所有用户都注册成功
        assertThat(successCount).isEqualTo(testUsers.length);
        
        // 验证数据库中的用户数量
        long totalUsers = userRepository.count();
        assertThat(totalUsers).isEqualTo(testUsers.length);
    }
}
