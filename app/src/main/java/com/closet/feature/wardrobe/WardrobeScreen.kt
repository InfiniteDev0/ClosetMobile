package com.closet.feature.wardrobe

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.closet.core.theme.ClosetBlack
import com.closet.core.theme.ClosetGray600
import com.closet.core.theme.ClosetWhite
import com.closet.core.theme.OutfitFamily
import com.closet.domain.model.User
import com.closet.feature.auth.AuthViewModel

/**
 * Wardrobe screen — Displays user's closet with navbar and bottom navigation. Assumes user is
 * authenticated; fetches user data from AuthViewModel.
 */
@Composable
fun WardrobeScreen(onSignedOut: () -> Unit, viewModel: AuthViewModel = viewModel()) {
    val user by remember { mutableStateOf(viewModel.getCurrentUser()) } // Use public method

    // Main layout mimicking the React AppLayout
    Column(
            modifier =
                    Modifier.fillMaxSize()
                            .background(Color(0xFFF9FAFB)) // Equivalent to bg-gray-50
                            .padding(12.dp), // px-3 py-3
            verticalArrangement = Arrangement.spacedBy(20.dp) // space-y-5
    ) {
        // Top Navbar
        WardrobeNavbar(user = user, onSignOut = onSignedOut)

        // Page content with transition (placeholder for wardrobe items)
        WardrobePageTransition {
            // TODO: Add wardrobe content here (e.g., grid of clothes)
            Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
            ) {
                Text(
                        text = "Your Wardrobe Items Here",
                        fontFamily = OutfitFamily,
                        fontSize = 18.sp,
                        color = ClosetGray600
                )
            }
        }

        // Bottom Navigation Bar
        WardrobeBottomBar()
    }
}

/** Top Navbar: "Today's Outfit", shopping basket with dot, and user avatar. */
@Composable
private fun WardrobeNavbar(user: User?, onSignOut: () -> Unit) {
    Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
    ) {
        // "Today's Outfit" section
        Row(
                modifier =
                        Modifier.height(40.dp)
                                .background(ClosetWhite, RoundedCornerShape(50))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .shadow(
                                        elevation = 4.dp,
                                        shape = RoundedCornerShape(50)
                                ), // Fixed shadow
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = "Today's Outfit",
                    fontFamily = OutfitFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = ClosetBlack
            )
        }

        // Right side: Shopping basket with dot, and avatar
        Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
            // Shopping basket button with red dot
            Box(
                    modifier =
                            Modifier.size(40.dp)
                                    .background(ClosetBlack, CircleShape)
                                    .clickable { /* TODO: Navigate to cart */},
                    contentAlignment = Alignment.Center
            ) {
                Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = "Shopping Basket",
                        tint = ClosetWhite,
                        modifier = Modifier.size(20.dp)
                )
                // Red dot for notification
                Box(
                        modifier =
                                Modifier.size(8.dp)
                                        .background(Color.Red, CircleShape)
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 4.dp, y = 4.dp)
                )
            }

            // User avatar (from photoUrl or placeholder icon)
            if (user?.photoUrl != null) {
                AsyncImage(
                        model = user.photoUrl,
                        contentDescription = "User Avatar",
                        modifier =
                                Modifier.size(40.dp).clip(CircleShape).clickable {
                                    onSignOut()
                                }, // Click to sign out
                        contentScale = ContentScale.Crop
                )
            } else {
                // Placeholder icon if no photoUrl
                Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "User Avatar Placeholder",
                        tint = ClosetGray600,
                        modifier =
                                Modifier.size(40.dp)
                                        .background(ClosetWhite, CircleShape)
                                        .padding(8.dp)
                                        .clickable { onSignOut() }
                )
            }
        }
    }
}

/** Page transition wrapper (simple animation for content changes). */
@Composable
private fun WardrobePageTransition(content: @Composable () -> Unit) {
    AnimatedContent(
            targetState = Unit, // Placeholder; change based on content key
            transitionSpec = {
                slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(300)
                ) togetherWith
                        slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                                animationSpec = tween(300)
                        )
            },
            label = "PageTransition"
    ) { content() }
}

/** Bottom Navigation Bar: Fixed icons for Wear, Wardrobe, Laundry, Shop, More. */
@Composable
private fun WardrobeBottomBar() {
    // Fixed at bottom using Box with Modifier.fillMaxWidth() and bottom padding
    Box(
            modifier =
                    Modifier.fillMaxWidth()
                            .background(
                                    ClosetWhite,
                                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                            )
                            .border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.6f),
                                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                            )
                            .padding(vertical = 8.dp, horizontal = 20.dp)
    ) {
        Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
        ) {
            val navItems =
                    listOf(
                            NavItem(
                                    "Wear",
                                    Icons.Filled.Star,
                                    isActive = false
                            ), // Sparkles equivalent
                            NavItem(
                                    "Wardrobe",
                                    Icons.Filled.Checkroom,
                                    isActive = true
                            ), // Wardrobe icon
                            NavItem("Laundry", Icons.Filled.LocalLaundryService, isActive = false),
                            NavItem("Shop", Icons.Filled.Store, isActive = false),
                            NavItem("More", Icons.Filled.MoreVert, isActive = false)
                    )

            navItems.forEach { item ->
                Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.clickable { /* TODO: Handle navigation */}
                ) {
                    Icon(
                            imageVector = item.icon,
                            contentDescription = item.name,
                            tint =
                                    if (item.isActive) Color(0xFFFC7962)
                                    else Color.Gray, // Active color
                            modifier = Modifier.size(24.dp)
                    )
                    Text(
                            text = item.name,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (item.isActive) Color(0xFFFC7962) else Color.Gray,
                            textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/** Data class for navigation items. */
data class NavItem(
        val name: String,
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val isActive: Boolean
)