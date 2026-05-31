package org.occasi.project.presentation.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.occasi.project.theme.primary

/**
 * A reusable step progress indicator showing numbered circles connected by lines.
 * Highlights the current and completed steps using the app's primary color.
 *
 * @param currentStep The current active step (1-indexed)
 * @param totalSteps The total number of steps (default: 3)
 */
@Composable
fun StepProgressIndicator(
    currentStep: Int,
    totalSteps: Int = 3,
    modifier: Modifier = Modifier
) {
    val activeColor = primary
    val inactiveColor = Color.LightGray

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().padding(vertical = 16.dp)
    ) {
        for (step in 1..totalSteps) {
            // Circle for this step
            val isCompleted = step < currentStep
            val isCurrent = step == currentStep
            val circleColor = if (isCompleted || isCurrent) activeColor else inactiveColor

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(circleColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$step",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Connecting line (except after the last step)
            if (step < totalSteps) {
                val lineColor = if (step < currentStep) activeColor else inactiveColor
                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .width(48.dp)
                        .padding(horizontal = 4.dp)
                        .background(lineColor)
                )
            }
        }
    }
}
