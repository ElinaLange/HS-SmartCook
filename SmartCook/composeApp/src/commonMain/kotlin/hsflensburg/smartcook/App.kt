package hsflensburg.smartcook

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import getContext
import getUsernameFromToken
import hsflensburg.smartcook.bluetooth.BluetoothViewModel
import hsflensburg.smartcook.bluetooth.rememberBluetoothController
import hsflensburg.smartcook.client.ClientHooks
import hsflensburg.smartcook.dto.CreateRecipeRequest
import hsflensburg.smartcook.home.*
import hsflensburg.smartcook.home.info.ArtificialIntelligenceView
import hsflensburg.smartcook.home.recipes.*
import hsflensburg.smartcook.ui.LoginView
import hsflensburg.smartcook.viewmodel.*
import hsflensburg.smartcook.ui.RegisterView
import hsflensburg.smartcook.ui.WelcomeView
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import smartcook.composeapp.generated.resources.Res
import smartcook.composeapp.generated.resources.welcome_bg
import hsflensburg.smartcook.utils.Uri
import hsflensburg.smartcook.home.info.HelpCenterView


@Serializable
object SplashPage

@Serializable
object WelcomePage

@Serializable
object RegisterPage

@Serializable
object LoginPage

@Serializable
object HomePage

@Serializable
object FavoritesPage

@Serializable
object ProfilePage

@Serializable
object CreateRecipePage

@Serializable
object SettingsPage

@Serializable
object RecipesPage

@Serializable
object StepsRecipesPage

//@Serializable
//object RecipesDetailsPage

@Serializable
object RecipesFormPage

@Serializable
object BluetoothConnectPage

@Serializable
object HelpCenterPage

@Serializable
object ArtificialIntelligencePage

@Serializable
object PrivacyPolicyPage

@Serializable
object TermsOfUsePage




@Composable
@Preview
fun App(isOffline: Boolean = false) {

    val navController = rememberNavController()
    val scaffoldState = rememberScaffoldState()
    val coroutineScope = rememberCoroutineScope()
    val btController = rememberBluetoothController()

    val context = getContext()
    val authViewModel = viewModel<AuthViewModel> { AuthViewModel() }
    val recipesViewModel = viewModel<RecipesViewModel> { RecipesViewModel() }
    val userViewModel = viewModel<UserViewModel> { UserViewModel() }
    val bluetoothViewModel = viewModel<BluetoothViewModel>(key = "BluetoothVM") {
        BluetoothViewModel(btController)
    }
    val userInfo by userViewModel.userInfo.collectAsState()

    val isLoggedIn = authViewModel.isLoggedIn.collectAsState()
    val token = authViewModel.token.collectAsState()
    val error = authViewModel.error.collectAsState()
    val username: String = getUsernameFromToken(context) ?: "Guest"

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isStepByStep = currentRoute?.startsWith("stepByStep") == true
    val canNavigateBack = navController.previousBackStackEntry != null
    val ImportSharedRoute = "import-shared?url={url}"

// Routen ohne Zurück-Pfeil (deine “Root”-Tabs + Welcome/Login)
    val rootRoutes = setOf(
        WelcomePage::class.qualifiedName!!,
        HomePage::class.qualifiedName!!,
        RecipesPage::class.qualifiedName!!,
        FavoritesPage::class.qualifiedName!!,
        SettingsPage::class.qualifiedName!!,
        LoginPage::class.qualifiedName!!,
        RegisterPage::class.qualifiedName!!
    )

    val showBack = !isStepByStep && canNavigateBack && (currentRoute !in rootRoutes)

    val tabs = listOf(
        TabItem(HomePage,   Icons.Filled.Home,     "Home"),
        TabItem(RecipesPage, Icons.AutoMirrored.Filled.List, "Recipes"),
        TabItem(FavoritesPage, Icons.Filled.Favorite, "Favorites"),
        TabItem(SettingsPage,  Icons.Filled.Settings, "Settings"),
    )



    LaunchedEffect(Unit) {
        authViewModel.checkLoginStatus(context)
        userViewModel.setUserInfo(context)
        ClientHooks.showSnackbar = { msg -> UiErrorDebounce.show(msg) }
        ClientHooks.onSessionExpired = {
            UiErrorDebounce.show("Session expired. Please sign in again.")
            AppEvents.emit(UiEvent.Navigate(LoginPage, clearBackStack = true))
        }
    }

    MaterialTheme {
        Scaffold(
            scaffoldState = scaffoldState,
            topBar = {
                if (isLoggedIn.value && !isStepByStep) {
                    AppTopBar(
                        navController = navController,
                        showBack      = showBack,
                        isOffline = isOffline,
                        onProfileClick = {
                            navController.navigate(ProfilePage) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (isLoggedIn.value && !isStepByStep) {
                    FooterBar(navController = navController, tabs = tabs)
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = scaffoldState.snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 72.dp)
                )
            },
        ) { innerPadding ->
            BindAppEventsTo(navController, scaffoldState.snackbarHostState)
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)) {
                NavHost(navController, startDestination = SplashPage) {

                    composable<SplashPage> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        LaunchedEffect(Unit) {
                            authViewModel.checkLoginStatus(context)
                            if (authViewModel.isLoggedIn.value) {
                                navController.navigate(HomePage) {
                                    popUpTo(SplashPage) { inclusive = true }
                                    launchSingleTop = true
                                }
                            } else {
                                navController.navigate(WelcomePage) {
                                    popUpTo(SplashPage) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }

                    composable<WelcomePage> {
                        LaunchedEffect(Unit) {
                            authViewModel.checkLoginStatus(context)
                        }
                        val bgPainter = painterResource(Res.drawable.welcome_bg)
                        WelcomeView(
                            backgroundPainter = bgPainter,
                            onSignIn = { navController.navigate(LoginPage) {
                                popUpTo(WelcomePage) { inclusive = true }
                            } },

                            onCreateAccount = { navController.navigate(RegisterPage) }
                        )
                    }
                    composable<LoginPage> {
                        var username by remember { mutableStateOf("") }
                        var password by remember { mutableStateOf("") }
                        val scope = rememberCoroutineScope()

                        Column {
                            LoginView(
                                username = username,
                                password = password,
                                errorMessage = error.value?.message,
                                onUsernameChange = { username = it },
                                onPasswordChange = { password = it },
                                onLogin = { u, p ->
                                    scope.launch {
                                        authViewModel.login(u, p, context) {
                                            navController.navigate(HomePage) {
                                                popUpTo(HomePage) { inclusive = true }
                                            }
                                        }
                                    }
                                },
                                onSignUp = {
                                    navController.navigate(RegisterPage) {
                                        popUpTo(RegisterPage) { inclusive = true }
                                    }
                                },
                                onErrorDismiss = { authViewModel.clearError() }
                            )
                        }
                    }


                    composable<RegisterPage> {
                        val scope = rememberCoroutineScope()

                        RegisterView(
                            errorMessage = error.value?.message,
                            onRegister = { username, email, password, role, inviteToken ->
                                scope.launch {
                                    authViewModel.register(
                                        username = username,
                                        email = email,
                                        password = password,
                                        role = role,
                                        inviteToken = inviteToken
                                    ) {
                                        navController.navigate(LoginPage) {
                                            popUpTo(LoginPage) { inclusive = true }
                                        }
                                    }
                                }
                            },
                            onSignIn = {
                                navController.navigate(LoginPage) {
                                    popUpTo(LoginPage) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable<HomePage> {
                        HomeView(
                            navController = navController,
                            recipesViewModel = recipesViewModel,
                            userViewModel = userViewModel
                        )
                    }

                    composable<RecipesPage> {
                        RecipesView(
                            navController = navController,
                            recipesViewModel= recipesViewModel,
                            userViewModel = userViewModel,
                            initialShowAll = true
                        )
                    }


                    composable<FavoritesPage> {
                        FavoritesView(
                            navController = navController,
                            userViewModel = userViewModel,
                            recipesViewModel = recipesViewModel
                        )
                    }

                    composable<SettingsPage> {
                        SettingsView( navController)
                    }

                    composable<BluetoothConnectPage> {
                        val scope = rememberCoroutineScope()
                        BluetoothDevicesView(
                            navController = navController,
                            navBack = { navController.popBackStack() },
                            bluetoothViewModel = bluetoothViewModel,
                            showSnackbar = { msg ->
                                scope.launch { scaffoldState.snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }

                    composable<ProfilePage> {
                        ProfileView(
                            navController = navController,
                            userViewModel = userViewModel,
                            onBack        = { navController.popBackStack() },
                            onLogout      = {
                                authViewModel.logout(context) {
                                    navController.navigate(WelcomePage) {
                                        popUpTo(WelcomePage) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        )
                    }

//                    composable<CreateRecipePage> {
//                        FetchUrlView(
//                            viewModel = recipesViewModel,
//                            navController = navController
//                        )
//                    }

                    composable<RecipesFormPage> {
                        userViewModel.setUserInfo(context);
                        val scope = rememberCoroutineScope()
                        val authorId = userViewModel.getUserInfo()!!.id
                        val draft = recipesViewModel.draftRecipe
                        var selectedId: String? = null
                        if (draft != null) {
                            selectedId = recipesViewModel.selected.value?.id;
                        }

                        RecipesFormView(
                            recipe = draft ?: CreateRecipeRequest(
                                title = "",
                                description = "",
                                authorId = authorId
                            ),
                            recipeId = selectedId,
                            authorId = authorId,
                            viewModel = recipesViewModel,
                            navController = navController,
                            showSnackbar = { msg ->
                                scope.launch { scaffoldState.snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }

                    composable("recipes/form") {
                        val draft = recipesViewModel.draftRecipe
                        val scope = rememberCoroutineScope()
                        RecipesFormView(
                            recipe       = draft ?: CreateRecipeRequest("", "", authorId = userViewModel.getUserInfo()!!.id),
                            recipeId     = null,
                            authorId     = userViewModel.getUserInfo()!!.id,
                            viewModel    = recipesViewModel,
                            navController= navController,
                            showSnackbar = { msg ->
                                scope.launch { scaffoldState.snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }

                    composable(
                        "recipes/form/{recipeId}",
                        arguments = listOf(navArgument("recipeId") {
                            type = NavType.StringType
                        })
                    ) { backStack ->
                        val recipeId = backStack.arguments?.getString("recipeId")!!
                        val context = getContext()
                        LaunchedEffect(recipeId) {
                            recipesViewModel.loadRecipeById(context, recipeId)
                        }
                        val scope = rememberCoroutineScope()
                        val dto by recipesViewModel.selected.collectAsState()
                        if (dto != null) {
                            val manualRecipe = dto!!.toCreateRecipeRequest()
                            recipesViewModel.setDraftRecipe(manualRecipe)
                            RecipesFormView(
                                recipe        = manualRecipe,
                                recipeId      = recipeId,
                                authorId      = dto!!.authorId,
                                viewModel     = recipesViewModel,
                                navController = navController,
                                showSnackbar = { msg ->
                                    scope.launch { scaffoldState.snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    composable("recipes/{recipeId}") { backStack ->
                        val id = backStack.arguments!!.getString("recipeId")!!
                        //val recipe = recipesViewModel.getRecipeById(id) ?: return@composable
                        val context = getContext()
                        val scope = coroutineScope
                        LaunchedEffect(id) {
                            recipesViewModel.loadRecipes(context)
                        }
                        val recipe by derivedStateOf {
                            recipesViewModel.getRecipeById(id)
                        }
                        if (recipe == null) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else {
                            RecipesDetailView(
                                navController = navController,
                                recipe = recipe!!,
                                userViewModel = userViewModel,
                                recipesViewModel = recipesViewModel,
                                onDelete = {
                                    recipesViewModel.deleteRecipe(context, id) { success, _ ->
                                        scope.launch {
                                            if (success) {
                                                navController.navigate(RecipesPage) {
                                                    popUpTo(RecipesPage) { inclusive = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }

                    composable("stepByStep/{recipeId}") { backStackEntry ->
                        val recipeId = backStackEntry.arguments?.getString("recipeId")
                        if (recipeId != null) {
                            RecipesStepsScreen(
                                recipeId = recipeId,
                                navController = navController,
                                recipesViewModel = recipesViewModel,
                                bluetoothViewModel = bluetoothViewModel,
                                userViewModel = userViewModel,
                                isOffline = isOffline
                            )
                        }
                    }

                    composable<StepsRecipesPage> {
                        backStackEntry ->
                        val recipeId = backStackEntry.arguments?.getString("recipeId")
                        if (recipeId != null) {
                            RecipesStepsScreen(
                                navController = navController,
                                recipesViewModel = recipesViewModel,
                                bluetoothViewModel = bluetoothViewModel,
                                recipeId = recipeId,
                                userViewModel = userViewModel,
                                isOffline = isOffline
                            )
                        }
                    }
                    composable(
                        route = ImportSharedRoute,
                        arguments = listOf(navArgument("url") { type = NavType.StringType }),
                        deepLinks = listOf(navDeepLink { uriPattern = "smartcook://share-import?url={url}" })
                    ) { backStackEntry ->
                        val encoded = backStackEntry.arguments?.getString("url").orEmpty()
                        val url = Uri.decode(encoded)
                        val context = getContext()

                        var loading by remember { mutableStateOf(true) }
                        var error by remember { mutableStateOf<String?>(null) }

                        BlockingLoader(
                            show = loading,
                            title = "Fetching recipe…",
                            message = "This may take a moment. Please review the extracted content – AI can make mistakes."
                        )

                        LaunchedEffect(url) {
                            recipesViewModel.fetchRecipe(context, url) { recipe, err ->
                                loading = false
                                if (recipe != null) {
                                    recipesViewModel.setDraftRecipe(recipe)
                                    navController.navigate(RecipesFormPage) {
                                        popUpTo(ImportSharedRoute) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } else {
                                    error = err ?: "Unexpected error. Please try again later."
                                }
                            }
                        }

                        if (error != null) {
                            androidx.compose.material3.AlertDialog(
                                onDismissRequest = {
                                    error = null
                                    navController.popBackStack()
                                },
                                title = { Text("Recipe could not be imported") },
                                text  = { Text(error!!) },
                                confirmButton = {
                                    TextButton(onClick = {
                                        error = null
                                        navController.popBackStack()
                                    }) { Text("Ok") }
                                },
                                dismissButton = {
                                    TextButton(onClick = {
                                        loading = true
                                        error = null
                                        recipesViewModel.fetchRecipe(context, url) { recipe, err ->
                                            loading = false
                                            if (recipe != null) {
                                                recipesViewModel.setDraftRecipe(recipe)
                                                navController.navigate(RecipesFormPage) {
                                                    popUpTo(ImportSharedRoute) { inclusive = true }
                                                    launchSingleTop = true
                                                }
                                            } else {
                                                error = err ?: "Unexpected error. Please try again later."
                                            }
                                        }
                                    }) { Text("Retry") }
                                }
                            )
                        }
                    }

                    composable<HelpCenterPage> {
                        HelpCenterView(navController = navController,userViewModel = userViewModel)
                    }

                    composable<ArtificialIntelligencePage> {
                        ArtificialIntelligenceView(navController = navController)
                    }

                    composable<PrivacyPolicyPage> {
                        hsflensburg.smartcook.home.info.PrivacyPolicyView(navController = navController)
                    }

                    composable<TermsOfUsePage> {
                        hsflensburg.smartcook.home.info.TermsOfUseView(navController = navController)
                    }

                }
            }
        }
    }
}

@Composable
fun BindAppEventsTo(
    navController: NavController,
    snackbarHostState: SnackbarHostState
) {
    LaunchedEffect(Unit) {
        AppEvents.events.collect { ev ->
            when (ev) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(ev.message)
                }
                is UiEvent.Navigate -> {
                    if (ev.clearBackStack) {
                        navController.navigate(ev.destination) {
                            popUpTo(0)
                            launchSingleTop = true
                        }
                    } else {
                        navController.navigate(ev.destination)
                    }
                }
            }
        }
    }
}


