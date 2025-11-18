package com.alfikri.rizky.zenithchain.features.exchangerate.data

import com.alfikri.rizky.zenithchain.features.exchangerate.data.remote.dto.toDomain
import com.alfikri.rizky.zenithchain.util.TestData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Unit tests for ExchangeRateDto extension functions
 */
class ExchangeRateDtoTest {

    @Test
    fun `RateInfoDto toDomain converts DTO to domain model correctly`() {
        // Given
        val dto = TestData.createRateInfoDto(
            name = "Ethereum",
            unit = "ETH",
            value = 0.05,
            type = "crypto"
        )
        val currencyId = "ethereum"

        // When
        val domain = dto.toDomain(currencyId)

        // Then
        assertEquals("ethereum", domain.currencyId)
        assertEquals("Ethereum", domain.name)
        assertEquals("ETH", domain.unit)
        assertEquals(0.05, domain.value)
        assertEquals("crypto", domain.type)
    }

    @Test
    fun `ExchangeRatesResponseDto toDomain filters crypto only`() {
        // Given
        val responseDto = TestData.createExchangeRatesResponseDto(
            rates = mapOf(
                "eth" to TestData.createRateInfoDto(
                    name = "Ethereum",
                    unit = "ETH",
                    value = 0.05,
                    type = "crypto"
                ),
                "ltc" to TestData.createRateInfoDto(
                    name = "Litecoin",
                    unit = "LTC",
                    value = 0.002,
                    type = "crypto"
                ),
                "usd" to TestData.createRateInfoDto(
                    name = "US Dollar",
                    unit = "$",
                    value = 50000.0,
                    type = "fiat"
                ),
                "eur" to TestData.createRateInfoDto(
                    name = "Euro",
                    unit = "€",
                    value = 45000.0,
                    type = "fiat"
                )
            )
        )

        // When
        val domainList = responseDto.toDomain()

        // Then
        assertEquals(2, domainList.size) // Only 2 crypto currencies
        assertTrue(domainList.all { it.type == "crypto" })
        assertTrue(domainList.any { it.currencyId == "eth" })
        assertTrue(domainList.any { it.currencyId == "ltc" })
    }

    @Test
    fun `ExchangeRatesResponseDto toDomain returns empty list when no crypto`() {
        // Given
        val responseDto = TestData.createExchangeRatesResponseDto(
            rates = mapOf(
                "usd" to TestData.createRateInfoDto(
                    name = "US Dollar",
                    unit = "$",
                    value = 50000.0,
                    type = "fiat"
                ),
                "eur" to TestData.createRateInfoDto(
                    name = "Euro",
                    unit = "€",
                    value = 45000.0,
                    type = "fiat"
                )
            )
        )

        // When
        val domainList = responseDto.toDomain()

        // Then
        assertTrue(domainList.isEmpty())
    }

    @Test
    fun `ExchangeRatesResponseDto toDomain returns all crypto currencies`() {
        // Given
        val responseDto = TestData.createExchangeRatesResponseDto(
            rates = mapOf(
                "eth" to TestData.createRateInfoDto(
                    name = "Ethereum",
                    unit = "ETH",
                    value = 0.05,
                    type = "crypto"
                ),
                "ltc" to TestData.createRateInfoDto(
                    name = "Litecoin",
                    unit = "LTC",
                    value = 0.002,
                    type = "crypto"
                ),
                "ada" to TestData.createRateInfoDto(
                    name = "Cardano",
                    unit = "ADA",
                    value = 0.00003,
                    type = "crypto"
                )
            )
        )

        // When
        val domainList = responseDto.toDomain()

        // Then
        assertEquals(3, domainList.size)
        assertTrue(domainList.all { it.type == "crypto" })
    }

    @Test
    fun `ExchangeRatesResponseDto toDomain maps currency IDs correctly`() {
        // Given
        val responseDto = TestData.createExchangeRatesResponseDto(
            rates = mapOf(
                "eth" to TestData.createRateInfoDto(
                    name = "Ethereum",
                    unit = "ETH",
                    value = 0.05,
                    type = "crypto"
                )
            )
        )

        // When
        val domainList = responseDto.toDomain()

        // Then
        assertEquals(1, domainList.size)
        assertEquals("eth", domainList[0].currencyId)
        assertEquals("Ethereum", domainList[0].name)
    }
}
