package io.github.bodyaant.expressivebypass.util

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList

object LocaleHelper {
    fun getSelectedLanguageTag(context: Context): String? {
        val locales = context.getSystemService(LocaleManager::class.java)?.applicationLocales
        if (locales == null || locales.isEmpty) return null
        return locales[0]?.language?.trim()?.takeIf { it.isNotEmpty() }
    }

    fun changeLanguage(context: Context, languageTag: String) {
        val cleanTag = languageTag.trim()
        val localeList = if (cleanTag.isEmpty()) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList.forLanguageTags(cleanTag)
        }
        context.getSystemService(LocaleManager::class.java)?.applicationLocales = localeList
    }
}
