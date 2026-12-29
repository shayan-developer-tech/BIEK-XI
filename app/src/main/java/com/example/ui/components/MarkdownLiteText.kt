package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FormulaMonoStyle

/**
 * Lightweight Compose renderer for AI tutor responses supporting headings, bold spans,
 * bullet lists, and inline/block code or formula highlights.
 */
@Composable
fun MarkdownLiteText(
    markdown: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val bodyColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val codeBg = MaterialTheme.colorScheme.background.copy(alpha = 0.65f)

    val lines = remember(markdown) { markdown.replace("\r\n", "\n").split("\n") }

    Column(modifier = modifier) {
        var inCodeBlock = false
        val codeBuffer = StringBuilder()

        for (rawLine in lines) {
            val trimmed = rawLine.trim()
            if (trimmed.startsWith("```")) {
                if (!inCodeBlock) {
                    inCodeBlock = true
                    codeBuffer.clear()
                } else {
                    inCodeBlock = false
                    val block = codeBuffer.toString().trimEnd()
                    if (block.isNotEmpty()) {
                        Surface(
                            color = codeBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = block,
                                style = FormulaMonoStyle,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                continue
            }

            if (inCodeBlock) {
                codeBuffer.appendLine(rawLine)
                continue
            }

            when {
                trimmed.isEmpty() -> Spacer(modifier = Modifier.height(6.dp))
                trimmed.startsWith("### ") -> Text(
                    text = parseInlineBold(trimmed.removePrefix("### "), accentColor, bodyColor),
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
                trimmed.startsWith("## ") -> Text(
                    text = parseInlineBold(trimmed.removePrefix("## "), accentColor, bodyColor),
                    style = MaterialTheme.typography.titleMedium,
                    color = accentColor,
                    modifier = Modifier.padding(top = 8.dp, bottom = 3.dp)
                )
                trimmed.startsWith("# ") -> Text(
                    text = parseInlineBold(trimmed.removePrefix("# "), accentColor, bodyColor),
                    style = MaterialTheme.typography.titleLarge,
                    color = bodyColor,
                    modifier = Modifier.padding(top = 8.dp, bottom = 3.dp)
                )
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                            append("•  ")
                        }
                        append(parseInlineBold(trimmed.drop(2), bodyColor, bodyColor))
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = bodyColor,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
                )
                trimmed.startsWith("> ") -> Text(
                    text = parseInlineBold(trimmed.removePrefix("> "), accentColor, mutedColor),
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedColor,
                    modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 2.dp)
                )
                else -> Text(
                    text = parseInlineBold(trimmed, bodyColor, bodyColor),
                    style = MaterialTheme.typography.bodyMedium,
                    color = bodyColor,
                    modifier = Modifier.padding(vertical = 1.5.dp)
                )
            }
        }
    }
}

private fun parseInlineBold(
    text: String,
    boldColor: Color,
    normalColor: Color
): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    while (cursor < text.length) {
        val boldStart = text.indexOf("**", cursor)
        if (boldStart == -1) {
            withStyle(SpanStyle(color = normalColor)) {
                append(text.substring(cursor))
            }
            break
        }
        if (boldStart > cursor) {
            withStyle(SpanStyle(color = normalColor)) {
                append(text.substring(cursor, boldStart))
            }
        }
        val boldEnd = text.indexOf("**", boldStart + 2)
        if (boldEnd == -1) {
            withStyle(SpanStyle(color = normalColor)) {
                append(text.substring(boldStart))
            }
            break
        }
        withStyle(SpanStyle(color = boldColor, fontWeight = FontWeight.SemiBold)) {
            append(text.substring(boldStart + 2, boldEnd))
        }
        cursor = boldEnd + 2
    }
}
