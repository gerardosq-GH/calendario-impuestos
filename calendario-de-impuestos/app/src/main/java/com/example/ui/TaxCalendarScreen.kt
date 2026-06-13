package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Tax
import com.example.utils.CalendarUtils
import com.example.viewmodel.TaxViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxCalendarScreen(viewModel: TaxViewModel) {
    val context = LocalContext.current
    val taxes by viewModel.allTaxes.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val selectedYear by viewModel.selectedYear.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val selectedDateString by viewModel.selectedDate.collectAsStateWithLifecycle()
    val userInitials by viewModel.userInitials.collectAsStateWithLifecycle()

    var showInfoDialog by remember { mutableStateOf(false) }
    var showAddForm by remember { mutableStateOf(false) }
    var taxToDelete by remember { mutableStateOf<Tax?>(null) }
    var taxToEdit by remember { mutableStateOf<Tax?>(null) }
    var showInitialsDialog by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Calendario, 1 = Todos los Impuestos, 2 = Estadísticas
    var searchQuery by remember { mutableStateOf("") }
    var filterStatus by remember { mutableIntStateOf(0) } // 0 = Todos, 1 = Pendientes, 2 = Pagados

    // Calculate details for calendar rendering
    val daysInMonth = remember(selectedYear, selectedMonth) {
        CalendarUtils.getDaysInMonth(selectedYear, selectedMonth)
    }

    // Taxes mapped by date so calendar can render green/red dots
    val taxMap = remember(taxes) {
        taxes.groupBy { it.dueDate }
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "IMPUESTOS",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { showInfoDialog = true },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("info_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Información",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            // Small user initials avatar box matching JD avatar in HTML
                            Box(
                                modifier = Modifier
                                    .height(36.dp)
                                    .widthIn(min = 36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .clickable { showInitialsDialog = true }
                                    .padding(horizontal = 8.dp)
                                    .testTag("avatar_box"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = userInitials,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 1.dp
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 1.dp
                    )
                    NavigationBar(
                        modifier = Modifier.navigationBarsPadding(),
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            icon = { Icon(Icons.Default.DateRange, contentDescription = "Calendario") },
                            label = { Text("Calendario", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("tab_calendar")
                        )
                        NavigationBarItem(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Lista") },
                            label = { Text("Impuestos", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("tab_taxes")
                        )
                        NavigationBarItem(
                            selected = showAddForm,
                            onClick = { showAddForm = !showAddForm },
                            icon = { Icon(if (showAddForm) Icons.Default.Close else Icons.Default.Add, contentDescription = "Nuevo Impuesto") },
                            label = { Text("Impuesto", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("add_tax_fab")
                        )
                        NavigationBarItem(
                            selected = activeTab == 2,
                            onClick = { activeTab = 2 },
                            icon = { Icon(Icons.Default.Info, contentDescription = "Resumen") },
                            label = { Text("Resumen", fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("tab_summary")
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Stats summary row at the top (Totalizer Card)
            item {
                StatsBanner(
                    stats = stats, 
                    taxes = taxes,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }

            // 2. Animated collapsible inline form
            item {
                AnimatedVisibility(
                    visible = showAddForm,
                    enter = expandVertically(animationSpec = spring()) + fadeIn(),
                    exit = shrinkVertically(animationSpec = spring()) + fadeOut()
                ) {
                    AddTaxInlineCard(
                        initialDate = selectedDateString,
                        onDismiss = { showAddForm = false },
                        onSave = { name, amount, date, category, note ->
                            viewModel.insertTax(name, amount, date, category, note)
                            showAddForm = false
                        }
                    )
                }
            }

            // 3. Tab-specific content
            when (activeTab) {
                0 -> {
                    // Calendar view
                    item {
                        CalendarViewSection(
                            selectedYear = selectedYear,
                            selectedMonth = selectedMonth,
                            selectedDateString = selectedDateString,
                            daysInMonth = daysInMonth,
                            taxMap = taxMap,
                            onMonthChange = { viewModel.changeMonth(it) },
                            onDateSelect = { viewModel.selectDate(it) }
                        )
                    }

                    // Daily taxes list header
                    item {
                        Text(
                            text = "Vencimientos para el " + formatReadableDateStr(selectedDateString),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                        )
                    }

                    val selectedDayTaxes = taxMap[selectedDateString] ?: emptyList()
                    if (selectedDayTaxes.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp, horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Sin vencimientos",
                                        tint = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "¡Al día! No hay impuestos que venzan hoy.",
                                        color = MaterialTheme.colorScheme.outline,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    } else {
                        items(selectedDayTaxes, key = { it.id }) { tax ->
                            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                                TaxItemRow(
                                    tax = tax,
                                    onTogglePaid = { viewModel.togglePaidStatus(tax) },
                                    onDelete = { taxToDelete = tax },
                                    onCopy = { newDate ->
                                        viewModel.insertTax(
                                            name = tax.name,
                                            amount = tax.amount,
                                            dueDate = newDate,
                                            category = tax.category,
                                            note = tax.note
                                        )
                                    },
                                    onEdit = { taxToEdit = tax }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    // Search bar
                    item {
                        Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Buscar impuestos...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Filters pills Row
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = filterStatus == 0,
                                onClick = { filterStatus = 0 },
                                label = { Text("Todos (${taxes.size})") }
                            )
                            FilterChip(
                                selected = filterStatus == 1,
                                onClick = { filterStatus = 1 },
                                label = { Text("Pendientes (${taxes.count { !it.isPaid }})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                            )
                            FilterChip(
                                selected = filterStatus == 2,
                                onClick = { filterStatus = 2 },
                                label = { Text("Pagados (${taxes.count { it.isPaid }})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFE8F5E9), 
                                    selectedLabelColor = Color(0xFF2E7D32)
                                )
                            )
                        }
                    }

                    val filteredTaxes = taxes.filter { tax ->
                        val matchesQuery = tax.name.contains(searchQuery, ignoreCase = true) || 
                                           tax.category.contains(searchQuery, ignoreCase = true) ||
                                           tax.note.contains(searchQuery, ignoreCase = true)
                        val matchesStatus = when (filterStatus) {
                            1 -> !tax.isPaid
                            2 -> tax.isPaid
                            else -> true
                        }
                        matchesQuery && matchesStatus
                    }

                    if (filteredTaxes.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp, horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "No se encontraron resultados",
                                        tint = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "No encontramos impuestos con esos criterios.",
                                        color = MaterialTheme.colorScheme.outline,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredTaxes, key = { it.id }) { tax ->
                            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                                TaxItemRow(
                                    tax = tax,
                                    onTogglePaid = { viewModel.togglePaidStatus(tax) },
                                    onDelete = { taxToDelete = tax },
                                    onCopy = { newDate ->
                                        viewModel.insertTax(
                                            name = tax.name,
                                            amount = tax.amount,
                                            dueDate = newDate,
                                            category = tax.category,
                                            note = tax.note
                                        )
                                    },
                                    onEdit = { taxToEdit = tax }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    val totalTaxes = taxes.size
                    val totalPaidCount = taxes.count { it.isPaid }
                    val totalPendingCount = taxes.count { !it.isPaid }

                    // Map categories with values
                    val categoryTotals = taxes.groupBy { it.category }.map { (category, list) ->
                        category to list.sumOf { it.amount }
                    }.sortedByDescending { it.second }

                    // General stats card
                    item {
                        Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = "Historial Acumulado (Total)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    Text(
                                        text = "$${String.format(Locale.US, "%,.2f", stats.totalAmount)}",
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Sumatoria total histórica registrada",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Card(
                                            modifier = Modifier.weight(1f),
                                            colors = CardDefaults.cardColors(
                                                containerColor = Color(0xFFE8F5E9)
                                            )
                                        ) {
                                            Column(Modifier.padding(12.dp)) {
                                                Text("Total Pagado", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    "$${String.format(Locale.US, "%,.0f", stats.paidAmount)}",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF2E7D32)
                                                )
                                                Text("$totalPaidCount impuestos", fontSize = 10.sp, color = Color(0xFF2E7D32).copy(alpha = 0.8f))
                                            }
                                        }

                                        Card(
                                            modifier = Modifier.weight(1f),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer
                                            )
                                        ) {
                                            Column(Modifier.padding(12.dp)) {
                                                Text("Total Pendiente", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    "$${String.format(Locale.US, "%,.0f", stats.pendingAmount)}",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                                Text("$totalPendingCount impuestos", fontSize = 10.sp, color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Category distribution card
                    item {
                        Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = "Gastos por Categoría",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    if (categoryTotals.isEmpty()) {
                                        Text(
                                            text = "Agrega impuestos para ver la distribución.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    } else {
                                        val maxVal = categoryTotals.first().second
                                        categoryTotals.forEach { (category, total) ->
                                            val progress = if (maxVal > 0) (total / maxVal).toFloat() else 0f
                                            
                                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${getCategoryEmoji(category)} $category",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "$${String.format(Locale.US, "%,.2f", total)}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                LinearProgressIndicator(
                                                    progress = { progress },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(8.dp)
                                                        .clip(RoundedCornerShape(4.dp)),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    taxToDelete?.let { tax ->
        AlertDialog(
            onDismissRequest = { taxToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Eliminar Impuesto", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "¿Estás seguro de que deseas eliminar el impuesto \"${tax.name}\" por un valor de $${String.format(Locale.US, "%,.2f", tax.amount)}?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTax(tax)
                        taxToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.onError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { taxToDelete = null },
                    modifier = Modifier.testTag("cancel_delete_button")
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Edit Tax Dialog
    taxToEdit?.let { tax ->
        EditTaxDialog(
            tax = tax,
            onDismiss = { taxToEdit = null },
            onSave = { updatedTax ->
                viewModel.updateTax(updatedTax)
                taxToEdit = null
                android.widget.Toast.makeText(
                    context,
                    "Impuesto actualizado",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    // Edit Initials Dialog
    if (showInitialsDialog) {
        var tempInitials by remember { mutableStateOf(userInitials) }
        AlertDialog(
            onDismissRequest = { showInitialsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "EDITAR", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Inserta tus iniciales o nombre (máximo 10 caracteres) para personalizar la cabecera:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = tempInitials,
                        onValueChange = {
                            if (it.length <= 10) { // Allow up to 10 characters
                                tempInitials = it
                            }
                        },
                        label = { Text("Iniciales") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_initials_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tempInitials.trim().isNotEmpty()) {
                            viewModel.updateInitials(tempInitials)
                            showInitialsDialog = false
                            android.widget.Toast.makeText(
                                context,
                                "Iniciales actualizadas a ${tempInitials.trim().uppercase()}",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.testTag("save_initials_button")
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showInitialsDialog = false },
                    modifier = Modifier.testTag("cancel_initials_button")
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Info Dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Información de Contacto", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🖥️  ", fontSize = 18.sp)
                        Text(text = "Gerardo Esquiú", fontWeight = FontWeight.SemiBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📨  ", fontSize = 18.sp)
                        Text(text = "jgsq0511@gmail.com")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📱  ", fontSize = 18.sp)
                        Text(text = "+5493875119555")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showInfoDialog = false },
                    modifier = Modifier.testTag("dismiss_info_button")
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun StatsBanner(
    stats: TaxViewModel.ScreenStats,
    taxes: List<Tax>,
    modifier: Modifier = Modifier
) {
    val totalPendingCount = remember(taxes) { taxes.count { !it.isPaid } }
    val nextPendingTax = remember(taxes) {
        taxes.filter { !it.isPaid }.minByOrNull { it.dueDate }
    }
    
    val nextDueDateStr = remember(nextPendingTax) {
        nextPendingTax?.let { tax ->
            try {
                val parts = tax.dueDate.split("-")
                val day = parts[2].toInt()
                val monthIdx = parts[1].toInt() - 1
                val compactMonth = CalendarUtils.MONTH_NAMES[monthIdx].take(3)
                "$day $compactMonth"
            } catch (e: Exception) {
                tax.dueDate
            }
        } ?: "N/D"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "TOTAL ACUMULADO",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$${String.format(Locale.US, "%,.2f", stats.totalAmount)}",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pending count pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (totalPendingCount > 0) Color(0xFFB3261E) else Color(0xFF2E7D32))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$totalPendingCount Pendiente" + (if (totalPendingCount != 1) "s" else ""),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Next due date pill
                if (nextPendingTax != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.5f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pendiente/Próximo: $nextDueDateStr",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarViewSection(
    selectedYear: Int,
    selectedMonth: Int,
    selectedDateString: String,
    daysInMonth: List<CalendarUtils.DayInfo>,
    taxMap: Map<String, List<Tax>>,
    onMonthChange: (Int) -> Unit,
    onDateSelect: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Month navigators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onMonthChange(-1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Mes Anterior"
                    )
                }

                Text(
                    text = "${CalendarUtils.MONTH_NAMES[selectedMonth]} $selectedYear",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(onClick = { onMonthChange(1) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Mes Siguiente"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Day names header (Lun, Mar, Mié, etc.)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                CalendarUtils.DAY_NAMES_SHORT.forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.width(42.dp),
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Month Grid Matrix style using Column/Row of size 7
            val rowsCount = daysInMonth.size / 7
            for (rowIdx in 0 until rowsCount) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (colIdx in 0..6) {
                        val dayInfo = daysInMonth[rowIdx * 7 + colIdx]
                        val isSelected = dayInfo.dateString == selectedDateString
                        val taxList = taxMap[dayInfo.dateString] ?: emptyList()

                        DayCell(
                            dayInfo = dayInfo,
                            isSelected = isSelected,
                            taxList = taxList,
                            onClick = { onDateSelect(dayInfo.dateString) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(
    dayInfo: CalendarUtils.DayInfo,
    isSelected: Boolean,
    taxList: List<Tax>,
    onClick: () -> Unit
) {
    val containerShape = CircleShape
    val isToday = remember(dayInfo.dateString) {
        val todayCal = GregorianCalendar()
        val todayStr = CalendarUtils.formatLocalDate(
            todayCal.get(Calendar.YEAR),
            todayCal.get(Calendar.MONTH),
            todayCal.get(Calendar.DAY_OF_MONTH)
        )
        dayInfo.dateString == todayStr
    }

    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(containerShape)
            .background(
                color = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else -> Color.Transparent
                }
            )
            .clickable { onClick() }
            .testTag("day_cell_${dayInfo.dateString}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = dayInfo.dayOfMonth.toString(),
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    dayInfo.isCurrentMonth -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                }
            )

            if (taxList.isNotEmpty()) {
                val hasPending = taxList.any { !it.isPaid }
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasPending) Color(0xFFC62828) else Color(0xFF2E7D32)
                        )
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun TaxItemRow(
    tax: Tax,
    onTogglePaid: () -> Unit,
    onDelete: () -> Unit,
    onCopy: (String) -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tax_card_${tax.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Thick left border if NOT paid to highlight urgency (matching border-l-4 in design theme)
            if (!tax.isPaid) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
            } else {
                Spacer(modifier = Modifier.width(4.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Custom rounded checkbox / state toggle
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (tax.isPaid) Color(0xFF2E7D32) else Color.Transparent)
                        .border(2.dp, if (tax.isPaid) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable { onTogglePaid() }
                        .testTag("toggle_paid_${tax.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (tax.isPaid) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Marca como Pendiente",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Details
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = tax.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (tax.isPaid) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Compact Category Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = getCategoryEmoji(tax.category) + " " + tax.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Fecha de vencimiento",
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Vence: ${formatReadableDateStr(tax.dueDate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    if (tax.note.isNotEmpty()) {
                        Text(
                            text = tax.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 4.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Amount and Actions
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$${String.format(Locale.US, "%,.2f", tax.amount)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (tax.isPaid) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onEdit() },
                            modifier = Modifier.size(36.dp).testTag("edit_tax_${tax.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar impuesto",
                                tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val parts = try {
                                    tax.dueDate.split("-")
                                } catch (e: Exception) {
                                    emptyList()
                                }
                                val y = if (parts.size == 3) (parts[0].toIntOrNull() ?: GregorianCalendar().get(Calendar.YEAR)) else GregorianCalendar().get(Calendar.YEAR)
                                val m = if (parts.size == 3) ((parts[1].toIntOrNull() ?: (GregorianCalendar().get(Calendar.MONTH) + 1)) - 1) else GregorianCalendar().get(Calendar.MONTH)
                                val d = if (parts.size == 3) (parts[2].toIntOrNull() ?: GregorianCalendar().get(Calendar.DAY_OF_MONTH)) else GregorianCalendar().get(Calendar.DAY_OF_MONTH)
                                
                                val dialogContext = context.findActivity() ?: context
                                try {
                                    DatePickerDialog(
                                        dialogContext,
                                        { _, year, month, dayOfMonth ->
                                            val newDateStr = CalendarUtils.formatLocalDate(year, month, dayOfMonth)
                                            onCopy(newDateStr)
                                            android.widget.Toast.makeText(
                                                context,
                                                "Impuesto copiado al ${formatReadableDateStr(newDateStr)}",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        y, m, d
                                    ).show()
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            },
                            modifier = Modifier.size(36.dp).testTag("copy_tax_${tax.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copiar impuesto a otra fecha",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = { onDelete() },
                            modifier = Modifier.size(36.dp).testTag("delete_tax_${tax.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AllTaxesSection(
    taxes: List<Tax>,
    onTogglePaid: (Tax) -> Unit,
    onDelete: (Tax) -> Unit,
    onCopy: (Tax, String) -> Unit,
    onEdit: (Tax) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterStatus by remember { mutableIntStateOf(0) } // 0 = Todos, 1 = Pendientes, 2 = Pagados

    val filteredTaxes = remember(taxes, searchQuery, filterStatus) {
        taxes.filter { tax ->
            val matchesQuery = tax.name.contains(searchQuery, ignoreCase = true) || 
                               tax.category.contains(searchQuery, ignoreCase = true) ||
                               tax.note.contains(searchQuery, ignoreCase = true)
            val matchesStatus = when (filterStatus) {
                1 -> !tax.isPaid
                2 -> tax.isPaid
                else -> true
            }
            matchesQuery && matchesStatus
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            placeholder = { Text("Buscar impuestos...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Filters pills Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterStatus == 0,
                onClick = { filterStatus = 0 },
                label = { Text("Todos (${taxes.size})") }
            )
            FilterChip(
                selected = filterStatus == 1,
                onClick = { filterStatus = 1 },
                label = { Text("Pendientes (${taxes.count { !it.isPaid }})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                )
            )
            FilterChip(
                selected = filterStatus == 2,
                onClick = { filterStatus = 2 },
                label = { Text("Pagados (${taxes.count { it.isPaid }})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFE8F5E9), // Light green
                    selectedLabelColor = Color(0xFF2E7D32)
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredTaxes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "No se encontraron resultados",
                        tint = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No encontramos impuestos con esos criterios.",
                        color = MaterialTheme.colorScheme.outline,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTaxes, key = { it.id }) { tax ->
                    TaxItemRow(
                        tax = tax,
                        onTogglePaid = { onTogglePaid(tax) },
                        onDelete = { onDelete(tax) },
                        onCopy = { newDate -> onCopy(tax, newDate) },
                        onEdit = { onEdit(tax) }
                    )
                }
            }
        }
    }
}

@Composable
fun StatsSection(stats: TaxViewModel.ScreenStats, taxes: List<Tax>) {
    val totalTaxes = taxes.size
    val totalPaidCount = taxes.count { it.isPaid }
    val totalPendingCount = taxes.count { !it.isPaid }

    // Map categories with values
    val categoryTotals = remember(taxes) {
        taxes.groupBy { it.category }.map { (category, list) ->
            category to list.sumOf { it.amount }
        }.sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Historial Acumulado (Total)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "$${String.format(Locale.US, "%,.2f", stats.totalAmount)}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Sumatoria total histórica registrada",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE8F5E9)
                            )
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Total Pagado", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "$${String.format(Locale.US, "%,.0f", stats.paidAmount)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                                Text("$totalPaidCount impuestos", fontSize = 10.sp, color = Color(0xFF2E7D32).copy(alpha = 0.8f))
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Total Pendiente", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "$${String.format(Locale.US, "%,.0f", stats.pendingAmount)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text("$totalPendingCount impuestos", fontSize = 10.sp, color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Gastos por Categoría",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (categoryTotals.isEmpty()) {
                        Text(
                            text = "Agrega impuestos para ver la distribución.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    } else {
                        val maxVal = categoryTotals.first().second
                        categoryTotals.forEach { (category, total) ->
                            val progress = if (maxVal > 0) (total / maxVal).toFloat() else 0f
                            
                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${getCategoryEmoji(category)} $category",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$${String.format(Locale.US, "%,.2f", total)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddTaxInlineCard(
    initialDate: String,
    onDismiss: () -> Unit,
    onSave: (name: String, amount: Double, dueDate: String, category: String, note: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var dueDateString by remember { mutableStateOf(initialDate) }
    var selectedCategory by remember { mutableStateOf("Servicios") }
    var note by remember { mutableStateOf("") }

    val categories = listOf("Servicios", "Impuestos", "Tasas", "Tarjetas", "Otros")

    // Error states
    var nameError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    // Keep the date synced if initialDate changes, but only if the user hasn't modified it manually
    LaunchedEffect(initialDate) {
        dueDateString = initialDate
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("add_tax_inline_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Registrar Nuevo Impuesto",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar panel",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Name and Amount row for better horizontal layout efficiency
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text("Nombre *", fontSize = 12.sp) },
                    placeholder = { Text("Ej: Luz, Patente...") },
                    isError = nameError,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("tax_name_field")
                )

                // Amount Field
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = {
                        if (it.isEmpty() || it.count { c -> c == '.' } <= 1 && it.all { c -> c.isDigit() || c == '.' }) {
                            amountStr = it
                            amountError = false
                        }
                    },
                    label = { Text("Monto *", fontSize = 12.sp) },
                    placeholder = { Text("0.00") },
                    prefix = { Text("$ ", style = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)) },
                    isError = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tax_amount_field")
                )
            }

            // Error messages underneath inputs in row if any
            if (nameError || amountError) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (nameError) {
                        Text(
                            text = "Falta el nombre.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1.5f).padding(start = 4.dp)
                        )
                    } else if (amountError) {
                        Spacer(modifier = Modifier.weight(1.5f))
                    }
                    if (amountError) {
                        Text(
                            text = "Monto inválido.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f).padding(start = 4.dp)
                        )
                    } else if (nameError) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Due Date & Note row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Due Date Selector
                OutlinedTextField(
                    value = formatReadableDateStr(dueDateString),
                    onValueChange = {},
                    label = { Text("Fecha de vencimiento", fontSize = 12.sp) },
                    readOnly = true,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    trailingIcon = {
                        IconButton(onClick = {
                            val parts = try {
                                dueDateString.split("-")
                            } catch (e: Exception) {
                                emptyList()
                            }
                            val y = if (parts.size == 3) (parts[0].toIntOrNull() ?: GregorianCalendar().get(Calendar.YEAR)) else GregorianCalendar().get(Calendar.YEAR)
                            val m = if (parts.size == 3) ((parts[1].toIntOrNull() ?: (GregorianCalendar().get(Calendar.MONTH) + 1)) - 1) else GregorianCalendar().get(Calendar.MONTH)
                            val d = if (parts.size == 3) (parts[2].toIntOrNull() ?: GregorianCalendar().get(Calendar.DAY_OF_MONTH)) else GregorianCalendar().get(Calendar.DAY_OF_MONTH)
                            
                            val dialogContext = context.findActivity() ?: context
                            try {
                                DatePickerDialog(
                                    dialogContext,
                                    { _, year, month, dayOfMonth ->
                                        dueDateString = CalendarUtils.formatLocalDate(year, month, dayOfMonth)
                                    },
                                    y, m, d
                                ).show()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.DateRange, contentDescription = "Elegir fecha", modifier = Modifier.size(16.dp))
                        }
                    },
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("tax_date_field")
                )

                // Optional Notes
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota (Opcional)", fontSize = 12.sp) },
                    placeholder = { Text("Ej: Nro de trámite") },
                    maxLines = 1,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("tax_note_field")
                )
            }

            // Category select row with subtle chips
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { category ->
                        val isSelected = category == selectedCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text(category, fontSize = 12.sp) },
                            leadingIcon = {
                                Text(getCategoryEmoji(category), fontSize = 12.sp)
                            },
                            modifier = Modifier.testTag("chip_$category")
                        )
                    }
                }
            }

            // Actions Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cancel_tax_button")
                ) {
                    Text("Cancelar")
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Button(
                    onClick = {
                        val finalName = name.trim()
                        val finalAmount = amountStr.toDoubleOrNull() ?: 0.0

                        if (finalName.isEmpty()) nameError = true
                        if (finalAmount <= 0.0) amountError = true

                        if (finalName.isNotEmpty() && finalAmount > 0.0) {
                            onSave(finalName, finalAmount, dueDateString, selectedCategory, note)
                            // Clear inputs
                            name = ""
                            amountStr = ""
                            note = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("save_tax_button")
                ) {
                    Icon(Icons.Default.Done, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guardar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Helpers for friendly formats
fun formatReadableDateStr(dateStr: String): String {
    return try {
        val parts = dateStr.split("-")
        val year = parts[0]
        val monthIdx = parts[1].toInt() - 1
        val day = parts[2].toInt()
        val monthName = CalendarUtils.MONTH_NAMES[monthIdx]
        "$day de $monthName, $year"
    } catch (e: Exception) {
        dateStr
    }
}

fun getCategoryEmoji(category: String): String {
    return when (category) {
        "Servicios" -> "🔌"
        "Impuestos" -> "🏛️"
        "Tasas" -> "🚜"
        "Tarjetas" -> "💳"
        else -> "📦"
    }
}

@Composable
fun EditTaxDialog(
    tax: Tax,
    onDismiss: () -> Unit,
    onSave: (Tax) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(tax.name) }
    var amountStr by remember { mutableStateOf(tax.amount.toString()) }
    var dueDateString by remember { mutableStateOf(tax.dueDate) }
    var selectedCategory by remember { mutableStateOf(tax.category) }
    var note by remember { mutableStateOf(tax.note) }

    val categories = listOf("Servicios", "Impuestos", "Tasas", "Tarjetas", "Otros")

    // Error states
    var nameError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Editar Impuesto",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text("Nombre *", fontSize = 12.sp) },
                    placeholder = { Text("Ej: Luz, Patente...") },
                    isError = nameError,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth().testTag("edit_tax_name_field")
                )

                if (nameError) {
                    Text(
                        text = "Falta el nombre.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                // Amount Field
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = {
                        if (it.isEmpty() || it.count { c -> c == '.' } <= 1 && it.all { c -> c.isDigit() || c == '.' }) {
                            amountStr = it
                            amountError = false
                        }
                    },
                    label = { Text("Monto *", fontSize = 12.sp) },
                    placeholder = { Text("0.00") },
                    prefix = { Text("$ ", style = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)) },
                    isError = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth().testTag("edit_tax_amount_field")
                )

                if (amountError) {
                    Text(
                        text = "Monto inválido.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                // Due Date Selector
                OutlinedTextField(
                    value = formatReadableDateStr(dueDateString),
                    onValueChange = {},
                    label = { Text("Fecha de vencimiento", fontSize = 12.sp) },
                    readOnly = true,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    trailingIcon = {
                        IconButton(onClick = {
                            val parts = try {
                                dueDateString.split("-")
                            } catch (e: Exception) {
                                emptyList()
                            }
                            val y = if (parts.size == 3) (parts[0].toIntOrNull() ?: GregorianCalendar().get(Calendar.YEAR)) else GregorianCalendar().get(Calendar.YEAR)
                            val m = if (parts.size == 3) ((parts[1].toIntOrNull() ?: (GregorianCalendar().get(Calendar.MONTH) + 1)) - 1) else GregorianCalendar().get(Calendar.MONTH)
                            val d = if (parts.size == 3) (parts[2].toIntOrNull() ?: GregorianCalendar().get(Calendar.DAY_OF_MONTH)) else GregorianCalendar().get(Calendar.DAY_OF_MONTH)
                            
                            val dialogContext = context.findActivity() ?: context
                            try {
                                DatePickerDialog(
                                    dialogContext,
                                    { _, year, month, dayOfMonth ->
                                        dueDateString = CalendarUtils.formatLocalDate(year, month, dayOfMonth)
                                    },
                                    y, m, d
                                ).show()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.DateRange, contentDescription = "Elegir fecha", modifier = Modifier.size(16.dp))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("edit_tax_date_field")
                )

                // Optional Notes
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota (Opcional)", fontSize = 12.sp) },
                    placeholder = { Text("Ej: Nro de trámite") },
                    maxLines = 1,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth().testTag("edit_tax_note_field")
                )

                // Category select
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Categoría",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { category ->
                            val isSelected = category == selectedCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = category },
                                label = { Text(category, fontSize = 12.sp) },
                                leadingIcon = {
                                    Text(getCategoryEmoji(category), fontSize = 12.sp)
                                },
                                modifier = Modifier.testTag("edit_chip_$category")
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalName = name.trim()
                    val finalAmount = amountStr.toDoubleOrNull() ?: 0.0

                    if (finalName.isEmpty()) nameError = true
                    if (finalAmount <= 0.0) amountError = true

                    if (finalName.isNotEmpty() && finalAmount > 0.0) {
                        onSave(
                            tax.copy(
                                name = finalName,
                                amount = finalAmount,
                                dueDate = dueDateString,
                                category = selectedCategory,
                                note = note
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("edit_save_button")
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("edit_cancel_button")
            ) {
                Text("Cancelar")
            }
        }
    )
}

// Extension to extract Activity from Context safely
private fun Context.findActivity(): Activity? {
    var infoContext = this
    while (infoContext is ContextWrapper) {
        if (infoContext is Activity) {
            return infoContext
        }
        infoContext = infoContext.baseContext
    }
    return null
}
