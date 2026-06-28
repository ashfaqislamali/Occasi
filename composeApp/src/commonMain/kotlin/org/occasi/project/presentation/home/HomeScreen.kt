package org.occasi.project.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.occasi_logo
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.DesignCard
import org.occasi.project.presentation.components.SmartImage
import org.occasi.project.presentation.components.ArtistCoverImage
import org.occasi.project.presentation.components.ShimmerArtistCard
import org.occasi.project.presentation.components.ShimmerDesignCard
import org.occasi.project.presentation.designs.HennaDesignsUiState
import org.occasi.project.presentation.designs.HennaDesignsViewModel
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.henna.HennaArtistsUiState
import org.occasi.project.presentation.henna.HennaArtistsViewModel
import org.occasi.project.presentation.profile.ProfileUiState
import org.occasi.project.presentation.profile.ProfileViewModel
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.presentation.invitation.InvitationCardsViewModel

@Composable
fun HomeScreen(
    artistsViewModel: HennaArtistsViewModel = koinViewModel(),
    designsViewModel: HennaDesignsViewModel = koinViewModel(),
    invitationCardsViewModel: InvitationCardsViewModel = koinViewModel(),
    profileViewModel: ProfileViewModel = koinViewModel(),
    favouritesViewModel: FavouritesViewModel = koinInject()
) {
    // Collect uiState as Compose state
    val artistsUiState by artistsViewModel.uiState.collectAsState()
    val designsUiState by designsViewModel.uiState.collectAsState()
    val profileUiState by profileViewModel.uiState.collectAsState()
    val favouritesState by favouritesViewModel.favourites.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }
    var isPopupRendered by remember { mutableStateOf(false) }
    var isPopupVisible by remember { mutableStateOf(false) }
    var justDismissed by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(showProfileDialog) {
        if (showProfileDialog) {
            isPopupRendered = true
            kotlinx.coroutines.delay(10)
            isPopupVisible = true
        } else {
            isPopupVisible = false
            kotlinx.coroutines.delay(200)
            isPopupRendered = false
        }
    }

    var showSubscribedMessage by remember { mutableStateOf(false) }
    
    // Define colors
    val primary = Color(0xFF962D37)
    val onPrimary = Color(0xFFD06D60)
    val background = Color(0xFFFFF8F7)
    val onBackground = Color(0xFF221919)
    val surfaceVariant = Color(0xFFF4DDDD)
    val onSurfaceVariant = Color(0xFF524343)
    val WarmRose = Color(0xFFFFF8F7)
    val secondary = Color(0xFF775656)

    var selectedCity by remember { mutableStateOf("") }
    var availableCities by remember { mutableStateOf<List<String>>(emptyList()) }

    // Fetch available cities on first load
    LaunchedEffect(Unit) {
        val result = artistsViewModel.loadAvailableCities()
        if (result.isNotEmpty()) {
            availableCities = result
            if (selectedCity.isEmpty()) {
                selectedCity = result.first()
                artistsViewModel.selectCity(result.first())
            }
        }
    }

    LaunchedEffect(showSubscribedMessage) {
        if (showSubscribedMessage) {
            kotlinx.coroutines.delay(3000)
            showSubscribedMessage = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {
        // 1. Scrollable Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 140.dp)
        ) {
            // Scrollable Top App Bar
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(background)
                        .statusBarsPadding()
                        .height(64.dp)
                        .drawBehind {
                            val strokeWidth = 1.dp.toPx()
                            drawLine(
                                color = surfaceVariant.copy(alpha = 0.2f),
                                start = Offset(0f, size.height - strokeWidth),
                                end = Offset(size.width, size.height - strokeWidth),
                                strokeWidth = strokeWidth
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Logo
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(primary)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(resource = Res.drawable.occasi_logo),
                                contentDescription = "Occasi Logo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }

                        // Right actions (Location & Profile)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            var expandedCityMenu by remember { mutableStateOf(false) }

                            Box {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color(0xFFFFF0F0).copy(alpha = 0.8f))
                                        .border(1.dp, primary.copy(alpha = 0.15f), RoundedCornerShape(999.dp))
                                        .clickable { expandedCityMenu = true }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Location",
                                        tint = primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = selectedCity.ifEmpty { "Mumbai" },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onBackground
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = expandedCityMenu,
                                    onDismissRequest = { expandedCityMenu = false }
                                ) {
                                    availableCities.forEach { city ->
                                        DropdownMenuItem(
                                            text = { Text(city) },
                                            onClick = {
                                                selectedCity = city
                                                artistsViewModel.selectCity(city)
                                                expandedCityMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Profile Trigger icon
                            Box {
                                IconButton(
                                    onClick = {
                                        if (!justDismissed) {
                                            showProfileDialog = !showProfileDialog
                                        }
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFF0F0).copy(alpha = 0.8f))
                                        .border(1.dp, primary.copy(alpha = 0.15f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = UiStrings.Home.PROFILE_CONTENT_DESCRIPTION,
                                        tint = onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                if (isPopupRendered) {
                                    val transition = updateTransition(targetState = isPopupVisible, label = "ProfilePopupTransition")
                                    val popupAlpha by transition.animateFloat(
                                        transitionSpec = { tween(durationMillis = 200) },
                                        label = "ProfilePopupAlpha"
                                    ) { visible ->
                                        if (visible) 1f else 0f
                                    }
                                    val popupScale by transition.animateFloat(
                                        transitionSpec = { tween(durationMillis = 200) },
                                        label = "ProfilePopupScale"
                                    ) { visible ->
                                        if (visible) 1f else 0.8f
                                    }

                                    androidx.compose.ui.window.Popup(
                                        alignment = Alignment.TopEnd,
                                        offset = androidx.compose.ui.unit.IntOffset(
                                            x = 0,
                                            y = with(androidx.compose.ui.platform.LocalDensity.current) { 44.dp.roundToPx() }
                                        ),
                                        onDismissRequest = {
                                            if (showProfileDialog) {
                                                showProfileDialog = false
                                                justDismissed = true
                                                coroutineScope.launch {
                                                    kotlinx.coroutines.delay(150)
                                                    justDismissed = false
                                                }
                                            }
                                        }
                                    ) {
                                        Surface(
                                            shape = BubbleShape(
                                                arrowWidth = 14.dp,
                                                arrowHeight = 9.dp,
                                                arrowOffset = 13.dp,
                                                cornerRadius = 16.dp
                                            ),
                                            color = Color.White,
                                            tonalElevation = 8.dp,
                                            shadowElevation = 8.dp,
                                            border = BorderStroke(1.dp, Color(0xFFFFF0F0)),
                                            modifier = Modifier
                                                .width(220.dp)
                                                .graphicsLayer {
                                                    alpha = popupAlpha
                                                    scaleX = popupScale
                                                    scaleY = popupScale
                                                    transformOrigin = TransformOrigin(1f, 0f)
                                                }
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 9.dp) // Arrow padding
                                                    .padding(16.dp),
                                                horizontalAlignment = Alignment.Start
                                            ) {
                                                // Name (if set)
                                                val name = profileUiState.name
                                                if (name.isNotBlank()) {
                                                    Text(
                                                        text = name,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = onBackground
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                }

                                                // Email (if available)
                                                val email = profileUiState.email
                                                if (email.isNotBlank()) {
                                                    Text(
                                                        text = email,
                                                        fontSize = 13.sp,
                                                        color = onSurfaceVariant
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                }

                                                // Phone number (if available)
                                                val phone = profileUiState.mobileNumber
                                                if (phone.isNotBlank()) {
                                                    Text(
                                                        text = phone,
                                                        fontSize = 13.sp,
                                                        color = onSurfaceVariant
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                }

                                                Spacer(modifier = Modifier.height(8.dp))
                                                androidx.compose.material3.HorizontalDivider(color = Color(0xFFFFF0F0))
                                                Spacer(modifier = Modifier.height(4.dp))

                                                // Logout Row
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            showProfileDialog = false
                                                            profileViewModel.logout()
                                                        }
                                                        .padding(vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                                        contentDescription = null,
                                                        tint = primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Text(
                                                        text = "Logout",
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = primary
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

            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(220.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    SmartImage(
                        data = "https://lh3.googleusercontent.com/aida-public/AB6AXuAq1HDdbLOdfcI41tzdDzsn_WhjzaPWuVEmAx0ebzMkr8BpRFs1Typ_Xz82PO_G-DhrqqK6nEl9pFWNpMt-r3b1WyLFoU02X6lhMdO-K8Q9dEIdmzhtYJUK2Ms7lH7gN3-OtDHU018t91xupCD8-HW2CbH_zusOAQJVW18UFmcFG-Kia6x7qY2xDjrdhEAqJiSFbwUoclgjfAuBCLCN0Lggvpvi298bvj9cJDAYVL2fl-KAEc14L55bqjfaHiG3f-Ujfp9llGoRO64",
                        contentDescription = "Intricate henna patterns banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, primary.copy(alpha = 0.9f))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "Artful Mehndi & Invitations\nfor Every Occasion.",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 28.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Discover the finest artists for your heritage celebrations.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // Top Artists Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = UiStrings.Home.TOP_ARTISTS,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackground
                    )
                    Text(
                        text = "View all",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = primary,
                        modifier = Modifier
                            .clickable { AppNavigator.navigateTo(Screen.HennaArtists) }
                            .padding(4.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            // Top Artists List
            item {
                when (val state = artistsUiState) {
                    is HennaArtistsUiState.Loading -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            repeat(3) {
                                ShimmerArtistCard()
                            }
                        }
                    }
                    is HennaArtistsUiState.Success -> {
                        val artists = state.artists.take(3)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            artists.forEach { artist ->
                                ArtistCard(
                                    id = artist.id,
                                    name = artist.name,
                                    location = artist.location,
                                    rating = artist.rating,
                                    reviews = artist.reviewCount,
                                    startingPrice = artist.startingPrice,
                                    coverImage = artist.coverImage,
                                    isLiked = (ItemType.ARTIST to artist.id) in favouritesState,
                                    onLikeClick = {
                                        favouritesViewModel.toggle(ItemType.ARTIST, artist.id)
                                    },
                                    primary = primary,
                                    onPrimary = onPrimary,
                                    surfaceVariant = surfaceVariant,
                                    onBackground = onBackground,
                                    onSurfaceVariant = onSurfaceVariant
                                )
                            }
                        }
                    }
                    is HennaArtistsUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.message,
                                fontSize = 14.sp,
                                color = onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { artistsViewModel.retry() },
                                colors = ButtonDefaults.buttonColors(containerColor = primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = UiStrings.Home.RETRY,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }

            // Popular Hand Designs Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Popular Hand Henna Designs",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackground
                    )
                    Text(
                        text = "View Gallery",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = primary,
                        modifier = Modifier
                            .clickable { AppNavigator.navigateTo(Screen.AllDesigns(org.occasi.project.domain.model.DesignType.HAND)) }
                            .padding(4.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item {
                when (val state = designsUiState) {
                    is HennaDesignsUiState.Loading -> {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(3) {
                                ShimmerDesignCard()
                            }
                        }
                    }
                    is HennaDesignsUiState.Success -> {
                        val designs = state.designs
                        val handDesigns = designs.filter { it.designType == org.occasi.project.domain.model.DesignType.HAND }
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(handDesigns.take(6)) { design ->
                                DesignCard(
                                    design = design,
                                    isLiked = (ItemType.DESIGN to design.id) in favouritesState,
                                    onLikeClick = {
                                        favouritesViewModel.toggle(ItemType.DESIGN, design.id)
                                    },
                                    modifier = Modifier.width(176.dp)
                                )
                            }
                        }
                    }
                    is HennaDesignsUiState.Error -> {
                        Text(
                            text = state.message,
                            fontSize = 14.sp,
                            color = onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }

            // Popular Feet Designs Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Popular Feet Henna Designs",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackground
                    )
                    Text(
                        text = "View Gallery",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = primary,
                        modifier = Modifier
                            .clickable { AppNavigator.navigateTo(Screen.AllDesigns(org.occasi.project.domain.model.DesignType.FEET)) }
                            .padding(4.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }

            item {
                when (val state = designsUiState) {
                    is HennaDesignsUiState.Loading -> {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(3) {
                                ShimmerDesignCard()
                            }
                        }
                    }
                    is HennaDesignsUiState.Success -> {
                        val designs = state.designs
                        val feetDesigns = designs.filter { it.designType == org.occasi.project.domain.model.DesignType.FEET }
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(feetDesigns.take(6)) { design ->
                                DesignCard(
                                    design = design,
                                    isLiked = (ItemType.DESIGN to design.id) in favouritesState,
                                    onLikeClick = {
                                        favouritesViewModel.toggle(ItemType.DESIGN, design.id)
                                    },
                                    modifier = Modifier.width(176.dp)
                                )
                            }
                        }
                    }
                    is HennaDesignsUiState.Error -> {
                        Text(
                            text = state.message,
                            fontSize = 14.sp,
                            color = onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }

            // Invitation Cards COMING SOON Placeholder Box
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(Color(0xFFFFF0F0).copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                        .border(1.dp, Color(0xFFDDC0BF).copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    // Rotated Coming Soon Ribbon
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 32.dp, y = 12.dp)
                            .graphicsLayer {
                                rotationZ = 45f
                            }
                            .background(primary)
                            .padding(horizontal = 40.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "COMING SOON",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Invitation Cards",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = onBackground
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Tilted Stack of three cards
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Left Card
                            Card(
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(140.dp)
                                    .graphicsLayer {
                                        rotationZ = -12f
                                        translationX = -60.dp.toPx()
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                border = BorderStroke(1.dp, Color(0xFFDDC0BF).copy(alpha = 0.2f))
                            ) {
                                SmartImage(
                                    data = "https://lh3.googleusercontent.com/aida-public/AB6AXuAq1HDdbLOdfcI41tzdDzsn_WhjzaPWuVEmAx0ebzMkr8BpRFs1Typ_Xz82PO_G-DhrqqK6nEl9pFWNpMt-r3b1WyLFoU02X6lhMdO-K8Q9dEIdmzhtYJUK2Ms7lH7gN3-OtDHU018t91xupCD8-HW2CbH_zusOAQJVW18UFmcFG-Kia6x7qY2xDjrdhEAqJiSFbwUoclgjfAuBCLCN0Lggvpvi298bvj9cJDAYVL2fl-KAEc14L55bqjfaHiG3f-Ujfp9llGoRO64",
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().graphicsLayer(alpha = 0.6f)
                                )
                            }

                            // Right Card
                            Card(
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(140.dp)
                                    .graphicsLayer {
                                        rotationZ = 12f
                                        translationX = 60.dp.toPx()
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                border = BorderStroke(1.dp, Color(0xFFDDC0BF).copy(alpha = 0.2f))
                            ) {
                                SmartImage(
                                    data = "https://lh3.googleusercontent.com/aida-public/AB6AXuB5_jMH_PByizd0GpOBulJViLUNLirqVIPuAwlIpJK_j2qcYx9uVrmQPIZmW5SyFQ7gOdGaV6jXR0hOAPERjGVH8bF65iloZVNRu2_d4JgzSKqzM4T6Lg0fiVEIGpqXsXDEbrD7mPh0yHU6Dteig7jLUqkN7dm2RNFOoUUkRnyo32YSuORNB-LgIFi9zohIo3WQqUbCOI97qKOouz1FzYouiEJcusQHzAYhvqNbRS_RywIbJf253Y1TzA-a9NczNWVztjQ4tYtLWT0",
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize().graphicsLayer(alpha = 0.6f)
                                )
                            }

                            // Center Card (On top)
                            Card(
                                modifier = Modifier
                                    .width(100.dp)
                                    .height(140.dp)
                                    .graphicsLayer {
                                        rotationZ = 0f
                                        translationX = 0f
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                                border = BorderStroke(1.dp, Color(0xFFDDC0BF).copy(alpha = 0.3f))
                            ) {
                                SmartImage(
                                    data = "https://lh3.googleusercontent.com/aida-public/AB6AXuBd7N4tReoiJ4Dm4zsl9EqTXYpj43rffCVfX6P-_fiFKvccQ8zC8JAn61ZAt74wA1bLX_JLjkffg50JUGjngdk5EctOwjoE3iFxm_psKhZgrPAGIFJL5RHqtlZxpQmp6QlWcITY0TmdD1F-woNlTeTGB4vMUKy0f5p0Qv8EKasopwCWEjFJP_hhb16IzGJ1WHgA-ztvNJk6IGqqXPb8mZ6YABQTwRueu6iQ8u6dCzxNZAKNwzgVPvCbf9OHlsNm1LNn53u0wKyCzfs",
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "We are focusing on henna artists right now, but premium designs for invitation cards will be available soon. If you are interested, hit the notify me button.",
                            color = onSurfaceVariant,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                showSubscribedMessage = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "Notify Me",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }


        // 3. Subscription snackbar feedback
        if (showSubscribedMessage) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .padding(bottom = 80.dp),
                action = {
                    TextButton(onClick = { showSubscribedMessage = false }) {
                        Text("Dismiss", color = Color.White)
                    }
                }
            ) {
                Text("Subscription registered! We will notify you when invitation cards are launched.")
            }
        }

    }
}

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    textColor: Color = Color(0xFF221919),
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (textColor == Color(0xFF221919)) Color(0xFF775656) else textColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Composable
fun ArtistCard(
    id: Long,
    name: String,
    location: String,
    rating: Float,
    reviews: Int,
    startingPrice: Int,
    coverImage: String,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    primary: Color,
    onPrimary: Color,
    surfaceVariant: Color,
    onBackground: Color,
    onSurfaceVariant: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDDC0BF).copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = id)) }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Image
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    ArtistCoverImage(
                        coverImage = coverImage,
                        contentDescription = "$name profile image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Like Button overlaid
                    IconButton(
                        onClick = onLikeClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(24.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isLiked) primary else onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Details Column
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = onBackground
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = location,
                            fontSize = 14.sp,
                            color = onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFF755A2F),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = rating.toString(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = onBackground
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "($reviews reviews)",
                            fontSize = 11.sp,
                            color = onSurfaceVariant
                        )
                    }
                }
            }

            // Absolute Price aligned to bottom right
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(top = 56.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "FROM",
                    fontSize = 11.sp,
                    color = Color(0xFF775656),
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "₹$startingPrice",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = primary
                )
            }
        }
    }
}

private class BubbleShape(
    private val arrowWidth: Dp = 12.dp,
    private val arrowHeight: Dp = 8.dp,
    private val arrowOffset: Dp = 16.dp,
    private val cornerRadius: Dp = 16.dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val width = size.width
        val height = size.height
        val arrowWidthPx = with(density) { arrowWidth.toPx() }
        val arrowHeightPx = with(density) { arrowHeight.toPx() }
        val arrowOffsetPx = with(density) { arrowOffset.toPx() }
        val radiusPx = with(density) { cornerRadius.toPx() }

        val path = Path().apply {
            moveTo(radiusPx, arrowHeightPx)
            
            // Arrow pointing up
            lineTo(width - arrowOffsetPx - arrowWidthPx, arrowHeightPx)
            lineTo(width - arrowOffsetPx - arrowWidthPx / 2f, 0f)
            lineTo(width - arrowOffsetPx, arrowHeightPx)
            
            lineTo(width - radiusPx, arrowHeightPx)
            
            // Top-right corner
            arcTo(
                rect = Rect(width - radiusPx * 2, arrowHeightPx, width, arrowHeightPx + radiusPx * 2),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            
            lineTo(width, height - radiusPx)
            
            // Bottom-right corner
            arcTo(
                rect = Rect(width - radiusPx * 2, height - radiusPx * 2, width, height),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            
            lineTo(radiusPx, height)
            
            // Bottom-left corner
            arcTo(
                rect = Rect(0f, height - radiusPx * 2, radiusPx * 2, height),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            
            lineTo(0f, arrowHeightPx + radiusPx)
            
            // Top-left corner
            arcTo(
                rect = Rect(0f, arrowHeightPx, radiusPx * 2, arrowHeightPx + radiusPx * 2),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false
            )
            
            close()
        }
        return Outline.Generic(path)
    }
}