package org.occasi.project.presentation.writereview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings

private val primary = Color(0xFF962D37)
private val background = Color(0xFFFFF8F7)
private val onSurfaceVariant = Color(0xFF524343)
private val errorColor = Color(0xFFF44336)
private val successColor = Color(0xFF4CAF50)
private val goldStar = Color(0xFFFFB800)
private val grayStar = Color(0xFFD0D0D0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteReviewScreen(viewModel: WriteReviewViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = UiStrings.Review.TITLE,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { AppNavigator.goBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = UiStrings.Review.BACK_CONTENT_DESCRIPTION,
                            tint = primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.submitSuccess -> SuccessContent()
                state.isSubmitting -> LoadingContent()
                else -> ReviewFormContent(state, viewModel)
            }
        }
    }
}

@Composable
private fun ReviewFormContent(state: WriteReviewUiState, viewModel: WriteReviewViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Error banner
        if (state.error != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDEDED))
            ) {
                Text(
                    text = state.error,
                    color = errorColor,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Overall rating (required)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = UiStrings.Review.OVERALL_RATING,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F)
                )
                Spacer(modifier = Modifier.height(8.dp))
                StarRatingSelector(
                    rating = state.overallRating,
                    onRatingChanged = { viewModel.setOverallRating(it) },
                    starSize = 36
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Category ratings (optional)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = UiStrings.Review.CATEGORY_RATINGS,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F)
                )
                Spacer(modifier = Modifier.height(12.dp))

                CategoryRatingRow(
                    label = UiStrings.Review.DESIGN_ACCURACY,
                    rating = state.designAccuracyRating,
                    onRatingChanged = { viewModel.setDesignAccuracyRating(it) }
                )
                CategoryRatingRow(
                    label = UiStrings.Review.PRINT_QUALITY,
                    rating = state.printQualityRating,
                    onRatingChanged = { viewModel.setPrintQualityRating(it) }
                )
                CategoryRatingRow(
                    label = UiStrings.Review.PAPER_FEEL,
                    rating = state.paperFeelRating,
                    onRatingChanged = { viewModel.setPaperFeelRating(it) }
                )
                CategoryRatingRow(
                    label = UiStrings.Review.PACKAGING,
                    rating = state.packagingRating,
                    onRatingChanged = { viewModel.setPackagingRating(it) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Review text
        Text(
            text = UiStrings.Review.WRITTEN_REVIEW,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1C1B1F)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = state.reviewText,
            onValueChange = { viewModel.setReviewText(it) },
            label = { Text(UiStrings.Review.SHARE_YOUR_EXPERIENCE) },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Photo upload placeholder
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = UiStrings.Review.ADD_PHOTOS,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = UiStrings.Review.ADD_PHOTOS_CONTENT_DESCRIPTION,
                    tint = onSurfaceVariant,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = UiStrings.Review.PHOTO_UPLOAD_COMING_SOON,
                    fontSize = 12.sp,
                    color = onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Submit button
        PrimaryButton(
            text = UiStrings.Review.SUBMIT_REVIEW,
            onClick = { viewModel.submitReview() },
            enabled = !state.isSubmitting
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun StarRatingSelector(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    starSize: Int = 28
) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = UiStrings.starContentDescription(i),
                tint = if (i <= rating) goldStar else grayStar,
                modifier = Modifier
                    .size(starSize.dp)
                    .clickable { onRatingChanged(i) }
            )
        }
    }
}

@Composable
private fun CategoryRatingRow(
    label: String,
    rating: Int,
    onRatingChanged: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        StarRatingSelector(
            rating = rating,
            onRatingChanged = onRatingChanged,
            starSize = 24
        )
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = primary)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = UiStrings.Review.SUBMITTING_REVIEW,
                fontSize = 14.sp,
                color = onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SuccessContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = UiStrings.Components.SUCCESS_CONTENT_DESCRIPTION,
                tint = successColor,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = UiStrings.Review.REVIEW_SUBMITTED,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C1B1F)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = UiStrings.Review.THANK_YOU_FEEDBACK,
                fontSize = 14.sp,
                color = onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton(
                text = UiStrings.Review.DONE,
                onClick = { AppNavigator.goBack() }
            )
        }
    }
}
