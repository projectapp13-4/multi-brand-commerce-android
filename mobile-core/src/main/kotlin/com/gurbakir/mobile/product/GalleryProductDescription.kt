package com.gurbakir.mobile.product

import android.graphics.Typeface
import android.text.Spanned
import android.text.style.StyleSpan
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.core.text.parseAsHtml
import com.gurbakir.storefront.StorefrontProductDetail

/** The provider's plain text remains authoritative. Only matching text may borrow its authored emphasis and breaks. */
internal fun StorefrontProductDetail.formattedDescription(): AnnotatedString {
    val source = descriptionHtml?.takeIf { it.length <= MAX_DESCRIPTION_HTML_LENGTH }
        ?: return AnnotatedString(description)
    val parsed = source.parseAsHtml { _, tag, text, _ ->
        if (tag.equals("li", ignoreCase = true) && text.isNotEmpty() && text.last() != '\n') text.append('\n')
    }
    val text = parsed.toString().trim()
    return if (text.length <= MAX_DESCRIPTION_TEXT_LENGTH && text.contentIdentity() == description.contentIdentity()) {
        parsed.withMerchantEmphasis(text)
    } else {
        AnnotatedString(description)
    }
}

private fun Spanned.withMerchantEmphasis(text: String): AnnotatedString {
    val start = indexOf(text)
    val emphasis = getSpans(0, length, StyleSpan::class.java)
    return buildAnnotatedString {
        append(text)
        emphasis.forEach { span ->
            val from = (getSpanStart(span) - start).coerceIn(0, text.length)
            val to = (getSpanEnd(span) - start).coerceIn(from, text.length)
            if (from < to) addStyle(span.nativeEmphasis(), from, to)
        }
    }
}

private fun StyleSpan.nativeEmphasis(): SpanStyle = SpanStyle(
    fontWeight = FontWeight.Bold.takeIf { style and Typeface.BOLD != 0 },
    fontStyle = FontStyle.Italic.takeIf { style and Typeface.ITALIC != 0 }
)

private fun String.contentIdentity(): String = filterNot { it.isWhitespace() || it == '\u00a0' }

private const val MAX_DESCRIPTION_HTML_LENGTH = 48_000
private const val MAX_DESCRIPTION_TEXT_LENGTH = 12_000
