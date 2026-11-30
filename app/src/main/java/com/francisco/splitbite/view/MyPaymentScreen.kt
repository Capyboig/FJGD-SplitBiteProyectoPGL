package com.francisco.splitbite.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.francisco.splitbite.R
import com.francisco.splitbite.model.MyPaymentUiState
import com.francisco.splitbite.model.PaymentMethod
import com.francisco.splitbite.ui.theme.AmberWarningBg
import com.francisco.splitbite.ui.theme.AmberWarningBorder
import com.francisco.splitbite.ui.theme.AmberWarningText
import com.francisco.splitbite.ui.theme.CardBorder
import com.francisco.splitbite.ui.theme.CreamBackground
import com.francisco.splitbite.ui.theme.DarkHeroCard
import com.francisco.splitbite.ui.theme.TerracottaPrimary
import com.francisco.splitbite.ui.theme.TextPrimary
import com.francisco.splitbite.ui.theme.TextSecondary

@Composable
fun MyPaymentScreen(
    uiState: MyPaymentUiState,
    onBack: () -> Unit,
    onSelectPaymentMethod: (String) -> Unit,
    onAddPaymentMethod: (String, String) -> Unit,
    onDismissError: () -> Unit,
    onConfirmPayment: () -> Unit
) {
    var showMethodPicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onDismissError()
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(
                color = CreamBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total a pagar",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = uiState.totalToPayText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    PrimaryTerracottaButton(
                        text = "Pagar ${uiState.totalToPayText}",
                        enabled = uiState.canPay,
                        leadingIcon = Icons.Outlined.Lock,
                        onClick = onConfirmPayment
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        onClick = onBack
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Tu parte",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = uiState.occasionSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            item {
                SplitBiteCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ParticipantAvatar(
                                initial = uiState.header.initial,
                                colorIndex = uiState.header.colorIndex,
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = uiState.header.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = uiState.header.itemCountLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "PAGAS",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = uiState.header.totalToPayText,
                                style = MaterialTheme.typography.headlineLarge,
                                fontSize = 26.sp,
                                color = TextPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    StatusPillBadge(
                        text = if (uiState.header.isPaid) "PAGADO" else "PARTE REVISADA",
                        style = PillStyle.SAGE,
                        leadingIcon = Icons.Outlined.CheckCircle
                    )
                }
            }

            item {
                SplitBiteCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tu consumo",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = uiState.consumedSubtotalText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    uiState.consumedItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DishCategoryIcon(category = item.category)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = item.fractionDetailText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = item.shareAmountText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = CardBorder
                    )

                    SummaryLineRow("Consumo asignado", uiState.consumedSubtotalText, bold = true)
                    Spacer(modifier = Modifier.height(6.dp))
                    SummaryLineRow(uiState.tipLabel, uiState.tipAmountText, bold = false)
                    Spacer(modifier = Modifier.height(6.dp))
                    SummaryLineRow("IVA incluido", uiState.ivaIncludedText, bold = false, muted = true)
                }
            }

            item {
                SplitBiteCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 34.dp)
                                .background(DarkHeroCard, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.selectedPaymentMethod?.brand?.take(4)?.uppercase() ?: "CARD",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MÉTODO DE PAGO",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = uiState.selectedPaymentMethod?.displayLabel ?: "Sin tarjeta",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "Cambiar",
                            color = TerracottaPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { showMethodPicker = true }
                                .padding(6.dp)
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = AmberWarningBg,
                    border = BorderStroke(1.dp, AmberWarningBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = AmberWarningText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.safe_payment_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberWarningText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    if (showMethodPicker) {
        PaymentMethodPickerDialog(
            methods = uiState.availablePaymentMethods,
            selectedId = uiState.selectedPaymentMethod?.id,
            onDismiss = { showMethodPicker = false },
            onSelect = { id ->
                onSelectPaymentMethod(id)
                showMethodPicker = false
            },
            onAddMethod = { brand, last4 ->
                onAddPaymentMethod(brand, last4)
                showMethodPicker = false
            }
        )
    }
}

@Composable
private fun SummaryLineRow(
    label: String,
    value: String,
    bold: Boolean,
    muted: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            color = if (muted) TextSecondary else TextPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = if (muted) TextSecondary else TextPrimary
        )
    }
}

@Composable
private fun PaymentMethodPickerDialog(
    methods: List<PaymentMethod>,
    selectedId: String?,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    onAddMethod: (String, String) -> Unit
) {
    var addingNew by remember { mutableStateOf(false) }
    var brand by remember { mutableStateOf("") }
    var last4 by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (addingNew) "Nueva tarjeta" else "Selecciona método de pago",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (!addingNew) {
                Column {
                    methods.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(method.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = method.id == selectedId,
                                onClick = { onSelect(method.id) }
                            )
                            Text(text = method.displayLabel)
                        }
                    }
                    TextButton(onClick = { addingNew = true }) {
                        Text("+ Añadir nueva tarjeta", color = TerracottaPrimary)
                    }
                }
            } else {
                Column {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Marca (ej. Visa, Amex)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = last4,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) last4 = it },
                        label = { Text("Últimos 4 dígitos") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (addingNew) {
                TextButton(onClick = { onAddMethod(brand, last4) }) {
                    Text("Guardar", color = TerracottaPrimary, fontWeight = FontWeight.Bold)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Cerrar")
                }
            }
        },
        dismissButton = {
            if (addingNew) {
                TextButton(onClick = { addingNew = false }) {
                    Text("Volver")
                }
            }
        }
    )
}
