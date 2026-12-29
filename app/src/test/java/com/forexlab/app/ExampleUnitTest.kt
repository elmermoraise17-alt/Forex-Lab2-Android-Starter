package com.forexlab.app

import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun appVersionStartsAtOne() {
        assertEquals("0.1.0", BuildConfig.VERSION_NAME)
    }
}
