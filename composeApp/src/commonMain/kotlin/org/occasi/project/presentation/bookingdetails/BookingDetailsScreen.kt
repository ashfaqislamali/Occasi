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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.todayIn
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.theme.White

@Composable
fun BookingFlowScreen() {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = White,
        topBar = {
            AppTopBar(title = "Booking Details", onBack = { AppNavigator.goBack() })
        },
        bottomBar = {
            PrimaryButton(
                text = if (pagerState.currentPage < 2) "Next" else "Complete Booking",
                onClick = {
                    val nextPage = pagerState.currentPage + 1
                    if (nextPage < 3) scope.launch { pagerState.animateScrollToPage(nextPage) }
                    // You can handle booking completion here if needed
                },
                enabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp) // reduced bottom padding
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            StepIndicator(currentStep = pagerState.currentPage, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
            HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                when (page) {
                    0 -> DateTimeStep()
                    1 -> UserDetailsStep()
                    2 -> PaymentStep()
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp), // reduced top and bottom padding
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Price",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "₹ 5,000",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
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
        colors = CardDefaults.cardColors(
            containerColor = White,
        ),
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
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = White,
                    shape = MaterialTheme.shapes.medium
                )
                .padding(vertical = 10.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "\uD83D\uDCDD", // note icon (📝)
                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "The time you select is an approximate arrival time. Your Henna artist may arrive a few minutes earlier or later depending on the day’s schedule. Thank you for your understanding!",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF4A5A6A),
            )
        }
    }
}

@Composable
fun DateTimeStep() {
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var selectedHour by remember { mutableStateOf(12) }
    var selectedMinute by remember { mutableStateOf(0) }
    var isAm by remember { mutableStateOf(true) }
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val daysInMonth = LocalDate(today.year, today.month, 1).run {
        var day = 1
        while (true) {
            try {
                LocalDate(today.year, today.month, day)
                day++
            } catch (e: Exception) {
                break
            }
        }
        day - 1
    }
    val firstDayOfWeek = LocalDate(today.year, today.month, 1).dayOfWeek.isoDayNumber % 7 // 0=Sunday

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Date of Service", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                // Simple Inline Calendar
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
                                    val isSelected = selectedDate == date
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(32.dp)
                                            .background(if (isSelected) Color(0xFF962D37) else Color.Transparent, CircleShape)
                                            .padding(2.dp)
                                            .clickable { selectedDate = date },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "$dateNum",
                                            color = if (isSelected) Color.White else Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        // Use new TimePickerCard
        TimePickerCard(
            selectedHour = selectedHour,
            selectedMinute = selectedMinute,
            isAm = isAm,
            onHourChange = { selectedHour = it },
            onMinuteChange = { selectedMinute = it },
            onAmPmChange = { isAm = it }
        )
        // Use new InfoCard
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
fun UserDetailsStep() {
    Column(horizontalAlignment = Alignment.Start) {
        Text("User Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = "Jane Doe",
            onValueChange = {},
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = "+91 9876543210",
            onValueChange = {},
            label = { Text("Phone Number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = "jane.doe@example.com",
            onValueChange = {},
            label = { Text("Email Address") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Address") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PaymentStep() {
    Column(horizontalAlignment = Alignment.Start) {
        Text("Payment Mode", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))

        var selectedOption by remember { mutableStateOf("Online") }

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = selectedOption == "Online",
                onClick = { selectedOption = "Online" }
            )
            Text("Pay Online")
        }

        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Coupon Code") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = selectedOption == "After",
                onClick = { selectedOption = "After" }
            )
            Text("Pay After Service")
        }

        Spacer(Modifier.height(24.dp))

        // Summary
        Text("Bridal Mehndi", fontWeight = FontWeight.Bold)
        Text("Date: April 15, 2024")
        Text("Time: 05:30 PM")
        Text("Price: ₹ 5,000")
    }
}
