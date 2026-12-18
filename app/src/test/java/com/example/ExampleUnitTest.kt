package com.example

import com.example.data.catalog.HardwareCatalog
import com.example.util.formatInr
import com.example.util.isValidEmail
import com.example.util.isValidOptionalGstin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun seededCartMatchesDesignTotal() {
        val total = HardwareCatalog.initialCartProductIds.sumOf { id ->
            requireNotNull(HardwareCatalog.getById(id)).priceInr
        }
        assertEquals(3, HardwareCatalog.initialCartProductIds.size)
        assertEquals(1409, total)
        assertEquals("₹1,409", formatInr(total))
    }

    @Test
    fun catalogContainsSixUniqueProducts() {
        assertEquals(6, HardwareCatalog.products.size)
        assertEquals(6, HardwareCatalog.products.map { it.id }.toSet().size)
        assertEquals(6, HardwareCatalog.products.map { it.sku }.toSet().size)
        assertEquals("₹2,360", formatInr(requireNotNull(HardwareCatalog.getById("arduino-uno-r4")).priceInr))
    }

    @Test
    fun gstinAndEmailValidation() {
        assertTrue(isValidOptionalGstin(""))
        assertTrue(isValidOptionalGstin("27AABCU9603R1ZM"))
        assertFalse(isValidOptionalGstin("27AAB"))
        assertTrue(isValidEmail("engineer@robocore.io"))
        assertFalse(isValidEmail("not-an-email"))
    }
}
