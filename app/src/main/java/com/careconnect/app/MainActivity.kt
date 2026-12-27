package com.careconnect.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.careconnect.app.ui.AppViewModel
import com.careconnect.app.ui.CareConnectApp
import com.careconnect.app.ui.theme.CareConnectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CareConnectTheme {
                val vm: AppViewModel = viewModel()
                CareConnectApp(vm)
            }
        }
    }
}
