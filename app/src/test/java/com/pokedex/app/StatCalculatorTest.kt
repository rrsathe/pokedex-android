package com.pokedex.app

import com.pokedex.app.domain.logic.StatCalculator
import com.pokedex.app.domain.model.StatValues
import org.junit.Assert.assertEquals
import org.junit.Test

class StatCalculatorTest {

    @Test
    fun `computes exact Lv100 Min Max and Total for Charmander 004`() {
        val charmander = StatValues(
            hp = 39,
            attack = 52,
            defense = 43,
            specialAttack = 60,
            specialDefense = 50,
            speed = 65
        )

        assertEquals(309, StatCalculator.statTotal(charmander))
        assertEquals(188 to 282, StatCalculator.calcLv100Hp(charmander.hp, 4))
        assertEquals(98 to 223, StatCalculator.calcLv100Stat(charmander.attack))
        assertEquals(81 to 203, StatCalculator.calcLv100Stat(charmander.defense))
        assertEquals(112 to 240, StatCalculator.calcLv100Stat(charmander.specialAttack))
        assertEquals(94 to 218, StatCalculator.calcLv100Stat(charmander.specialDefense))
        assertEquals(121 to 251, StatCalculator.calcLv100Stat(charmander.speed))
    }

    @Test
    fun `special cases Shedinja 292 HP to 1 and 1`() {
        assertEquals(1 to 1, StatCalculator.calcLv100Hp(1, 292))
        assertEquals(1 to 1, StatCalculator.calcLv100Hp(1))
    }

    @Test
    fun `formats Bulbasaur 001 height weight and catch rate`() {
        assertEquals("0.7m (2'04\")", StatCalculator.formatHeight(0.7))
        assertEquals("6.9kg (15.2 lbs)", StatCalculator.formatWeight(6.9))
        assertEquals("5.9%", StatCalculator.formatCatchRatePercent(45))
        assertEquals("0.0%", StatCalculator.formatCatchRatePercent(0))
        assertEquals("45 (5.9% with PokéBall, full HP)", StatCalculator.formatCatchRateDisplay(45))
    }

    @Test
    fun `formats National Pokedex IDs`() {
        assertEquals("#001", StatCalculator.formatDexNumber(1))
        assertEquals("#055", StatCalculator.formatDexNumber(55))
        assertEquals("#1025", StatCalculator.formatDexNumber(1025))
    }
}
