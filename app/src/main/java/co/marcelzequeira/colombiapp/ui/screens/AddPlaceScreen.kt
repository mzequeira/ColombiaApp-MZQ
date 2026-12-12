package co.marcelzequeira.colombiapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import co.marcelzequeira.colombiapp.navigation.AppRoutes
import co.marcelzequeira.colombiapp.ui.components.AppBottomNavigation
import co.marcelzequeira.colombiapp.ui.components.AppHeader
import co.marcelzequeira.colombiapp.ui.theme.AppBackground
import co.marcelzequeira.colombiapp.ui.theme.BrandGreenDark
import co.marcelzequeira.colombiapp.ui.theme.BrandGreenLight
import co.marcelzequeira.colombiapp.ui.theme.BrandPurple
import co.marcelzequeira.colombiapp.ui.theme.BrandPurpleBorder
import co.marcelzequeira.colombiapp.ui.theme.BrandPurpleLight
import co.marcelzequeira.colombiapp.ui.theme.CardBorder
import co.marcelzequeira.colombiapp.ui.theme.ColombiappTheme
import co.marcelzequeira.colombiapp.ui.theme.TextPrimary
import co.marcelzequeira.colombiapp.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AddPlaceScreen(
    onNavigate: (AppRoutes) -> Unit,
    onSavePlace: (
        title: String,
        department: String,
        municipality: String,
        category: String,
        dateInput: String,
        description: String
    ) -> Unit,
    visitedDepartmentsCount: Int = 6,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    onDismissError: () -> Unit = {},
    onLogoutClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val shortChipFormatter = remember { DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("es-CO")) }
    val todayChipLabel = remember { "Hoy (${today.format(shortChipFormatter).replace(".", "")})" }

    var name by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("Meta") }
    var municipality by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Naturaleza") }
    var selectedDateQuick by remember { mutableStateOf(todayChipLabel) }
    var dateText by remember { mutableStateOf(today.format(dateFormatter)) }
    var notes by remember { mutableStateOf("") }

    var deptDropdownExpanded by remember { mutableStateOf(false) }

    val categories = listOf("Naturaleza", "Pueblos", "Cultura", "Gastronomía")
    val departmentsList = listOf(
        "Meta",
        "Quindío",
        "Bolívar",
        "Boyacá",
        "Antioquia",
        "Cundinamarca",
        "Valle del Cauca",
        "Santander",
        "Magdalena",
        "Nariño",
        "Amazonas",
        "Chocó"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppHeader(
                departmentCount = "$visitedDepartmentsCount / 32 dptos",
                onLogoutClick = onLogoutClick
            )
        },
        bottomBar = { AppBottomNavigation(currentRoute = AppRoutes.AddPlace, onNavigate = onNavigate) },
        containerColor = AppBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Title
            Text(
                text = "Registrar nuevo lugar",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Subtitle
            Text(
                text = "Guarda los detalles de tu visita para que quede registrada en tu bitácora.",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Main Form Container Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    if (errorMessage != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFEE2E2))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = errorMessage,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF991B1B)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Dotted Photo Upload Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(BrandPurpleLight.copy(alpha = 0.5f))
                            .border(1.dp, BrandPurpleBorder, RoundedCornerShape(16.dp))
                            .clickable { },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddAPhoto,
                                    contentDescription = "Añadir foto",
                                    tint = BrandPurple,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Añadir fotografía del lugar",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPurple
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "JPG o PNG desde tu galería",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Nombre del lugar
                    Text(
                        text = "Nombre del lugar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            onDismissError()
                        },
                        placeholder = { Text("Ej. Caño Cristales", fontSize = 14.sp, color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPurple,
                            unfocusedBorderColor = CardBorder
                        ),
                        singleLine = true,
                        enabled = !isSaving
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Row: Departamento & Municipio
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Departamento Column
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Departamento",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = department,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { deptDropdownExpanded = true },
                                            enabled = !isSaving
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDropDown,
                                                contentDescription = null,
                                                tint = TextSecondary
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandPurple,
                                        unfocusedBorderColor = CardBorder
                                    ),
                                    enabled = !isSaving
                                )

                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable(enabled = !isSaving) { deptDropdownExpanded = true }
                                )

                                DropdownMenu(
                                    expanded = deptDropdownExpanded,
                                    onDismissRequest = { deptDropdownExpanded = false }
                                ) {
                                    departmentsList.forEach { item ->
                                        DropdownMenuItem(
                                            text = { Text(item) },
                                            onClick = {
                                                department = item
                                                deptDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Municipio Column
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Municipio",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = municipality,
                                onValueChange = {
                                    municipality = it
                                    onDismissError()
                                },
                                placeholder = { Text("Ej. La Macarena", fontSize = 14.sp, color = TextSecondary) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandPurple,
                                    unfocusedBorderColor = CardBorder
                                ),
                                singleLine = true,
                                enabled = !isSaving
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Categoría
                    Text(
                        text = "Categoría",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = cat == selectedCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                label = {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandPurple,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = CardBorder,
                                    selectedBorderColor = BrandPurple
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Fecha en la que fuiste
                    Text(
                        text = "Fecha en la que fuiste",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(todayChipLabel, "Ayer").forEach { opt ->
                            val isSelected = opt == selectedDateQuick
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedDateQuick = opt
                                    val chosenDate = if (opt == "Ayer") today.minusDays(1) else today
                                    dateText = chosenDate.format(dateFormatter)
                                },
                                label = {
                                    Text(
                                        text = opt,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandGreenLight,
                                    selectedLabelColor = BrandGreenDark,
                                    containerColor = Color.White,
                                    labelColor = TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = CardBorder,
                                    selectedBorderColor = BrandGreenDark
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPurple,
                            unfocusedBorderColor = CardBorder
                        ),
                        singleLine = true,
                        enabled = !isSaving
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Recuerdo o nota personal
                    Text(
                        text = "Recuerdo o nota personal",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("¿Qué fue lo que más te gustó de este lugar?", fontSize = 13.sp, color = TextSecondary) },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPurple,
                            unfocusedBorderColor = CardBorder
                        ),
                        enabled = !isSaving
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Button: Guardar lugar en mi bitácora
                    Button(
                        onClick = {
                            onSavePlace(
                                name,
                                department,
                                municipality,
                                selectedCategory,
                                dateText,
                                notes
                            )
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurple)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = "Guardar lugar en mi bitácora",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddPlaceScreenPreview() {
    ColombiappTheme {
        AddPlaceScreen(onNavigate = {}, onSavePlace = { _, _, _, _, _, _ -> })
    }
}
