package com.francisco.splitbite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.francisco.splitbite.repository.SplitBiteRepositoryProvider
import com.francisco.splitbite.ui.theme.SplitBiteTheme
import com.francisco.splitbite.view.SplitBiteNavHost
import com.francisco.splitbite.viewmodel.MyPaymentViewModel
import com.francisco.splitbite.viewmodel.MyPaymentViewModelFactory
import com.francisco.splitbite.viewmodel.PaymentConfirmationViewModel
import com.francisco.splitbite.viewmodel.PaymentConfirmationViewModelFactory
import com.francisco.splitbite.viewmodel.SplitBillViewModel
import com.francisco.splitbite.viewmodel.SplitBillViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = SplitBiteRepositoryProvider.instance

        setContent {
            SplitBiteTheme {
                val splitBillViewModel: SplitBillViewModel = viewModel(
                    factory = SplitBillViewModelFactory(repository)
                )
                val myPaymentViewModel: MyPaymentViewModel = viewModel(
                    factory = MyPaymentViewModelFactory(repository)
                )
                val paymentConfirmationViewModel: PaymentConfirmationViewModel = viewModel(
                    factory = PaymentConfirmationViewModelFactory(repository)
                )

                SplitBiteNavHost(
                    splitBillViewModel = splitBillViewModel,
                    myPaymentViewModel = myPaymentViewModel,
                    paymentConfirmationViewModel = paymentConfirmationViewModel,
                    onExitApp = { finish() }
                )
            }
        }
    }
}
