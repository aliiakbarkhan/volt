package com.volt.music.ui.navigation

import android.net.Uri

enum class VoltTab(val route: String) {
    HOME("home"),
    SEARCH("search"),
    LIBRARY("library"),
    PROFILE("profile")
}

object VoltRoutes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIBRARY = "library"
    const val PROFILE = "profile"
    const val LIKED_SONGS = "liked_songs"
    const val ALBUM_DETAIL = "album/{albumName}/{artistName}"
    const val ARTIST_DETAIL = "artist/{artistName}"
    const val PLAYLIST_DETAIL = "playlist/{playlistId}"

    fun albumDetail(albumName: String, artistName: String): String =
        "album/${Uri.encode(albumName)}/${Uri.encode(artistName)}"

    fun artistDetail(artistName: String): String =
        "artist/${Uri.encode(artistName)}"

    fun playlistDetail(playlistId: Long): String =
        "playlist/$playlistId"
}
