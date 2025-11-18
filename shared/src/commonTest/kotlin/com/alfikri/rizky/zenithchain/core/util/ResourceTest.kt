package com.alfikri.rizky.zenithchain.core.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for Resource sealed class
 */
class ResourceTest {

    @Test
    fun `Success holds data correctly`() {
        // When
        val resource = Resource.Success("test data")

        // Then
        assertIs<Resource.Success<String>>(resource)
        assertEquals("test data", resource.data)
    }

    @Test
    fun `Success can hold different data types`() {
        // Given/When
        val stringResource = Resource.Success("string")
        val intResource = Resource.Success(42)
        val listResource = Resource.Success(listOf(1, 2, 3))

        // Then
        assertEquals("string", stringResource.data)
        assertEquals(42, intResource.data)
        assertEquals(listOf(1, 2, 3), listResource.data)
    }

    @Test
    fun `Error holds message and throwable`() {
        // Given
        val exception = RuntimeException("test exception")

        // When
        val resource = Resource.Error("error message", exception)

        // Then
        assertIs<Resource.Error>(resource)
        assertEquals("error message", resource.message)
        assertEquals(exception, resource.throwable)
    }

    @Test
    fun `Error can be created without throwable`() {
        // When
        val resource = Resource.Error("error message")

        // Then
        assertIs<Resource.Error>(resource)
        assertEquals("error message", resource.message)
        assertNull(resource.throwable)
    }

    @Test
    fun `Loading is a singleton object`() {
        // When
        val resource1 = Resource.Loading
        val resource2 = Resource.Loading

        // Then
        assertIs<Resource.Loading>(resource1)
        assertTrue(resource1 === resource2) // Same instance
    }

    @Test
    fun `Success with null data works correctly`() {
        // When
        val resource = Resource.Success<String?>(null)

        // Then
        assertIs<Resource.Success<String?>>(resource)
        assertNull(resource.data)
    }

    @Test
    fun `Success with empty list works correctly`() {
        // When
        val resource = Resource.Success(emptyList<String>())

        // Then
        assertIs<Resource.Success<List<String>>>(resource)
        assertTrue(resource.data.isEmpty())
    }

    @Test
    fun `Error with empty message works correctly`() {
        // When
        val resource = Resource.Error("")

        // Then
        assertIs<Resource.Error>(resource)
        assertEquals("", resource.message)
    }

    @Test
    fun `Resource can be used in when expression`() {
        // Given
        val successResource: Resource<String> = Resource.Success("data")
        val errorResource: Resource<String> = Resource.Error("error")
        val loadingResource: Resource<String> = Resource.Loading

        // When/Then
        val successResult = when (successResource) {
            is Resource.Success -> "success"
            is Resource.Error -> "error"
            is Resource.Loading -> "loading"
        }
        assertEquals("success", successResult)

        val errorResult = when (errorResource) {
            is Resource.Success -> "success"
            is Resource.Error -> "error"
            is Resource.Loading -> "loading"
        }
        assertEquals("error", errorResult)

        val loadingResult = when (loadingResource) {
            is Resource.Success -> "success"
            is Resource.Error -> "error"
            is Resource.Loading -> "loading"
        }
        assertEquals("loading", loadingResult)
    }

    @Test
    fun `Resource Success can hold complex data structures`() {
        // Given
        data class ComplexData(
            val id: Int,
            val name: String,
            val items: List<String>
        )

        val data = ComplexData(
            id = 1,
            name = "test",
            items = listOf("item1", "item2")
        )

        // When
        val resource = Resource.Success(data)

        // Then
        assertIs<Resource.Success<ComplexData>>(resource)
        assertEquals(1, resource.data.id)
        assertEquals("test", resource.data.name)
        assertEquals(2, resource.data.items.size)
    }

    @Test
    fun `Resource Error can hold nested exceptions`() {
        // Given
        val rootCause = IllegalArgumentException("root cause")
        val wrappedException = RuntimeException("wrapped", rootCause)

        // When
        val resource = Resource.Error("error occurred", wrappedException)

        // Then
        assertIs<Resource.Error>(resource)
        assertEquals("error occurred", resource.message)
        assertEquals(wrappedException, resource.throwable)
        assertEquals(rootCause, resource.throwable?.cause)
    }
}
