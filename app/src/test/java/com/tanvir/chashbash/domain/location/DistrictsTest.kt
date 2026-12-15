package com.tanvir.chashbash.domain.location

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DistrictsTest {
    @Test fun allSixtyFourDistrictsWithUniqueIds() {
        assertEquals(64, Districts.all.size)
        assertEquals(64, Districts.all.map { it.id }.toSet().size)
    }

    @Test fun nearestToDhakaCityIsDhaka() {
        assertEquals("dhaka", Districts.nearest(23.78, 90.40)?.id)
    }

    @Test fun nearestToSylhetCityIsSylhet() {
        assertEquals("sylhet", Districts.nearest(24.89, 91.88)?.id)
    }

    @Test fun outsideBangladeshIsNull() {
        assertNull(Districts.nearest(51.50, -0.12))
    }

    @Test fun searchMatchesBanglaAndEnglish() {
        assertTrue(Districts.search("কুমিল্লা").any { it.id == "cumilla" })
        assertTrue(Districts.search("cumil").any { it.id == "cumilla" })
        assertEquals(64, Districts.search("").size)
    }
}
