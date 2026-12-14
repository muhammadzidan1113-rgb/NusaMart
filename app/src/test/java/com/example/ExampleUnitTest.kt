package com.example

import com.example.model.calculateDistanceKm
import com.example.model.computeShippingFee
import com.example.model.formatRupiah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun distanceAndShippingCalculation_isAccurate() {
        val dist = calculateDistanceKm(-5.1432, 119.4085, -5.1515, 119.4368)
        assertTrue("Expected positive distance >= 1.0 km, got $dist", dist >= 1.0)

        val bikeFee = computeShippingFee(dist, "Bike")
        val carFee = computeShippingFee(dist, "Car")
        assertTrue("Bike fee should be >= 8000", bikeFee >= 8000L)
        assertTrue("Car fee should be >= Bike fee", carFee >= bikeFee)
    }

    @Test
    fun formatRupiah_formatsIndonesianCurrency() {
        assertEquals("Rp 153.000", formatRupiah(153000L))
    }
}
