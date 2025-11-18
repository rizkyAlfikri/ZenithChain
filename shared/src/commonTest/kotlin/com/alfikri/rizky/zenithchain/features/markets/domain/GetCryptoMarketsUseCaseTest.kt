package com.alfikri.rizky.zenithchain.features.markets.domain

import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.features.markets.data.FakeMarketsRepository
import com.alfikri.rizky.zenithchain.features.markets.domain.usecase.GetCryptoMarketsUseCase
import com.alfikri.rizky.zenithchain.util.TestData
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Unit tests for GetCryptoMarketsUseCase
 */
class GetCryptoMarketsUseCaseTest {

    private lateinit var useCase: GetCryptoMarketsUseCase
    private lateinit var fakeRepository: FakeMarketsRepository

    @BeforeTest
    fun setup() {
        fakeRepository = FakeMarketsRepository()
        useCase = GetCryptoMarketsUseCase(fakeRepository)
    }

    @Test
    fun `invoke calls repository with correct parameters`() = runTest {
        // Given
        val markets = TestData.createCryptoMarketList().associateBy { it.symbol }
        fakeRepository.responseData = markets

        // When
        val flow = useCase.invoke(
            vsCurrency = "usd",
            order = "market_cap_desc",
            perPage = 100,
            page = 1,
            forceRefresh = false
        )

        flow.collect { /* Collect to trigger call */ }

        // Then
        assertEquals(1, fakeRepository.callCount)
        val params = fakeRepository.lastParameters
        assertEquals("usd", params?.vsCurrency)
        assertEquals("market_cap_desc", params?.order)
        assertEquals(100, params?.perPage)
        assertEquals(1, params?.page)
        assertEquals(false, params?.forceRefresh)
    }

    @Test
    fun `invoke uses default parameters correctly`() = runTest {
        // Given
        fakeRepository.responseData = emptyMap()

        // When
        val flow = useCase.invoke()
        flow.collect { /* Collect to trigger call */ }

        // Then
        val params = fakeRepository.lastParameters
        assertEquals("usd", params?.vsCurrency)
        assertEquals("market_cap_desc", params?.order)
        assertEquals(100, params?.perPage)
        assertEquals(1, params?.page)
        assertEquals(false, params?.forceRefresh)
    }

    @Test
    fun `invoke returns success when repository returns success`() = runTest {
        // Given
        val markets = TestData.createCryptoMarketList().associateBy { it.symbol }
        fakeRepository.responseData = markets

        // When
        val flow = useCase.invoke()

        // Then
        val results = mutableListOf<Resource<Map<String, *>>>()
        flow.collect { results.add(it) }

        assertTrue(results.first() is Resource.Loading)
        val successResult = results.last()
        assertIs<Resource.Success<Map<String, *>>>(successResult)
        assertEquals(3, successResult.data.size)
    }

    @Test
    fun `invoke returns error when repository returns error`() = runTest {
        // Given
        fakeRepository.shouldReturnError = true

        // When
        val flow = useCase.invoke()

        // Then
        val results = mutableListOf<Resource<Map<String, *>>>()
        flow.collect { results.add(it) }

        val errorResult = results.last()
        assertIs<Resource.Error>(errorResult)
    }

    @Test
    fun `invoke with forceRefresh true passes parameter to repository`() = runTest {
        // Given
        fakeRepository.responseData = emptyMap()

        // When
        val flow = useCase.invoke(forceRefresh = true)
        flow.collect { /* Collect to trigger call */ }

        // Then
        assertEquals(true, fakeRepository.lastParameters?.forceRefresh)
    }

    @Test
    fun `invoke with custom parameters passes them to repository`() = runTest {
        // Given
        fakeRepository.responseData = emptyMap()

        // When
        val flow = useCase.invoke(
            vsCurrency = "eur",
            order = "volume_desc",
            perPage = 50,
            page = 2,
            forceRefresh = true
        )
        flow.collect { /* Collect to trigger call */ }

        // Then
        val params = fakeRepository.lastParameters
        assertEquals("eur", params?.vsCurrency)
        assertEquals("volume_desc", params?.order)
        assertEquals(50, params?.perPage)
        assertEquals(2, params?.page)
        assertEquals(true, params?.forceRefresh)
    }
}
