package com.dessalines.thumbkey.db

enum class ClipboardContentKind {
    TEXT,
    OTP,
    URL,
    EMAIL,
    SENSITIVE,
}

enum class ClipboardFilter {
    ALL,
    PINNED,
    SMART,
    SENSITIVE,
}

data class ClipboardClassification(
    val kind: ClipboardContentKind,
    val otpCode: String? = null,
    val host: String? = null,
)

private const val MAX_SCAN_LENGTH = 512
private const val MAX_OTP_LENGTH = 240
private const val FULL_SPAN_TEXT_THRESHOLD = 90

private val OTP_CODE_REGEX = Regex("(?<![0-9A-Za-z])(\\d{4,8})(?![0-9A-Za-z])")
private val OTP_KEYWORDS =
    listOf(
        "код",
        "code",
        "otp",
        "пароль",
        "подтвержд",
        "2fa",
        "sms",
        "вход",
        "verify",
        "verification",
        "passcode",
        "auth",
        "login",
        "token",
        "confirm",
    )

fun classifyClipboardItem(item: ClipboardItem): ClipboardClassification {
    if (item.isSensitive) {
        return ClipboardClassification(ClipboardContentKind.SENSITIVE)
    }
    val sample = item.text.take(MAX_SCAN_LENGTH).trim()
    if (sample.isEmpty()) {
        return ClipboardClassification(ClipboardContentKind.TEXT)
    }
    if (sample.length <= MAX_OTP_LENGTH) {
        val lower = sample.lowercase()
        if (OTP_KEYWORDS.any { lower.contains(it) }) {
            val code = OTP_CODE_REGEX.find(sample)?.groupValues?.getOrNull(1)
            if (code != null) {
                return ClipboardClassification(ClipboardContentKind.OTP, otpCode = code)
            }
        }
    }
    extractUrlHost(sample)?.let { host ->
        return ClipboardClassification(ClipboardContentKind.URL, host = host)
    }
    if (isPlainEmail(sample)) {
        return ClipboardClassification(ClipboardContentKind.EMAIL)
    }
    return ClipboardClassification(ClipboardContentKind.TEXT)
}

fun matchesClipboardFilter(
    item: ClipboardItem,
    classification: ClipboardClassification,
    filter: ClipboardFilter,
): Boolean =
    when (filter) {
        ClipboardFilter.ALL -> {
            true
        }

        ClipboardFilter.PINNED -> {
            item.isPinned
        }

        ClipboardFilter.SMART -> {
            classification.kind == ClipboardContentKind.OTP ||
                classification.kind == ClipboardContentKind.URL ||
                classification.kind == ClipboardContentKind.EMAIL
        }

        ClipboardFilter.SENSITIVE -> {
            item.isSensitive
        }
    }

fun isFullSpanClipboardCard(
    item: ClipboardItem,
    classification: ClipboardClassification,
): Boolean = classification.kind == ClipboardContentKind.OTP || item.text.length > FULL_SPAN_TEXT_THRESHOLD

private fun extractUrlHost(text: String): String? {
    if (text.any { it.isWhitespace() }) return null
    val lower = text.lowercase()
    val prefixLength =
        when {
            lower.startsWith("https://") -> 8
            lower.startsWith("http://") -> 7
            else -> return null
        }
    val rest = text.substring(prefixLength)
    val host = rest.substringBefore('/').substringBefore('?').substringBefore('#')
    if (host.isEmpty() || !host.contains('.')) return null
    return host
}

private fun isPlainEmail(text: String): Boolean {
    if (text.length > 254 || text.any { it.isWhitespace() }) return false
    val at = text.indexOf('@')
    if (at <= 0 || at != text.lastIndexOf('@')) return false
    val domain = text.substring(at + 1)
    val dot = domain.indexOf('.')
    return dot > 0 && dot < domain.length - 1 && !domain.startsWith('.') && !domain.endsWith('.')
}
