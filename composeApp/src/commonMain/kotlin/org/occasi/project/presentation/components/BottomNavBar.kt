package org.occasi.project.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.ic_logo_wordmark
import org.jetbrains.compose.resources.painterResource

// ─── Nav items — order: Home, Search, [Logo], My Orders, Profile ─────────────
enum class NavRoute {
    HOME,
    SEARCH,
    MY_ORDERS,
    PROFILE
}

private data class NavItem(
        val route: NavRoute,
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val label: String,
)

private val NAV_ITEMS =
        listOf(
                NavItem(NavRoute.HOME, Icons.Rounded.Home, "Home"),
                NavItem(NavRoute.SEARCH, Icons.Rounded.Search, "Search"),
                NavItem(NavRoute.MY_ORDERS, Icons.Rounded.ShoppingBag, "My Orders"),
                NavItem(NavRoute.PROFILE, Icons.Rounded.Person, "Profile"),
        )

// ─── Arc shape ───────────────────────────────────────────────────────────────
private class ArcNavShape(
        private val logoRadius: Float,
        private val gap: Float,
        private val shoulderRadius: Float,
) : Shape {
    override fun createOutline(
            size: Size,
            layoutDirection: LayoutDirection,
            density: Density
    ): Outline {
        val cx = size.width / 2f
        val R = logoRadius + gap
        val S = shoulderRadius

        val d = kotlin.math.sqrt(R * R + 2f * R * S)
        val alphaRad = kotlin.math.asin(S / (R + S))
        val alpha = (alphaRad * 180f / kotlin.math.PI).toFloat()

        val path =
                Path().apply {
                    moveTo(0f, 0f)
                    lineTo(cx - d, 0f)

                    // Left shoulder arc
                    arcTo(
                            rect = Rect(cx - d - S, 0f, cx - d + S, 2f * S),
                            startAngleDegrees = 270f,
                            sweepAngleDegrees = 90f - alpha,
                            forceMoveTo = false
                    )

                    // Main cutout arc
                    arcTo(
                            rect = Rect(cx - R, -R, cx + R, R),
                            startAngleDegrees = 180f - alpha,
                            sweepAngleDegrees = 2f * alpha - 180f,
                            forceMoveTo = false
                    )

                    // Right shoulder arc
                    arcTo(
                            rect = Rect(cx + d - S, 0f, cx + d + S, 2f * S),
                            startAngleDegrees = 180f + alpha,
                            sweepAngleDegrees = 90f - alpha,
                            forceMoveTo = false
                    )

                    lineTo(size.width, 0f)
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
        return Outline.Generic(path)
    }
}

// ─── Main composable ─────────────────────────────────────────────────────────
@Composable
fun BrandBottomNavBar(
        currentRoute: NavRoute,
        onNavigate: (NavRoute) -> Unit,
        onLogoClick: () -> Unit,
        modifier: Modifier = Modifier,
) {
    // Theme-aware color tokens
    val navBarColor = MaterialTheme.colorScheme.primary
    val goldRing = MaterialTheme.colorScheme.tertiary

    val logoSize = 72.dp
    val gap = 8.dp // uniform gap around logo inside arc
    val shoulderRadius = 24.dp // smooth shoulder radius for premium look
    val barHeight = 80.dp

    // Retrieve system navigation bar insets to prevent overlapping
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val containerHeight = barHeight + logoSize / 2 + bottomPadding

    val logoRadiusPx =
            with(androidx.compose.ui.platform.LocalDensity.current) { (logoSize / 2).toPx() }
    val gapPx = with(androidx.compose.ui.platform.LocalDensity.current) { gap.toPx() }
    val shoulderRadiusPx =
            with(androidx.compose.ui.platform.LocalDensity.current) { shoulderRadius.toPx() }

    Box(
            modifier = modifier.fillMaxWidth().height(containerHeight),
    ) {
        // Bar with arc cutout extending to the absolute bottom of the screen (behind system nav
        // bar)
        Box(
                modifier =
                        Modifier.fillMaxWidth()
                                .height(barHeight + bottomPadding)
                                .align(Alignment.BottomCenter)
                                .clip(ArcNavShape(logoRadiusPx, gapPx, shoulderRadiusPx))
                                .background(navBarColor),
        ) {
            Row(
                    modifier =
                            Modifier.fillMaxWidth()
                                    .height(barHeight)
                                    .align(Alignment.TopCenter)
                                    .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left side: Home, Search
                NAV_ITEMS.take(2).forEach { item ->
                    NavTabItem(item, item.route == currentRoute) { onNavigate(item.route) }
                }

                // Center spacer for logo
                Spacer(modifier = Modifier.width(logoSize + gap * 2))

                // Right side: My Orders, Profile
                NAV_ITEMS.drop(2).forEach { item ->
                    NavTabItem(item, item.route == currentRoute) { onNavigate(item.route) }
                }
            }
        }

        // Floating logo — center at bar top edge
        Box(
                modifier =
                        Modifier.size(logoSize)
                                .align(Alignment.TopCenter)
                                .shadow(elevation = 6.dp, shape = CircleShape)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, Color.Gray, CircleShape)
                                .clickable { onLogoClick() },
                contentAlignment = Alignment.Center,
        ) {
            Image(
                    painter = painterResource(resource = Res.drawable.ic_logo_wordmark),
                    contentDescription = "Occasi Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
            )
        }
    }
}

// ─── Tab item ─────────────────────────────────────────────────────────────────
@Composable
private fun NavTabItem(item: NavItem, isSelected: Boolean, onClick: () -> Unit) {
    // Theme-aware tab colors
    val selectedIcon = MaterialTheme.colorScheme.primary
    val unselectedIcon = MaterialTheme.colorScheme.background.copy(alpha = 0.6f)
    val selectedBg = MaterialTheme.colorScheme.background

    val iconColor = if (isSelected) selectedIcon else unselectedIcon
    val bg = if (isSelected) selectedBg else Color.Transparent

    Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier =
                    Modifier.clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .clickable(onClick = onClick)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
        )
        Text(
                text = item.label,
                style =
                        MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight =
                                        if (isSelected)
                                                androidx.compose.ui.text.font.FontWeight.Bold
                                        else androidx.compose.ui.text.font.FontWeight.Normal
                        ),
                color = iconColor
        )
    }
}

// ─── Usage ────────────────────────────────────────────────────────────────────
// var current by remember { mutableStateOf(NavRoute.HOME) }
// Scaffold(
//     bottomBar = {
//         BrandBottomNavBar(
//             currentRoute = current,
//             onNavigate   = { current = it },
//             onLogoClick  = { /* open logo screen */ },
//         )
//     }
// ) { ... }
