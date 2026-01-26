package com.smart.common.approval_process.enums;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ApprovalConstantTest {

    @Test
    public void testRegexSpecialCharacterEcmNotAllow() {
        String expected = "[<>=#$%*'@!^]";
        String actual = ApprovalConstant.REGEX_SPECIAL_CHARACTER_ECM_NOT_ALLOW;
        assertEquals(expected, actual);
    }
}