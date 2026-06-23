package org.occasi.project.presentation.bookingcreation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.mehndi_designer_banner
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.presentation.util.FieldKeys

private val berryRed = Color(0xFF962D37)
private val warmRose = Color(0xFFFFF8F7)
private val outlineColor = Color(0xFF857373)
private val onSurface = Color(0xFF221919)
private val onSurfaceVariant = Color(0xFF574242)
private val outlineVariant = Color(0xFFDDC0BF)
private val blushSurface = Color(0xFFF4DDDD)
private val errorRed = Color(0xFFBA1A1A)
private val successColor = Color(0xFF4CAF50)

/**
 * 3-step booking creation screen redesigned to match layout, theme, and typography standards.
 * Step 1: Date/Time, Step 2: User Details, Step 3: Payment Summary.
 * Displays context header (design, artist, complexity, price) across all steps.
 *
 * Requirements: 11.1, 11.3, 11.5, 12.1, 13.1, 14.1, 14.2
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingCreationScreen(viewModel: BookingCreationViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = warmRose,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (state.currentStep) {
                            BookingStep.DATE_TIME -> UiStrings.Booking.SELECT_DATE_TIME
                            BookingStep.USER_DETAILS -> UiStrings.Booking.YOUR_DETAILS
                            BookingStep.PAYMENT_SUMMARY -> UiStrings.Booking.CONFIRM_BOOKING
                        },
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = berryRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            letterSpacing = (-0.5).sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (state.currentStep == BookingStep.DATE_TIME) {
                            AppNavigator.goBack()
                        } else {
                            viewModel.goBack()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = UiStrings.Components.BACK_CONTENT_DESCRIPTION,
                            tint = berryRed
                        )
                    }
                },
                actions = {
                    Text(
                        text = when (state.currentStep) {
                            BookingStep.DATE_TIME -> "Step 1 of 3"
                            BookingStep.USER_DETAILS -> "Step 2 of 3"
                            BookingStep.PAYMENT_SUMMARY -> "Step 3 of 3"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(end = 16.dp)
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = warmRose.copy(alpha = 0.8f))
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.bookingSuccess -> SuccessContent(bookingId = state.bookingId)
                state.isLoading -> LoadingContent()
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Context header — visible on all steps
                        ContextHeader(state)

                        // Step indicator
                        StepIndicator(currentStep = state.currentStep)

                        // Error banner
                        if (state.error != null) {
                            Text(
                                text = state.error!!,
                                style = MaterialTheme.typography.bodySmall.copy(color = errorRed, fontSize = 13.sp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        // Step content
                        when (state.currentStep) {
                            BookingStep.DATE_TIME -> DateTimeStep(state, viewModel)
                            BookingStep.USER_DETAILS -> UserDetailsStep(state, viewModel)
                            BookingStep.PAYMENT_SUMMARY -> PaymentSummaryStep(state, viewModel)
                        }
                    }
                }
            }
        }
    }
}

// --- Context Header ---

@Composable
private fun ContextHeader(state: BookingCreationState) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        val handDesign = state.handDesign
        val feetDesign = state.feetDesign

        if (handDesign != null && feetDesign != null) {
            // Render Hand Design Card
            SingleDesignContextCard(
                name = handDesign.name,
                imageUrl = handDesign.imageUrl,
                complexity = handDesign.complexity.displayName,
                designId = handDesign.id,
                artistName = state.artistName,
                artistId = state.artistId,
                price = handDesign.startingPrice
            )
            // Render Feet Design Card
            SingleDesignContextCard(
                name = feetDesign.name,
                imageUrl = feetDesign.imageUrl,
                complexity = feetDesign.complexity.displayName,
                designId = feetDesign.id,
                artistName = state.artistName,
                artistId = state.artistId,
                price = feetDesign.startingPrice
            )
        } else {
            // Render single card
            SingleDesignContextCard(
                name = state.designName ?: "",
                imageUrl = state.designImageUrl,
                complexity = state.complexity,
                designId = state.handDesignId ?: state.feetDesignId ?: 0L,
                artistName = state.artistName,
                artistId = state.artistId,
                price = state.price
            )
        }
    }
}

@Composable
private fun SingleDesignContextCard(
    name: String,
    imageUrl: String,
    complexity: String,
    designId: Long,
    artistName: String,
    artistId: Long,
    price: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, outlineColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Design thumbnail (80×80dp, rounded corners)
            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "$name preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Image(
                    painter = painterResource(Res.drawable.mehndi_designer_banner),
                    contentDescription = "Design placeholder",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "₹$price",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = berryRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = UiStrings.byArtist(artistName),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = onSurfaceVariant,
                        fontSize = 14.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFED2D2)
                    ) {
                        Text(
                            text = complexity.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFF7A5858),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (designId > 0) {
                            Text(
                                text = UiStrings.Booking.VIEW_DESIGN,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = berryRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                modifier = Modifier
                                    .clickable {
                                        AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = designId))
                                    }
                            )
                        }
                        Text(text = "|", style = MaterialTheme.typography.bodySmall.copy(color = onSurfaceVariant.copy(alpha = 0.3f)))
                        if (artistId > 0) {
                            Text(
                                text = UiStrings.Booking.VIEW_ARTIST_PROFILE,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = berryRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                modifier = Modifier
                                    .clickable {
                                        AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = artistId))
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Step Indicator ---

@Composable
private fun StepIndicator(currentStep: BookingStep) {
    val steps = listOf(UiStrings.Booking.STEP_DATE_TIME, UiStrings.Booking.STEP_DETAILS, UiStrings.Booking.STEP_CONFIRM)
    val currentIndex = currentStep.ordinal

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            val isCompleted = index < currentIndex
            val isCurrent = index == currentIndex
            val isActive = isCompleted || isCurrent

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = if (isActive) berryRed else Color(0xFFF0DEDE),
                    modifier = Modifier
                        .size(32.dp)
                        .then(
                            if (!isActive) Modifier.border(1.dp, outlineVariant, CircleShape) else Modifier
                        )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = UiStrings.stepCompleted(index + 1),
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isActive) Color.White else onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isActive) berryRed else onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    )
                )
            }

            if (index < steps.size - 1) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(1.dp)
                        .background(if (index < currentIndex) berryRed.copy(alpha = 0.3f) else outlineVariant)
                        .align(Alignment.CenterVertically)
                        .padding(bottom = 16.dp) // Offset to align with circles vertically
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

// --- Step 1: Date/Time ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateTimeStep(state: BookingCreationState, viewModel: BookingCreationViewModel) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val todayMillis = remember {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        today.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= todayMillis
            }
        }
    )

    val timePickerState = rememberTimePickerState()

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(
            text = UiStrings.Booking.WHEN_APPOINTMENT,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = onSurface
            )
        )

        // Date Field (Label Outside)
        Column {
            Text(
                text = UiStrings.Booking.DATE_LABEL,
                style = MaterialTheme.typography.labelMedium.copy(color = onSurfaceVariant, fontWeight = FontWeight.Medium)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.selectedDate,
                onValueChange = {},
                placeholder = {
                    Text(
                        text = UiStrings.Booking.TAP_TO_SELECT_DATE,
                        style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                    )
                },
                isError = state.dateError != null,
                readOnly = true,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable { showDatePicker = true },
                enabled = false, // Prevents keyboard input but maintains clickability on wrapper
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledBorderColor = if (state.dateError != null) errorRed else outlineColor,
                    disabledTextColor = onSurface,
                    disabledContainerColor = Color.White
                )
            )
            AnimatedVisibility(
                visible = state.dateError != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = state.dateError ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = errorRed, fontSize = 12.sp),
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }

        // Time Field (Label Outside)
        Column {
            Text(
                text = UiStrings.Booking.TIME_LABEL,
                style = MaterialTheme.typography.labelMedium.copy(color = onSurfaceVariant, fontWeight = FontWeight.Medium)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.selectedTime,
                onValueChange = {},
                placeholder = {
                    Text(
                        text = UiStrings.Booking.TAP_TO_SELECT_TIME,
                        style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                    )
                },
                isError = state.timeError != null,
                readOnly = true,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clickable { showTimePicker = true },
                enabled = false,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledBorderColor = if (state.timeError != null) errorRed else outlineColor,
                    disabledTextColor = onSurface,
                    disabledContainerColor = Color.White
                )
            )
            AnimatedVisibility(
                visible = state.timeError != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = state.timeError ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = errorRed, fontSize = 12.sp),
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.validateAndAdvance() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = berryRed,
                contentColor = Color.White
            )
        ) {
            Text(
                text = UiStrings.Booking.NEXT,
                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
            )
        }
    }

    // --- Date Picker Dialog ---
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val instant = Instant.fromEpochMilliseconds(millis)
                        val localDate = instant.toLocalDateTime(TimeZone.UTC).date
                        val formatted = "%04d-%02d-%02d".format(
                            localDate.year,
                            localDate.monthNumber,
                            localDate.dayOfMonth
                        )
                        viewModel.updateDate(formatted)
                    }
                    showDatePicker = false
                }) {
                    Text(UiStrings.Dialogs.OK, color = berryRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(UiStrings.Dialogs.CANCEL, color = onSurfaceVariant)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // --- Time Picker Dialog ---
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(UiStrings.Dialogs.SELECT_TIME, style = MaterialTheme.typography.titleMedium.copy(color = berryRed)) },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(onClick = {
                    val formatted = "%02d:%02d".format(
                        timePickerState.hour,
                        timePickerState.minute
                    )
                    viewModel.updateTime(formatted)
                    showTimePicker = false
                }) {
                    Text(UiStrings.Dialogs.OK, color = berryRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(UiStrings.Dialogs.CANCEL, color = onSurfaceVariant)
                }
            }
        )
    }
}

// --- Step 2: User Details ---

@Composable
private fun UserDetailsStep(state: BookingCreationState, viewModel: BookingCreationViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(
            text = UiStrings.Booking.TELL_US_ABOUT_YOURSELF,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = onSurface
            )
        )

        // Full Name Field
        Column {
            Text(
                text = UiStrings.Booking.FULL_NAME,
                style = MaterialTheme.typography.labelMedium.copy(color = onSurfaceVariant, fontWeight = FontWeight.Medium)
            )
            Spacer(modifier = Modifier.height(8.dp))
            val nameErr = state.fieldErrors[FieldKeys.NAME]
            OutlinedTextField(
                value = state.customerName,
                onValueChange = { viewModel.onNameChanged(it) },
                placeholder = {
                    Text(
                        text = "Full Name",
                        style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                    )
                },
                singleLine = true,
                isError = nameErr != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .onFocusChanged { if (!it.isFocused) viewModel.onNameBlur() },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = berryRed,
                    unfocusedBorderColor = outlineColor,
                    errorBorderColor = errorRed,
                    cursorColor = berryRed
                ),
                textStyle = MaterialTheme.typography.bodyMedium
            )
            AnimatedVisibility(
                visible = nameErr != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = nameErr ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = errorRed, fontSize = 12.sp),
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }

        // Phone Number Field
        Column {
            Text(
                text = UiStrings.Booking.PHONE_NUMBER,
                style = MaterialTheme.typography.labelMedium.copy(color = onSurfaceVariant, fontWeight = FontWeight.Medium)
            )
            Spacer(modifier = Modifier.height(8.dp))
            val phoneErr = state.fieldErrors[FieldKeys.PHONE]
            OutlinedTextField(
                value = state.customerPhone,
                onValueChange = { viewModel.onPhoneChanged(it) },
                placeholder = {
                    Text(
                        text = "Phone Number",
                        style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                    )
                },
                singleLine = true,
                isError = phoneErr != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .onFocusChanged { if (!it.isFocused) viewModel.onPhoneBlur() },
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = berryRed,
                    unfocusedBorderColor = outlineColor,
                    errorBorderColor = errorRed,
                    cursorColor = berryRed
                ),
                textStyle = MaterialTheme.typography.bodyMedium
            )
            AnimatedVisibility(
                visible = phoneErr != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = phoneErr ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = errorRed, fontSize = 12.sp),
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }

        // Email Field (Optional)
        Column {
            Text(
                text = UiStrings.Booking.EMAIL_OPTIONAL,
                style = MaterialTheme.typography.labelMedium.copy(color = onSurfaceVariant, fontWeight = FontWeight.Medium)
            )
            Spacer(modifier = Modifier.height(8.dp))
            val emailErr = state.fieldErrors[FieldKeys.EMAIL]
            OutlinedTextField(
                value = state.customerEmail,
                onValueChange = { viewModel.onEmailChanged(it) },
                placeholder = {
                    Text(
                        text = "Email (optional)",
                        style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                    )
                },
                singleLine = true,
                isError = emailErr != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .onFocusChanged { if (!it.isFocused) viewModel.onEmailBlur() },
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = berryRed,
                    unfocusedBorderColor = outlineColor,
                    errorBorderColor = errorRed,
                    cursorColor = berryRed
                ),
                textStyle = MaterialTheme.typography.bodyMedium
            )
            AnimatedVisibility(
                visible = emailErr != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = emailErr ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = errorRed, fontSize = 12.sp),
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }

        // Service Address Field
        Column {
            Text(
                text = UiStrings.Booking.SERVICE_ADDRESS,
                style = MaterialTheme.typography.labelMedium.copy(color = onSurfaceVariant, fontWeight = FontWeight.Medium)
            )
            Spacer(modifier = Modifier.height(8.dp))
            val addressErr = state.fieldErrors[FieldKeys.ADDRESS]
            OutlinedTextField(
                value = state.serviceAddress,
                onValueChange = { viewModel.onAddressChanged(it) },
                placeholder = {
                    Text(
                        text = "Service Address",
                        style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                    )
                },
                singleLine = false,
                maxLines = 3,
                isError = addressErr != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .onFocusChanged { if (!it.isFocused) viewModel.onAddressBlur() },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = berryRed,
                    unfocusedBorderColor = outlineColor,
                    errorBorderColor = errorRed,
                    cursorColor = berryRed
                ),
                textStyle = MaterialTheme.typography.bodyMedium
            )
            AnimatedVisibility(
                visible = addressErr != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = addressErr ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = errorRed, fontSize = 12.sp),
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { viewModel.goBack() },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, Color(0xFF775656)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color(0xFF775656)
                )
            ) {
                Text(
                    text = "Back",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Button(
                onClick = { viewModel.validateAndAdvance() },
                enabled = state.isFormValid,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = berryRed,
                    contentColor = Color.White,
                    disabledContainerColor = berryRed.copy(alpha = 0.4f),
                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    text = UiStrings.Booking.NEXT,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

// --- Step 3: Payment Summary ---

@Composable
private fun PaymentSummaryStep(state: BookingCreationState, viewModel: BookingCreationViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        // Booking summary card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, outlineVariant.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = UiStrings.Booking.BOOKING_SUMMARY,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = onSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                SummaryRow("Date", state.selectedDate)
                SummaryRow("Time", state.selectedTime)

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color(0xFFEEE8E8)
                )

                SummaryRow("Name", state.customerName)
                SummaryRow("Phone", state.customerPhone)
                if (state.customerEmail.isNotBlank()) {
                    SummaryRow("Email", state.customerEmail)
                }
                SummaryRow("Address", state.serviceAddress)

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color(0xFFEEE8E8)
                )

                // Design details row
                if (state.handDesign != null && state.feetDesign != null) {
                    DesignSummaryRow(design = state.handDesign, artistName = state.artistName, artistId = state.artistId)
                    Spacer(modifier = Modifier.height(16.dp))
                    DesignSummaryRow(design = state.feetDesign, artistName = state.artistName, artistId = state.artistId)
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.designImageUrl.isNotBlank()) {
                            AsyncImage(
                                model = state.designImageUrl,
                                contentDescription = "${state.designName} preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else {
                            Image(
                                painter = painterResource(Res.drawable.mehndi_designer_banner),
                                contentDescription = "Design placeholder",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SummaryRow("Design", state.designName ?: "")
                            SummaryRow("Artist", state.artistName)
                            SummaryRow("Complexity", state.complexity)
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color(0xFFEEE8E8)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = UiStrings.Booking.TOTAL,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                    Text(
                        text = "₹${state.price}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = berryRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                }
            }
        }

        // Payment method selection
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = UiStrings.Booking.PAYMENT_METHOD_LABEL,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            PaymentOptionCard(
                label = UiStrings.Booking.PAY_ONLINE,
                description = UiStrings.Booking.PAY_ONLINE_DESC,
                isSelected = state.paymentMethod == "ONLINE",
                isOnline = true,
                onClick = { viewModel.updatePaymentMethod("ONLINE") }
            )
            PaymentOptionCard(
                label = UiStrings.Booking.PAY_AFTER_SERVICE,
                description = UiStrings.Booking.PAY_AFTER_SERVICE_DESC,
                isSelected = state.paymentMethod == "PAY_AFTER_SERVICE",
                isOnline = false,
                onClick = { viewModel.updatePaymentMethod("PAY_AFTER_SERVICE") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { viewModel.goBack() },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(2.dp, Color(0xFF775656)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = Color(0xFF775656)
                )
            ) {
                Text(
                    text = "Back",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Button(
                onClick = { viewModel.validateAndAdvance() },
                modifier = Modifier
                    .weight(2f)
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = berryRed,
                    contentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = UiStrings.Booking.CONFIRM_BOOKING,
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = onSurfaceVariant, fontSize = 13.sp),
            modifier = Modifier.weight(0.3f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            textAlign = TextAlign.End,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = onSurface,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
            modifier = Modifier.weight(0.7f)
        )
    }
}

@Composable
private fun PaymentOptionCard(
    label: String,
    description: String,
    isSelected: Boolean,
    isOnline: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) berryRed else outlineVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(blushSurface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isOnline) Icons.Filled.Payments else Icons.Filled.Handshake,
                    contentDescription = null,
                    tint = if (isOnline) berryRed else Color(0xFF775656),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = onSurfaceVariant,
                        fontSize = 11.sp
                    )
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = UiStrings.Components.SELECTED_CONTENT_DESCRIPTION,
                    tint = berryRed,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// --- Loading & Success states ---

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(color = berryRed)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = UiStrings.Booking.CREATING_BOOKING,
                style = MaterialTheme.typography.bodySmall.copy(color = onSurfaceVariant, fontSize = 14.sp)
            )
        }
    }
}

@Composable
private fun SuccessContent(bookingId: Long?) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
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
                text = UiStrings.Booking.BOOKING_CONFIRMED,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                )
            )
            if (bookingId != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = UiStrings.Booking.bookingId(bookingId),
                    style = MaterialTheme.typography.bodySmall.copy(color = onSurfaceVariant, fontSize = 14.sp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { AppNavigator.goBack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = berryRed,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun DesignSummaryRow(design: org.occasi.project.domain.model.HennaDesign, artistName: String, artistId: Long) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        AsyncImage(
            model = design.imageUrl,
            contentDescription = "${design.name} preview",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = design.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "₹${design.startingPrice}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = berryRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Artist: $artistName",
                    style = MaterialTheme.typography.bodySmall.copy(color = onSurfaceVariant, fontSize = 12.sp)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFED2D2)
                ) {
                    Text(
                        text = design.complexity.name.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF7A5858),
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = UiStrings.Booking.VIEW_DESIGN,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = berryRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier
                        .clickable {
                            AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = design.id))
                        }
                )
                Text(text = "|", style = MaterialTheme.typography.bodySmall.copy(color = onSurfaceVariant.copy(alpha = 0.3f)))
                Text(
                    text = UiStrings.Booking.VIEW_ARTIST_PROFILE,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = berryRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier
                        .clickable {
                            AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = artistId))
                        }
                )
            }
        }
    }
}
