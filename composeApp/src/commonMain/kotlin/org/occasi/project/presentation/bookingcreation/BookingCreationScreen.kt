package org.occasi.project.presentation.bookingcreation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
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
import org.occasi.project.presentation.components.PrimaryButton

private val primary = Color(0xFF962D37)
private val background = Color(0xFFFFF8F7)
private val onSurfaceVariant = Color(0xFF524343)
private val errorColor = Color(0xFFF44336)
private val successColor = Color(0xFF4CAF50)

/**
 * 3-step booking creation screen.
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
        containerColor = background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (state.currentStep) {
                            BookingStep.DATE_TIME -> "Select Date & Time"
                            BookingStep.USER_DETAILS -> "Your Details"
                            BookingStep.PAYMENT_SUMMARY -> "Confirm Booking"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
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
                            contentDescription = "Back",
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
                state.bookingSuccess -> SuccessContent(bookingId = state.bookingId)
                state.isLoading -> LoadingContent()
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // Context header — visible on all steps
                        ContextHeader(state)

                        Spacer(modifier = Modifier.height(8.dp))

                        // Step indicator
                        StepIndicator(currentStep = state.currentStep)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Error banner
                        if (state.error != null) {
                            Text(
                                text = state.error!!,
                                color = errorColor,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Design thumbnail (64×64dp, rounded corners)
            if (state.designImageUrl.isNotBlank()) {
                AsyncImage(
                    model = state.designImageUrl,
                    contentDescription = "${state.designName} preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Image(
                    painter = painterResource(Res.drawable.mehndi_designer_banner),
                    contentDescription = "Design placeholder",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.designName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "by ${state.artistName}",
                    fontSize = 14.sp,
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF0F0FF)
                    ) {
                        Text(
                            text = state.complexity,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF3F51B5),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "₹${state.price}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (state.designId > 0) {
                        Text(
                            text = "View Design",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primary,
                            modifier = Modifier.clickable {
                                AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = state.designId))
                            }
                        )
                    }
                    if (state.artistId > 0) {
                        Text(
                            text = "View Artist Profile",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primary,
                            modifier = Modifier.clickable {
                                AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = state.artistId))
                            }
                        )
                    }
                }
            }
        }
    }
}

// --- Step Indicator ---

@Composable
private fun StepIndicator(currentStep: BookingStep) {
    val steps = listOf("Date/Time", "Details", "Confirm")
    val currentIndex = currentStep.ordinal

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            val isCompleted = index < currentIndex
            val isCurrent = index == currentIndex
            val isActive = isCompleted || isCurrent
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isActive) primary else Color(0xFFE0E0E0),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Step ${index + 1} completed",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) Color.White else onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = if (isActive) primary else onSurfaceVariant
                )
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

    // Compute today's start-of-day millis for disabling past dates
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

    Column {
        Text(
            text = "When would you like your appointment?",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1C1B1F)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Date field — read-only, opens DatePickerDialog on tap
        OutlinedTextField(
            value = state.selectedDate,
            onValueChange = {},
            label = { Text("Date") },
            placeholder = { Text("Tap to select date") },
            isError = state.dateError != null,
            readOnly = true,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true }
        )
        if (state.dateError != null) {
            Text(
                text = state.dateError!!,
                color = errorColor,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Time field — read-only, opens TimePickerDialog on tap
        OutlinedTextField(
            value = state.selectedTime,
            onValueChange = {},
            label = { Text("Time") },
            placeholder = { Text("Tap to select time") },
            isError = state.timeError != null,
            readOnly = true,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showTimePicker = true }
        )
        if (state.timeError != null) {
            Text(
                text = state.timeError!!,
                color = errorColor,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryButton(
            text = "Next",
            onClick = { viewModel.validateAndAdvance() }
        )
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
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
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
            title = { Text("Select Time") },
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
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --- Step 2: User Details ---

@Composable
private fun UserDetailsStep(state: BookingCreationState, viewModel: BookingCreationViewModel) {
    Column {
        Text(
            text = "Tell us about yourself",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1C1B1F)
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = state.customerName,
            onValueChange = { viewModel.updateCustomerName(it) },
            label = { Text("Full Name") },
            isError = state.nameError != null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (state.nameError != null) {
            Text(
                text = state.nameError!!,
                color = errorColor,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.customerPhone,
            onValueChange = { viewModel.updateCustomerPhone(it) },
            label = { Text("Phone Number") },
            placeholder = { Text("10-digit number") },
            isError = state.phoneError != null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (state.phoneError != null) {
            Text(
                text = state.phoneError!!,
                color = errorColor,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.customerEmail,
            onValueChange = { viewModel.updateCustomerEmail(it) },
            label = { Text("Email (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.serviceAddress,
            onValueChange = { viewModel.updateServiceAddress(it) },
            label = { Text("Service Address") },
            isError = state.addressError != null,
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        if (state.addressError != null) {
            Text(
                text = state.addressError!!,
                color = errorColor,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = { viewModel.goBack() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Back", color = primary)
            }
            PrimaryButton(
                text = "Next",
                onClick = { viewModel.validateAndAdvance() },
                modifier = Modifier.weight(1f)
            )
        }
    }
}


// --- Step 3: Payment Summary ---

@Composable
private fun PaymentSummaryStep(state: BookingCreationState, viewModel: BookingCreationViewModel) {
    Column {
        // Booking summary card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Booking Summary",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F)
                )
                Spacer(modifier = Modifier.height(12.dp))

                SummaryRow("Date", state.selectedDate)
                SummaryRow("Time", state.selectedTime)

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = Color(0xFFEEE8E8)
                )

                SummaryRow("Name", state.customerName)
                SummaryRow("Phone", state.customerPhone)
                if (state.customerEmail.isNotBlank()) {
                    SummaryRow("Email", state.customerEmail)
                }
                SummaryRow("Address", state.serviceAddress)

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = Color(0xFFEEE8E8)
                )

                // Design image + details row
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        SummaryRow("Design", state.designName)
                        SummaryRow("Artist", state.artistName)
                        SummaryRow("Complexity", state.complexity)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F)
                    )
                    Text(
                        text = "₹${state.price}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Payment method selection
        Text(
            text = "Payment Method",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1C1B1F)
        )
        Spacer(modifier = Modifier.height(8.dp))

        PaymentOptionCard(
            label = "Pay Online",
            description = "Pay securely via Razorpay",
            isSelected = state.paymentMethod == "ONLINE",
            onClick = { viewModel.updatePaymentMethod("ONLINE") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        PaymentOptionCard(
            label = "Pay After Service",
            description = "Pay the artist after the session",
            isSelected = state.paymentMethod == "PAY_AFTER_SERVICE",
            onClick = { viewModel.updatePaymentMethod("PAY_AFTER_SERVICE") }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = { viewModel.goBack() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Back", color = primary)
            }
            PrimaryButton(
                text = "Confirm Booking",
                onClick = { viewModel.validateAndAdvance() },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = onSurfaceVariant)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1C1B1F)
        )
    }
}

@Composable
private fun PaymentOptionCard(
    label: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFFFF0F0) else Color.White
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) primary else Color(0xFFD7C1C1)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F)
                )
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = primary,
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = primary)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Creating your booking...",
                fontSize = 14.sp,
                color = onSurfaceVariant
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
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success",
                tint = successColor,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Booking Confirmed!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C1B1F)
            )
            if (bookingId != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Booking ID: #$bookingId",
                    fontSize = 14.sp,
                    color = onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton(
                text = "Done",
                onClick = { AppNavigator.goBack() }
            )
        }
    }
}
