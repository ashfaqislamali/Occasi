package org.occasi.project.presentation.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.presentation.strings.UiStrings

private val primary = Color(0xFF962D37)
private val onSurfaceVariant = Color(0xFF524343)

/**
 * Profile popup that appears near the profile icon on the Home screen.
 * Uses DropdownMenu so it anchors to the icon position.
 *
 * Shows name (if registered), mobile number (if registered), email (if registered),
 * and a Logout button.
 */
@Composable
fun ProfilePopup(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onLogout: () -> Unit,
    uiState: ProfileUiState
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.clip(RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 200.dp, max = 280.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            if (uiState.name.isNotBlank()) {
                Text(
                    text = uiState.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F)
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            if (uiState.mobileNumber.isNotBlank()) {
                Text(
                    text = uiState.mobileNumber,
                    fontSize = 14.sp,
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (uiState.email.isNotBlank()) {
                Text(
                    text = uiState.email,
                    fontSize = 14.sp,
                    color = onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFE0E0E0))
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = primary)
            ) {
                Text(
                    text = UiStrings.Profile.LOGOUT,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
