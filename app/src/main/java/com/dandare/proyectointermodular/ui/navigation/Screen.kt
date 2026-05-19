package com.dandare.proyectointermodular.ui.navigation

/**
 * Clase sellada que define todas las rutas de navegación de la aplicación.
 *
 * Cada objeto hijo representa una pantalla y encapsula su ruta de navegación.
 * Las pantallas con argumentos opcionan métodos `createRoute()` para construir
 * la ruta con los parámetros necesarios de forma tipada.
 *
 * @property route Ruta de navegación utilizada por el [androidx.navigation.NavController].
 *
 * @author Daniel González Molina
 */
sealed class Screen(val route: String) {
    /** Pantalla principal de inicio (Home). */
    object Home : Screen("home")
    /** Pantalla de la colección de juegos. */
    object Collection : Screen("collection")
    /** Pantalla de registro/alta de un elemento. Admite `parentId` opcional como argumento de query. */
    object Register : Screen("register?parentId={parentId}") {
        /**
         * Construye la ruta de registro con o sin ID de elemento padre.
         *
         * @param parentId ID del elemento padre o `null` para un elemento raíz.
         */
        fun createRoute(parentId: Int? = null) = if (parentId != null) "register?parentId=$parentId" else "register"
    }
    /** Pantalla de edición de un elemento existente. */
    object Edit : Screen("edit/{gameId}") {
        /**
         * Construye la ruta de edición con el ID del elemento.
         *
         * @param gameId ID del elemento a editar.
         */
        fun createRoute(gameId: Int) = "edit/$gameId"
    }
    /** Pantalla de detalle de un elemento de la colección. */
    object Detail : Screen("detail/{gameId}") {
        /**
         * Construye la ruta de detalle con el ID del elemento.
         *
         * @param gameId ID del elemento a visualizar.
         */
        fun createRoute(gameId: Int) = "detail/$gameId"
    }
    /** Pantalla de perfil del usuario. */
    object Profile : Screen("profile")
    /** Pantalla con el listado de quedadas. */
    object Meetings : Screen("meetings")
    /** Pantalla para crear o editar una quedada. Admite `meetingId` opcional para edición. */
    object HostMeeting : Screen("host_meeting?meetingId={meetingId}") {
        /**
         * Construye la ruta del formulario de quedada.
         *
         * @param meetingId ID de la quedada a editar, o `null` para crear una nueva.
         */
        fun createRoute(meetingId: String? = null) = if (meetingId != null) "host_meeting?meetingId=$meetingId" else "host_meeting"
    }
    /** Pantalla de detalle de una quedada. */
    object MeetingDetail : Screen("meeting_detail/{meetingId}") {
        /**
         * Construye la ruta de detalle de quedada con su ID.
         *
         * @param meetingId ID de la quedada.
         */
        fun createRoute(meetingId: String) = "meeting_detail/$meetingId"
    }
    /** Pantalla de configuración general de la aplicación. */
    object Settings : Screen("settings")
    /** Pantalla de inicio de sesión y registro. */
    object Login : Screen("login")
    /** Pantalla de gestión de amigos y solicitudes. */
    object Friends : Screen("friends")
    /** Pantalla de configuración de la cuenta del usuario. */
    object AccountSettings : Screen("account_settings")
    /** Pantalla de información sobre la aplicación. */
    object About : Screen("about")
}
