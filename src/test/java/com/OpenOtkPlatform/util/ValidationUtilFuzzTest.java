package com.OpenOtkPlatform.util;

import edu.berkeley.cs.jqf.fuzz.Fuzz;
import edu.berkeley.cs.jqf.fuzz.JQF;
import org.junit.runner.RunWith;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ValidationUtil工具类模糊测试
 * 使用JQF框架进行基于属性的测试和模糊测试

 */
@RunWith(JQF.class)
public class ValidationUtilFuzzTest {

    @Fuzz
    public void testIsValidEmailFuzz(String email) {
        boolean result = ValidationUtil.isValidEmail(email);
        
        if (email == null || email.trim().isEmpty()) {
            assertThat(result).isFalse();
        }
        
        if (email != null) {
            String trimmedEmail = email.trim();
            boolean trimmedResult = ValidationUtil.isValidEmail(trimmedEmail);
            assertThat(result != trimmedResult).isFalse();
        }
        
        if (email != null && !email.trim().isEmpty()) {
            String trimmedEmail = email.trim();
            
            // 简单的邮箱格式规则（不要求完全准确，但能捕获明显的错误）
            boolean looksLikeEmail = trimmedEmail.contains("@")
                                    && trimmedEmail.contains(".")
                                    && trimmedEmail.indexOf("@") < trimmedEmail.lastIndexOf(".")
                                    && trimmedEmail.indexOf("@") > 0
                                    && trimmedEmail.lastIndexOf(".") < trimmedEmail.length() - 1;
            
            if (looksLikeEmail && !result) {
                System.err.println("[WARNING] String looks like email but isValidEmail returned false: '" + email + "'");
            }
            
            boolean clearlyNotEmail = !trimmedEmail.contains("@")
                                    || !trimmedEmail.contains(".")
                                    || trimmedEmail.indexOf("@") >= trimmedEmail.lastIndexOf(".");
            
            assertThat(clearlyNotEmail && result).isFalse();
        }

    }
}
