package ru.klimtrofimov.vkeducationstarter.presentation.appdetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.klimtrofimov.vkeducationstarter.domain.repository.AppDetailsRepository
import ru.klimtrofimov.vkeducationstarter.domain.repository.AppsRepository

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AppsRepository,
    private val detailsRepository: AppDetailsRepository,
) : ViewModel() {
    private val appId: String = checkNotNull(savedStateHandle["appId"])
    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state = _state.asStateFlow()
    private var installJob: Job? = null
    private var observeJob: Job? = null

    init {
        observeAppDetails()
    }

    fun onRetryClick() {
        if (_state.value is AppDetailsState.Error) observeAppDetails()
    }

    private fun observeAppDetails() {
        observeJob?.cancel()
        _state.value = AppDetailsState.Loading
        observeJob = viewModelScope.launch {
            try {
                val showcase = repository.getCachedApps().ifEmpty { repository.getApps() }.take(9)
                detailsRepository.observeAppDetails(appId)
                    .catch { _state.value = AppDetailsState.Error }
                    .collect { appDetails ->
                        // Обновляем только данные из БД: прогресс установки и раскрытие описания сохраняются.
                        _state.update { current ->
                            if (current is AppDetailsState.Content) current.copy(appDetails = appDetails)
                            else AppDetailsState.Content(appDetails = appDetails, showcaseApps = showcase)
                        }
                    }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _state.value = AppDetailsState.Error
            }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            try {
                detailsRepository.toggleWishlist(appId)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Состояние не меняется: иконка обновляется только из БД через Flow.
            }
        }
    }

    fun onReadMoreClick() {
        _state.update { current ->
            if (current is AppDetailsState.Content) current.copy(descriptionCollapsed = false)
            else current
        }
    }

    fun onInstallClick() {
        val current = _state.value as? AppDetailsState.Content ?: return
        when (current.installState) {
            is InstallState.Installing -> {
                installJob?.cancel()
                installJob = null
                updateInstallState(InstallState.NotInstalled)
            }
            InstallState.NotInstalled -> {
                updateInstallState(InstallState.Installing(0))
                installJob = viewModelScope.launch {
                    emulateInstall()
                    installJob = null
                }
            }
            InstallState.Installed -> Unit
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 5..100 step 5) {
            delay(150)
            updateInstallState(InstallState.Installing(progress))
        }
        updateInstallState(InstallState.Installed)
    }

    private fun updateInstallState(installState: InstallState) {
        _state.update { current ->
            if (current is AppDetailsState.Content) current.copy(installState = installState)
            else current
        }
    }
}
