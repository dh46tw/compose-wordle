package tw.dh46.compose.wordle.ui.settings

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 *  Created by danielhuang on 2025/3/7
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(): ViewModel() {

    private val _isDarkTheme = mutableStateOf(false)
    val isDarkTheme: State<Boolean> = _isDarkTheme

    fun toggleDarkTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }
}