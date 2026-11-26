package com.minishop.common.error;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

public class ErrorCodeTest {

    @Test
    @DisplayName("测试错误码数量")
    void testErrorCodeCount() {
        assertEquals(16, ErrorCode.values().length);
        assertThat(ErrorCode.values()).hasSize(16);
    }

    @ParameterizedTest 
    @DisplayName("测试错误码范围")
    @EnumSource(value = ErrorCode.class)
    void testErrorCodeScope(ErrorCode errorCode) {
        Set<Integer> allowCode = Set.of(400, 404, 409, 500, 503);
        assertTrue(allowCode.contains(errorCode.getHttpStatus()), () -> errorCode + " not found");
    }

    @ParameterizedTest 
    @DisplayName("测试错误码Code和名称是否匹配")
    @CsvSource({
        "STOCK_INSUFFICIENT,409", 
        "PRODUCT_NOT_FOUND,404",
        "VALIDATION_FAILED,400",
        "STOCK_SERVICE_UNAVAILABLE,503",
        "INTERNAL_ERROR,500",
    })
    void testErrorCodeMatchSpeci(String name, int expectCode) {
        ErrorCode code = ErrorCode.valueOf(name);
        assertEquals(expectCode, code.getHttpStatus(), () -> name + " httpstate is wrong");
    }

    @ParameterizedTest 
    @EnumSource(value = ErrorCode.class)
    void testErrorCodeDefaultMessageNotNull(ErrorCode errorCode) {
        assertThat(errorCode.getDefaultMessage()).isNotBlank();
    }

}
