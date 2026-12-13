package com.anisync.android.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anisync.android.R
import com.anisync.android.util.TranslateUtils
import com.anisync.android.util.stripHtml
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Toggles translated text in the caller's existing content area. */
@Composable
fun TranslateIconButton(
    text: String?,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
    onTranslationChange: (String?) -> Unit = {},
    autoTranslate: Boolean = false,
    additionalText: String? = null,
    onAdditionalTranslationChange: (String?) -> Unit = {}
) {
    val context = LocalContext.current
    val sourceMarkup = text.orEmpty()
    val additionalSource = additionalText.orEmpty()
    val plainText = remember(text, additionalText) {
        listOfNotNull(text?.stripHtml()?.trim(), additionalText?.stripHtml()?.trim())
            .any(String::isNotBlank)
    }
    var translatedText by remember(sourceMarkup, additionalSource) { mutableStateOf<String?>(null) }
    var translatedAdditionalText by remember(sourceMarkup, additionalSource) { mutableStateOf<String?>(null) }
    var isLoading by remember(sourceMarkup, additionalSource) { mutableStateOf(false) }
    var requestToken by remember(sourceMarkup, additionalSource) { mutableIntStateOf(if (autoTranslate) 1 else 0) }
    var isTranslated by remember(sourceMarkup, additionalSource) { mutableStateOf(false) }

    LaunchedEffect(requestToken, sourceMarkup, additionalSource) {
        if (requestToken > 0 && !isLoading) {
            isLoading = true
            try {
                val results = withContext(Dispatchers.IO) {
                    coroutineScope {
                        val body = async {
                            sourceMarkup.takeIf(String::isNotBlank)?.let {
                                TranslateUtils.translateMarkupToIndonesian(context, it)
                            }
                        }
                        val additional = async {
                            additionalSource.takeIf(String::isNotBlank)?.let {
                                TranslateUtils.translateToIndonesian(context, it)
                            }
                        }
                        body.await() to additional.await()
                    }
                }
                translatedText = results.first?.takeIf { it.isNotBlank() }
                translatedAdditionalText = results.second?.takeIf { it.isNotBlank() }
                if (translatedText != null || translatedAdditionalText != null) {
                    isTranslated = true
                    onTranslationChange(translatedText)
                    onAdditionalTranslationChange(translatedAdditionalText)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // A failed request must return the button to its idle state so it can be retried.
                translatedText = null
                translatedAdditionalText = null
                isTranslated = false
            } finally {
                isLoading = false
            }
        }
    }

    IconButton(
        onClick = {
            if (isTranslated) {
                isTranslated = false
                onTranslationChange(null)
                onAdditionalTranslationChange(null)
            } else if (!isLoading && plainText) {
                if (translatedText != null || translatedAdditionalText != null) {
                    isTranslated = true
                    onTranslationChange(translatedText)
                    onAdditionalTranslationChange(translatedAdditionalText)
                } else {
                    requestToken++
                }
            }
        },
        enabled = plainText && !isLoading,
        modifier = modifier
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(iconSize * 0.72f),
                strokeWidth = 2.dp,
                color = tint
            )
        } else {
            Icon(
                imageVector = Icons.Default.Translate,
                contentDescription = stringResource(R.string.translate),
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
