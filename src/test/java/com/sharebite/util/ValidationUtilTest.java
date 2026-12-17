package com.sharebite.util;

import com.sharebite.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void validEmailPasses() {
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("donor1@sharebite.org"));
    }

    @Test
    void invalidEmailThrows() {
        assertThrows(InvalidInputException.class, () -> ValidationUtil.validateEmail("not-an-email"));
    }

    @Test
    void shortPasswordThrows() {
        assertThrows(InvalidInputException.class, () -> ValidationUtil.validatePassword("123"));
    }

    @Test
    void parsePositiveIntRejectsZeroAndOverflow() {
        assertThrows(InvalidInputException.class, () -> ValidationUtil.parsePositiveInt("0", "Servings", 5000));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.parsePositiveInt("6000", "Servings", 5000));
        assertThrows(InvalidInputException.class, () -> ValidationUtil.parsePositiveInt("abc", "Servings", 5000));
    }

    @Test
    void pastBestBeforeThrows() {
        LocalDateTime now = LocalDateTime.now();
        assertThrows(InvalidInputException.class,
                () -> ValidationUtil.validateBestBefore(now.minusHours(2), now.minusMinutes(1)));
    }
}
