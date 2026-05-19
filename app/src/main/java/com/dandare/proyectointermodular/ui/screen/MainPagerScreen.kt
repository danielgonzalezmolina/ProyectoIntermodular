package com.dandare.proyectointermodular.ui.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.dandare.proyectointermodular.ui.components.common.VaultNavigationBar
import com.dandare.proyectointermodular.ui.components.common.VaultTopAppBar
import com.dandare.proyectointermodular.ui.navigation.Screen
import com.dandare.proyectointermodular.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

/**
 * Pantalla contenedora del paginador horizontal de las tres secciones principales.
 *
 * Aloja Home, Collection y Meetings en un [HorizontalPager] con una única barra
 * superior y barra de navegación inferior compartidas. La página inicial se determina
 * por el argumento de navegación `page`.
 *
 * @param initialPage Índice de la página que se mostrará al entrar (0=Home, 1=Collection, 2=Meetings).
 * @param onNavigateToDetail Callback para navegar al detalle de un juego por su ID.
 * @param onNavigateToEdit Callback para navegar al formulario de edición de un juego.
 * @param onNavigateToRegister Callback para navegar al formulario de registro de nuevo elemento.
 * @param onNavigateToProfile Callback para navegar al perfil del usuario.
 * @param onNavigateToSettings Callback para navegar a los ajustes.
 * @param onNavigateToRoute Callback genérico de navegación por ruta.
 * @param viewModel ViewModel compartido para los datos del usuario.
 *
 * @author Daniel González Molina
 */
@Composable
fun MainPagerScreen(
    initialPage: Int = 0,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToRoute: (String) -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(initialPage = initialPage) { 3 }
    val scope = rememberCoroutineScope()
    val user = viewModel.userData

    LaunchedEffect(Unit) {
        viewModel.loadUserData()
    }

    LaunchedEffect(initialPage) {
        pagerState.scrollToPage(initialPage)
    }

    val tabs = listOf("home", "collection", "meetings")
    
    Scaffold(
        topBar = {
            VaultTopAppBar(
                title = when (pagerState.currentPage) {
                    0 -> "GAMEVAULT"
                    1 -> "COLLECTION"
                    else -> "MEETINGS"
                },
                onProfileClick = onNavigateToProfile,
                photoUrl = user?.photoUrl
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            VaultNavigationBar(
                currentRoute = tabs[pagerState.currentPage],
                onNavigate = { route ->
                    val index = tabs.indexOf(route)
                    if (index >= 0) {
                        scope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    } else {
                        onNavigateToRoute(route)
                    }
                }
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            userScrollEnabled = true
        ) { page ->
            when (page) {
                0 -> HomeScreen(
                    onNavigateToCollection = {
                        scope.launch { pagerState.animateScrollToPage(1) }
                    },
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigate = onNavigateToRoute,
                    showScaffold = false,
                    photoUrl = user?.photoUrl,
                    userName = user?.displayName
                )
                1 -> CollectionScreen(
                    onNavigateToRegister = onNavigateToRegister,
                    onNavigateToDetail = onNavigateToDetail,
                    onNavigateToEdit = onNavigateToEdit,
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigate = onNavigateToRoute,
                    showScaffold = false,
                    photoUrl = user?.photoUrl
                )
                2 -> MeetingsScreen(
                    onNavigateToHost = { onNavigateToRoute(Screen.HostMeeting.route) },
                    onNavigateToDetail = { id -> onNavigateToRoute(Screen.MeetingDetail.createRoute(id)) },
                    showScaffold = false
                )
            }
        }
    }
}
