package com.francisco.splitbite.view

import android.content.Intent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.francisco.splitbite.R
import com.francisco.splitbite.model.PaymentConfirmationUiState
import com.francisco.splitbite.model.PaymentStatus
import com.francisco.splitbite.ui.theme.CreamBackground
import com.francisco.splitbite.ui.theme.DarkHeroCard
import com.francisco.splitbite.ui.theme.NeutralPillBg
import com.francisco.splitbite.ui.theme.SageGreen
import com.francisco.splitbite.ui.theme.SageSoftBg
import com.francisco.splitbite.ui.theme.TerracottaPrimary
import com.francisco.splitbite.ui.theme.TextPrimary
import com.francisco.splitbite.ui.theme.TextSecondary

@Composable
fun PaymentConfirmationScreen(
    uiState: PaymentConfirmationUiState,
    onToggleReceiptDialog: (Boolean) -> Unit,
    onBackToGroup: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = CreamBackground,
        bottomBar = {
            Surface(
                color = CreamBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrimaryTerracottaButton(
                        text = "Volver al grupo",
                        leadingIcon = Icons.Outlined.Group,
                        onClick = onBackToGroup
                    )
                    SecondaryOutlinedButton(
                        text = "Compartir comprobante",
                        leadingIcon = Icons.Outlined.Share,
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, uiState.shareReceiptText)
                            }
                            context.startActivity(
                                Intent.createChooser(sendIntent, "Compartir comprobante")
                            )
                        }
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.appTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    CircleIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        onClick = onBackToGroup
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = DarkHeroCard
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(SageGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "¡Pago realizado!",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tu parte de ${uiState.restaurantName} está saldada.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFB5B0A6)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = uiState.paidAmountText,
                            style = MaterialTheme.typography.headlineLarge,
                            fontSize = 34.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        StatusPillBadge(
                            text = "PAGO CONFIRMADO",
                            style = PillStyle.DARK_CHIP,
                            leadingIcon = Icons.Outlined.VerifiedUser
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
                        Text(
                            text = "Detalles del pago",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Ver recibo",
                            color = TerracottaPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { onToggleReceiptDialog(true) }
                                .padding(4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    DetailRow(
                        icon = Icons.Outlined.CreditCard,
                        label = "Método",
                        value = uiState.paymentRecord?.methodLabel ?: "-"
                    )
                    DetailRow(
                        icon = Icons.Outlined.CalendarToday,
                        label = "Fecha y hora",
                        value = uiState.paymentRecord?.timestampLabel ?: "-"
                    )
                    DetailRow(
                        icon = Icons.Outlined.Tag,
                        label = "Referencia",
                        value = uiState.paymentRecord?.reference ?: "-"
                    )
                    DetailRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "Restaurante",
                        value = uiState.paymentRecord?.restaurantName ?: uiState.restaurantName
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
                            text = "Reparto del grupo",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = uiState.groupProgress.paidVsTotalText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = SageGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (uiState.groupProgress.isTableFullySettled) {
                            "${uiState.groupProgress.paidCountLabel} · Cuenta saldada"
                        } else {
                            uiState.groupProgress.paidCountLabel
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { uiState.groupProgress.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = SageGreen,
                        trackColor = NeutralPillBg
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    uiState.participantStatuses.forEach { person ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ParticipantAvatar(
                                initial = person.initial,
                                colorIndex = person.colorIndex,
                                size = 34.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = person.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = person.amountText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPillBadge(
                                text = if (person.status == PaymentStatus.PAID) "PAGADO" else "PENDIENTE",
                                style = if (person.status == PaymentStatus.PAID) PillStyle.SAGE else PillStyle.NEUTRAL
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showReceiptDialog) {
        AlertDialog(
            onDismissRequest = { onToggleReceiptDialog(false) },
            title = { Text("Recibo de pago", fontWeight = FontWeight.Bold) },
            text = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SageSoftBg
                ) {
                    Text(
                        text = uiState.shareReceiptText,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { onToggleReceiptDialog(false) }) {
                    Text("Cerrar", color = TerracottaPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}
