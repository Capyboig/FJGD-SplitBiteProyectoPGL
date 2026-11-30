package com.francisco.splitbite.view

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.francisco.splitbite.viewmodel.MyPaymentViewModel
import com.francisco.splitbite.viewmodel.PaymentConfirmationViewModel
import com.francisco.splitbite.viewmodel.SetupViewModel
import com.francisco.splitbite.viewmodel.SplitBillViewModel

enum class SplitBiteScreen {
    SETUP,
    SPLIT_BILL,
    MY_PAYMENT,
    PAYMENT_CONFIRMATION
}

fun previousScreenFor(current: SplitBiteScreen): SplitBiteScreen? = when (current) {
    SplitBiteScreen.SETUP -> null
    SplitBiteScreen.SPLIT_BILL -> SplitBiteScreen.SETUP
    SplitBiteScreen.MY_PAYMENT -> SplitBiteScreen.SPLIT_BILL
    SplitBiteScreen.PAYMENT_CONFIRMATION -> SplitBiteScreen.SPLIT_BILL
}

@Composable
fun SplitBiteNavHost(
    setupViewModel: SetupViewModel,
    splitBillViewModel: SplitBillViewModel,
    myPaymentViewModel: MyPaymentViewModel,
    paymentConfirmationViewModel: PaymentConfirmationViewModel,
    startOnSetup: Boolean = false,
    onExitApp: () -> Unit = {}
) {
    var currentScreen by rememberSaveable {
        mutableStateOf(if (startOnSetup) SplitBiteScreen.SETUP else SplitBiteScreen.SPLIT_BILL)
    }

    LaunchedEffect(myPaymentViewModel) {
        myPaymentViewModel.paymentSucceededEvent.collect {
            currentScreen = SplitBiteScreen.PAYMENT_CONFIRMATION
        }
    }

    BackHandler(enabled = currentScreen != SplitBiteScreen.SPLIT_BILL) {
        val previous = previousScreenFor(currentScreen)
        if (previous != null) {
            currentScreen = previous
        } else {
            onExitApp()
        }
    }

    when (currentScreen) {
        SplitBiteScreen.SETUP -> {
            val state by setupViewModel.uiState.collectAsState()
            SetupScreen(
                uiState = state,
                onRestaurantNameChanged = setupViewModel::onRestaurantNameChanged,
                onOccasionLabelChanged = setupViewModel::onOccasionLabelChanged,
                onConfirmRestaurantInfo = setupViewModel::onConfirmRestaurantInfo,
                onAddParticipant = setupViewModel::onAddParticipant,
                onSelectSelf = setupViewModel::onSelectSelf,
                onConfirmSetup = {
                    if (setupViewModel.onConfirmSetup()) {
                        currentScreen = SplitBiteScreen.SPLIT_BILL
                    }
                },
                onDismissError = setupViewModel::onDismissError
            )
        }

        SplitBiteScreen.SPLIT_BILL -> {
            val state by splitBillViewModel.uiState.collectAsState()
            SplitBillScreen(
                uiState = state,
                onSelectParticipant = splitBillViewModel::onSelectParticipant,
                onAddParticipant = splitBillViewModel::onAddParticipant,
                onSetDishParticipants = splitBillViewModel::onSetDishParticipants,
                onAddDish = splitBillViewModel::onAddDish,
                onUpdateTipPercentage = splitBillViewModel::onUpdateTipPercentage,
                onResetTable = splitBillViewModel::onResetTable,
                onDismissError = splitBillViewModel::onDismissError,
                onNavigateToMyPayment = { currentScreen = SplitBiteScreen.MY_PAYMENT },
                onBackPressed = { currentScreen = SplitBiteScreen.SETUP }
            )
        }

        SplitBiteScreen.MY_PAYMENT -> {
            val state by myPaymentViewModel.uiState.collectAsState()
            MyPaymentScreen(
                uiState = state,
                onBack = { currentScreen = SplitBiteScreen.SPLIT_BILL },
                onSelectPaymentMethod = myPaymentViewModel::onSelectPaymentMethod,
                onAddPaymentMethod = myPaymentViewModel::onAddPaymentMethod,
                onDismissError = myPaymentViewModel::onDismissError,
                onConfirmPayment = myPaymentViewModel::onConfirmPayment
            )
        }

        SplitBiteScreen.PAYMENT_CONFIRMATION -> {
            val state by paymentConfirmationViewModel.uiState.collectAsState()
            PaymentConfirmationScreen(
                uiState = state,
                onToggleReceiptDialog = paymentConfirmationViewModel::onToggleReceiptDialog,
                onBackToGroup = { currentScreen = SplitBiteScreen.SPLIT_BILL }
            )
        }
    }
}
