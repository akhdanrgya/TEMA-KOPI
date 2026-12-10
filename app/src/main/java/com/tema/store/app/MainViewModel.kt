package com.tema.store.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tema.store.core.data.CartCounter
import com.tema.store.core.data.Session
import com.tema.store.core.data.SessionStore
import com.tema.store.core.network.ApiService
import com.tema.store.core.network.safeApiCall
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SessionState {
    data object Checking : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val session: Session) : SessionState
}

/** Memantau sesi login (DataStore) untuk menentukan layar awal dan menu sesuai role. */
@HiltViewModel
class MainViewModel @Inject constructor(
    sessionStore: SessionStore,
    private val cartCounter: CartCounter,
    private val api: ApiService,
) : ViewModel() {
    val sessionState: StateFlow<SessionState> = sessionStore.session
        .map { if (it == null) SessionState.LoggedOut else SessionState.LoggedIn(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Checking)

    val cartCount: StateFlow<Int> = cartCounter.count

    init {
        // Isi badge keranjang sekali setiap kali pembeli login.
        viewModelScope.launch {
            sessionState.filterIsInstance<SessionState.LoggedIn>().map { it.session.token }.distinctUntilChanged().collect {
                cartCounter.set(0)
                safeApiCall { api.getCart() }.onSuccess { cart -> cartCounter.set(cart.items.size) }
            }
        }
    }
}
