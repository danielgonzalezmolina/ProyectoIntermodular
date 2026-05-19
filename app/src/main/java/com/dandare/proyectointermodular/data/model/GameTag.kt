package com.dandare.proyectointermodular.data.model

/**
 * Enumerado con las categorías predefinidas que se pueden asignar a un elemento de la colección.
 *
 * Cada constante tiene un nombre legible para el usuario almacenado en [displayName].
 * Las etiquetas personalizadas (libres) se gestionan por separado como cadenas en [CollectionItem.userTags].
 *
 * @property displayName Nombre de la etiqueta que se muestra en la interfaz de usuario.
 *
 * @author Daniel González Molina
 */
enum class GameTag(val displayName: String) {
    /** Juego de mesa genérico. */
    BOARD_GAME("Board Game"),
    /** Juego de estrategia. */
    STRATEGY("Strategy"),
    /** Juego cooperativo. */
    COOPERATIVE("Cooperative"),
    /** Juego de construcción de mazos. */
    DECK_BUILDING("Deck Building"),
    /** Juego de temática económica. */
    ECONOMIC("Economic"),
    /** Juego de temática fantástica. */
    FANTASY("Fantasy"),
    /** Juego con mecánicas de combate. */
    COMBAT("Combat"),
    /** Juego de gestión de zoo. */
    ZOO("Zoo"),
    /** Juego ambientado en el universo Dune. */
    DUNE("Dune")
}
