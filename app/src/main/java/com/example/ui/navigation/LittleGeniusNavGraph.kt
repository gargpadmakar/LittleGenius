package com.example.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.curriculum.AdvancedCurriculumCatalog
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.AppThemeOption
import com.example.domain.model.GameType
import com.example.domain.model.HindiGroup
import com.example.domain.model.LearningCategory
import com.example.domain.model.TopicSubGroup
import com.example.ui.screens.*
import com.example.ui.theme.AppTheme
import com.example.ui.theme.ThemeManager
import com.example.ui.theme.rememberWindowAdaptiveInfo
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
    @Serializable data object DrawTrace : AppRoute
    @Serializable data object MathsOperations : AppRoute
    @Serializable data object StoryTime : AppRoute
    @Serializable data object VoiceLearning : AppRoute
    @Serializable data class FirstWords(val initialIndex: Int = 0) : AppRoute
    @Serializable data object SmartRevision : AppRoute
    @Serializable data object AchievementGarden : AppRoute
    @Serializable data object DailyJourney : AppRoute
    @Serializable data object GamesHub : AppRoute
    @Serializable data class GamePlay(val gameTypeId: String) : AppRoute
    @Serializable data object MyStars : AppRoute
    @Serializable data object ParentDashboard : AppRoute
    @Serializable data object ThemeSettings : AppRoute
}

@Composable
fun LittleGeniusNavHost(
    sessionViewModel: AppSessionViewModel,
    themeManager: ThemeManager,
    splashFinished: Boolean = true
) {
    val navController = rememberNavController()
    val settings by sessionViewModel.settings.collectAsStateWithLifecycle()
    val totalStars by sessionViewModel.totalStars.collectAsStateWithLifecycle()
    val dailyTimeLimitReached by sessionViewModel.dailyTimeLimitReached.collectAsStateWithLifecycle()
    val themePreference by themeManager.themeState.collectAsStateWithLifecycle()
    val audioEngine = sessionViewModel.audioEngine

    var showParentGate by remember { mutableStateOf(false) }
    var dismissedTimeReminderForMinutes by remember { mutableIntStateOf(-1) }

    val navigateToCategory: (LearningCategory, Int) -> Unit = { category, itemIndex ->
        when (category) {
            LearningCategory.ENGLISH_ABCD ->
                navController.navigate(AppRoute.EnglishAbcd(itemIndex))
            LearningCategory.HINDI_SWAR ->
                navController.navigate(AppRoute.HindiVarnamala(isVyanjan = false, initialIndex = itemIndex))
            LearningCategory.HINDI_VYANJAN ->
                navController.navigate(AppRoute.HindiVarnamala(isVyanjan = true, initialIndex = itemIndex))
            LearningCategory.NUMBERS ->
                navController.navigate(AppRoute.Numbers(itemIndex))
            LearningCategory.FRUITS_VEGGIES ->
                navController.navigate(AppRoute.FruitsVeggies)
            LearningCategory.ANIMALS_BIRDS ->
                navController.navigate(AppRoute.AnimalsBirds)
            LearningCategory.COLORS_SHAPES ->
                navController.navigate(AppRoute.ColorsShapes)
            LearningCategory.MY_BODY ->
                navController.navigate(AppRoute.MyBody(itemIndex))
            LearningCategory.MULTIPLICATION_TABLES ->
                navController.navigate(AppRoute.MultiplicationTables(itemIndex))
            LearningCategory.MY_FAMILY ->
                navController.navigate(AppRoute.MyFamily(itemIndex))
            LearningCategory.VEHICLES_TRANSPORT ->
                navController.navigate(AppRoute.VehiclesTransport(itemIndex))
            LearningCategory.DAILY_ACTIVITIES_HABITS ->
                navController.navigate(AppRoute.DailyActivitiesHabits(itemIndex))
            LearningCategory.FEELINGS_EMOTIONS ->
                navController.navigate(AppRoute.FeelingsEmotions(itemIndex))
            LearningCategory.PHONICS_SOUNDS ->
                navController.navigate(AppRoute.PhonicsSounds(itemIndex))
            LearningCategory.DRAW_TRACE ->
                navController.navigate(AppRoute.DrawTrace)
            LearningCategory.MATHS_OPERATIONS ->
                navController.navigate(AppRoute.MathsOperations)
            LearningCategory.STORY_TIME ->
                navController.navigate(AppRoute.StoryTime)
            LearningCategory.FIRST_WORDS ->
                navController.navigate(AppRoute.FirstWords(itemIndex))
        }
    }

    val limitMinutes = settings.dailyTimeLimitMinutes
    if (dailyTimeLimitReached && dismissedTimeReminderForMinutes != limitMinutes) {
        AlertDialog(
            onDismissRequest = { dismissedTimeReminderForMinutes = limitMinutes },
            containerColor = AppTheme.colors.surface,
            title = { Text("Time for a Cozy Break!", color = AppTheme.colors.textPrimary) },
            text = {
                Text(
                    text = "You have been learning for $limitMinutes minutes today! Bobo says great job — stretch your arms or drink water, and play more whenever a parent says okay.",
                    color = AppTheme.colors.textSecondary
                )
            },
            confirmButton = {
                Button(onClick = { dismissedTimeReminderForMinutes = limitMinutes }) {
                    Text("Okay, Thanks Bobo!")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dismissedTimeReminderForMinutes = limitMinutes
                        showParentGate = true
                    }
                ) {
                    Text("Parent Controls", color = AppTheme.colors.primary)
                }
            }
        )
    }

    if (showParentGate) {
        ParentGateDialog(
            onSuccess = {
                showParentGate = false
                navController.navigate(AppRoute.ParentDashboard)
            },
            onDismiss = { showParentGate = false }
        )
    }

    val windowInfo = rememberWindowAdaptiveInfo()

    Scaffold(
        containerColor = AppTheme.colors.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(vertical = windowInfo.tvOverscanVerticalPadding + windowInfo.roundVerticalPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.Home,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable<AppRoute.Home> {
                    val continueLearning by sessionViewModel.continueLearningInfo.collectAsStateWithLifecycle()
                    val journeyCompletedCount by sessionViewModel.journeyCompletedCount.collectAsStateWithLifecycle()
                    val dailyJourneySteps by sessionViewModel.dailyJourneySteps.collectAsStateWithLifecycle()
                    val gardenUnlockedCount by sessionViewModel.gardenUnlockedCount.collectAsStateWithLifecycle()
                    HomeScreen(
                        starsCount = totalStars,
                        continueLearning = continueLearning,
                        voiceEnabled = settings.voiceEnabled,
                        voiceActivitiesEnabled = settings.voiceActivitiesEnabled,
                        isEyeComfortActive = themePreference.themeOption == AppThemeOption.EYE_COMFORT,
                        hiddenCategoryIds = settings.hiddenCategoryIds,
                        journeyCompletedCount = journeyCompletedCount,
                        journeyTotalCount = dailyJourneySteps.size,
                        gardenUnlockedCount = gardenUnlockedCount,
                        audioEngine = audioEngine,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onToggleEyeComfort = themeManager::toggleEyeComfort,
                        onContinueLearning = { info -> navigateToCategory(info.category, info.itemIndex) },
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
                        onOpenDrawTrace = { navController.navigate(AppRoute.DrawTrace) },
                        onOpenMathsOperations = { navController.navigate(AppRoute.MathsOperations) },
                        onOpenStoryTime = { navController.navigate(AppRoute.StoryTime) },
                        onOpenFirstWords = { navController.navigate(AppRoute.FirstWords()) },
                        onOpenVoiceLearning = { navController.navigate(AppRoute.VoiceLearning) },
                        onOpenSmartRevision = { navController.navigate(AppRoute.SmartRevision) },
                        onOpenAchievementGarden = { navController.navigate(AppRoute.AchievementGarden) },
                        onOpenDailyJourney = { navController.navigate(AppRoute.DailyJourney) },
                        onOpenGames = { navController.navigate(AppRoute.GamesHub) },
                        onOpenMyStars = { navController.navigate(AppRoute.MyStars) },
                        onOpenParentDashboard = { showParentGate = true },
                        playGreeting = splashFinished
                    )
                }

                composable<AppRoute.EnglishAbcd> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.EnglishAbcd>()
                    EnglishAbcdScreen(
                        initialIndex = route.initialIndex,
                        starsCount = totalStars,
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
                        starsCount = totalStars,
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
                        starsCount = totalStars,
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
                        starsCount = totalStars,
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
                        starsCount = totalStars,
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
                        starsCount = totalStars,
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
                        starsCount = totalStars,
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
                        starsCount = totalStars,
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
                    val itemProgressMap by sessionViewModel.itemProgressMap.collectAsStateWithLifecycle()
                    MyFamilyScreen(
                        initialIndex = route.initialIndex,
                        starsCount = totalStars,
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
                    val itemProgressMap by sessionViewModel.itemProgressMap.collectAsStateWithLifecycle()
                    VehiclesTransportScreen(
                        initialIndex = route.initialIndex,
                        starsCount = totalStars,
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
                    val itemProgressMap by sessionViewModel.itemProgressMap.collectAsStateWithLifecycle()
                    DailyActivitiesHabitsScreen(
                        initialIndex = route.initialIndex,
                        starsCount = totalStars,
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
                    val itemProgressMap by sessionViewModel.itemProgressMap.collectAsStateWithLifecycle()
                    FeelingsEmotionsScreen(
                        initialIndex = route.initialIndex,
                        starsCount = totalStars,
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
                    val itemProgressMap by sessionViewModel.itemProgressMap.collectAsStateWithLifecycle()
                    PhonicsSoundsScreen(
                        initialIndex = route.initialIndex,
                        starsCount = totalStars,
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

                composable<AppRoute.DrawTrace> {
                    DrawTraceScreen(
                        starsCount = totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onModuleVisited = sessionViewModel::recordModuleVisited,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.MathsOperations> {
                    MathsOperationsScreen(
                        starsCount = totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        autoSpeakOnCard = settings.autoSpeakOnCard,
                        audioEngine = audioEngine,
                        onModuleVisited = sessionViewModel::recordModuleVisited,
                        onCardViewed = sessionViewModel::recordCardViewed,
                        onQuizAttempt = { id, cat, correct -> sessionViewModel.recordQuizAttempt(id, cat, correct) },
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.StoryTime> {
                    val storyProgressMap by sessionViewModel.storyProgressMap.collectAsStateWithLifecycle()
                    StoryTimeScreen(
                        starsCount = totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        storyProgressMap = storyProgressMap,
                        onModuleVisited = sessionViewModel::recordModuleVisited,
                        onToggleFavorite = sessionViewModel::toggleStoryFavorite,
                        onStoryPageRead = sessionViewModel::recordStoryPageRead,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.VoiceLearning> {
                    VoiceLearningScreen(
                        starsCount = totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        voiceActivitiesEnabled = settings.voiceActivitiesEnabled,
                        audioEngine = audioEngine,
                        onQuizAttempt = { id, cat, correct -> sessionViewModel.recordQuizAttempt(id, cat, correct) },
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.FirstWords> { backStackEntry ->
                    val route = backStackEntry.toRoute<AppRoute.FirstWords>()
                    val itemProgressMap by sessionViewModel.itemProgressMap.collectAsStateWithLifecycle()
                    FirstWordsScreen(
                        initialIndex = route.initialIndex,
                        starsCount = totalStars,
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

                composable<AppRoute.SmartRevision> {
                    val revisionRecommendations by sessionViewModel.revisionRecommendations.collectAsStateWithLifecycle()
                    SmartRevisionScreen(
                        starsCount = totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        recommendations = revisionRecommendations,
                        onBuildSession = sessionViewModel::buildSmartRevisionSession,
                        onQuizAttempt = { id, cat, correct -> sessionViewModel.recordQuizAttempt(id, cat, correct) },
                        onRevisionCompleted = { id, cat -> sessionViewModel.recordRevisionCompleted(id, cat) },
                        onActivityCompleted = { cat -> sessionViewModel.recordActivityCompleted(cat) },
                        onOpenCategory = { cat -> navigateToCategory(cat, 0) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.AchievementGarden> {
                    val gardenRewards by sessionViewModel.gardenRewards.collectAsStateWithLifecycle()
                    AchievementGardenScreen(
                        starsCount = totalStars,
                        rewards = gardenRewards,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.DailyJourney> {
                    val dailyJourneySteps by sessionViewModel.dailyJourneySteps.collectAsStateWithLifecycle()
                    DailyJourneyScreen(
                        starsCount = totalStars,
                        steps = dailyJourneySteps,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        onOpenCategory = { cat -> navigateToCategory(cat, 0) },
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.GamesHub> {
                    GamesHubScreen(
                        starsCount = totalStars,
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
                        totalStarsCount = totalStars,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onOpenStars = { navController.navigate(AppRoute.MyStars) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.MyStars> {
                    val stats by sessionViewModel.dashboardStats.collectAsStateWithLifecycle()
                    MyStarsScreen(
                        stats = stats,
                        voiceEnabled = settings.voiceEnabled,
                        audioEngine = audioEngine,
                        onToggleVoice = { sessionViewModel.setVoiceEnabled(!settings.voiceEnabled) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<AppRoute.ParentDashboard> {
                    val stats by sessionViewModel.dashboardStats.collectAsStateWithLifecycle()
                    val storyProgressMap by sessionViewModel.storyProgressMap.collectAsStateWithLifecycle()
                    val recentSessions by sessionViewModel.recentSessions.collectAsStateWithLifecycle()
                    val totalSessionsCount by sessionViewModel.totalSessionsCount.collectAsStateWithLifecycle()
                    val revisionRecommendations by sessionViewModel.revisionRecommendations.collectAsStateWithLifecycle()
                    val gardenRewards by sessionViewModel.gardenRewards.collectAsStateWithLifecycle()
                    val favoriteStories = remember(storyProgressMap) {
                        AdvancedCurriculumCatalog.stories.filter { storyProgressMap[it.id]?.isFavorite == true }
                    }
                    ParentDashboardScreen(
                        stats = stats,
                        settings = settings,
                        themePreference = themePreference,
                        totalSessionsCount = totalSessionsCount,
                        recentSessions = recentSessions,
                        recommendations = revisionRecommendations,
                        gardenRewards = gardenRewards,
                        favoriteStories = favoriteStories,
                        onOpenThemeSettings = { navController.navigate(AppRoute.ThemeSettings) },
                        onSetEyeComfortEnabled = themeManager::setEyeComfortEnabled,
                        onStartRevisionSession = { navController.navigate(AppRoute.SmartRevision) },
                        onSetVoiceEnabled = sessionViewModel::setVoiceEnabled,
                        onSetSoundEffectsEnabled = sessionViewModel::setSoundEffectsEnabled,
                        onSetAutoSpeakOnCard = sessionViewModel::setAutoSpeakOnCard,
                        onSetSpeechSpeed = sessionViewModel::setSpeechSpeed,
                        onSetHindiPromptEnabled = sessionViewModel::setHindiPromptEnabled,
                        onSetVoiceActivitiesEnabled = sessionViewModel::setVoiceActivitiesEnabled,
                        onSetAudioVolumePercent = sessionViewModel::setAudioVolumePercent,
                        onSetDailyTimeLimitMinutes = sessionViewModel::setDailyTimeLimitMinutes,
                        onSetCategoryHidden = sessionViewModel::setCategoryHidden,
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

            if (AppTheme.colors.eyeShieldTint.alpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppTheme.colors.eyeShieldTint)
                )
            }
        }
    }
}
