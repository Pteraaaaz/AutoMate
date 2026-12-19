package com.example.automate.auth

import org.junit.Assert.*
import org.junit.Test

class AuthValidationTest {
    @Test fun indonesianNumbersNormalizeAndInvalidNumbersAreRejected() {
        listOf("081234567890", "81234567890", "+62 812-3456-7890", "6281234567890")
            .forEach { assertEquals("+6281234567890", AuthValidation.phone(it)) }
        listOf("", "123456", "8123", "812345678901234", "+1 81234567890", "812abc34567890", "++6281234567890")
            .forEach { assertNull(AuthValidation.phone(it)) }
    }
    @Test fun emailPasswordAndMask() {
        assertTrue(AuthValidation.email("nama@example.com"))
        assertFalse(AuthValidation.email("nama@"))
        assertFalse(AuthValidation.email("a b@example.com"))
        assertFalse(AuthValidation.password("1234567"))
        assertTrue(AuthValidation.password("12345678"))
        assertEquals(4, AuthValidation.strength("MobilAman123!"))
        assertFalse(AuthValidation.mask("+6281234567890").contains("8123456"))
    }
    @Test fun otpReportsIncompleteWrongExpiredAndValidCodes() {
        assertTrue(DemoOtp.error("123", 5000, 1000)!!.contains("lengkap"))
        assertTrue(DemoOtp.error("111111", 5000, 1000)!!.contains("salah"))
        assertTrue(DemoOtp.error("123456", 5000, 5000)!!.contains("kedaluwarsa"))
        assertNull(DemoOtp.error("123456", 5000, 4999))
    }
}
