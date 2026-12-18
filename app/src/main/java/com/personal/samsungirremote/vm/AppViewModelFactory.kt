package com.personal.samsungirremote.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.personal.samsungirremote.data.AppContainer

class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel: ViewModel = when {
            modelClass.isAssignableFrom(TvRemoteViewModel::class.java) -> TvRemoteViewModel(container)
            modelClass.isAssignableFrom(DiagnosticsViewModel::class.java) -> DiagnosticsViewModel(container)
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
        return viewModel as T
    }
}
