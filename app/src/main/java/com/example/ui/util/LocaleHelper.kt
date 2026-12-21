package com.example.ui.util

import android.content.Context
import android.content.res.Configuration
import com.example.domain.model.AppLanguage
import java.util.Locale

/**
 * Returns a localized [Context] configured for Persian (`fa`) or English (`en`)
 * so stringResource() updates instantaneously when the user switches languages
 * without restarting the Activity.
 */
fun Context.createLocalizedContext(language: AppLanguage): Context {
    val locale = Locale.forLanguageTag(language.code)
    val config = Configuration(resources.configuration)
    config.setLocale(locale)
    config.setLayoutDirection(locale)
    return createConfigurationContext(config)
}
