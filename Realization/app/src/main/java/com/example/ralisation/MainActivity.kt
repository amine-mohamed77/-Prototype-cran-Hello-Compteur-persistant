// MainActivity.kt
package com.example.ralisation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.ceil

// Time Slot Configuration
data class TimeSlot(
    val label: String,
    val startHour: Int,
    val startMin: Int,
    val endHour: Int,
    val endMin: Int,
    val rate: Double
)

val TIME_SLOTS = listOf(
    TimeSlot("Night", 0, 0, 7, 59, 4.0),
    TimeSlot("Day", 8, 0, 18, 59, 8.0),
    TimeSlot("Evening", 19, 0, 23, 59, 6.0)
)

// Calculation Result
data class CalculationResult(
    val startTime: String,
    val endTime: String,
    val totalDuration: Int, // in minutes
    val breakdown: List<SlotBreakdown>,
    val totalCost: Double,
    val roundingMode: RoundingMode,
    val timestamp: String
)

data class SlotBreakdown(
    val slot: String,
    val duration: Int, // in minutes
    val cost: Double,
    val rate: Double
)

enum class RoundingMode {
    PROPORTIONAL,
    HOUR_STARTED
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ParkingFeeCalculatorApp()
            }
        }
    }
}

@Composable
fun ParkingFeeCalculatorApp() {
    var startTime by remember { mutableStateOf("09:30") }
    var endTime by remember { mutableStateOf("11:05") }
    var roundingMode by remember { mutableStateOf(RoundingMode.PROPORTIONAL) }
    var result by remember { mutableStateOf<CalculationResult?>(null) }
    var history by remember { mutableStateOf<List<CalculationResult>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF4F46E5)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "ParkingFee Calculator",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Calculate parking rates by time slot",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Time Slots Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Time Slots & Rates",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
                Spacer(modifier = Modifier.height(12.dp))

                TIME_SLOTS.forEach { slot ->
                    TimeSlotCard(slot)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Input Form
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Start Time
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = { Text("Start Time (HH:MM)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // End Time
                OutlinedTextField(
                    value = endTime,
                    onValueChange = { endTime = it },
                    label = { Text("End Time (HH:MM)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Rounding Mode
                Text(
                    text = "Rounding Mode",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF6B7280)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = roundingMode == RoundingMode.PROPORTIONAL,
                        onClick = { roundingMode = RoundingMode.PROPORTIONAL },
                        label = { Text("Proportional") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = roundingMode == RoundingMode.HOUR_STARTED,
                        onClick = { roundingMode = RoundingMode.HOUR_STARTED },
                        label = { Text("Hour Started") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Calculate Button
                Button(
                    onClick = {
                        val calcResult = calculateParkingFee(startTime, endTime, roundingMode)
                        if (calcResult != null) {
                            result = calcResult
                            history = (listOf(calcResult) + history).take(3)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5))
                ) {
                    Text("Calculate Parking Fee", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Result Display
        result?.let { res ->
            Spacer(modifier = Modifier.height(16.dp))
            ResultCard(res)
        }

        // History
        if (history.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            HistoryCard(history)
        }
    }
}

@Composable
fun TimeSlotCard(slot: TimeSlot) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = slot.label,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4F46E5)
                )
                Text(
                    text = "${String.format("%02d:%02d", slot.startHour, slot.startMin)} - " +
                            "${String.format("%02d:%02d", slot.endHour, slot.endMin)}",
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }
            Text(
                text = "${slot.rate.toInt()} MAD/h",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF4F46E5)
            )
        }
    }
}

@Composable
fun ResultCard(result: CalculationResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Calculation Result",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Summary
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Period:", fontSize = 12.sp, color = Color(0xFF6B7280))
                        Text(
                            "${result.startTime} → ${result.endTime}",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Duration:", fontSize = 12.sp, color = Color(0xFF6B7280))
                        Text(
                            formatDuration(result.totalDuration),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mode:", fontSize = 12.sp, color = Color(0xFF6B7280))
                        Text(
                            if (result.roundingMode == RoundingMode.PROPORTIONAL) "Proportional" else "Hour Started",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Breakdown
            Text(
                text = "Breakdown by Slot:",
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF374151)
            )
            Spacer(modifier = Modifier.height(8.dp))

            result.breakdown.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = item.slot,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4F46E5)
                            )
                            Text(
                                text = "${formatDuration(item.duration)} × ${item.rate.toInt()} MAD/h",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                        Text(
                            text = "${String.format("%.2f", item.cost)} MAD",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF4F46E5)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Total
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Amount",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "${String.format("%.2f", result.totalCost)} MAD",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun HistoryCard(history: List<CalculationResult>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Recent Calculations",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
            Spacer(modifier = Modifier.height(12.dp))

            history.forEach { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${item.startTime} → ${item.endTime}",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${formatDuration(item.totalDuration)} • ${item.timestamp}",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                        Text(
                            text = "${String.format("%.2f", item.totalCost)} MAD",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

// Utility Functions
fun parseTime(timeStr: String): Pair<Int, Int>? {
    return try {
        val parts = timeStr.split(":")
        if (parts.size == 2) {
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()
            if (hour in 0..23 && minute in 0..59) {
                Pair(hour, minute)
            } else null
        } else null
    } catch (e: Exception) {
        null
    }
}

fun timeToMinutes(hour: Int, minute: Int): Int = hour * 60 + minute

fun getSlotForTime(hour: Int, minute: Int): TimeSlot? {
    val minutes = timeToMinutes(hour, minute)
    return TIME_SLOTS.firstOrNull { slot ->
        val slotStart = timeToMinutes(slot.startHour, slot.startMin)
        val slotEnd = timeToMinutes(slot.endHour, slot.endMin)
        minutes in slotStart..slotEnd
    }
}

fun formatDuration(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return "${h}h ${m}m"
}

fun calculateParkingFee(
    startTimeStr: String,
    endTimeStr: String,
    roundingMode: RoundingMode
): CalculationResult? {
    val start = parseTime(startTimeStr) ?: return null
    val end = parseTime(endTimeStr) ?: return null

    var startMinutes = timeToMinutes(start.first, start.second)
    var endMinutes = timeToMinutes(end.first, end.second)

    // Handle crossing midnight
    if (endMinutes <= startMinutes) {
        endMinutes += 24 * 60
    }

    val totalDuration = endMinutes - startMinutes
    val breakdownMap = mutableMapOf<String, SlotBreakdown>()
    var totalCost = 0.0

    var currentMinutes = startMinutes

    while (currentMinutes < endMinutes) {
        val currentHour = (currentMinutes % (24 * 60)) / 60
        val currentMin = currentMinutes % 60

        val currentSlot = getSlotForTime(currentHour, currentMin)
        if (currentSlot == null) {
            currentMinutes++
            continue
        }

        // Find end of current slot
        var slotEndMinutes = timeToMinutes(currentSlot.endHour, currentSlot.endMin)

        // Adjust for day boundary
        if (currentMinutes >= 24 * 60) {
            slotEndMinutes += 24 * 60
        } else if (slotEndMinutes < (currentMinutes % (24 * 60))) {
            slotEndMinutes += 24 * 60
        }

        val segmentEnd = minOf(endMinutes, slotEndMinutes + 1)
        val durationInSlot = segmentEnd - currentMinutes

        val cost = when (roundingMode) {
            RoundingMode.PROPORTIONAL -> {
                val hours = durationInSlot / 60.0
                hours * currentSlot.rate
            }
            RoundingMode.HOUR_STARTED -> {
                val hoursStarted = ceil(durationInSlot / 60.0).toInt()
                hoursStarted * currentSlot.rate
            }
        }

        // Accumulate by slot
        val existing = breakdownMap[currentSlot.label]
        if (existing != null) {
            breakdownMap[currentSlot.label] = existing.copy(
                duration = existing.duration + durationInSlot,
                cost = existing.cost + cost
            )
        } else {
            breakdownMap[currentSlot.label] = SlotBreakdown(
                slot = currentSlot.label,
                duration = durationInSlot,
                cost = cost,
                rate = currentSlot.rate
            )
        }

        totalCost += cost
        currentMinutes = segmentEnd
    }

    val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val timestamp = formatter.format(Date())

    return CalculationResult(
        startTime = startTimeStr,
        endTime = endTimeStr,
        totalDuration = totalDuration,
        breakdown = breakdownMap.values.toList(),
        totalCost = (totalCost * 100).toLong() / 100.0,
        roundingMode = roundingMode,
        timestamp = timestamp
    )
}
