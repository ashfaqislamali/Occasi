package org.occasi.project.presentation.invitation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.serialization.json.Json
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.ic_arrow_back
import occasi.composeapp.generated.resources.invitation_card
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.data.InvitationCard
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.theme.White

@Composable
fun InvitationCardsScreen() {
    val cards = remember { mutableStateListOf<InvitationCard>() }

    LaunchedEffect(Unit) {
        val loaded = loadMockInvitationCards()
        cards.clear()
        cards.addAll(loaded)
    }

    val categorized = cards.groupBy { it.priceRange }

    Scaffold { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).background(White)) {

            Box(modifier = Modifier.padding(16.dp).background(White).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(Res.drawable.ic_arrow_back),
                        contentDescription = null,
                        modifier = Modifier
                            .size(24.dp)
                            .padding(4.dp)
                            .clickable { AppNavigator.goBack() }
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Invitation Cards",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                categorized.forEach { (priceRange, cardsInRange) ->
                    item {
                        if (priceRange == categorized.keys.first()) {
                            Text(
                                text = "Select from exquisite designs\nfor your big day!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.CenterHorizontally)
                            )
                        }

                        Spacer(modifier = Modifier.height(7.dp))

                        Column {
                            Text(
                                text = priceRange,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(cardsInRange.chunked(2)) { cardColumn ->
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(16.dp),
                                    ) {
                                        cardColumn.forEach { card ->
                                            InvitationCardItem(card)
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
fun InvitationCardItem(card: InvitationCard, modifier: Modifier = Modifier) {
    val image = when (card.imageRes) {
        "invite_card_1" -> Res.drawable.invitation_card
        "invite_card_2" -> Res.drawable.invitation_card
        "invite_card_3" -> Res.drawable.invitation_card
        "invite_card_4" -> Res.drawable.invitation_card
        else -> Res.drawable.invitation_card
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        onClick = { AppNavigator.navigateTo(Screen.InvitationCardDetailScreen) },
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                painter = painterResource(image),
                contentDescription = "Card Design",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(250.dp)
                    .height(300.dp)
            )

            Text(
                text = "₹${card.price}",
                color = Color.Black,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(Color(0xFFFFB703), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}


suspend fun loadMockInvitationCards(): List<InvitationCard> {
    val json = Res.readBytes("files/invitation_cards.json").decodeToString()
    println("💡 Loaded JSON: $json")
    return Json.decodeFromString(json)
}
