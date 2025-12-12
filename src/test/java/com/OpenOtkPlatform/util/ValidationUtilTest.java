package com.OpenOtkPlatform.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ValidationUtil工具类单元测试
 * 测试数据验证功能，包括邮箱、手机号、用户名、密码等验证
 */
class ValidationUtilTest {
    
    @Test
    @DisplayName("测试私有构造函数 - 工具类不应被实例化")
    void testPrivateConstructor() {
        // 工具类应该有私有构造函数
        // 这个测试主要是为了文档目的
        // 可以通过反射验证构造函数是私有的
        var constructors = ValidationUtil.class.getDeclaredConstructors();
        assertThat(constructors).hasSize(1);
        assertThat(constructors[0].getModifiers()).isEqualTo(java.lang.reflect.Modifier.PRIVATE);
    }
    
    @ParameterizedTest
    @DisplayName("测试有效邮箱格式验证")
    @ValueSource(strings = {
        "test@example.com",
        "user.name@domain.co.uk",
        "user+tag@example.org",
        "123@456.com",
        "a@b.cd"
    })
    void testIsValidEmail_ValidEmails(String email) {
        assertThat(ValidationUtil.isValidEmail(email)).isTrue();
    }
    
    @ParameterizedTest
    @DisplayName("测试无效邮箱格式验证")
    @NullAndEmptySource
    @ValueSource(strings = {
        "invalid-email",
        "@example.com",
        "user@",
        "user@.com",
        "user@com.",
        "user@example.",
        "user@example.c",
        "user name@example.com"
    })
    void testIsValidEmail_InvalidEmails(String email) {
        assertThat(ValidationUtil.isValidEmail(email)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试有效手机号格式验证")
    @ValueSource(strings = {
        "13800138000",
        "13912345678",
        "15098765432",
        "17600001111",
        "19988887777"
    })
    void testIsValidPhone_ValidPhones(String phone) {
        assertThat(ValidationUtil.isValidPhone(phone)).isTrue();
    }
    
    @ParameterizedTest
    @DisplayName("测试无效手机号格式验证")
    @NullAndEmptySource
    @ValueSource(strings = {
        "12345678901",    // 不是1开头
        "23800138000",    // 第二位不是3-9
        "1380013800",     // 少于11位
        "138001380000",   // 多于11位
        "1380013800a",    // 包含字母
        "+8613800138000"  // 包含国际区号
        // 注意：" 13800138000 " 经过trim()后是有效的，所以移除此测试用例
    })
    void testIsValidPhone_InvalidPhones(String phone) {
        assertThat(ValidationUtil.isValidPhone(phone)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试有效用户名格式验证")
    @ValueSource(strings = {
        "user123",
        "test_user",
        "User123",
        "abc123def",
        "u123",
        "username_1234567890"  // 20字符
    })
    void testIsValidUsername_ValidUsernames(String username) {
        assertThat(ValidationUtil.isValidUsername(username)).isTrue();
    }
    
    @ParameterizedTest
    @DisplayName("测试无效用户名格式验证")
    @NullAndEmptySource
    @ValueSource(strings = {
        "usr",           // 少于4字符
        "username_123456789012", // 22字符，多于20字符
        "user@name",     // 包含特殊字符@
        "user-name",     // 包含特殊字符-
        "user name",     // 包含空格
        "123",           // 少于4字符
        ""               // 空字符串
        // 注意："username_12345678901" 是20字符，是有效的
    })
    void testIsValidUsername_InvalidUsernames(String username) {
        assertThat(ValidationUtil.isValidUsername(username)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试有效密码验证")
    @ValueSource(strings = {
        "123456",        // 最小长度
        "password123",
        "P@ssw0rd!",
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"   // 50个a，最大长度
    })
    void testIsValidPassword_ValidPasswords(String password) {
        assertThat(ValidationUtil.isValidPassword(password)).isTrue();
    }
    
    @ParameterizedTest
    @DisplayName("测试无效密码验证")
    @NullAndEmptySource
    @ValueSource(strings = {
        "12345",         // 少于6字符
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",  // 51个a，多于50字符
        "     ",         // 只有空格
        ""               // 空字符串
    })
    void testIsValidPassword_InvalidPasswords(String password) {
        assertThat(ValidationUtil.isValidPassword(password)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试有效价格验证")
    @CsvSource({
        "0.0, true",
        "1.0, true",
        "100.0, true",
        "1000000.0, true",
        "-1.0, false",
        "1000001.0, false"
    })
    void testIsValidPrice(Double price, boolean expected) {
        assertThat(ValidationUtil.isValidPrice(price)).isEqualTo(expected);
    }
    
    @Test
    @DisplayName("测试有效价格验证 - null值")
    void testIsValidPrice_Null() {
        assertThat(ValidationUtil.isValidPrice(null)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试有效库存验证")
    @CsvSource({
        "0, true",
        "1, true",
        "100, true",
        "10000, true",
        "-1, false",
        "10001, false"
    })
    void testIsValidStock(Integer stock, boolean expected) {
        assertThat(ValidationUtil.isValidStock(stock)).isEqualTo(expected);
    }
    
    @Test
    @DisplayName("测试有效库存验证 - null值")
    void testIsValidStock_Null() {
        assertThat(ValidationUtil.isValidStock(null)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试有效商品名称验证")
    @ValueSource(strings = {
        "ab",           // 最小长度2
        "商品名称",
        "Test Item 123",
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa" // 100个a，最大长度
    })
    void testIsValidItemName_ValidNames(String name) {
        assertThat(ValidationUtil.isValidItemName(name)).isTrue();
    }
    
    @ParameterizedTest
    @DisplayName("测试无效商品名称验证")
    @NullAndEmptySource
    @ValueSource(strings = {
        "a",            // 少于2字符
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // 101个a，多于100字符
        "   ",          // 只有空格
        ""              // 空字符串
    })
    void testIsValidItemName_InvalidNames(String name) {
        assertThat(ValidationUtil.isValidItemName(name)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试有效商品描述验证")
    @ValueSource(strings = {
        "",             // 空字符串
        "商品描述",
        "Test description with special characters: !@#$%^&*()"
    })
    void testIsValidItemDescription_ValidDescriptions(String description) {
        assertThat(ValidationUtil.isValidItemDescription(description)).isTrue();
    }
    
    @Test
    @DisplayName("测试无效商品描述验证 - null")
    void testIsValidItemDescription_Null() {
        assertThat(ValidationUtil.isValidItemDescription(null)).isFalse();
    }
    
    @Test
    @DisplayName("测试过长商品描述验证")
    void testIsValidItemDescription_TooLong() {
        // 创建1001个字符的字符串
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            sb.append('a');
        }
        String longDescription = sb.toString();
        assertThat(ValidationUtil.isValidItemDescription(longDescription)).isFalse();
    }
    
    @Test
    @DisplayName("测试最大长度商品描述验证")
    void testIsValidItemDescription_MaxLength() {
        // 创建1000个字符的字符串
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        String maxLengthDescription = sb.toString();
        assertThat(ValidationUtil.isValidItemDescription(maxLengthDescription)).isTrue();
    }
    
    @ParameterizedTest
    @DisplayName("测试正整数验证")
    @CsvSource({
        "1, true",
        "100, true",
        "0, false",
        "-1, false"
    })
    void testIsPositiveInteger(Integer number, boolean expected) {
        assertThat(ValidationUtil.isPositiveInteger(number)).isEqualTo(expected);
    }
    
    @Test
    @DisplayName("测试正整数验证 - null值")
    void testIsPositiveInteger_Null() {
        assertThat(ValidationUtil.isPositiveInteger(null)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试正双精度数验证")
    @CsvSource({
        "0.1, true",
        "100.0, true",
        "0.0, false",
        "-1.0, false"
    })
    void testIsPositiveDouble(Double number, boolean expected) {
        assertThat(ValidationUtil.isPositiveDouble(number)).isEqualTo(expected);
    }
    
    @Test
    @DisplayName("测试正双精度数验证 - null值")
    void testIsPositiveDouble_Null() {
        assertThat(ValidationUtil.isPositiveDouble(null)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试非负整数验证")
    @CsvSource({
        "0, true",
        "1, true",
        "100, true",
        "-1, false"
    })
    void testIsNonNegativeInteger(Integer number, boolean expected) {
        assertThat(ValidationUtil.isNonNegativeInteger(number)).isEqualTo(expected);
    }
    
    @Test
    @DisplayName("测试非负整数验证 - null值")
    void testIsNonNegativeInteger_Null() {
        assertThat(ValidationUtil.isNonNegativeInteger(null)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试非负双精度数验证")
    @CsvSource({
        "0.0, true",
        "0.1, true",
        "100.0, true",
        "-0.1, false"
    })
    void testIsNonNegativeDouble(Double number, boolean expected) {
        assertThat(ValidationUtil.isNonNegativeDouble(number)).isEqualTo(expected);
    }
    
    @Test
    @DisplayName("测试非负双精度数验证 - null值")
    void testIsNonNegativeDouble_Null() {
        assertThat(ValidationUtil.isNonNegativeDouble(null)).isFalse();
    }
    
    @ParameterizedTest
    @DisplayName("测试字符串长度验证")
    @CsvSource({
        "'test', 1, 10, true",      // 长度4在1-10之间
        "'a', 1, 5, true",          // 长度1在1-5之间
        "'abcde', 1, 5, true",      // 长度5在1-5之间
        "'', 0, 5, true",           // 空字符串，min=0
        "'', 1, 5, false",          // 空字符串，min=1
        "'too long', 1, 5, false",  // 长度8大于5
        "'short', 10, 20, false"    // 长度5小于10
    })
    void testIsStringLengthValid(String str, int minLength, int maxLength, boolean expected) {
        assertThat(ValidationUtil.isStringLengthValid(str, minLength, maxLength)).isEqualTo(expected);
    }
    
    @Test
    @DisplayName("测试字符串长度验证 - null值")
    void testIsStringLengthValid_Null() {
        assertThat(ValidationUtil.isStringLengthValid(null, 1, 10)).isFalse();
    }
}
