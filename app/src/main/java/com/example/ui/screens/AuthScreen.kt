package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.data.PendingSignupProfile
import com.example.data.PremsCatalog
import com.example.notifications.DailyReminderScheduler
import com.example.ui.components.AvatarCatalog
import com.example.ui.components.AvatarCropDialog
import com.example.ui.components.PlayerAvatar
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.NebulaCyan
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.TwilightOutlineSubtle
import com.example.ui.theme.TwilightSurface
import kotlinx.coroutines.launch

private enum class AuthFlowStage {
    TUTORIAL_LANGUAGE,
    TUTORIAL_SLIDES,
    CHOICE,
    SIGNUP_STEP_1_INFO,
    SIGNUP_STEP_2_AVATAR
}

private data class OnboardingCopy(
    val skip: String,
    val next: String,
    val back: String,
    val start: String,
    val langTitle: String,
    val langSubtitle: String,
    val tutBadge: (Int) -> String,
    val tutTitles: List<String>,
    val tutSubtitles: List<String>,
    val welcomeBadge: String,
    val tagline: String,
    val connecting: String,
    val createAccount: String,
    val signInGoogle: String,
    val stepBadge: (Int) -> String,
    val step1Title: String,
    val step1Sub: String,
    val firstNameLabel: String,
    val pseudoLabel: String,
    val pseudoCounter: (Int) -> String,
    val step2Title: String,
    val step2Sub: String,
    val importPhoto: String,
    val removePhoto: String,
    val photoError: String,
    val finishCreate: String,
    val pseudoRequiredNote: String
)

private fun onboardingCopyFor(lang: AppLanguage): OnboardingCopy = when (lang) {
    AppLanguage.FR -> OnboardingCopy(
        skip = "Passer",
        next = "Suivant",
        back = "Retour",
        start = "Commencer",
        langTitle = "Choisissez votre langue",
        langSubtitle = "Vous pourrez la changer plus tard à tout moment dans les paramètres.",
        tutBadge = { "TUTORIEL • ÉTAPE $it / 3" },
        tutTitles = listOf("Photographiez la Lune", "Classements & Trophées", "Boutique quotidienne"),
        tutSubtitles = listOf(
            "Prenez la Lune en direct 24h/24. Chaque photo est analysée et le premier validé devient le Prems du jour !",
            "Montez dans le classement mondial (Jour, Mois, Année) et débloquez jusqu'à 200 trophées stellaires.",
            "Découvrez la boutique qui change chaque jour et personnalisez votre profil à tout moment dans le Casier."
        ),
        welcomeBadge = "BIENVENUE SUR PREMS",
        tagline = "La course stellaire quotidienne",
        connecting = "Connexion en cours…",
        createAccount = "Créer un compte",
        signInGoogle = "Se connecter (Google)",
        stepBadge = { "Étape $it / 2" },
        step1Title = "Votre pseudo / nom de joueur",
        step1Sub = "Votre pseudo et votre nom de joueur sont identiques et seront conservés dans l'application (14 caractères max).",
        firstNameLabel = "Prénom (facultatif)",
        pseudoLabel = "Pseudo / Nom du joueur (14 car. max) *",
        pseudoCounter = { "$it / 14 caractères" },
        step2Title = "Photo de profil (PP)",
        step2Sub = "Choisissez une icône gratuite ou importez votre propre photo. Elle sera conservée dans l'app jusqu'à un autre changement.",
        importPhoto = "Importer une photo",
        removePhoto = "Retirer",
        photoError = "Impossible d'importer cette image.",
        finishCreate = "Terminer & Créer le compte",
        pseudoRequiredNote = "Ensuite, choisissez votre compte Google uniquement pour sécuriser la création (votre nom Google ne sera pas utilisé)."
    )
    AppLanguage.EN -> OnboardingCopy(
        skip = "Skip",
        next = "Next",
        back = "Back",
        start = "Get started",
        langTitle = "Choose your language",
        langSubtitle = "You can change it later anytime in Settings.",
        tutBadge = { "TUTORIAL • STEP $it / 3" },
        tutTitles = listOf("Photograph the Moon", "Leaderboards & Trophies", "Daily Shop"),
        tutSubtitles = listOf(
            "Snap the Moon live 24/7. Every photo is verified and the first approved player becomes today's Prems!",
            "Climb the global rankings (Day, Month, Year) and unlock up to 200 stellar trophies.",
            "Browse the daily rotating shop and customize your profile anytime in your Locker."
        ),
        welcomeBadge = "WELCOME TO PREMS",
        tagline = "The daily lunar race",
        connecting = "Signing in…",
        createAccount = "Create account",
        signInGoogle = "Sign in (Google)",
        stepBadge = { "Step $it / 2" },
        step1Title = "Your username / player name",
        step1Sub = "Your username and player name are the same and will be kept in the app (14 characters max).",
        firstNameLabel = "First name (optional)",
        pseudoLabel = "Username / Player name (14 chars max) *",
        pseudoCounter = { "$it / 14 characters" },
        step2Title = "Profile picture",
        step2Sub = "Pick a free icon or import your own photo. It will stay in the app until you change it.",
        importPhoto = "Import photo",
        removePhoto = "Remove",
        photoError = "Could not import this image.",
        finishCreate = "Finish & Create account",
        pseudoRequiredNote = "Next, pick your Google account only to secure signup (your Google name will not be used)."
    )
    AppLanguage.FI -> OnboardingCopy(
        skip = "Ohita",
        next = "Seuraava",
        back = "Takaisin",
        start = "Aloita",
        langTitle = "Valitse kieli",
        langSubtitle = "Voit vaihtaa kielen myöhemmin milloin tahansa asetuksissa.",
        tutBadge = { "OPAS • VAIHE $it / 3" },
        tutTitles = listOf("Kuvaa Kuuta", "Tulostaulukot & Palkinnot", "Päivän kauppa"),
        tutSubtitles = listOf(
            "Ota kuva Kuusta milloin vain. Ensimmäinen hyväksytty pelaaja on päivän Prems!",
            "Nouse maailmanlaajuiselle listalle (Päivä, Kuukausi, Vuosi) ja avaa jopa 200 palkintoa.",
            "Tutustu päivittäin vaihtuvaan kauppaan ja muokkaa profiiliasi milloin vain kaapissa."
        ),
        welcomeBadge = "TERVETULOA PREMSIIN",
        tagline = "Päivittäinen kuukilpailu",
        connecting = "Kirjaudutaan…",
        createAccount = "Luo tili",
        signInGoogle = "Kirjaudu (Google)",
        stepBadge = { "Vaihe $it / 2" },
        step1Title = "Nimimerkkisi / pelaajanimesi",
        step1Sub = "Nimimerkkisi ja pelaajanimesi ovat sama asia ja pysyvät sovelluksessa (enintään 14 merkkiä).",
        firstNameLabel = "Etunimi (valinnainen)",
        pseudoLabel = "Nimimerkki / Pelaajanimi (max 14) *",
        pseudoCounter = { "$it / 14 merkkiä" },
        step2Title = "Profiilikuva",
        step2Sub = "Valitse ilmainen kuvake tai tuo oma valokuvasi. Se pysyy sovelluksessa kunnes vaihdat sen.",
        importPhoto = "Tuo valokuva",
        removePhoto = "Poista",
        photoError = "Kuvan tuonti epäonnistui.",
        finishCreate = "Valmis & Luo tili",
        pseudoRequiredNote = "Valitse seuraavaksi Google-tilisi vain kirjautumisen turvaamiseksi (Google-nimeäsi ei käytetä)."
    )
}

@Composable
fun AuthScreen(
    onSignupDraftReady: (PendingSignupProfile?) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val currentAppLang = LocalAppStrings.current.language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var stage by remember { mutableStateOf(AuthFlowStage.TUTORIAL_LANGUAGE) }
    var tutorialPage by remember { mutableIntStateOf(0) }
    var selectedLanguage by remember { mutableStateOf(currentAppLang) }
    val copy = remember(selectedLanguage) { onboardingCopyFor(selectedLanguage) }

    var firstName by remember { mutableStateOf("") }
    var pseudo by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf("moon") }
    var customAvatarB64 by remember { mutableStateOf<String?>(null) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val freeAvatars = remember {
        AvatarCatalog.filter { it.shopItemId == null }.take(8)
    }

    fun buildCurrentDraft(): PendingSignupProfile {
        val cleanPseudo = pseudo.trim().take(PremsCatalog.MAX_PSEUDO_LENGTH)
        return PendingSignupProfile(
            firstName = firstName.trim().ifBlank { cleanPseudo }.take(50),
            pseudo = cleanPseudo,
            avatarIcon = selectedAvatar.ifBlank { "moon" },
            avatarPhotoBase64 = customAvatarB64
        )
    }

    fun persistDraftNow() {
        val draft = buildCurrentDraft()
        onSignupDraftReady(draft)
        scope.launch {
            DailyReminderScheduler.savePendingSignupDraft(context, draft)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pendingCropUri = uri
            errorMessage = null
        }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser != null) {
            onAuthSuccess()
            return@LaunchedEffect
        }
        // Pre-load any previously saved signup draft (pseudo + avatar) so choices persist across restarts
        val savedDraft = DailyReminderScheduler.readPendingSignupDraft(context)
        if (savedDraft != null) {
            firstName = savedDraft.firstName
            pseudo = savedDraft.pseudo
            selectedAvatar = savedDraft.avatarIcon.ifBlank { "moon" }
            customAvatarB64 = savedDraft.avatarPhotoBase64?.takeIf { it.isNotBlank() }
        }
    }

    BackHandler(enabled = stage != AuthFlowStage.TUTORIAL_LANGUAGE) {
        stage = when (stage) {
            AuthFlowStage.TUTORIAL_LANGUAGE -> AuthFlowStage.TUTORIAL_LANGUAGE
            AuthFlowStage.TUTORIAL_SLIDES -> if (tutorialPage > 0) {
                tutorialPage--
                AuthFlowStage.TUTORIAL_SLIDES
            } else {
                AuthFlowStage.TUTORIAL_LANGUAGE
            }
            AuthFlowStage.CHOICE -> AuthFlowStage.TUTORIAL_SLIDES
            AuthFlowStage.SIGNUP_STEP_1_INFO -> AuthFlowStage.CHOICE
            AuthFlowStage.SIGNUP_STEP_2_AVATAR -> AuthFlowStage.SIGNUP_STEP_1_INFO
        }
    }

    fun launchSignupWithGoogle() {
        val draft = buildCurrentDraft()
        isLoading = true
        errorMessage = null
        scope.launch {
            DailyReminderScheduler.savePendingSignupDraft(context, draft)
            onSignupDraftReady(draft)
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = onAuthSuccess,
                onAuthError = { err ->
                    isLoading = false
                    errorMessage = err
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightVoid)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_auth_cosmos),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightVoid.copy(alpha = 0.55f),
                            MidnightVoid.copy(alpha = 0.25f),
                            MidnightVoid.copy(alpha = 0.85f),
                            MidnightVoid
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            when (stage) {
                AuthFlowStage.TUTORIAL_LANGUAGE -> {
                    TutorialLanguageStep(
                        copy = copy,
                        selectedLang = selectedLanguage,
                        onSelectLang = { lang ->
                            selectedLanguage = lang
                            scope.launch {
                                DailyReminderScheduler.saveLanguage(context, lang)
                            }
                        },
                        onNext = {
                            scope.launch {
                                DailyReminderScheduler.saveLanguage(context, selectedLanguage)
                            }
                            stage = AuthFlowStage.TUTORIAL_SLIDES
                        },
                        onSkip = {
                            scope.launch {
                                DailyReminderScheduler.saveLanguage(context, selectedLanguage)
                            }
                            stage = AuthFlowStage.CHOICE
                        }
                    )
                }

                AuthFlowStage.TUTORIAL_SLIDES -> {
                    TutorialStepContent(
                        copy = copy,
                        page = tutorialPage,
                        onNext = {
                            if (tutorialPage < 2) {
                                tutorialPage++
                            } else {
                                stage = AuthFlowStage.CHOICE
                            }
                        },
                        onSkip = { stage = AuthFlowStage.CHOICE }
                    )
                }

                AuthFlowStage.CHOICE -> {
                    AuthChoiceContent(
                        copy = copy,
                        onCreateAccount = {
                            errorMessage = null
                            stage = AuthFlowStage.SIGNUP_STEP_1_INFO
                        },
                        onSignIn = {
                            onSignupDraftReady(null)
                            isLoading = true
                            errorMessage = null
                            scope.launch {
                                DailyReminderScheduler.clearPendingSignupDraft(context)
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = onAuthSuccess,
                                    onAuthError = { err ->
                                        isLoading = false
                                        errorMessage = err
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isLoading = false }
                                )
                            }
                        },
                        isLoading = isLoading,
                        errorMessage = errorMessage
                    )
                }

                AuthFlowStage.SIGNUP_STEP_1_INFO -> {
                    SignupStep1Content(
                        copy = copy,
                        firstName = firstName,
                        onFirstNameChange = { if (it.length <= 50) firstName = it },
                        pseudo = pseudo,
                        onPseudoChange = { if (it.length <= PremsCatalog.MAX_PSEUDO_LENGTH) pseudo = it },
                        onNext = {
                            if (pseudo.isNotBlank()) {
                                persistDraftNow()
                                stage = AuthFlowStage.SIGNUP_STEP_2_AVATAR
                            }
                        },
                        onBack = { stage = AuthFlowStage.CHOICE }
                    )
                }

                AuthFlowStage.SIGNUP_STEP_2_AVATAR -> {
                    SignupStep2Content(
                        copy = copy,
                        pseudo = pseudo,
                        freeAvatars = freeAvatars.map { it.key },
                        selectedAvatar = selectedAvatar,
                        customAvatarB64 = customAvatarB64,
                        onAvatarSelect = {
                            selectedAvatar = it
                            customAvatarB64 = null
                            errorMessage = null
                        },
                        onRemovePhoto = { customAvatarB64 = null },
                        onPickPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onFinish = {
                            errorMessage = null
                            launchSignupWithGoogle()
                        },
                        onBack = { stage = AuthFlowStage.SIGNUP_STEP_1_INFO }
                    )
                }
            }
        }
    }

    pendingCropUri?.let { uri ->
        AvatarCropDialog(
            imageUri = uri,
            onDismiss = { pendingCropUri = null },
            onCropped = { encoded ->
                customAvatarB64 = encoded
                errorMessage = null
                pendingCropUri = null
            },
            onError = {
                errorMessage = copy.photoError
                Toast.makeText(context, copy.photoError, Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun TutorialLanguageStep(
    copy: OnboardingCopy,
    selectedLang: AppLanguage,
    onSelectLang: (AppLanguage) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("onboarding_lang_skip")
            ) {
                Text(copy.skip, color = Color.White.copy(alpha = 0.75f))
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = copy.langTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = LunarGold,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = copy.langSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.75f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(36.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = selectedLang == lang
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) LunarGold.copy(alpha = 0.25f) else TwilightSurface,
                    border = BorderStroke(2.dp, if (selected) LunarGold else TwilightOutlineSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable { onSelectLang(lang) }
                        .testTag("onboarding_lang_${lang.code}")
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = lang.flag, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = lang.nativeLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = LunarGold)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(44.dp))

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = LunarGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_lang_next")
        ) {
            Text(copy.next, style = MaterialTheme.typography.titleMedium, color = OnLunarGold, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TutorialStepContent(
    copy: OnboardingCopy,
    page: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    val icons = listOf(Icons.Rounded.CameraAlt, Icons.Rounded.EmojiEvents, Icons.Rounded.Storefront)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LunarGold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.35f))
            ) {
                Text(
                    text = copy.tutBadge(page + 1),
                    style = MaterialTheme.typography.labelSmall,
                    color = LunarGold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            TextButton(
                onClick = onSkip,
                modifier = Modifier.testTag("onboarding_tutorial_skip")
            ) {
                Text(copy.skip, color = Color.White.copy(alpha = 0.75f))
            }
        }

        Spacer(Modifier.height(48.dp))

        Surface(
            shape = CircleShape,
            color = LunarGold.copy(alpha = 0.15f),
            modifier = Modifier.size(100.dp),
            border = BorderStroke(2.dp, LunarGold.copy(alpha = 0.5f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icons[page],
                    contentDescription = null,
                    tint = LunarGold,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = copy.tutTitles[page],
            style = MaterialTheme.typography.headlineMedium,
            color = LunarGold,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = copy.tutSubtitles[page],
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(56.dp))

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = LunarGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_tutorial_next")
        ) {
            Text(
                text = if (page == 2) copy.start else copy.next,
                style = MaterialTheme.typography.titleMedium,
                color = OnLunarGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AuthChoiceContent(
    copy: OnboardingCopy,
    onCreateAccount: () -> Unit,
    onSignIn: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = LunarGold.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.35f))
        ) {
            Text(
                text = copy.welcomeBadge,
                style = MaterialTheme.typography.labelSmall,
                color = LunarGold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = "PREMS",
            style = MaterialTheme.typography.displayLarge,
            color = LunarGold,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = copy.tagline,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(60.dp))

        if (isLoading) {
            CircularProgressIndicator(color = LunarGold)
            Spacer(Modifier.height(16.dp))
            Text(copy.connecting, color = Color.White)
        } else {
            Button(
                onClick = onCreateAccount,
                colors = ButtonDefaults.buttonColors(containerColor = LunarGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("auth_create_account_button")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = OnLunarGold)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = copy.createAccount,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnLunarGold,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = onSignIn,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.5.dp, LunarGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("auth_google_signin_button")
            ) {
                Icon(Icons.Rounded.Login, contentDescription = null, tint = LunarGold)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = copy.signInGoogle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (errorMessage != null) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = errorMessage,
                color = ErrorCoral,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SignupStep1Content(
    copy: OnboardingCopy,
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    pseudo: String,
    onPseudoChange: (String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(4.dp))
                Text(copy.back, color = Color.White)
            }
            Text(copy.stepBadge(1), color = LunarGold, style = MaterialTheme.typography.labelMedium)
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = copy.step1Title,
            style = MaterialTheme.typography.headlineSmall,
            color = LunarGold,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = copy.step1Sub,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.72f)
        )

        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = firstName,
            onValueChange = onFirstNameChange,
            label = { Text(copy.firstNameLabel) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_firstname_input")
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = pseudo,
            onValueChange = { if (it.length <= PremsCatalog.MAX_PSEUDO_LENGTH) onPseudoChange(it) },
            label = { Text(copy.pseudoLabel) },
            singleLine = true,
            supportingText = {
                Text(copy.pseudoCounter(pseudo.length), color = Color.White.copy(alpha = 0.65f))
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_pseudo_input")
        )

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = onNext,
            enabled = pseudo.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = LunarGold),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("signup_step1_next")
        ) {
            Text(copy.next, style = MaterialTheme.typography.titleMedium, color = OnLunarGold, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SignupStep2Content(
    copy: OnboardingCopy,
    pseudo: String,
    freeAvatars: List<String>,
    selectedAvatar: String,
    customAvatarB64: String?,
    onAvatarSelect: (String) -> Unit,
    onRemovePhoto: () -> Unit,
    onPickPhoto: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    onFinish: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(4.dp))
                Text(copy.back, color = Color.White)
            }
            Text(copy.stepBadge(2), color = LunarGold, style = MaterialTheme.typography.labelMedium)
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = copy.step2Title,
            style = MaterialTheme.typography.headlineSmall,
            color = LunarGold,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = copy.step2Sub,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        // Live Avatar Preview (shows imported photo or chosen icon)
        PlayerAvatar(
            displayName = pseudo.ifBlank { "P" },
            photoUrl = null,
            avatarIcon = selectedAvatar,
            avatarPhotoBase64 = customAvatarB64,
            size = 92.dp,
            borderColor = LunarGold
        )

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onPickPhoto,
                border = BorderStroke(1.5.dp, NebulaCyan.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = NebulaCyan),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("signup_import_photo_button")
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(copy.importPhoto, fontWeight = FontWeight.Bold, maxLines = 1)
            }
            if (customAvatarB64 != null) {
                OutlinedButton(
                    onClick = onRemovePhoto,
                    border = BorderStroke(1.5.dp, ErrorCoral.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("signup_remove_photo_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = copy.removePhoto)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        freeAvatars.chunked(4).forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowKeys.forEach { key ->
                    val spec = AvatarCatalog.firstOrNull { it.key == key } ?: return@forEach
                    val isSelected = customAvatarB64 == null && selectedAvatar == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) spec.tint.copy(alpha = 0.25f) else spec.bgColor.copy(alpha = 0.9f))
                            .clickable { onAvatarSelect(key) }
                            .testTag("signup_avatar_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) spec.tint else TwilightOutlineSubtle
                            ),
                            modifier = Modifier.matchParentSize()
                        ) {}
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = key,
                            tint = spec.tint,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                repeat(4 - rowKeys.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = ErrorCoral,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = copy.pseudoRequiredNote,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.65f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LunarGold)
            }
        } else {
            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = LunarGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("signup_finish_button")
            ) {
                Text(copy.finishCreate, style = MaterialTheme.typography.titleMedium, color = OnLunarGold, fontWeight = FontWeight.Bold)
            }
        }
    }
}
