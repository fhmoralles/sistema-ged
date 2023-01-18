package br.com.thinkproject.sistemaged.usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import br.com.thinkproject.ged.infra.exceptions.BusinessException;
import br.com.thinkproject.ged.user.Password;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PasswordTest {

    @Test
    @DisplayName("Should be equal when the provided arguments are equal")
    void equals() {
        assertEquals(Password.of("1"), Password.of("1"));
        assertEquals(Password.of("123456"), Password.of("123456"));
        assertEquals(Password.of("abc"), Password.of("abc"));
        assertEquals(Password.of("ABC 123"), Password.of("ABC 123"));
    }

    @Test
    @DisplayName("Should not be equal when the provided arguments are not equal")
    void equalsWithDifferentArguments() {
        assertNotEquals(Password.of("1"), Password.of("12"));
        assertNotEquals(Password.of("123456"), Password.of("12345"));
        assertNotEquals(Password.of("abc"), Password.of("abc1"));
        assertNotEquals(Password.of("ABC 123"), Password.of("ABC123"));
    }

    @Test
    @DisplayName("Should throw an exception when the provided argument is equal or empty")
    void ofWithInvalidArguments() {
        assertThrows(BusinessException.class, () -> Password.of(null));
        assertThrows(BusinessException.class, () -> Password.of(""));
    }

    @Test
    @DisplayName("Hashed password should be different from the unhashed value")
    void hash() {
        assertNotEquals("1", Password.of("1").hash());
        assertNotEquals("123456", Password.of("123456").hash());
        assertNotEquals("abc", Password.of("abc").hash());
        assertNotEquals("ABC 123", Password.of("ABC 123").hash());
    }

    @Test
    @DisplayName("Should return 'true' for passwords that matches")
    void matchesWithSamePassword() {
        assertTrue(Password.matches(Password.of("1").hash(), "1"));
        assertTrue(Password.matches(Password.of("123456").hash(), "123456"));
        assertTrue(Password.matches(Password.of("abc").hash(), "abc"));
        assertTrue(Password.matches(Password.of("ABC 123").hash(), "ABC 123"));
    }

    @Test
    @DisplayName("Should return 'false' for passwords that don't match")
    void matchesWithDifferentPasswords() {
        assertFalse(Password.matches(Password.of("1").hash(), "12"));
        assertFalse(Password.matches(Password.of("123456").hash(), "12345"));
        assertFalse(Password.matches(Password.of("abc").hash(), "abc1"));
        assertFalse(Password.matches(Password.of("ABC 123").hash(), "ABC123"));
    }

}
