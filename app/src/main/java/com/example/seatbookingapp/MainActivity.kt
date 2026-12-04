package com.example.seatbookingapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SeatBookingApp()
        }
    }
}

@Composable
private fun SeatBookingApp() {
    var showLaunchImage by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1_000)
        showLaunchImage = false
    }

    if (showLaunchImage) {
        LaunchImageScreen()
        return
    }

    val context = LocalContext.current
    val repository = remember { BookingPreferencesRepository(context) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val savedState = remember { repository.loadState() }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Color(0xFF2A5DB0),
            secondary = Color(0xFF6B4BB6),
            surface = Color.White,
            background = Color(0xFFF7F7F7),
        ),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F5F5)) {
            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                containerColor = Color(0xFFF5F5F5),
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = "form",
                    modifier = Modifier.padding(innerPadding),
                ) {
                    composable("form") {
                        FormScreen(
                            initialState = savedState,
                            onSaveState = { repository.saveState(it) },
                            onOpenPreview = { navController.navigate("preview") },
                            snackbarHostState = snackbarHostState,
                        )
                    }
                    composable("preview") {
                        PreviewScreen(
                            state = repository.loadState(),
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LaunchImageScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF8123D6)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.my_splash),
            contentDescription = "Launch image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

private data class BookingEntry(
    val date: String = today(),
    val selectedSeatId: String = "",
    val selectedDcLocation: String = "",
    val selectedTimeSlot: String = "",
)

private data class BookingFormState(
    val bookings: List<BookingEntry> = defaultBookingEntries(),
    val seatIds: List<String> = listOf("NOSTP 01 10 A 090", "GURST 02 03 A 017", "GURST 02 03 A 019"),
    val dcLocations: List<String> = listOf(
        "Noida, NOSTP, BHUT01, FLOOR-16, A",
        "Gurgaon, GURST, GGNUT, FLOOR-3, A",
        "Gurgaon, GURST, GGNUT, FLOOR-2, A",
    ),
    val timeSlots: List<String> = listOf("08:00AM - 02:00PM", "08:00AM - 11:45AM", "04:00PM - 07:45PM"),
)

private fun defaultBookingEntries(): List<BookingEntry> {
    val today = today()
    return listOf(
        BookingEntry(
            date = today,
            selectedSeatId = "NOSTP 01 10 A 090",
            selectedDcLocation = "Noida, NOSTP, BHUT01, FLOOR-16, A",
            selectedTimeSlot = "08:00AM - 02:00PM",
        ),
        BookingEntry(
            date = today,
            selectedSeatId = "GURST 02 03 A 017",
            selectedDcLocation = "Gurgaon, GURST, GGNUT, FLOOR-3, A",
            selectedTimeSlot = "08:00AM - 11:45AM",
        ),
    )
}

private class BookingPreferencesRepository(context: Context) {
    private val prefs = context.getSharedPreferences("seat_booking_prefs", Context.MODE_PRIVATE)

    fun loadState(): BookingFormState {
        val defaultState = BookingFormState()
        val seatIds = prefs.getString(KEY_SEAT_IDS, null)?.decodeList().orEmpty().ifEmpty { defaultState.seatIds }
        val dcLocations = prefs.getString(KEY_DC_LOCATIONS, null)?.decodeList().orEmpty().ifEmpty { defaultState.dcLocations }
        val timeSlots = prefs.getString(KEY_TIME_SLOTS, null)?.decodeList().orEmpty().ifEmpty { defaultState.timeSlots }
        val bookings = prefs.getString(KEY_BOOKINGS, null)
            ?.decodeBookings()
            .orEmpty()
            .ifEmpty { migratedSingleBooking(defaultState, seatIds, dcLocations, timeSlots) }

        return BookingFormState(
            bookings = bookings.map { it.withFallbacks(seatIds, dcLocations, timeSlots) },
            seatIds = seatIds,
            dcLocations = dcLocations,
            timeSlots = timeSlots,
        )
    }

    fun saveState(state: BookingFormState) {
        prefs.edit()
            .putString(KEY_BOOKINGS, state.bookings.encodeBookings())
            .putString(KEY_SEAT_IDS, state.seatIds.encodeList())
            .putString(KEY_DC_LOCATIONS, state.dcLocations.encodeList())
            .putString(KEY_TIME_SLOTS, state.timeSlots.encodeList())
            .apply()
    }

    private fun migratedSingleBooking(
        defaultState: BookingFormState,
        seatIds: List<String>,
        dcLocations: List<String>,
        timeSlots: List<String>,
    ): List<BookingEntry> {
        val oldDate = prefs.getString(KEY_DATE, today()).orEmpty()
        val oldSeat = prefs.getString(KEY_SELECTED_SEAT, seatIds.firstOrNull().orEmpty()).orEmpty()
        val oldDc = prefs.getString(KEY_SELECTED_DC, dcLocations.firstOrNull().orEmpty()).orEmpty()
        val oldSlot = prefs.getString(KEY_SELECTED_SLOT, timeSlots.firstOrNull().orEmpty()).orEmpty()
        val migrated = BookingEntry(oldDate, oldSeat, oldDc, oldSlot).withFallbacks(seatIds, dcLocations, timeSlots)
        return if (oldSeat.isBlank() && oldDc.isBlank() && oldSlot.isBlank()) defaultState.bookings else listOf(migrated, defaultState.bookings.last())
    }

    companion object {
        private const val KEY_DATE = "date"
        private const val KEY_SELECTED_SEAT = "selected_seat"
        private const val KEY_SELECTED_DC = "selected_dc"
        private const val KEY_SELECTED_SLOT = "selected_slot"
        private const val KEY_SEAT_IDS = "seat_ids"
        private const val KEY_DC_LOCATIONS = "dc_locations"
        private const val KEY_TIME_SLOTS = "time_slots"
        private const val KEY_BOOKINGS = "bookings"
    }
}

private fun BookingEntry.withFallbacks(
    seatIds: List<String>,
    dcLocations: List<String>,
    timeSlots: List<String>,
): BookingEntry = copy(
    date = date.ifBlank { today() },
    selectedSeatId = selectedSeatId.ifBlank { seatIds.firstOrNull().orEmpty() },
    selectedDcLocation = selectedDcLocation.ifBlank { dcLocations.firstOrNull().orEmpty() },
    selectedTimeSlot = selectedTimeSlot.ifBlank { timeSlots.firstOrNull().orEmpty() },
)

private fun List<String>.encodeList(): String = joinToString("\n|\n")

private fun String.decodeList(): List<String> = split("\n|\n").map { it.trim() }.filter { it.isNotEmpty() }

private fun List<BookingEntry>.encodeBookings(): String {
    val array = JSONArray()
    forEach { booking ->
        array.put(
            JSONObject()
                .put("date", booking.date)
                .put("seat", booking.selectedSeatId)
                .put("dc", booking.selectedDcLocation)
                .put("slot", booking.selectedTimeSlot),
        )
    }
    return array.toString()
}

private fun String.decodeBookings(): List<BookingEntry> = runCatching {
    val array = JSONArray(this)
    buildList {
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            add(
                BookingEntry(
                    date = item.optString("date"),
                    selectedSeatId = item.optString("seat"),
                    selectedDcLocation = item.optString("dc"),
                    selectedTimeSlot = item.optString("slot"),
                ),
            )
        }
    }
}.getOrDefault(emptyList())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormScreen(
    initialState: BookingFormState,
    onSaveState: (BookingFormState) -> Unit,
    onOpenPreview: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val seatIds = remember { mutableStateListOf(*initialState.seatIds.toTypedArray()) }
    val dcLocations = remember { mutableStateListOf(*initialState.dcLocations.toTypedArray()) }
    val timeSlots = remember { mutableStateListOf(*initialState.timeSlots.toTypedArray()) }
    val bookings = remember {
        mutableStateListOf(*initialState.bookings.map { it.withFallbacks(seatIds, dcLocations, timeSlots) }.toTypedArray())
    }
    var datePickerIndex by remember { mutableStateOf<Int?>(null) }
    var editorTarget by remember { mutableStateOf<EditableField?>(null) }
    val scope = rememberCoroutineScope()

    fun currentState(): BookingFormState = BookingFormState(
        bookings = bookings.toList(),
        seatIds = seatIds.toList(),
        dcLocations = dcLocations.toList(),
        timeSlots = timeSlots.toList(),
    )

    fun persist() {
        onSaveState(currentState())
    }

    fun updateBooking(index: Int, booking: BookingEntry) {
        if (index in bookings.indices) {
            bookings[index] = booking.withFallbacks(seatIds, dcLocations, timeSlots)
            persist()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                //modifier = Modifier.height(30.dp),
                title = { Text("Seat Booking Setup") },
                windowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF2A2A2A),
                )
            )
        },
        containerColor = Color(0xFFF5F5F5),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "All values are stored locally on this device. Add or remove booking cards, then swipe the display screen to view them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF5C5C5C),
                )
            }
            items(bookings.indices.toList()) { index ->
                BookingFormCard(
                    title = "Booking ${index + 1}",
                    booking = bookings[index],
                    seatIds = seatIds,
                    dcLocations = dcLocations,
                    timeSlots = timeSlots,
                    canRemove = bookings.size > 1,
                    onPickDate = { datePickerIndex = index },
                    onRemove = {
                        if (bookings.size > 1) {
                            bookings.removeAt(index)
                            persist()
                        }
                    },
                    onBookingChange = { updateBooking(index, it) },
                    onEditOptions = { editorTarget = it },
                )
            }
            item {
                OutlinedAddButton(
                    onClick = {
                        bookings.add(
                            BookingEntry(
                                date = today(),
                                selectedSeatId = seatIds.firstOrNull().orEmpty(),
                                selectedDcLocation = dcLocations.firstOrNull().orEmpty(),
                                selectedTimeSlot = timeSlots.firstOrNull().orEmpty(),
                            ),
                        )
                        persist()
                    },
                )
            }
            item {
                Button(
                    onClick = {
                        persist()
                        onOpenPreview()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Next")
                }
            }
        }
    }

    datePickerIndex?.let { index ->
        val pickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = parseDate(bookings.getOrNull(index)?.date.orEmpty()),
        )
        DatePickerDialog(
            onDismissRequest = { datePickerIndex = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            updateBooking(index, bookings[index].copy(date = formatDate(it)))
                        }
                        datePickerIndex = null
                    },
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { datePickerIndex = null }) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    editorTarget?.let { target ->
        val options = when (target) {
            EditableField.SeatId -> seatIds
            EditableField.DcLocation -> dcLocations
            EditableField.TimeSlot -> timeSlots
        }
        DropdownEditorDialog(
            title = target.title,
            options = options,
            onDismiss = { editorTarget = null },
            onSave = { updatedOptions ->
                options.clear()
                options.addAll(updatedOptions)
                for (index in bookings.indices) {
                    bookings[index] = bookings[index].withFallbacks(seatIds, dcLocations, timeSlots)
                }
                persist()
                editorTarget = null
                scope.launch {
                    snackbarHostState.showSnackbar("${target.title} updated on this device")
                }
            },
        )
    }
}

@Composable
private fun BookingFormCard(
    title: String,
    booking: BookingEntry,
    seatIds: List<String>,
    dcLocations: List<String>,
    timeSlots: List<String>,
    canRemove: Boolean,
    onPickDate: () -> Unit,
    onRemove: () -> Unit,
    onBookingChange: (BookingEntry) -> Unit,
    onEditOptions: (EditableField) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF232323),
                )
                if (canRemove) {
                    TextButton(onClick = onRemove) {
                        Text("Remove")
                    }
                }
            }
            DateField(
                value = booking.date,
                onClick = onPickDate,
            )
            EditableDropdownField(
                label = "Seat ID",
                value = booking.selectedSeatId,
                options = seatIds,
                onValueSelected = { onBookingChange(booking.copy(selectedSeatId = it)) },
                onEditClicked = { onEditOptions(EditableField.SeatId) },
            )
            EditableDropdownField(
                label = "DC Location",
                value = booking.selectedDcLocation,
                options = dcLocations,
                onValueSelected = { onBookingChange(booking.copy(selectedDcLocation = it)) },
                onEditClicked = { onEditOptions(EditableField.DcLocation) },
            )
            EditableDropdownField(
                label = "Time Slot",
                value = booking.selectedTimeSlot,
                options = timeSlots,
                onValueSelected = { onBookingChange(booking.copy(selectedTimeSlot = it)) },
                onEditClicked = { onEditOptions(EditableField.TimeSlot) },
            )
        }
    }
}

@Composable
private fun OutlinedAddButton(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Icon(Icons.Outlined.Add, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Add booking card")
    }
}

@Composable
private fun DateField(
    value: String,
    onClick: () -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
            ) { onClick() },
        label = { Text("Date") },
        readOnly = true,
        enabled = false,
        trailingIcon = {
            Icon(
                imageVector = Icons.Outlined.ArrowDropDown,
                contentDescription = "Pick date",
            )
        },
        colors = TextFieldDefaults.colors(
            disabledContainerColor = Color.White,
            disabledIndicatorColor = Color(0xFFD4D4D4),
            disabledTextColor = Color(0xFF202020),
            disabledLabelColor = Color(0xFF5C5C5C),
            disabledTrailingIconColor = Color(0xFF555555),
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditableDropdownField(
    label: String,
    value: String,
    options: List<String>,
    onValueSelected: (String) -> Unit,
    onEditClicked: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF252525),
            )
            TextButton(onClick = onEditClicked) {
                Text("Edit options")
            }
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                readOnly = true,
                placeholder = { Text("Select $label") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                    focusedBorderColor = Color(0xFF2A5DB0),
                    unfocusedBorderColor = Color(0xFFD4D4D4),
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                ),
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onValueSelected(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DropdownEditorDialog(
    title: String,
    options: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit,
) {
    val editableOptions = remember(options) { mutableStateListOf(*options.toTypedArray()) }
    var newValue by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit $title") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = newValue,
                    onValueChange = { newValue = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Add new value") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                val trimmed = newValue.trim()
                                if (trimmed.isNotEmpty() && trimmed !in editableOptions) {
                                    editableOptions.add(trimmed)
                                    newValue = ""
                                }
                            },
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = "Add")
                        }
                    },
                )
                Divider()
                LazyColumn(
                    modifier = Modifier.height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(editableOptions) { option ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = option,
                                modifier = Modifier.weight(1f),
                                color = Color(0xFF232323),
                            )
                            IconButton(
                                onClick = {
                                    if (editableOptions.size > 1) {
                                        editableOptions.remove(option)
                                    }
                                },
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(editableOptions.toList()) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreviewScreen(
    state: BookingFormState,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.height(50.dp),
                title = {
                    Text(
                        "Book Seat for Time Slots",
                        fontSize = 19.sp,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "More")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF333333),
                ),
                windowInsets = WindowInsets(0.dp, 10.dp, 0.dp, 0.dp),
            )
        },
        containerColor = Color(0xFFF6F6F6),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF0F4F8))
                    .padding(horizontal = 24.dp, vertical = 18.dp),
            ) {
                Text(
                    buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                color = Color(0xFF3F72B3),
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("Click Here")
                        }

                        append(" to view the cities/DCs where only full-day slots are available.")
                    },
                    fontSize = 14.sp,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
            ) {
                Text(
                    text = "Booking Updates",
                    color = Color(0xFF232323),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 25.sp,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(18.dp))
                BookingCardsRow(bookings = state.bookings)
            }
        }
    }
}

@Composable
private fun BookingCardsRow(bookings: List<BookingEntry>) {
    val scrollState = rememberScrollState()
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val cardWidth = (screenWidth - 72.dp).coerceAtLeast(260.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(start = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        bookings.forEach { booking ->
            BookingCard(
                booking = booking,
                modifier = Modifier.width(cardWidth),
            )
        }
    }
}

@Composable
private fun BookingCard(
    booking: BookingEntry,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = booking.date.ifBlank { today() },
                    color = Color(0xFF7A7A7A),
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Booked",
                    color = Color(0xFF5FD15E),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = booking.selectedSeatId,
                color = Color(0xFF232323),
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = booking.selectedDcLocation,
                color = Color(0xFF2A2A2A),
                fontSize = 16.sp,
                lineHeight = 24.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = booking.selectedTimeSlot,
                color = Color(0xFF2A2A2A),
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Cancel",
                color = Color(0xFF7B4ACB),
                fontSize = 16.sp,
            )
        }
    }
}

@Preview(
    name = "Entry Form",
    showBackground = true,
    widthDp = 393,
    heightDp = 852,
)
@Composable
private fun FormScreenPreview() {
    SeatBookingPreviewTheme {
        FormScreen(
            initialState = previewState(),
            onSaveState = {},
            onOpenPreview = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(
    name = "Display Screen",
    showBackground = true,
    widthDp = 393,
    heightDp = 852,
)
@Composable
private fun DisplayScreenPreview() {
    SeatBookingPreviewTheme {
        PreviewScreen(
            state = previewState(),
            onBack = {},
        )
    }
}

@Preview(
    name = "Booking Card Row",
    showBackground = true,
    widthDp = 393,
    heightDp = 240,
)
@Composable
private fun BookingCardsRowPreview() {
    SeatBookingPreviewTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF6F6F6))
                .padding(vertical = 24.dp),
        ) {
            BookingCardsRow(bookings = previewState().bookings)
        }
    }
}

@Composable
private fun SeatBookingPreviewTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Color(0xFF2A5DB0),
            secondary = Color(0xFF6B4BB6),
            surface = Color.White,
            background = Color(0xFFF7F7F7),
        ),
        content = content,
    )
}

private fun previewState(): BookingFormState = BookingFormState(
    bookings = listOf(
        BookingEntry(
            date = "11-Apr-2026",
            selectedSeatId = "NOSTP 02 16 A 090",
            selectedDcLocation = "Noida, NOSTP, BHUT01, FLOOR-16, A",
            selectedTimeSlot = "08:00AM - 02:00PM",
        ),
        BookingEntry(
            date = "11-Apr-2026",
            selectedSeatId = "GURST 02 03 A 017",
            selectedDcLocation = "Gurgaon, GURST, GGNUT, FLOOR-3, A",
            selectedTimeSlot = "08:00AM - 11:45AM",
        ),
    ),
)

private enum class EditableField(val title: String) {
    SeatId("Seat IDs"),
    DcLocation("DC Locations"),
    TimeSlot("Time Slots"),
}

private fun today(): String {
    val formatter = SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH)
    return formatter.format(Date())
}

private fun formatDate(timeInMillis: Long): String {
    val formatter = SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH)
    return formatter.format(Date(timeInMillis))
}

private fun parseDate(value: String): Long? {
    return runCatching {
        SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH).parse(value)?.time
    }.getOrNull()
}
