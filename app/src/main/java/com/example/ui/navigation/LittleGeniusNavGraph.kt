package com.example.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.GameType
import com.example.domain.model.HindiGroup
import com.example.domain.model.LearningCategory
import com.example.domain.model.TopicSubGroup
import com.example.ui.screens.*
import com.example.ui.theme.AppTheme
import com.example.ui.theme.ThemeManager
import com.example.ui.viewmodel.AppSessionViewModel
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable data object Home : AppRoute
    @Serializable data class EnglishAbcd(val initialIndex: Int = 0) : AppRoute
    @Serializable data class HindiVarnamala(
        val isVyanjan: Boolean = false,
        val initialIndex: Int = 0
    ) : AppRoute
    @Serializable data class Numbers(val initialIndex: Int = 0) : AppRoute
    @Serializable data object FruitsVeggies : AppRoute
    @Serializable data object AnimalsBirds : AppRoute
    @Serializable data object ColorsShapes : AppRoute
    @Serializable data class MyBody(val initialIndex: Int = 0) : AppRoute
    @Serializable data class MultiplicationTables(val initialIndex: Int = 0) : AppRoute
    @Serializable data class MyFamily(val initialIndex: Int = 0) : AppRoute
    @Serializable data class VehiclesTransport(val initialIndex: Int = 0) : AppRoute
    @Serializable data class DailyActivitiesHabits(val initialIndex: Int = 0) : AppRoute
    @Serializable data class FeelingsEmotions(val initialIndex: Int = 0) : AppRoute
    @Serializable data class PhonicsSounds(val initialIndex: Int = 0) : AppRoute
    @Serializable data object GamesHub : AppRoute
    @Serializable data class GamePlay(val gameTypeId: String) : AppRoute
    @Serializable data object MyStars : AppRoute
    @Serializable data object ParentDashboard : AppRoute
    @Serializable data object ThemeSettings : AppRoute
}

@Composable
fun LittleGeniusNavHost(
    sessionViewModel: AppSessionViewModel,
    themeManager: ThemeManager
) {
    val navController = rememberNavController()
    val settings by sessionViewModel.settings.collectAsStateWithLifecycle()
    val stats by sessionViewModel.dashboardStats.collectAsStateWithLifecycle()
    val itemProgressMap by sessionViewModel.itemProgressMap.collectAsStateWithLifecycle()
    val continueLearning by sessionViewModel.continueLearningInfo.collectAsStateWithLifecycle()
    val themePreference by themeManager.themeState.collectAsStateWithLifecycle()
    val audioEngine = sessionViewModel.audioEngine

    var showParentGate by remember { mutableStateOf(false) }

    if (showParentGate) {
        ParentGateDialog(
            onSuccess = {
                showParentGate = false
                navController.navigate(AppRoute.ParentDashboard)
            },
            onDismiss = { showParentGate = false }
        )
    }

    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.Home,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable<AppRoute.Home> {
                    HomeScreen(
                        stats = stats,
                        continueLearning = continueLearning,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onContinueLearning = { info ->
                            when (info.category) {
                                LearningCategory.ENGLISH_ABCD ->
                                    navController.navigate(AppRoute.EnglishAbcd(info.itemIndex))
                                LearningCategory.HINDI_SWAR ->
                                    navController.navigate(AppRoute.HindiVarnamala(isVyanjan = false, initialIndex = info.itemIndex))
                                LearningCategory.HINDI_VYANJAN ->
                                    navController.navigate(AppRoute.HindiVarnamala(isVyanjan = true, initialIndex = info.itemIndex))
                                LearningCategory.NUMBERS ->
                                    navController.navigate(AppRoute.Numbers(info.itemIndex))
                                LearningCategory.FRUITS_VEGGIES ->
                                    navController.navigate(AppRoute.FruitsVeggies)
                                LearningCategory.ANIMALS_BIRDS ->
                                    navController.navigate(AppRoute.AnimalsBirds)
                                LearningCategory.COLORS_SHAPES ->
                                    navController.navigate(AppRoute.ColorsShapes)
                                LearningCategory.MY_BODY ->
                                    navController.navigate(AppRoute.MyBody(info.itemIndex))
                                LearningCategory.MULTIPLICATION_TABLES ->
                                    navController.navigate(AppRoute.MultiplicationTables(info.itemIndex))
                                LearningCategory.MY_FAMILY ->
                                    navController.navigate(AppRoute.MyFamily(info.itemIndex))
                                LearningCategory.VEHICLES_TRANSPORT ->
                                    navController.navigate(AppRoute.VehiclesTransport(info.itemIndex))
                                LearningCategory.DAILY_ACTIVITIES_HABITS ->
                                    navController.navigate(AppRoute.DailyActivitiesHabits(info.itemIndex))
                                LearningCategory.FEELINGS_EMOTIONS ->
                                    navController.navigate(AppRoute.FeelingsEmotions(info.itemIndex))
                                LearningCategory.PHONICS_SOUNDS ->
                                    navController.navigate(AppRoute.PhonicsSounds(info.itemIndex))
                            }
                        },
                        onOpenEnglishAbcd = { navController.navigate(AppRoute.EnglishAbcd()) },
                        onOpenHindiVarnamala = { navController.navigate(AppRoute.HindiVarnamala()) },
                        onOpenNumbers = { navController.navigate(AppRoute.Numbers()) },
                        onOpenFruitsVeggies = { navController.navigate(AppRoute.FruitsVeggies) },
                        onOpenAnimalsBirds = { navController.navigate(AppRoute.AnimalsBirds) },
                        onOpenColorsShapes = { navController.navigate(AppRoute.ColorsShapes) },
                        onOpenMyBody = { navController.navigate(AppRoute.MyBody()) },
                        onOpenMultiplicationTables = { navController.navigate(AppRoute.MultiplicationTables()) },
                        onOpenMyFamily = { navController.navigate(AppRoute.MyFamily()) },
                        onOpenVehiclesTransport = { navController.navigate(AppRoute.VehiclesTransport()) },
                        onOpenDailyActivitiesHabits = { navController.navigate(AppRoute.DailyActivitiesHabits()) },
                        onOpenFeelingsEmotions = { navController.navigate(AppRoute.FeelingsEmotions()) },
                        onOpenPhonicsSounds = { navController.navigate(AppRoute.PhonicsSounds()) },
                        onOpenGames = { navController.navigate(AppRoute.GamesHub) },
                        onOpenMyStars = { navController.navigate(AppRoute.MyStars) },
                        onOpenParentDashboard = { showParentGate = true }
                    )
                }

                composable<AppRoute.EnglishAbcd> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.EnglishAbcd>()
                    EnglishAbcdScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.HindiVarnamala> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.HindiVarnamala>()
                    HindiVarnamalaScreen(
                        initialGroup = if (route.isVyanjan) HindiGroup.VYANJAN else HindiGroup.SWAR,
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.Numbers> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.Numbers>()
                    NumbersScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.FruitsVeggies> {
                    TopicExplorerScreen(
                        screenTitle = "Fruits & Veggies",
                        category = LearningCategory.FRUITS_VEGGIES,
                        allCards = CurriculumCatalog.fruitsAndVeggies,
                        tabOptions = listOf(
                            TopicSubGroup.FRUIT to "Fruits",
                            TopicSubGroup.VEGETABLE to "Vegetables"
                        ),
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.AnimalsBirds> {
                    TopicExplorerScreen(
                        screenTitle = "Animals & Birds",
                        category = LearningCategory.ANIMALS_BIRDS,
                        allCards = CurriculumCatalog.animalsAndBirds,
                        tabOptions = listOf(
                            TopicSubGroup.ANIMAL to "Animals",
                            TopicSubGroup.BIRD to "Birds"
                        ),
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.ColorsShapes> {
                    TopicExplorerScreen(
                        screenTitle = "Colors & Shapes",
                        category = LearningCategory.COLORS_SHAPES,
                        allCards = CurriculumCatalog.colorsAndShapes,
                        tabOptions = listOf(
                            TopicSubGroup.COLOR to "Colors",
                            TopicSubGroup.SHAPE to "Shapes"
                        ),
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.MyBody> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.MyBody>()
                    MyBodyScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onEarnStar = sessionViewModel::recordActivityStar,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.MultiplicationTables> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.MultiplicationTables>()
                    MultiplicationTablesScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onEarnStar = sessionViewModel::recordActivityStar,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.MyFamily> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.MyFamily>()
                    MyFamilyScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        itemProgressMap = itemProgressMap,
                        onModuleVisited = sessionViewModel::recordModuleVisited,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onQuizAttempt = { id, cat, correct -> sessionViewModel.recordQuizAttempt(id, cat, correct) },
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onRevisionCompleted = { id, cat -> sessionViewModel.recordRevisionCompleted(id, cat) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.VehiclesTransport> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.VehiclesTransport>()
                    VehiclesTransportScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        itemProgressMap = itemProgressMap,
                        onModuleVisited = sessionViewModel::recordModuleVisited,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onQuizAttempt = { id, cat, correct -> sessionViewModel.recordQuizAttempt(id, cat, correct) },
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onRevisionCompleted = { id, cat -> sessionViewModel.recordRevisionCompleted(id, cat) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.DailyActivitiesHabits> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.DailyActivitiesHabits>()
                    DailyActivitiesHabitsScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        itemProgressMap = itemProgressMap,
                        onModuleVisited = sessionViewModel::recordModuleVisited,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onQuizAttempt = { id, cat, correct -> sessionViewModel.recordQuizAttempt(id, cat, correct) },
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onRevisionCompleted = { id, cat -> sessionViewModel.recordRevisionCompleted(id, cat) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.FeelingsEmotions> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.FeelingsEmotions>()
                    FeelingsEmotionsScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        itemProgressMap = itemProgressMap,
                        onModuleVisited = sessionViewModel::recordModuleVisited,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onQuizAttempt = { id, cat, correct -> sessionViewModel.recordQuizAttempt(id, cat, correct) },
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onRevisionCompleted = { id, cat -> sessionViewModel.recordRevisionCompleted(id, cat) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.PhonicsSounds> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.PhonicsSounds>()
                    PhonicsSoundsScreen(
                        initialIndex = route.initialIndex,
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        itemProgressMap = itemProgressMap,
                        onModuleVisited = sessionViewModel::recordModuleVisited,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onQuizAttempt = { id, cat, correct -> sessionViewModel.recordQuizAttempt(id, cat, correct) },
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onRevisionCompleted = { id, cat -> sessionViewModel.recordRevisionCompleted(id, cat) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.GamesHub> {
                    GamesHubScreen(
                        starsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onSelectGame = { gameType ->
                            navController.navigate(AppRoute.GamePlay(gameType.id))
                        },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.GamePlay> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.GamePlay>()
                    val gameType = GameType.entries.firstOrNull { it.id == route.gameTypeId }
                        ?: GameType.FIND_ALPHABET
                    GamePlayScreen(
                        gameType = gameType,
                        totalStarsCount = stats.totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.MyStars> {
                    MyStarsScreen(
                        stats = stats,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.ParentDashboard> {
                    ParentDashboardScreen(
                        stats = stats,
                        settings = settings,
                        themePreference = themePreference,
                        onOpenThemeSettings = { navController.navigate(AppRoute.ThemeSettings) },
                        onSetVoiceEnabled = sessionViewModel::setVoiceEnabled,
                        onSetSoundEffectsEnabled = sessionViewModel::setSoundEffectsEnabled,
                        onSetAutoSpeakOnCard = sessionViewModel::setAutoSpeakOnCard,
                        onSetSpeechSpeed = sessionViewModel::setSpeechSpeed,
                        onSetHindiPromptEnabled = sessionViewModel::setHindiPromptEnabled,
                        onResetProgress = sessionViewModel::resetProgress,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.ThemeSettings> {
                    ThemeSettingsScreen(
                        themePreference = themePreference,
                        onSelectTheme = themeManager::selectTheme,
                        onSelectAppearanceMode = themeManager::setAppearanceMode,
                        onResetToDefault = themeManager::resetToDefault,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
