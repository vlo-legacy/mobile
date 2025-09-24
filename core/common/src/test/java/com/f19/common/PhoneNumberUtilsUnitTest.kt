package com.f19.common

import com.f19.common.utils.PhoneUtil
import org.junit.Test
import org.junit.Assert.*

class PhoneNumberUtilsUnitTest {

    @Test
    fun testFormatPhoneToE164_validVietnameseNumber() {
        val result = PhoneUtil.formatPhoneToE164("0901234567", "VN")
        assertEquals("+84901234567", result)
    }

    @Test
    fun testFormatPhoneToE164_validUSNumber() {
        val result = PhoneUtil.formatPhoneToE164("2025551234", "US")
        assertEquals("+12025551234", result)
    }

    @Test
    fun testFormatPhoneToE164_validNumberWithCountryCode() {
        val result = PhoneUtil.formatPhoneToE164("+84901234567", "VN")
        assertEquals("+84901234567", result)
    }

    @Test
    fun testFormatPhoneToE164_invalidNumber() {
        val result = PhoneUtil.formatPhoneToE164("123", "VN")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToE164_emptyString() {
        val result = PhoneUtil.formatPhoneToE164("", "VN")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToE164_nullRegionCode() {
        val result = PhoneUtil.formatPhoneToE164("0901234567", "")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToE164_invalidRegionCode() {
        val result = PhoneUtil.formatPhoneToE164("0901234567", "XX")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToE164_numberParseException() {
        val result = PhoneUtil.formatPhoneToE164("abc123", "VN")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToE164_validNumberWithCountryCodeAndBlankRegion() {
        val result = PhoneUtil.formatPhoneToE164("+84901234567", "")
        assertEquals("+84901234567", result)
    }

    @Test
    fun testFormatPhoneToE164_validNumberWithCountryCodeAndInvalidRegion() {
        val result = PhoneUtil.formatPhoneToE164("+84901234567", "XX")
        assertEquals("+84901234567", result)
    }

    @Test
    fun testFormatPhoneToE164_validNumberWithCountryCodeAndDifferentRegion() {
        val result = PhoneUtil.formatPhoneToE164("+84901234567", "US")
        assertEquals("+84901234567", result)
    }

    @Test
    fun testFormatPhoneToE164_validUSNumberWithVNRegion() {
        val result = PhoneUtil.formatPhoneToE164("+12025551234", "VN")
        assertEquals("+12025551234", result)
    }

    @Test
    fun testFormatPhoneToLocal_validVietnameseNumber() {
        val result = PhoneUtil.formatPhoneToLocal("0901234567", "VN")
        assertEquals("0901 234 567", result)
    }

    @Test
    fun testFormatPhoneToLocal_validUSNumber() {
        val result = PhoneUtil.formatPhoneToLocal("2025551234", "US")
        assertEquals("(202) 555-1234", result)
    }

    @Test
    fun testFormatPhoneToLocal_validNumberWithCountryCode() {
        val result = PhoneUtil.formatPhoneToLocal("+84901234567", "VN")
        assertEquals("0901 234 567", result)
    }

    @Test
    fun testFormatPhoneToLocal_invalidNumber() {
        val result = PhoneUtil.formatPhoneToLocal("123", "VN")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToLocal_emptyString() {
        val result = PhoneUtil.formatPhoneToLocal("", "VN")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToLocal_nullRegionCode() {
        val result = PhoneUtil.formatPhoneToLocal("0901234567", "")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToLocal_invalidRegionCode() {
        val result = PhoneUtil.formatPhoneToLocal("0901234567", "XX")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToLocal_numberParseException() {
        val result = PhoneUtil.formatPhoneToLocal("abc123", "VN")
        assertNull(result)
    }

    @Test
    fun testFormatPhoneToLocal_validNumberWithCountryCodeAndBlankRegion() {
        val result = PhoneUtil.formatPhoneToLocal("+84901234567", "")
        assertEquals("0901 234 567", result)
    }

    @Test
    fun testFormatPhoneToLocal_validNumberWithCountryCodeAndInvalidRegion() {
        val result = PhoneUtil.formatPhoneToLocal("+84901234567", "XX")
        assertEquals("0901 234 567", result)
    }

    @Test
    fun testFormatPhoneToLocal_validNumberWithCountryCodeAndDifferentRegion() {
        val result = PhoneUtil.formatPhoneToLocal("+84901234567", "US")
        assertEquals("0901 234 567", result)
    }

    @Test
    fun testFormatPhoneToLocal_validUSNumberWithVNRegion() {
        val result = PhoneUtil.formatPhoneToLocal("+12025551234", "VN")
        assertEquals("(202) 555-1234", result)
    }

    @Test
    fun testGetCountryNameFromPhone_validVietnameseNumber() {
        val result = PhoneUtil.getCountryNameFromPhone("+84901234567")
        assertEquals("Vietnam", result)
    }

    @Test
    fun testGetCountryNameFromPhone_validUSNumber() {
        val result = PhoneUtil.getCountryNameFromPhone("+12025551234")
        assertEquals("United States", result)
    }

    @Test
    fun testGetCountryNameFromPhone_validNumberWithDefaultRegion() {
        val result = PhoneUtil.getCountryNameFromPhone("0901234567", "VN")
        assertEquals("Vietnam", result)
    }

    @Test
    fun testGetCountryNameFromPhone_invalidNumber() {
        val result = PhoneUtil.getCountryNameFromPhone("123")
        assertNull(result)
    }

    @Test
    fun testGetCountryNameFromPhone_emptyString() {
        val result = PhoneUtil.getCountryNameFromPhone("")
        assertNull(result)
    }

    @Test
    fun testGetCountryNameFromPhone_numberParseException() {
        val result = PhoneUtil.getCountryNameFromPhone("abc123")
        assertNull(result)
    }

    @Test
    fun testGetCountryNameFromPhone_validNumberDifferentDefaultRegion() {
        val result = PhoneUtil.getCountryNameFromPhone("2025551234", "US")
        assertEquals("United States", result)
    }

    @Test
    fun testCheckPhoneValid_validVietnameseNumber() {
        val result = PhoneUtil.checkPhoneValid("0901234567", "VN")
        assertTrue(result)
    }

    @Test
    fun testCheckPhoneValid_validUSNumber() {
        val result = PhoneUtil.checkPhoneValid("2025551234", "US")
        assertTrue(result)
    }

    @Test
    fun testCheckPhoneValid_validNumberWithCountryCode() {
        val result = PhoneUtil.checkPhoneValid("+84901234567", "VN")
        assertTrue(result)
    }

    @Test
    fun testCheckPhoneValid_invalidNumber() {
        val result = PhoneUtil.checkPhoneValid("123", "VN")
        assertFalse(result)
    }

    @Test
    fun testCheckPhoneValid_emptyString() {
        val result = PhoneUtil.checkPhoneValid("", "VN")
        assertFalse(result)
    }

    @Test
    fun testCheckPhoneValid_invalidRegionCode() {
        val result = PhoneUtil.checkPhoneValid("0901234567", "XX")
        assertFalse(result)
    }

    @Test
    fun testCheckPhoneValid_numberParseException() {
        val result = PhoneUtil.checkPhoneValid("abc123", "VN")
        assertFalse(result)
    }

    @Test
    fun testCheckPhoneValid_nullRegionCode() {
        val result = PhoneUtil.checkPhoneValid("0901234567", "")
        assertFalse(result)
    }

    @Test
    fun testCheckPhoneValid_validNumberWithCountryCodeAndBlankRegion() {
        val result = PhoneUtil.checkPhoneValid("+84901234567", "")
        assertTrue(result)
    }

    @Test
    fun testCheckPhoneValid_validNumberWithCountryCodeAndInvalidRegion() {
        val result = PhoneUtil.checkPhoneValid("+84901234567", "XX")
        assertTrue(result)
    }

    @Test
    fun testCheckPhoneValid_validNumberWithCountryCodeAndDifferentRegion() {
        val result = PhoneUtil.checkPhoneValid("+84901234567", "US")
        assertTrue(result)
    }

    @Test
    fun testCheckPhoneValid_validUSNumberWithVNRegion() {
        val result = PhoneUtil.checkPhoneValid("+12025551234", "VN")
        assertTrue(result)
    }

    @Test
    fun testGetCountryNameFromPhone_validNumberWithBlankDefaultRegion() {
        val result = PhoneUtil.getCountryNameFromPhone("+84901234567", "")
        assertEquals("Vietnam", result)
    }

    @Test
    fun testGetCountryNameFromPhone_validNumberWithInvalidDefaultRegion() {
        val result = PhoneUtil.getCountryNameFromPhone("+84901234567", "XX")
        assertEquals("Vietnam", result)
    }

    @Test
    fun testGetCountryNameFromPhone_localNumberWithInvalidDefaultRegion() {
        val result = PhoneUtil.getCountryNameFromPhone("0901234567", "XX")
        assertNull(result)
    }
}