package com.sudokustudio.data

data class PlayPreferences(
    val showMistakes: Boolean = true,
    val highlightSameNumbers: Boolean = true,
    val pauseOnBackground: Boolean = true,
)

object PlayPreferencesCodec {
    fun encode(preferences: PlayPreferences): String {
        return listOf(
            Version,
            preferences.showMistakes.toString(),
            preferences.highlightSameNumbers.toString(),
            preferences.pauseOnBackground.toString(),
        ).joinToString(separator = "|")
    }

    fun decode(raw: String): PlayPreferences? {
        val parts = raw.split("|")
        if (parts.size != 4 || parts[0] != Version) return null
        return runCatching {
            PlayPreferences(
                showMistakes = parts[1].toBooleanStrict(),
                highlightSameNumbers = parts[2].toBooleanStrict(),
                pauseOnBackground = parts[3].toBooleanStrict(),
            )
        }.getOrNull()
    }

    private const val Version = "play-preferences-v1"
}
