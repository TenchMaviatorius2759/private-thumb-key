package com.dessalines.thumbkey.db

import com.dessalines.thumbkey.utils.ClipboardPasteEcho
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardBehaviorTest {
    @Test
    fun pasteKeepsTheTimestampUnlessMoveToTopIsOn() {
        assertNull(timestampAfterPaste(moveToTop = false, now = 50L))
        assertEquals(50L, timestampAfterPaste(moveToTop = true, now = 50L))
    }

    @Test
    fun metadataLineDropsHiddenPartsAndTheSeparator() {
        assertNull(clipboardMetadataLine(null, null))
        assertNull(clipboardMetadataLine("", "  "))
        assertEquals("5 characters", clipboardMetadataLine(null, "5 characters"))
        assertEquals("2 min ago", clipboardMetadataLine("2 min ago", null))
        assertEquals("2 min ago · 5 characters", clipboardMetadataLine("2 min ago", "5 characters"))
    }

    @Test
    fun pasteLeavesEveryEntryWhereItIsWhenMoveToTopIsOff() {
        assertEquals(listOf(1, 2, 3, 4, 5), historyIds(pastedId = 5, moveToTop = false, now = 100L))
        assertEquals(listOf(1, 2, 3, 4, 5), historyIds(pastedId = 3, moveToTop = false, now = 100L))
    }

    @Test
    fun pasteBringsTheEntryForwardWithoutPassingPins() {
        assertEquals(listOf(1, 2, 5, 3, 4), historyIds(pastedId = 5, moveToTop = true, now = 100L))
        assertEquals(listOf(2, 1, 3, 4, 5), historyIds(pastedId = 2, moveToTop = true, now = 100L))
    }

    @Test
    fun aClipboardChangeOfThePastedTextIsNotANewCopy() {
        var time = 0L
        val echo = ClipboardPasteEcho(windowMillis = 1_000L) { time }
        echo.note("alpha")
        assertTrue(echo.consumeIfEcho("alpha"))
        assertFalse(echo.consumeIfEcho("alpha"))

        echo.note("alpha")
        assertFalse(echo.consumeIfEcho("beta"))
        assertTrue(echo.consumeIfEcho("alpha"))

        echo.note("alpha")
        time = 1_001L
        assertFalse(echo.consumeIfEcho("alpha"))
    }

    @Test
    fun classifierDetectsSensitiveOtpUrlEmailAndPlainText() {
        val sensitive = ClipboardItem(id = 1, text = "K9#mP2!vQ8", isSensitive = true)
        assertEquals(ClipboardContentKind.SENSITIVE, classifyClipboardItem(sensitive).kind)

        val otp = ClipboardItem(id = 2, text = "Ваш код подтверждения: 482910. Не сообщайте его.")
        val otpResult = classifyClipboardItem(otp)
        assertEquals(ClipboardContentKind.OTP, otpResult.kind)
        assertEquals("482910", otpResult.otpCode)
        assertTrue(isFullSpanClipboardCard(otp, otpResult))

        val url = ClipboardItem(id = 3, text = "https://github.com/TenchMaviatorius2759/private-thumb-key")
        val urlResult = classifyClipboardItem(url)
        assertEquals(ClipboardContentKind.URL, urlResult.kind)
        assertEquals("github.com", urlResult.host)

        val email = ClipboardItem(id = 4, text = "design-review@thumbkey.plus")
        assertEquals(ClipboardContentKind.EMAIL, classifyClipboardItem(email).kind)

        val yearOnly = ClipboardItem(id = 5, text = "Отчёт за 2026 год")
        assertEquals(ClipboardContentKind.TEXT, classifyClipboardItem(yearOnly).kind)
    }

    @Test
    fun filterMatchesCategoriesAccurately() {
        val pinned = ClipboardItem(id = 1, text = "hello", isPinned = true)
        val otp = ClipboardItem(id = 2, text = "Verification code 918273")
        val secret = ClipboardItem(id = 3, text = "secret", isSensitive = true)

        assertTrue(matchesClipboardFilter(pinned, classifyClipboardItem(pinned), ClipboardFilter.PINNED))
        assertFalse(matchesClipboardFilter(otp, classifyClipboardItem(otp), ClipboardFilter.PINNED))
        assertTrue(matchesClipboardFilter(otp, classifyClipboardItem(otp), ClipboardFilter.SMART))
        assertTrue(matchesClipboardFilter(secret, classifyClipboardItem(secret), ClipboardFilter.SENSITIVE))
        assertFalse(matchesClipboardFilter(pinned, classifyClipboardItem(pinned), ClipboardFilter.SENSITIVE))
    }

    private fun historyIds(
        pastedId: Int,
        moveToTop: Boolean,
        now: Long,
    ): List<Int> {
        val slots =
            listOf(
                Slot(1, timestamp = 50L, pinned = true),
                Slot(2, timestamp = 40L, pinned = true),
                Slot(3, timestamp = 30L, pinned = false),
                Slot(4, timestamp = 20L, pinned = false),
                Slot(5, timestamp = 10L, pinned = false),
            )
        val next =
            slots.map { slot ->
                if (slot.id != pastedId) {
                    slot
                } else {
                    timestampAfterPaste(moveToTop, now)?.let { slot.copy(timestamp = it) } ?: slot
                }
            }
        return next
            .sortedWith(compareByDescending<Slot> { it.pinned }.thenByDescending { it.timestamp })
            .map { it.id }
    }

    private data class Slot(
        val id: Int,
        val timestamp: Long,
        val pinned: Boolean,
    )
}
