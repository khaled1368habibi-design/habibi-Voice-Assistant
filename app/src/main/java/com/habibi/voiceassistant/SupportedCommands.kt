package com.habibi.voiceassistant

/**
 * Command support is intentionally conservative in this starter release.
 * It does not perform calls, send messages, or change protected settings silently.
 * Sensitive actions should always require an explicit confirmation from the owner.
 */
object SupportedCommands {
    val examples = listOf(
        "ایمو را باز کن",
        "واتساپ را باز کن",
        "تلگرام را باز کن",
        "تنظیمات را باز کن",
        "وای فای را باز کن",
        "مصرف اینترنت را نشان بده",
        "دوربین را باز کن",
        "با شماره ۰۷XXXXXXXX تماس بگیر"
    )
}
