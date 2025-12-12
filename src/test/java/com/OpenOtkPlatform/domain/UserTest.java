package com.OpenOtkPlatform.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * User领域模型单元测试
 * 测试User类的核心功能：余额操作、数据验证、时间戳管理等
 */
class UserTest {
    
    private User user;
    
    @BeforeEach
    void setUp() {
        user = new User("testuser", "password123", "test@example.com", "13800138000");
        user.setId(1L);
        user.setBalance(100.0);
    }
    
    @Test
    @DisplayName("测试User构造函数 - 默认值设置")
    void testConstructorDefaultValues() {
        User newUser = new User();
        assertThat(newUser.getBalance()).isEqualTo(0.0);
        assertThat(newUser.getCreateTime()).isNotNull();
        assertThat(newUser.getUpdateTime()).isNotNull();
    }
    
    @Test
    @DisplayName("测试User构造函数 - 带参数")
    void testConstructorWithParameters() {
        User newUser = new User("john", "pass123", "john@example.com", "13900139000");
        assertThat(newUser.getUsername()).isEqualTo("john");
        assertThat(newUser.getEmail()).isEqualTo("john@example.com");
        assertThat(newUser.getPhone()).isEqualTo("13900139000");
        assertThat(newUser.getBalance()).isEqualTo(0.0);
        assertThat(newUser.getCreateTime()).isNotNull();
        assertThat(newUser.getUpdateTime()).isNotNull();
    }
    
    @Test
    @DisplayName("测试余额增加 - 正数金额")
    void testAddBalancePositiveAmount() {
        double initialBalance = user.getBalance();
        user.addBalance(50.0);
        assertThat(user.getBalance()).isEqualTo(initialBalance + 50.0);
    }
    
    @Test
    @DisplayName("测试余额增加 - 零金额")
    void testAddBalanceZeroAmount() {
        double initialBalance = user.getBalance();
        user.addBalance(0.0);
        assertThat(user.getBalance()).isEqualTo(initialBalance);
    }
    
    @Test
    @DisplayName("测试余额增加 - 负数金额")
    void testAddBalanceNegativeAmount() {
        double initialBalance = user.getBalance();
        user.addBalance(-10.0);
        assertThat(user.getBalance()).isEqualTo(initialBalance);
    }
    
    @Test
    @DisplayName("测试余额扣款 - 余额充足")
    void testDeductBalanceSufficientFunds() {
        boolean result = user.deductBalance(30.0);
        assertThat(result).isTrue();
        assertThat(user.getBalance()).isEqualTo(70.0);
    }
    
    @Test
    @DisplayName("测试余额扣款 - 余额不足")
    void testDeductBalanceInsufficientFunds() {
        boolean result = user.deductBalance(150.0);
        assertThat(result).isFalse();
        assertThat(user.getBalance()).isEqualTo(100.0);
    }
    
    @Test
    @DisplayName("测试余额扣款 - 零金额")
    void testDeductBalanceZeroAmount() {
        boolean result = user.deductBalance(0.0);
        assertThat(result).isFalse();
        assertThat(user.getBalance()).isEqualTo(100.0);
    }
    
    @Test
    @DisplayName("测试余额扣款 - 负数金额")
    void testDeductBalanceNegativeAmount() {
        boolean result = user.deductBalance(-10.0);
        assertThat(result).isFalse();
        assertThat(user.getBalance()).isEqualTo(100.0);
    }
    
    @Test
    @DisplayName("测试设置属性时更新时间戳")
    void testUpdateTimeOnPropertyChange() {
        Date initialUpdateTime = user.getUpdateTime();
        
        // 等待一小段时间确保时间不同
        try { Thread.sleep(10); } catch (InterruptedException e) {}
        
        user.setUsername("newname");
        assertThat(user.getUpdateTime()).isAfter(initialUpdateTime);
        
        initialUpdateTime = user.getUpdateTime();
        try { Thread.sleep(10); } catch (InterruptedException e) {}
        
        user.setEmail("new@example.com");
        assertThat(user.getUpdateTime()).isAfter(initialUpdateTime);
    }
    
    @Test
    @DisplayName("测试toString方法")
    void testToString() {
        String toString = user.toString();
        assertThat(toString).contains("User{");
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("username='testuser'");
        assertThat(toString).contains("email='test@example.com'");
    }
    
    @Test
    @DisplayName("测试Getter和Setter方法")
    void testGettersAndSetters() {
        user.setId(2L);
        assertThat(user.getId()).isEqualTo(2L);
        
        user.setUsername("newuser");
        assertThat(user.getUsername()).isEqualTo("newuser");
        
        user.setPassword("newpass");
        assertThat(user.getPassword()).isEqualTo("newpass");
        
        user.setEmail("new@test.com");
        assertThat(user.getEmail()).isEqualTo("new@test.com");
        
        user.setPhone("13999999999");
        assertThat(user.getPhone()).isEqualTo("13999999999");
        
        user.setBalance(200.0);
        assertThat(user.getBalance()).isEqualTo(200.0);
        
        Date now = new Date();
        user.setCreateTime(now);
        assertThat(user.getCreateTime()).isEqualTo(now);
        
        user.setUpdateTime(now);
        assertThat(user.getUpdateTime()).isEqualTo(now);
    }
}
