package org.occasi.project.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.occasi.project.presentation.components.SmartImage
import org.occasi.project.presentation.components.ArtistCoverImage
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.DesignCard
import org.occasi.project.presentation.components.InvitationCardItem
import org.occasi.project.presentation.components.ShimmerArtistCard
import org.occasi.project.presentation.components.ShimmerDesignCard
import org.occasi.project.presentation.components.ShimmerInvitationCard
import org.occasi.project.presentation.designs.HennaDesignsUiState
import org.occasi.project.presentation.designs.HennaDesignsViewModel
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.henna.HennaArtistsUiState
import org.occasi.project.presentation.henna.HennaArtistsViewModel
import org.occasi.project.presentation.invitation.InvitationCardsUiState
import org.occasi.project.presentation.invitation.InvitationCardsViewModel
import org.occasi.project.presentation.profile.ProfilePopup
import org.occasi.project.presentation.profile.ProfileUiState
import org.occasi.project.presentation.profile.ProfileViewModel
import org.occasi.project.presentation.strings.UiStrings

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
    val invitationCardsUiState by invitationCardsViewModel.uiState.collectAsState()
    val profileUiState by profileViewModel.uiState.collectAsState()

    // Observe favourites state for recomposition when likes change
    val favouritesState by favouritesViewModel.favourites.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }
    
    // Define colors
    val primary = Color(0xFF962D37)
    val onPrimary = Color(0xFFD06D60)
    val background = Color(0xFFFFF8F7)
    val onBackground = Color(0xFF221919)
    val surfaceVariant = Color(0xFFF4DDDD)
    val onSurfaceVariant = Color(0xFF524343)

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

    var likedInvitations by remember { mutableStateOf(setOf<Long>()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(background)
    ) {
        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(primary, onPrimary)
                        )
                    )
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Top Row - Brand Name and Profile
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star, // Use Sparkles icon if available
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = UiStrings.Home.APP_NAME,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = UiStrings.Home.APP_TAGLINE,
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        // Profile Icon with popup
                        Box {
                            IconButton(
                                onClick = { showProfileDialog = true },
                                modifier = Modifier
                                    .background(
                                        color = Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = UiStrings.Home.PROFILE_CONTENT_DESCRIPTION,
                                    tint = Color.White
                                )
                            }

                            ProfilePopup(
                                expanded = showProfileDialog,
                                onDismiss = { showProfileDialog = false },
                                onLogout = {
                                    showProfileDialog = false
                                    profileViewModel.logout()
                                },
                                uiState = profileUiState
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // City Selection Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.3f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = UiStrings.Home.YOUR_LOCATION,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )

                                var expanded by remember { mutableStateOf(false) }

                                Box {
                                    TextButton(
                                        onClick = { expanded = true },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text(
                                            text = selectedCity,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false }
                                    ) {
                                        availableCities.forEach { city ->
                                            DropdownMenuItem(
                                                text = { Text(city) },
                                                onClick = {
                                                    selectedCity = city
                                                    artistsViewModel.selectCity(city)
                                                    expanded = false
                                                }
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

        item { Spacer(modifier = Modifier.height(24.dp)) }

        // Top Artists Section
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = UiStrings.Home.TOP_ARTISTS,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackground
                )
                Text(
                    text = UiStrings.Home.TOP_ARTISTS_SUBTITLE,
                    fontSize = 14.sp,
                    color = onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Artist Cards - Handle loading, success, and error states
        item {
            when (artistsUiState) {
                is HennaArtistsUiState.Loading -> {
                    // Show 3 shimmer cards while loading
                    Column {
                        repeat(3) {
                            ShimmerArtistCard()
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
                is HennaArtistsUiState.Success -> {
                    // Display up to 3 artists from API response
                    val artists = (artistsUiState as HennaArtistsUiState.Success).artists.take(3)
                    Column {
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
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
                is HennaArtistsUiState.Error -> {
                    // Show error message with retry button
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = (artistsUiState as HennaArtistsUiState.Error).message,
                            fontSize = 14.sp,
                            color = onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { artistsViewModel.retry() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primary
                            )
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

        // Browse All Artists Button
        item {
            Button(
                onClick = { AppNavigator.navigateTo(Screen.HennaArtists) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(primary, onPrimary)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = UiStrings.Home.BROWSE_ALL_ARTISTS,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }

        // Popular Hand Designs Section
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "Popular Hand Designs",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackground
                )
                Text(
                    text = "Explore beautiful henna patterns for hands",
                    fontSize = 14.sp,
                    color = onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            when (designsUiState) {
                is HennaDesignsUiState.Loading -> {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(2) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                ShimmerDesignCard()
                                ShimmerDesignCard()
                            }
                        }
                    }
                }
                is HennaDesignsUiState.Success -> {
                    val designs = (designsUiState as HennaDesignsUiState.Success).designs
                    val handDesigns = designs.filter { it.designType == org.occasi.project.domain.model.DesignType.HAND }
                    val chunkedDesigns = handDesigns.take(8).chunked(2)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(chunkedDesigns) { pair ->
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                pair.forEach { design ->
                                    DesignCard(
                                        design = design,
                                        isLiked = (ItemType.DESIGN to design.id) in favouritesState,
                                        onLikeClick = {
                                            favouritesViewModel.toggle(ItemType.DESIGN, design.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                is HennaDesignsUiState.Error -> {
                    Text(
                        text = (designsUiState as HennaDesignsUiState.Error).message,
                        fontSize = 14.sp,
                        color = onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Button(
                onClick = { AppNavigator.navigateTo(Screen.AllDesigns(org.occasi.project.domain.model.DesignType.HAND)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(colors = listOf(primary, onPrimary)),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Browse Hand Designs",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }

        // Popular Feet/Legs Designs Section
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "Popular Feet / Legs Designs",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackground
                )
                Text(
                    text = "Explore elegant feet and leg henna patterns",
                    fontSize = 14.sp,
                    color = onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            when (designsUiState) {
                is HennaDesignsUiState.Loading -> {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(2) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                ShimmerDesignCard()
                                ShimmerDesignCard()
                            }
                        }
                    }
                }
                is HennaDesignsUiState.Success -> {
                    val designs = (designsUiState as HennaDesignsUiState.Success).designs
                    val feetDesigns = designs.filter { it.designType == org.occasi.project.domain.model.DesignType.FEET }
                    val chunkedDesigns = feetDesigns.take(8).chunked(2)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(chunkedDesigns) { pair ->
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                pair.forEach { design ->
                                    DesignCard(
                                        design = design,
                                        isLiked = (ItemType.DESIGN to design.id) in favouritesState,
                                        onLikeClick = {
                                            favouritesViewModel.toggle(ItemType.DESIGN, design.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                is HennaDesignsUiState.Error -> {
                    Text(
                        text = (designsUiState as HennaDesignsUiState.Error).message,
                        fontSize = 14.sp,
                        color = onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Button(
                onClick = { AppNavigator.navigateTo(Screen.AllDesigns(org.occasi.project.domain.model.DesignType.FEET)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(colors = listOf(primary, onPrimary)),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Browse Feet / Legs Designs",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }

        // Invitation Cards Section
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = UiStrings.Home.INVITATION_CARDS,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackground
                )
                Text(
                    text = UiStrings.Home.INVITATION_CARDS_SUBTITLE,
                    fontSize = 14.sp,
                    color = onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Invitation Cards Grid - Handle loading, success, and error states (2-row layout)
        item {
            when (invitationCardsUiState) {
                is InvitationCardsUiState.Loading -> {
                    // Show shimmer cards in 2-row layout while loading
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(4) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ShimmerInvitationCard()
                                ShimmerInvitationCard()
                            }
                        }
                    }
                }
                is InvitationCardsUiState.Success -> {
                    // Display cards in 2-row horizontally scrollable grid
                    val cards = (invitationCardsUiState as InvitationCardsUiState.Success).cards
                    val chunkedCards = cards.chunked(2)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(chunkedCards) { pair ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                pair.forEach { card ->
                                    InvitationCardItem(
                                        card = card,
                                        isLiked = likedInvitations.contains(card.id),
                                        onLikeClick = {
                                            likedInvitations = if (likedInvitations.contains(card.id)) {
                                                likedInvitations - card.id
                                            } else {
                                                likedInvitations + card.id
                                            }
                                        },
                                        onClick = { AppNavigator.navigateTo(Screen.InvitationCardDetailScreen(cardId = card.id)) }
                                    )
                                }
                            }
                        }
                    }
                }
                is InvitationCardsUiState.Error -> {
                    // Show error message with retry button
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = (invitationCardsUiState as InvitationCardsUiState.Error).message,
                            fontSize = 14.sp,
                            color = onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { invitationCardsViewModel.retry() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primary
                            )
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

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Browse All Invitations Button
        item {
            Button(
                onClick = { AppNavigator.navigateTo(Screen.InvitationCards) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(primary, onPrimary)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Browse All Invitation Cards",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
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
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        onClick = { AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = id))},
        border = BorderStroke(1.dp, surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Artist Image with Gradient Border
            Box {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(primary, onPrimary)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(2.dp)
                ) {
                    ArtistCoverImage(
                        coverImage = coverImage,
                        contentDescription = "$name profile image",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                // Like Button
                IconButton(
                    onClick = onLikeClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-8).dp)
                        .size(28.dp)
                        .background(Color.White, CircleShape)
                        .border(1.dp, surfaceVariant, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (isLiked) primary else onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Artist Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackground
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = location,
                        fontSize = 14.sp,
                        color = onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Transparent,
                        modifier = Modifier.background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(primary, onPrimary)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = rating.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "$reviews reviews",
                        fontSize = 12.sp,
                        color = onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "From ₹$startingPrice",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                }
            }
        }
    }
}