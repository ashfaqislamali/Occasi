package org.occasi.project.presentation.bookingdetails

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.todayIn
import org.occasi.project.common.formatAsPrice
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.White

@Composable
fun BookingFlowScreen(viewModel: BookingViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = White,
        topBar = {
            AppTopBar(
                title = UiStrings.Booking.BOOKING_DETAILS,
                onBack = {
                    if (uiState.currentStep > 0) {
                        viewModel.previousStep()
                    } else {
                        AppNavigator.goBack()
                    }
                }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Error message
                if (uiState.error != null) {
                    Text(
                        text = uiState.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                PrimaryButton(
                    text = if (uiState.currentStep < 2) UiStrings.Booking.NEXT else UiStrings.Booking.COMPLETE_BOOKING,
                    onClick = {
                        if (uiState.currentStep < 2) {
                            viewModel.nextStep()
                        } else {
                            viewModel.submitBooking()
                        }
                    },
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(Modifier.height(24.dp))
                StepIndicator(currentStep = uiState.currentStep, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(24.dp))
                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.currentStep) {
                        0 -> DateTimeStep(
                            selectedDate = uiState.selectedDate,
                            selectedHour = uiState.selectedHour,
                            selectedMinute = uiState.selectedMinute,
                            isAm = uiState.isAm,
                            fieldErrors = uiState.fieldErrors,
                            onDateSelected = { viewModel.selectDate(it) },
                            onHourChange = { viewModel.selectTime(it, uiState.selectedMinute, uiState.isAm) },
                            onMinuteChange = { viewModel.selectTime(uiState.selectedHour, it, uiState.isAm) },
                            onAmPmChange = { viewModel.selectTime(uiState.selectedHour, uiState.selectedMinute, it) }
                        )
                        1 -> UserDetailsStep(
                            name = uiState.customerName,
                            phone = uiState.customerPhone,
                            email = uiState.customerEmail,
                            address = uiState.serviceAddress,
                            fieldErrors = uiState.fieldErrors,
                            onNameChange = { viewModel.setName(it) },
                            onPhoneChange = { viewModel.setPhone(it) },
                            onEmailChange = { viewModel.setEmail(it) },
                            onAddressChange = { viewModel.setAddress(it) }
                        )
                        2 -> PaymentStep(
                            paymentMethod = uiState.paymentMethod,
                            designName = uiState.designName,
                            artistName = uiState.artistName,
                            price = uiState.price,
                            selectedDate = uiState.selectedDate,
                            selectedHour = uiState.selectedHour,
                            selectedMinute = uiState.selectedMinute,
                            isAm = uiState.isAm,
                            onPaymentMethodSelected = { viewModel.selectPaymentMethod(it) }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Price",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = uiState.price.formatAsPrice(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Loading overlay
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}


@Composable
fun StepIndicator(currentStep: Int, modifier: Modifier = Modifier) {
    val primary = Color(0xFF962D37)
    val inactive = Color.LightGray
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        repeat(3) { index ->
            if (index > 0) {
                val lineColor = if (currentStep >= index) primary else inactive
                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .width(58.dp)
                        .padding(horizontal = 6.dp)
                        .background(lineColor)
                )
            }
            val isMiddle = index == 1
            val circleSize = if (isMiddle) 32.dp else 20.dp
            val circleColor = when {
                currentStep > index -> primary
                currentStep == index -> primary
                else -> inactive
            }
            Box(
                modifier = Modifier
                    .size(circleSize)
                    .background(circleColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isMiddle) {
                    Text(
                        text = "${currentStep + 1}",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TimePickerCard(
    selectedHour: Int,
    selectedMinute: Int,
    isAm: Boolean,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onAmPmChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = White),
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(bottom = 16.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DropdownMenuBox(
                        value = selectedHour,
                        range = 1..12,
                        onValueChange = onHourChange,
                        label = "Hour"
                    )
                    Text(":", Modifier.padding(horizontal = 4.dp))
                    DropdownMenuBox(
                        value = selectedMinute,
                        range = 0..59,
                        onValueChange = onMinuteChange,
                        label = "Minute",
                        format = { it.toString().padStart(2, '0') }
                    )
                }
                Row(
                    Modifier
                        .background(Color(0xFFE0E0E0), shape = CircleShape)
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val selectedColor = MaterialTheme.colorScheme.primary
                    val unselectedColor = Color.Transparent
                    Text(
                        text = "AM",
                        modifier = Modifier
                            .background(if (isAm) selectedColor else unselectedColor, shape = CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clickable { onAmPmChange(true) },
                        color = if (isAm) Color.White else Color.Black,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "PM",
                        modifier = Modifier
                            .background(if (!isAm) selectedColor else unselectedColor, shape = CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clickable { onAmPmChange(false) },
                        color = if (!isAm) Color.White else Color.Black,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun InfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = White, shape = MaterialTheme.shapes.medium)
                .padding(vertical = 10.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "\uD83D\uDCDD",
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = UiStrings.Booking.TIME_INFO,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF4A5A6A),
            )
        }
    }
}


@Composable
fun DateTimeStep(
    selectedDate: LocalDate?,
    selectedHour: Int,
    selectedMinute: Int,
    isAm: Boolean,
    fieldErrors: Map<String, String>,
    onDateSelected: (LocalDate) -> Unit,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onAmPmChange: (Boolean) -> Unit
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val daysInMonth = run {
        var day = 1
        while (true) {
            try {
                LocalDate(today.year, today.month, day)
                day++
            } catch (_: Exception) {
                break
            }
        }
        day - 1
    }
    val firstDayOfWeek = LocalDate(today.year, today.month, 1).dayOfWeek.isoDayNumber % 7

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(UiStrings.Booking.DATE_OF_SERVICE, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                Column(Modifier.padding(8.dp)) {
                    Text("${today.month} ${today.year}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                            Text(it, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    val totalCells = daysInMonth + firstDayOfWeek
                    for (week in 0 until ((totalCells + 6) / 7)) {
                        Row(Modifier.fillMaxWidth()) {
                            for (day in 0..6) {
                                val cell = week * 7 + day
                                if (cell < firstDayOfWeek || cell >= daysInMonth + firstDayOfWeek) {
                                    Box(Modifier.weight(1f).height(32.dp)) {}
                                } else {
                                    val dateNum = cell - firstDayOfWeek + 1
                                    val date = LocalDate(today.year, today.month, dateNum)
                                    val isPast = date < today
                                    val isSelected = selectedDate == date
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(32.dp)
                                            .background(
                                                when {
                                                    isSelected -> Color(0xFF962D37)
                                                    else -> Color.Transparent
                                                },
                                                CircleShape
                                            )
                                            .padding(2.dp)
                                            .clickable(enabled = !isPast) { onDateSelected(date) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "$dateNum",
                                            color = when {
                                                isSelected -> Color.White
                                                isPast -> Color.LightGray
                                                else -> Color.Black
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // Inline date error
                if (fieldErrors.containsKey("date")) {
                    Text(
                        text = fieldErrors["date"] ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                    )
                }
            }
        }
        TimePickerCard(
            selectedHour = selectedHour,
            selectedMinute = selectedMinute,
            isAm = isAm,
            onHourChange = onHourChange,
            onMinuteChange = onMinuteChange,
            onAmPmChange = onAmPmChange
        )
        InfoCard()
    }
}

@Composable
fun DropdownMenuBox(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    label: String,
    format: (Int) -> String = { it.toString() }
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = format(value),
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            modifier = Modifier.width(80.dp).clickable { expanded = true }
        )
        androidx.compose.material3.DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            range.forEach {
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(format(it)) },
                    onClick = {
                        onValueChange(it)
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun UserDetailsStep(
    name: String,
    phone: String,
    email: String,
    address: String,
    fieldErrors: Map<String, String>,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onAddressChange: (String) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        Text(UiStrings.Booking.USER_DETAILS, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(UiStrings.Booking.NAME_LABEL) },
            isError = fieldErrors.containsKey("name"),
            supportingText = if (fieldErrors.containsKey("name")) {
                { Text(fieldErrors["name"] ?: "", color = MaterialTheme.colorScheme.error) }
            } else null,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = { Text(UiStrings.Booking.PHONE_NUMBER_LABEL) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            isError = fieldErrors.containsKey("phone"),
            supportingText = if (fieldErrors.containsKey("phone")) {
                { Text(fieldErrors["phone"] ?: "", color = MaterialTheme.colorScheme.error) }
            } else null,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text(UiStrings.Booking.EMAIL_ADDRESS_LABEL) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = address,
            onValueChange = onAddressChange,
            label = { Text(UiStrings.Booking.ADDRESS_LABEL) },
            isError = fieldErrors.containsKey("address"),
            supportingText = if (fieldErrors.containsKey("address")) {
                { Text(fieldErrors["address"] ?: "", color = MaterialTheme.colorScheme.error) }
            } else null,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PaymentStep(
    paymentMethod: PaymentMethod,
    designName: String,
    artistName: String,
    price: Int,
    selectedDate: LocalDate?,
    selectedHour: Int,
    selectedMinute: Int,
    isAm: Boolean,
    onPaymentMethodSelected: (PaymentMethod) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        Text(UiStrings.Booking.PAYMENT_MODE, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = paymentMethod == PaymentMethod.ONLINE,
                onClick = { onPaymentMethodSelected(PaymentMethod.ONLINE) }
            )
            Text(UiStrings.Booking.PAY_ONLINE)
        }

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = paymentMethod == PaymentMethod.PAY_AFTER_SERVICE,
                onClick = { onPaymentMethodSelected(PaymentMethod.PAY_AFTER_SERVICE) }
            )
            Text(UiStrings.Booking.PAY_AFTER_SERVICE)
        }

        Spacer(Modifier.height(24.dp))

        // Booking summary
        if (designName.isNotBlank()) {
            Text(designName, fontWeight = FontWeight.Bold)
        }
        if (artistName.isNotBlank()) {
            Text("Artist: $artistName", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
        if (selectedDate != null) {
            Text("Date: $selectedDate")
        }
        val amPmLabel = if (isAm) "AM" else "PM"
        Text("Time: ${selectedHour.toString().padStart(2, '0')}:${selectedMinute.toString().padStart(2, '0')} $amPmLabel")
        Text("Price: ${price.formatAsPrice()}", fontWeight = FontWeight.Bold)
    }
}
