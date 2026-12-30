package dev.section.ui.mobile.shell

import dev.section.designsystem.PerdeFonts

/** The app's languages, each named in its own language. */
internal val Languages = listOf("en" to "English", "ckb" to "کوردی", "ar" to "العربية")
    .map { (code, name) -> Choice(code, name, font = PerdeFonts.body(code)) }
