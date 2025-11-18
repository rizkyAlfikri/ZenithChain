package com.alfikri.rizky.zenithchain.features.exchangerate.domain

import com.alfikri.rizky.zenithchain.core.util.Resource
import com.alfikri.rizky.zenithchain.features.exchangerate.data.FakeExchangeRateRepository
import com.alfikri.rizky.zenithchain.features.exchangerate.domain.usecase.GetExchangeRatesUseCase
import com.alfikri.rizky.zenithchain.util.TestData
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Unit tests for GetExchangeRatesUseCase
 */
class GetExchangeRatesUseCaseTest {

    private lateinit var useCase: GetExchangeRatesUseCase
    private lateinit var fakeRepository: FakeExchangeRateRepository

    @BeforeTest
    fun setup() {
        fakeRepository = FakeExchangeRateRepository()
        useCase = GetExchangeRatesUseCase(fakeRepository)
    }

    @Test
    fun `invoke calls repository with correct parameters`() = runTest {
        // Given
        val rates = TestData.createExchangeRateList()
        fakeRepository.responseData = rates

        // When
        val flow = useCase.invoke(forceRefresh = false)
        flow.collect { /* Collect to trigger call */ }

        // Then
        assertEquals(1, fakeRepository.callCount)
        assertEquals(false, fakeRepository.lastForceRefresh)
    }

    @Test
    fun `invoke uses default parameter correctly`() = runTest {
        // Given
        fakeRepository.responseData = emptyList()

        // When
        val flow = useCase.invoke()
        flow.collect { /* Collect to trigger call */ }

        // Then
        assertEquals(false, fakeRepository.lastForceRefresh)
    }

    @Test
    fun `invoke returns success when repository returns success`() = runTest {
        // Given
        val rates = TestData.createExchangeRateList()
        fakeRepository.responseData = rates

        // When
        val flow = useCase.invoke()

        // Then
        val results = mutableListOf<Resource<List<*>>>()
        flow.collect { results.add(it) }

        assertTrue(results.first() is Resource.Loading)
        val successResult = results.last()
        assertIs<Resource.Success<List<*>>>(successResult)
        assertEquals(3, successResult.data.size)
    }

    @Test
    fun `invoke returns error when repository returns error`() = runTest {
        // Given
        fakeRepository.shouldReturnError = true

        // When
        val flow = useCase.invoke()

        // Then
        val results = mutableListOf<Resource<List<*>>>()
        flow.collect { results.add(it) }

        val errorResult = results.last()
        assertIs<Resource.Error>(errorResult)
    }

    @Test
    fun `invoke with forceRefresh true passes parameter to repository`() = runTest {
        // Given
        fakeRepository.responseData = emptyList()

        // When
        val flow = useCase.invoke(forceRefresh = true)
        flow.collect { /* Collect to trigger call */ }

        // Then
        assertEquals(true, fakeRepository.lastForceRefresh)
    }

    @Test
    fun `invoke with forceRefresh false passes parameter to repository`() = runTest {
        // Given
        fakeRepository.responseData = emptyList()

        // When
        val flow = useCase.invoke(forceRefresh = false)
        flow.collect { /* Collect to trigger call */ }

        // Then
        assertEquals(false, fakeRepository.lastForceRefresh)
    }

    @Test
    fun `invoke returns all exchange rates from repository`() = runTest {
        // Given
        val rates = listOf(
            TestData.createExchangeRate(currencyId = "eth", name = "Ethereum", value = 0.05),
            TestData.createExchangeRate(currencyId = "ltc", name = "Litecoin", value = 0.002),
            TestData.createExchangeRate(currencyId = "ada", name = "Cardano", value = 0.00003)
        )
        fakeRepository.responseData = rates

        // When
        val flow = useCase.invoke()

        val results = mutableListOf<Resource<List<*>>>()
        flow.collect { results.add(it) }

        // Then
        val successResult = results.last()
        assertIs<Resource.Success<List<*>>>(successResult)
        assertEquals(3, successResult.data.size)
    }
}
