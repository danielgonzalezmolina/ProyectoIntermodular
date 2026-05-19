package com.dandare.proyectointermodular.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Collection : Screen("collection")
    object Register : Screen("register?parentId={parentId}") {
        fun createRoute(parentId: Int? = null) = if (parentId != null) "register?parentId=$parentId" else "register"
    }
    object Edit : Screen("edit/{gameId}") {
        fun createRoute(gameId: Int) = "edit/$gameId"
    }
    object Detail : Screen("detail/{gameId}") {
        fun createRoute(gameId: Int) = "detail/$gameId"
    }
    object Profile : Screen("profile")
    object Meetings : Screen("meetings")
    object HostMeeting : Screen("host_meeting?meetingId={meetingId}") {
        fun createRoute(meetingId: String? = null) = if (meetingId != null) "host_meeting?meetingId=$meetingId" else "host_meeting"
    }
    object MeetingDetail : Screen("meeting_detail/{meetingId}") {
        fun createRoute(meetingId: String) = "meeting_detail/$meetingId"
    }
    object Settings : Screen("settings")
    object Login : Screen("login")
    object Friends : Screen("friends")
    object AccountSettings : Screen("account_settings")
    object About : Screen("about")
}
