package com.francisco.splitbite.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.francisco.splitbite.model.ParticipantChipUi
import com.francisco.splitbite.model.SetupStep
import com.francisco.splitbite.model.SetupUiState
import com.francisco.splitbite.ui.theme.CardBorder
import com.francisco.splitbite.ui.theme.CardSurface
import com.francisco.splitbite.ui.theme.CreamBackground
import com.francisco.splitbite.ui.theme.TerracottaPrimary
import com.francisco.splitbite.ui.theme.TerracottaSoftBg
import com.francisco.splitbite.ui.theme.TerracottaText
import com.francisco.splitbite.ui.theme.TextPrimary
import com.francisco.splitbite.ui.theme.TextSecondary

/**
 * Pantalla de onboarding en 2 pasos (Tarea 6.4).
 * Sin lógica de negocio: todo el estado llega desde SetupViewModel.
 */
@Composable
fun SetupScreen(
    uiState: SetupUiState,
    onRestaurantNameChanged: (String) -> Unit,
    onOccasionLabelChanged: (String) -> Unit,
    onConfirmRestaurantInfo: () -> Unit,
    onAddParticipant: (String) -> Unit,
    onSelectSelf: (String) -> Unit,
    onConfirmSetup: () -> Unit,
    onDismissError: () -> Unit
) {
    var showAddParticipant by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onDismissError()
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            SetupHeader()
            Spacer(modifier = Modifier.height(18.dp))
            SetupStepIndicator(currentStep = uiState.step)
            Spacer(modifier = Modifier.height(24.dp))

            when (uiState.step) {
                SetupStep.RESTAURANT_INFO -> RestaurantInfoStep(
                    uiState = uiState,
                    onRestaurantNameChanged = onRestaurantNameChanged,
                    onOccasionLabelChanged = onOccasionLabelChanged,
                    onConfirmRestaurantInfo = onConfirmRestaurantInfo
                )

                SetupStep.ADD_GUESTS -> AddGuestsStep(
                    uiState = uiState,
                    onSelectSelf = onSelectSelf,
                    onAddParticipantClick = { showAddParticipant = true },
                    onConfirmSetup = onConfirmSetup
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showAddParticipant) {
        AddParticipantDialog(
            onDismiss = { showAddParticipant = false },
            onConfirm = { name ->
                onAddParticipant(name)
                showAddParticipant = false
            }
        )
    }
}

@Composable
private fun SetupHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .padding(0.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = TerracottaSoftBg,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Restaurant,
                        contentDescription = null,
                        tint = TerracottaPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = "SplitBite",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Prepara la mesa antes de empezar",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun SetupStepIndicator(currentStep: SetupStep) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SetupStepChip(
            number = "1",
            label = "Restaurante",
            active = currentStep == SetupStep.RESTAURANT_INFO
        )
        Text(
            text = " → ",
            color = TextSecondary,
            style = MaterialTheme.typography.bodySmall
        )
        SetupStepChip(
            number = "2",
            label = "Comensales",
            active = currentStep == SetupStep.ADD_GUESTS
        )
    }
}

@Composable
private fun SetupStepChip(number: String, label: String, active: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) TerracottaSoftBg else CardSurface,
        border = BorderStroke(1.dp, if (active) TerracottaSoftBg else CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (active) TerracottaText else TextSecondary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                color = if (active) TerracottaText else TextSecondary
            )
        }
    }
}

@Composable
private fun RestaurantInfoStep(
    uiState: SetupUiState,
    onRestaurantNameChanged: (String) -> Unit,
    onOccasionLabelChanged: (String) -> Unit,
    onConfirmRestaurantInfo: () -> Unit
) {
    Column {
        Text(
            text = "Ponle nombre a la mesa",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Así podréis reconocer la cuenta en todo momento.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = uiState.restaurantName,
            onValueChange = { name ->
                if (name.length <= 40) onRestaurantNameChanged(name)
            },
            label = { Text("Nombre del restaurante") },
            singleLine = true,
            supportingText = { Text("${uiState.restaurantName.length}/40") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = uiState.occasionLabel,
            onValueChange = { label ->
                if (label.length <= 60) onOccasionLabelChanged(label)
            },
            label = { Text("Ocasión (opcional)") },
            placeholder = { Text("Cena de cumpleaños") },
            singleLine = true,
            supportingText = { Text("${uiState.occasionLabel.length}/60") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        PrimaryTerracottaButton(
            text = "Siguiente →",
            enabled = uiState.canProceedFromRestaurant,
            onClick = onConfirmRestaurantInfo
        )
    }
}

@Composable
private fun AddGuestsStep(
    uiState: SetupUiState,
    onSelectSelf: (String) -> Unit,
    onAddParticipantClick: () -> Unit,
    onConfirmSetup: () -> Unit
) {
    Column {
        Text(
            text = "¿Quiénes comparten la mesa?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Añade a todos los que comparten la cuenta (mínimo 2)",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        if (uiState.participants.isEmpty()) {
            EmptyGuestsHint()
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.participants.forEach { participant ->
                    GuestRow(
                        participant = participant,
                        onClick = { onSelectSelf(participant.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        AddGuestButton(onClick = onAddParticipantClick)
        Spacer(modifier = Modifier.height(24.dp))

        if (uiState.participants.isNotEmpty() && !uiState.canProceedFromGuests) {
            Text(
                text = if (uiState.participants.size < 2) {
                    "Añade al menos 2 comensales para continuar"
                } else {
                    "Toca a la persona que eres tú para continuar"
                },
                style = MaterialTheme.typography.bodySmall,
                color = TerracottaText
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        PrimaryTerracottaButton(
            text = "¡Empezar a dividir!",
            enabled = uiState.canProceedFromGuests,
            onClick = onConfirmSetup
        )
    }
}

@Composable
private fun GuestRow(
    participant: ParticipantChipUi,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Seleccionar a ${participant.rawName}" }
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (participant.isActiveUser) TerracottaSoftBg else CardSurface,
        border = BorderStroke(
            1.dp,
            if (participant.isActiveUser) TerracottaPrimary else CardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ParticipantAvatar(
                initial = participant.initial,
                colorIndex = participant.colorIndex,
                size = 42.dp,
                isSelected = participant.isActiveUser
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = participant.rawName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (participant.isActiveUser) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = TerracottaPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Tú",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = TerracottaPrimary
                )
            }
        }
    }
}

@Composable
private fun EmptyGuestsHint() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Text(
            text = "Todavía no hay nadie en la mesa. Añade al primer comensal.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun AddGuestButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = TerracottaSoftBg
            ) {
                Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = "Añadir participante",
                        tint = TerracottaPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Añadir comensal",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = TerracottaText,
                fontSize = 15.sp
            )
        }
    }
}
