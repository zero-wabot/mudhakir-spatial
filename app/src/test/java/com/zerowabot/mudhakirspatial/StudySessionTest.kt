package com.zerowabot.mudhakirspatial

import com.zerowabot.mudhakirspatial.model.Decks
import com.zerowabot.mudhakirspatial.model.StudySession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudySessionTest {

    private val lesson = Decks.byId("cell")!!

    @Test
    fun deck_has_cards() {
        assertTrue(Decks.lessons.isNotEmpty())
        assertTrue(lesson.cards.size >= 6)
    }

    @Test
    fun reveal_marks_answer_visible() {
        val s = StudySession.forLesson(lesson)
        assertFalse(s.revealed)
        assertTrue(s.reveal().revealed)
    }

    @Test
    fun mark_known_advances_and_records_card() {
        val s = StudySession.forLesson(lesson).reveal().markKnown()
        assertEquals(1, s.index)
        assertTrue(s.known.contains(0))
        assertFalse(s.revealed)
    }

    @Test
    fun mark_again_advances_without_recording() {
        val s = StudySession.forLesson(lesson).reveal().markAgain()
        assertEquals(1, s.index)
        assertTrue(s.known.isEmpty())
    }

    @Test
    fun progress_and_finish() {
        var s = StudySession.forLesson(lesson)
        repeat(lesson.cards.size) { s = s.reveal().markKnown() }
        assertTrue(s.finished)
        assertEquals(1f, s.progress, 0.0001f)
        assertEquals(lesson.cards.size, s.known.size)
    }

    @Test
    fun restart_keeps_known_cards() {
        val s = StudySession.forLesson(lesson).reveal().markKnown().restart()
        assertEquals(0, s.index)
        assertFalse(s.finished)
        assertTrue(s.known.contains(0))
    }

    @Test
    fun known_indices_outside_deck_are_dropped() {
        val s = StudySession.forLesson(lesson, known = setOf(0, 99))
        assertEquals(setOf(0), s.known)
    }

    @Test
    fun cannot_advance_past_end() {
        var s = StudySession.forLesson(lesson)
        repeat(lesson.cards.size + 3) { s = s.reveal().markKnown() }
        assertEquals(lesson.cards.size, s.index)
        assertTrue(s.finished)
    }
}
