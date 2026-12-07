package com.example.wechat

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MutableStateEqualityTest {
    @Test
    fun separateStatesRemainUnequalBeforeAndAfterValueChanges() {
        val a = mutableStateOf("Hello")
        val b = mutableStateOf("Hello")
        val alias = a

        assertFalse(a == b)
        assertFalse(a === b)
        assertTrue(a.value == b.value)
        assertTrue(a == alias)

        a.value = "World"

        assertFalse(a == b)
        assertFalse(a === b)
        assertFalse(a.value == b.value)
        assertTrue(a == alias)
        assertEquals("World", alias.value)
    }

    @Test
    fun androidMutableStateInheritsObjectEquals() {
        val state = mutableStateOf("Hello")

        assertEquals(
            Any::class.java,
            state.javaClass.getMethod("equals", Any::class.java).declaringClass,
        )
    }

    @Test
    fun mutationPolicyControlsAssignmentOfEqualValues() {
        val original = TextValue("Hello")
        val equalReplacement = TextValue("Hello")
        assertNotSame(original, equalReplacement)
        assertEquals(original, equalReplacement)

        val defaultPolicyState = mutableStateOf(original)
        val referentialPolicyState = mutableStateOf(original, referentialEqualityPolicy())

        defaultPolicyState.value = equalReplacement
        referentialPolicyState.value = equalReplacement

        assertSame(original, defaultPolicyState.value)
        assertSame(equalReplacement, referentialPolicyState.value)
    }

    private data class TextValue(val text: String)
}
