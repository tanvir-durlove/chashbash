package com.tanvir.chashbash.domain.planning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DataProvenanceTest {

    @Test
    fun `seed data is not stale within six months`() {
        assertFalse(DataProvenance.RESEARCH_SEED.isStale(LocalDate.of(2027, 5, 1)))
    }

    @Test
    fun `seed data is stale after six months`() {
        assertTrue(DataProvenance.RESEARCH_SEED.isStale(LocalDate.of(2027, 7, 1)))
    }

    @Test
    fun `crop provenance carries crop confidence`() {
        val potato = CropCatalog.crops.first { it.id == "potato" }
        assertEquals(Confidence.LOW, potato.provenance.confidence)
        assertEquals(DataSource.RESEARCH, potato.provenance.source)
    }

    @Test
    fun `research data never shows selected district as data area`() {
        assertNull(DataProvenance.RESEARCH_SEED.displayAreaName("ঢাকা"))
    }

    @Test
    fun `user provided data shows selected district`() {
        val user = DataProvenance.RESEARCH_SEED.copy(
            source = DataSource.USER_PROVIDED,
            area = DataArea.USER_AREA,
        )
        assertEquals("ঢাকা", user.displayAreaName("ঢাকা"))
        assertNull(user.displayAreaName(null))
        assertNull(user.displayAreaName(" "))
    }

    @Test
    fun `cattle assumptions carry provenance`() {
        val p = CattleAssumptions.PRELIMINARY.provenance
        assertEquals(Confidence.MEDIUM, p.confidence)
        assertEquals(DataArea.ALL_BANGLADESH, p.area)
    }
}
