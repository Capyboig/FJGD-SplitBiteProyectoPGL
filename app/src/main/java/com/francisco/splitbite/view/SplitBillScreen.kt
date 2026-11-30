package com.francisco.splitbite.view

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.francisco.splitbite.R
import com.francisco.splitbite.model.AssignmentType
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.model.DishRowUi
import com.francisco.splitbite.model.ParticipantChipUi
import com.francisco.splitbite.model.SplitBillUiState
import com.francisco.splitbite.ui.theme.CreamBackground
import com.francisco.splitbite.ui.theme.DarkHeroCard
import com.francisco.splitbite.ui.theme.DarkHeroChip
import com.francisco.splitbite.ui.theme.SageGreen
import com.francisco.splitbite.ui.theme.TerracottaPrimary
import com.francisco.splitbite.ui.theme.TextPrimary
import com.francisco.splitbite.ui.theme.TextSecondary

@Composable
fun SplitBillScreen(
    uiState: SplitBillUiState,
    onSelectParticipant: (String) -> Unit,
    onAddParticipant: (String) -> Unit,
    onSetDishParticipants: (String, List<String>) -> Unit,
    onAddDish: (String, Long, DishCategory, List<String>) -> Unit,
    onUpdateTipPercentage: (Int) -> Unit,
    onResetTable: () -> Unit,
    onDismissError: () -> Unit,
    onNavigateToMyPayment: () -> Unit,
    onBackPressed: () -> Unit = {}
) {
    var editingDish by remember { mutableStateOf<DishRowUi?>(null) }
    var showAddParticipant by remember { mutableStateOf(false) }
    var showEditTip by remember { mutableStateOf(false) }
    var showAddDish by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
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
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    val ctaText = if (uiState.activeParticipantPaid) {
                        "Parte ya pagada · ${uiState.activeParticipantTotalText}"
                    } else {
                        "Revisar mi parte · ${uiState.activeParticipantTotalText}"
                    }
                    PrimaryTerracottaButton(
                        text = ctaText,
                        enabled = uiState.canProceedToPayment,
                        leadingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = onNavigateToMyPayment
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
                        onClick = onBackPressed
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.restaurantName,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = uiState.occasionLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = stringResource(R.string.cd_more_options),
                                tint = TerracottaPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Añadir plato o bebida") },
                                onClick = {
                                    showMoreMenu = false
                                    showAddDish = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Reiniciar mesa demo") },
                                onClick = {
                                    showMoreMenu = false
                                    onResetTable()
                                }
                            )
                        }
                    }
                }
            }

            item {
                HeroBillSummaryCard(
                    uiState = uiState,
                    onEditTipClick = { showEditTip = true }
                )
            }

            item {
                ParticipantsCard(
                    participants = uiState.participants,
                    onSelectParticipant = onSelectParticipant,
                    onAddClick = { showAddParticipant = true }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Platos y bebidas",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (uiState.allDishesAssigned) SageGreen else TerracottaPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = uiState.assignedCountLabel,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = if (uiState.allDishesAssigned) SageGreen else TerracottaPrimary
                        )
                    }
                }
            }

            items(uiState.dishes, key = { it.id }) { dish ->
                DishRowCard(
                    dish = dish,
                    onClick = { editingDish = dish }
                )
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }

    editingDish?.let { dish ->
        AssignDishDialog(
            dish = dish,
            participants = uiState.participants,
            activeParticipantId = uiState.activeParticipantId,
            onDismiss = { editingDish = null },
            onSave = { updatedIds ->
                onSetDishParticipants(dish.id, updatedIds)
                editingDish = null
            }
        )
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

    if (showEditTip) {
        EditTipDialog(
            currentTipPercentage = uiState.tipPercentage,
            onDismiss = { showEditTip = false },
            onConfirm = { percent ->
                onUpdateTipPercentage(percent)
                showEditTip = false
            }
        )
    }

    if (showAddDish) {
        AddDishDialog(
            participants = uiState.participants,
            onDismiss = { showAddDish = false },
            onConfirm = { name, cents, cat, assignees ->
                onAddDish(name, cents, cat, assignees)
                showAddDish = false
            }
        )
    }
}

@Composable
private fun HeroBillSummaryCard(
    uiState: SplitBillUiState,
    onEditTipClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = DarkHeroCard
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TOTAL CON PROPINA",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFB5B0A6)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.peopleAndStatusLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE0DDD5)
                    )
                }
                Text(
                    text = uiState.totalWithTipText,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = uiState.subtotalText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB5B0A6)
                )
                Text(text = "•", color = Color(0xFF78736A))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DarkHeroChip,
                    modifier = Modifier.clickable(onClick = onEditTipClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.tipAmountText,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFEAE7DF),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit_tip),
                            tint = TerracottaPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.iva_included_note),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8C877E)
            )
        }
    }
}

@Composable
private fun ParticipantsCard(
    participants: List<ParticipantChipUi>,
    onSelectParticipant: (String) -> Unit,
    onAddClick: () -> Unit
) {
    SplitBiteCard(contentPadding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿Quién comparte?",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Row(
                modifier = Modifier
                    .clickable(onClick = onAddClick)
                    .padding(vertical = 4.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.PersonAdd,
                    contentDescription = stringResource(R.string.cd_add_participant),
                    tint = TerracottaPrimary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Añadir",
                    color = TerracottaPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(participants, key = { it.id }) { person ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(64.dp)
                        .clickable { onSelectParticipant(person.id) }
                ) {
                    ParticipantAvatar(
                        initial = person.initial,
                        colorIndex = person.colorIndex,
                        size = 44.dp,
                        isSelected = person.isActiveUser
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = person.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (person.isActiveUser) FontWeight.Bold else FontWeight.Medium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (person.isPaid) "Pagado" else person.amountText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (person.isPaid) SageGreen else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DishRowCard(
    dish: DishRowUi,
    onClick: () -> Unit
) {
    val pillStyle = when {
        dish.assignmentType == AssignmentType.UNASSIGNED -> PillStyle.NEUTRAL
        dish.badgeText == "TUYO" -> PillStyle.SAGE
        dish.assignmentType == AssignmentType.SHARED -> PillStyle.TERRACOTTA
        else -> PillStyle.SAGE
    }

    SplitBiteCard(
        contentPadding = 14.dp,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DishCategoryIcon(category = dish.category)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusPillBadge(text = dish.badgeText, style = pillStyle)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = dish.subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = dish.totalPriceText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
