package org.occasi.project.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.arrow_forward
import occasi.composeapp.generated.resources.down_arrow
import occasi.composeapp.generated.resources.invitation_card_banner
import occasi.composeapp.generated.resources.location
import occasi.composeapp.generated.resources.mehndi_designer_banner
import occasi.composeapp.generated.resources.profile
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.home.bottomsheet.CMPBottomSheetContent
import org.occasi.project.theme.DarkCocoa
import org.occasi.project.theme.DeepOceanBlue
import org.occasi.project.theme.MidnightTeal
import org.occasi.project.theme.OliveGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF2F2F2))
                .padding(paddingValues)
        ) {

            var showBottomSheet by remember { mutableStateOf(false) }
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

            if (showBottomSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showBottomSheet = false },
                    sheetState = sheetState,
                    dragHandle = { BottomSheetDefaults.DragHandle() }
                ) {
                    CMPBottomSheetContent()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.location),
                            contentDescription = "Location",
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp).padding(4.dp)
                        )
                        Text(
                            text = "Mumbai",
                            color = Color.Black,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        Icon(
                            painter = painterResource(Res.drawable.down_arrow),
                            contentDescription = "Dropdown",
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp).padding(4.dp)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Image(
                            painter = painterResource(Res.drawable.profile),
                            contentDescription = "Profile",
                            modifier = Modifier
                                .size(37.dp)
                                .clip(CircleShape)
                                .background(Color.Gray)
                                .clickable { showBottomSheet = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Column {
                    ServiceCard(
                        imageRes = Res.drawable.mehndi_designer_banner,
                        label = "Mehndi Designers",
                        labelColor = OliveGold,
                        arrowBgColor = DarkCocoa,
                        onClick = { AppNavigator.navigateTo(Screen.HennaArtists) }
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    ServiceCard(
                        imageRes = Res.drawable.invitation_card_banner,
                        label = "Invitation Cards",
                        labelColor = DeepOceanBlue,
                        arrowBgColor = MidnightTeal,
                        onClick = { AppNavigator.navigateTo(Screen.InvitationCards) }
                    )
                }
            }

            Button(
                onClick = { /* Navigate to profile */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Browse All",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Icon(
                        painter = painterResource(Res.drawable.arrow_forward),
                        contentDescription = "Browse All",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ServiceCard(
    imageRes: DrawableResource,
    label: String,
    labelColor: Color,
    arrowBgColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(180.dp),
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(labelColor)
                    .fillMaxWidth()
                    .padding(vertical = 9.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .weight(.1f)
                        .clip(CircleShape)
                        .background(arrowBgColor)
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.arrow_forward),
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}
