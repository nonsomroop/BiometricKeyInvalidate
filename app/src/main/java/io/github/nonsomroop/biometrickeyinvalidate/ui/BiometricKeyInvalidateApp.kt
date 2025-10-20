package io.github.nonsomroop.biometrickeyinvalidate.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.nonsomroop.biometrickeyinvalidate.R
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricKeyStoreManager
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricPromptHost
import io.github.nonsomroop.biometrickeyinvalidate.ui.screens.BasicBiometricScreen
import io.github.nonsomroop.biometrickeyinvalidate.ui.screens.HomeScreen
import io.github.nonsomroop.biometrickeyinvalidate.ui.screens.KeystoreScreen
import io.github.nonsomroop.biometrickeyinvalidate.ui.theme.BiometricKeyInvalidateTheme
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val BASIC = "basic"
    const val KEYSTORE = "keystore"
}

@Composable
fun BiometricKeyInvalidateApp(
    promptHost: BiometricPromptHost,
    keyStoreManager: BiometricKeyStoreManager
) {
    BiometricKeyInvalidateTheme {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        AppScaffold(
            navController = navController,
            snackbarHostState = snackbarHostState
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier.padding(padding)
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        onNavigateToBasic = { navController.navigate(Routes.BASIC) },
                        onNavigateToKeystore = { navController.navigate(Routes.KEYSTORE) }
                    )
                }
                composable(Routes.BASIC) {
                    BasicBiometricScreen(
                        promptHost = promptHost,
                        onShowMessage = { message ->
                            scope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    )
                }
                composable(Routes.KEYSTORE) {
                    KeystoreScreen(
                        promptHost = promptHost,
                        keyStoreManager = keyStoreManager,
                        onShowMessage = { message ->
                            scope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    content: @Composable (PaddingValues) -> Unit
) {
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry.value?.destination?.route ?: Routes.HOME
    val showBackButton = currentRoute != Routes.HOME
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = when (currentRoute) {
                    Routes.HOME -> stringResource(R.string.title_home)
                    Routes.BASIC -> stringResource(R.string.title_basic_prompt)
                    Routes.KEYSTORE -> stringResource(R.string.title_keystore_prompt)
                    else -> stringResource(R.string.title_home)
                }) },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        content = { innerPadding -> content(innerPadding) }
    )
}
