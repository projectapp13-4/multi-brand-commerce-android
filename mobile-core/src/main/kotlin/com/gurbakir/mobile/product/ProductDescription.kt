package com.gurbakir.mobile.product

import androidx.core.text.parseAsHtml
import com.gurbakir.storefront.StorefrontProductDetail

/** Native text only: retain provider block boundaries without executing HTML, loading images or opening links. */
internal fun StorefrontProductDetail.displayDescription(): String {
    val source = descriptionHtml?.takeIf { it.length <= MAX_DESCRIPTION_HTML_LENGTH } ?: return description
    val structured = source.parseAsHtml { _, tag, output, _ ->
        // Older framework parsers delegate unrecognized list items to the tag handler.
        if (tag.equals("li", ignoreCase = true) && output.isNotEmpty() && output.last() != '\n') {
            output.append('\n')
        }
    }.toString().trim()
    // Use structure only when it describes exactly the same content as the authoritative plain field.
    // Unsupported markup, omitted content or an over-length plain field falls back without guessing.
    return structured.takeIf {
        it.length <= MAX_DESCRIPTION_TEXT_LENGTH && it.contentIdentity() == description.contentIdentity()
    } ?: description
}

private fun String.contentIdentity(): String = filterNot { it.isWhitespace() || it == '\u00a0' }

private const val MAX_DESCRIPTION_HTML_LENGTH = 48_000
private const val MAX_DESCRIPTION_TEXT_LENGTH = 12_000
