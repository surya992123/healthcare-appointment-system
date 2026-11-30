
package com.healthcare;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.healthcare.util.ValidationUtil;
import com.healthcare.exception.InvalidInputException;

class ValidationUtilTest {

    @Test
    void validPhonePasses() {

        assertDoesNotThrow(() ->
                ValidationUtil.validatePhone("9876543210")
        );
    }

    @Test
    void shortPhoneFails() {

        assertThrows(
                InvalidInputException.class,
                () -> ValidationUtil.validatePhone("123")
        );
    }

    @Test
    void negativeAgeFails() {

        assertThrows(
                InvalidInputException.class,
                () -> ValidationUtil.validateAge(-1)
        );
    }
}

