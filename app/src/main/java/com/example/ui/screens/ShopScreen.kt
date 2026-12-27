package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CosmeticsCatalog
import com.example.data.PremsCatalog
import com.example.data.ShopItemCategory
import com.example.data.ShopItemDefinition
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.avatarVectorForKey
import com.example.ui.components.cardFrameBorder
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LunarGold
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OnLunarGold
import com.example.ui.theme.SuccessMint
import kotlinx.coroutines.delay

@Composable
fun ShopScreen(
    profileState: UiState<UserProfile?>,
    onBuyShopItem: (ShopItemDefinition, (Boolean, String?) -> Unit) -> Unit,
    onEquipShopCosmetic: (ShopItemDefinition, (Boolean, String?) -> Unit) -> Unit = { _, _ -> },
    onRetryProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val profile = (profileState as? UiState.Success)?.data
    val lunarPoints = profile?.lunarPoints ?: 0L
    val unlocked = remember(profile?.unlockedShopItems) {
        profile?.unlockedShopItems?.toSet().orEmpty()
    }

    var currentDateKey by remember { mutableStateOf(PremsCatalog.currentDateKey()) }
    var remainingMs by remember { mutableLongStateOf(PremsCatalog.millisUntilMidnight()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            remainingMs = PremsCatalog.millisUntilMidnight()
            val newKey = PremsCatalog.currentDateKey()
            if (newKey != currentDateKey) {
                currentDateKey = newKey
            }
        }
    }

    // Keep today's bought item visible as "Équipé / Équiper" during the same visit so players get instant feedback
    var sessionBoughtIds by remember(currentDateKey) { mutableStateOf<Set<String>>(emptySet()) }
    val excludedFromPick = remember(unlocked, sessionBoughtIds) { unlocked - sessionBoughtIds }
    val dailyItems = remember(currentDateKey, excludedFromPick) {
        PremsCatalog.dailyRotatingShopItems(
            unlockedIds = excludedFromPick,
            maxItems = 4
        )
    }
    var busyItemId by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    val dailyHeaderTitle = when (s.language) {
        AppLanguage.FR -> "BOUTIQUE DU JOUR"
        AppLanguage.EN -> "DAILY SHOP"
        AppLanguage.FI -> "PÄIVÄN KAUPPA"
    }
    val dailyHeaderSubtitle = when (s.language) {
        AppLanguage.FR -> "4 objets inédits que tu ne possèdes pas encore • Achat en points lunaires"
        AppLanguage.EN -> "4 unowned daily offers • Buy with lunar points"
        AppLanguage.FI -> "4 uutta esinettä joita et vielä omista • Osta kuupisteillä"
    }
    val nextResetLabel = when (s.language) {
        AppLanguage.FR -> "Renouvellement dans ${PremsCatalog.formatCountdown(remainingMs)}"
        AppLanguage.EN -> "Refreshes in ${PremsCatalog.formatCountdown(remainingMs)}"
        AppLanguage.FI -> "Uusiutuu ${PremsCatalog.formatCountdown(remainingMs)} kuluttua"
    }
    val collectionProgress = when (s.language) {
        AppLanguage.FR -> "Collection : ${unlocked.size} / ${PremsCatalog.shopItems.size}"
        AppLanguage.EN -> "Collection: ${unlocked.size} / ${PremsCatalog.shopItems.size}"
        AppLanguage.FI -> "Kokoelma: ${unlocked.size} / ${PremsCatalog.shopItems.size}"
    }
    val dailySectionLabel = when (s.language) {
        AppLanguage.FR -> "Offres disponibles aujourd'hui"
        AppLanguage.EN -> "Available Today"
        AppLanguage.FI -> "Saatavilla tänään"
    }
    val allOwnedTitle = when (s.language) {
        AppLanguage.FR -> "Collection complète !"
        AppLanguage.EN -> "Full Collection Unlocked!"
        AppLanguage.FI -> "Kokoelma täynnä!"
    }
    val allOwnedSubtitle = when (s.language) {
        AppLanguage.FR -> "Tu possèdes déjà tous les objets de la boutique. Retrouve-les dans ton Casier."
        AppLanguage.EN -> "You already own every shop item. Customize your card anytime in your Locker."
        AppLanguage.FI -> "Omistat jo kaikki kaupan esineet. Löydät ne kaapistasi."
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f)
                        ),
                        border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = LunarGold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = dailyHeaderTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = dailyHeaderSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = LunarGold.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, LunarGold.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Stars,
                                            contentDescription = null,
                                            tint = LunarGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = s.lunarPointsBalance(lunarPoints),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = LunarGold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                                ) {
                                    Text(
                                        text = collectionProgress,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = nextResetLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (profileState is UiState.Loading) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = LunarGold,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = s.authLoading,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (profileState is UiState.Error) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = profileState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = onRetryProfile,
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(s.camRetry)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = dailySectionLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (dailyItems.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                            ),
                            border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = SuccessMint,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = allOwnedTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessMint
                                )
                                Text(
                                    text = allOwnedSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(dailyItems, key = { it.id }) { item ->
                        val isOwned = item.id in unlocked
                        val isEquipped = when (item.category) {
                            ShopItemCategory.AVATAR_ICON -> profile?.avatarIcon == item.cosmeticKey && profile.avatarPhotoBase64.isNullOrBlank()
                            ShopItemCategory.BACKDROP -> profile?.appBackdrop == item.cosmeticKey
                            ShopItemCategory.CARD_THEME -> profile?.cardTheme == item.cosmeticKey
                            ShopItemCategory.CARD_FRAME -> profile?.cardFrame == item.cosmeticKey
                        }
                        val canAfford = lunarPoints >= item.price
                        val isBusy = busyItemId == item.id
                        val itemTitle = s.shopItemTitle(item)
                        val rarityColor = Color(item.rarity.hex)

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)
                            ),
                            border = BorderStroke(
                                width = if (isEquipped) 2.dp else 1.25.dp,
                                color = if (isEquipped) SuccessMint else rarityColor.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_item_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShopItemPreview(item = item)

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = itemTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = s.shopItemCategoryLabel(item.category),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = rarityColor.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = item.rarity.label(s.language),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = rarityColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isOwned) s.shopAlreadyOwnedBadge else "${item.price} pts lunaires",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOwned) SuccessMint else LunarGold
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                when {
                                    isEquipped -> {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SuccessMint.copy(alpha = 0.18f),
                                            border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.5f)),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = SuccessMint,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = s.shopEquippedBadge,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SuccessMint,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    isOwned -> {
                                        OutlinedButton(
                                            onClick = {
                                                busyItemId = item.id
                                                onEquipShopCosmetic(item) { ok, msg ->
                                                    busyItemId = null
                                                    snackbarMessage = msg ?: if (ok) s.shopEquippedMsg(itemTitle) else s.shopNotOwnedError
                                                }
                                            },
                                            enabled = busyItemId == null,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.6f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessMint),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("shop_equip_${item.id}")
                                        ) {
                                            if (isBusy) {
                                                CircularProgressIndicator(
                                                    color = SuccessMint,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Text(s.shopEquipBtn, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    else -> {
                                        Button(
                                            onClick = {
                                                if (profile == null) {
                                                    onRetryProfile()
                                                    snackbarMessage = s.authLoading
                                                    return@Button
                                                }
                                                if (!canAfford) {
                                                    snackbarMessage = "${s.shopNotEnoughPoints(item.price)} (${s.lunarPointsBalance(lunarPoints)})"
                                                    return@Button
                                                }
                                                busyItemId = item.id
                                                onBuyShopItem(item) { ok, msg ->
                                                    busyItemId = null
                                                    if (ok) {
                                                        sessionBoughtIds = sessionBoughtIds + item.id
                                                    }
                                                    snackbarMessage = msg ?: if (ok) {
                                                        s.shopPurchasedMsg(itemTitle)
                                                    } else {
                                                        s.shopNotEnoughPoints(item.price)
                                                    }
                                                }
                                            },
                                            enabled = busyItemId == null,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (canAfford) LunarGold else MaterialTheme.colorScheme.surface,
                                                contentColor = if (canAfford) OnLunarGold else LunarGold
                                            ),
                                            border = if (canAfford) null else BorderStroke(1.dp, LunarGold.copy(alpha = 0.45f)),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("shop_buy_${item.id}")
                                        ) {
                                            if (isBusy) {
                                                CircularProgressIndicator(
                                                    color = OnLunarGold,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "${item.price} lun.",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopItemPreview(item: ShopItemDefinition) {
    when (item.category) {
        ShopItemCategory.CARD_THEME -> {
            val spec = CosmeticsCatalog.themeByKey(item.cosmeticKey)
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(spec.topHex), Color(spec.midHex), Color(spec.bottomHex))
                        )
                    )
                    .cardFrameBorder(CosmeticsCatalog.frames.first().copy(primaryHex = spec.accentHex), 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(spec.accentHex))
                )
            }
        }
        ShopItemCategory.CARD_FRAME -> {
            val spec = CosmeticsCatalog.frameByKey(item.cosmeticKey)
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MidnightVoid)
                    .cardFrameBorder(spec, 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(spec.primaryHex),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        ShopItemCategory.AVATAR_ICON -> {
            val spec = CosmeticsCatalog.exclusiveAvatarByKey(item.cosmeticKey)
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color(spec?.bgHex ?: item.secondaryHex)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = avatarVectorForKey(spec?.iconKey ?: item.cosmeticKey),
                    contentDescription = null,
                    tint = Color(spec?.tintHex ?: item.accentHex),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        ShopItemCategory.BACKDROP -> {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(item.accentHex), Color(item.secondaryHex)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Landscape,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
