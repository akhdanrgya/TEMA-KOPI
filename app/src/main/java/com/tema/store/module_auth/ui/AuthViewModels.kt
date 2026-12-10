package com.tema.store.module_auth.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tema.store.core.network.AddressDto
import com.tema.store.core.network.AddressRequest
import com.tema.store.core.network.ApiException
import com.tema.store.core.network.ProfileRequest
import com.tema.store.core.network.RegisterRequest
import com.tema.store.core.network.UserDto
import com.tema.store.core.ui.UiState
import com.tema.store.module_auth.data.AddressRepository
import com.tema.store.module_auth.data.AuthRepository
import com.tema.store.module_auth.data.AuthValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Mengubah error dari repository menjadi pesan untuk UI. */
internal fun Throwable.userMessage() = message ?: "Terjadi kesalahan"
internal fun Throwable.fieldErrors() = (this as? ApiException)?.fieldErrors.orEmpty()

// ---------------- Login ----------------

data class LoginForm(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    private val _form = MutableStateFlow(LoginForm())
    val form: StateFlow<LoginForm> = _form.asStateFlow()

    private val _state = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val state: StateFlow<UiState<UserDto>> = _state.asStateFlow()

    fun onEmailChange(value: String) = _form.update { it.copy(email = value, emailError = null) }
    fun onPasswordChange(value: String) = _form.update { it.copy(password = value, passwordError = null) }

    fun login() {
        val f = _form.value
        // Field login menerima email atau nomor HP.
        val emailError = if ("@" in f.email) AuthValidator.email(f.email)
        else AuthValidator.required(f.email, "Email atau nomor HP")
        val passwordError = AuthValidator.required(f.password, "Kata sandi")
        if (emailError != null || passwordError != null) {
            _form.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        _state.value = UiState.Loading
        viewModelScope.launch {
            repository.login(f.email, f.password)
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(it.userMessage()) }
        }
    }

    fun dismissError() {
        if (_state.value is UiState.Error) _state.value = UiState.Idle
    }
}

// ---------------- Register ----------------

data class RegisterForm(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val errors: Map<String, String> = emptyMap(),
)

@HiltViewModel
class RegisterViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    private val _form = MutableStateFlow(RegisterForm())
    val form: StateFlow<RegisterForm> = _form.asStateFlow()

    private val _state = MutableStateFlow<UiState<UserDto>>(UiState.Idle)
    val state: StateFlow<UiState<UserDto>> = _state.asStateFlow()

    fun onChange(field: String, value: String) = _form.update {
        when (field) {
            "name" -> it.copy(name = value)
            "email" -> it.copy(email = value)
            "phone" -> it.copy(phone = value)
            "password" -> it.copy(password = value)
            else -> it.copy(confirmPassword = value)
        }.copy(errors = it.errors - field)
    }

    fun register() {
        val f = _form.value
        val errors = buildMap {
            AuthValidator.required(f.name, "Nama")?.let { put("name", it) }
            AuthValidator.email(f.email)?.let { put("email", it) }
            AuthValidator.phone(f.phone)?.let { put("phone", it) }
            AuthValidator.password(f.password)?.let { put("password", it) }
            if (f.confirmPassword != f.password) put("confirm", "Konfirmasi kata sandi tidak sama")
        }
        if (errors.isNotEmpty()) {
            _form.update { it.copy(errors = errors) }
            return
        }
        _state.value = UiState.Loading
        viewModelScope.launch {
            repository.register(RegisterRequest(f.name.trim(), f.email.trim(), f.phone.trim(), f.password))
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { e ->
                    _form.update { it.copy(errors = e.fieldErrors()) }
                    _state.value = UiState.Error(e.userMessage())
                }
        }
    }

    fun dismissError() {
        if (_state.value is UiState.Error) _state.value = UiState.Idle
    }
}

// ---------------- Profil ----------------

data class ProfileForm(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val currentPassword: String = "",
    val newPassword: String = "",
    val errors: Map<String, String> = emptyMap(),
)

@HiltViewModel
class ProfileViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    private val _profile = MutableStateFlow<UiState<UserDto>>(UiState.Loading)
    val profile: StateFlow<UiState<UserDto>> = _profile.asStateFlow()

    private val _editing = MutableStateFlow(false)
    val editing: StateFlow<Boolean> = _editing.asStateFlow()

    private val _form = MutableStateFlow(ProfileForm())
    val form: StateFlow<ProfileForm> = _form.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val saveState: StateFlow<UiState<Unit>> = _saveState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _profile.value = UiState.Loading
        viewModelScope.launch {
            repository.getProfile()
                .onSuccess { _profile.value = UiState.Success(it) }
                .onFailure { _profile.value = UiState.Error(it.userMessage()) }
        }
    }

    fun startEdit() {
        val user = (_profile.value as? UiState.Success)?.data ?: return
        _form.value = ProfileForm(user.name, user.email, user.phone)
        _editing.value = true
    }

    fun cancelEdit() {
        _editing.value = false
    }

    fun onChange(field: String, value: String) = _form.update {
        when (field) {
            "name" -> it.copy(name = value)
            "email" -> it.copy(email = value)
            "phone" -> it.copy(phone = value)
            "current_password" -> it.copy(currentPassword = value)
            else -> it.copy(newPassword = value)
        }.copy(errors = it.errors - field)
    }

    fun save() {
        val f = _form.value
        val changingPassword = f.newPassword.isNotEmpty()
        val errors = buildMap {
            AuthValidator.required(f.name, "Nama")?.let { put("name", it) }
            AuthValidator.email(f.email)?.let { put("email", it) }
            AuthValidator.phone(f.phone)?.let { put("phone", it) }
            if (changingPassword) {
                AuthValidator.password(f.newPassword)?.let { put("password", it) }
                AuthValidator.required(f.currentPassword, "Kata sandi lama")?.let { put("current_password", it) }
            }
        }
        if (errors.isNotEmpty()) {
            _form.update { it.copy(errors = errors) }
            return
        }
        _saveState.value = UiState.Loading
        viewModelScope.launch {
            val request = ProfileRequest(
                f.name.trim(), f.email.trim(), f.phone.trim(),
                currentPassword = f.currentPassword.takeIf { changingPassword },
                password = f.newPassword.takeIf { changingPassword },
            )
            repository.updateProfile(request)
                .onSuccess {
                    _profile.value = UiState.Success(it)
                    _editing.value = false
                    _saveState.value = UiState.Success(Unit)
                }
                .onFailure { e ->
                    _form.update { it.copy(errors = e.fieldErrors()) }
                    _saveState.value = UiState.Error(e.userMessage())
                }
        }
    }

    fun consumeSaveState() {
        _saveState.value = UiState.Idle
    }

    /** Sesi dihapus oleh repository; App otomatis kembali ke layar login. */
    fun logout() {
        viewModelScope.launch { repository.logout() }
    }
}

// ---------------- Daftar alamat ----------------

@HiltViewModel
class AddressListViewModel @Inject constructor(private val repository: AddressRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<AddressDto>>>(UiState.Loading)
    val state: StateFlow<UiState<List<AddressDto>>> = _state.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun load() {
        if (_state.value !is UiState.Success) _state.value = UiState.Loading
        viewModelScope.launch {
            repository.getAddresses()
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(it.userMessage()) }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            repository.deleteAddress(id)
                .onSuccess {
                    _message.value = "Alamat dihapus"
                    load()
                }
                .onFailure { _message.value = it.userMessage() }
        }
    }

    fun consumeMessage() {
        _message.value = null
    }
}

// ---------------- Form alamat ----------------

data class AddressForm(
    val recipient: String = "",
    val phone: String = "",
    val fullAddress: String = "",
    val city: String = "",
    val postalCode: String = "",
    val errors: Map<String, String> = emptyMap(),
)

@HiltViewModel
class AddressFormViewModel @Inject constructor(
    private val repository: AddressRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    /** -1 berarti tambah alamat baru. */
    val addressId: Long = savedStateHandle.get<Long>("addressId") ?: -1L
    val isEdit get() = addressId > 0

    private val _form = MutableStateFlow(AddressForm())
    val form: StateFlow<AddressForm> = _form.asStateFlow()

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val state: StateFlow<UiState<Unit>> = _state.asStateFlow()

    init {
        if (isEdit) {
            viewModelScope.launch {
                repository.getAddresses().onSuccess { list ->
                    list.firstOrNull { it.id == addressId }?.let { a ->
                        _form.value = AddressForm(a.recipient, a.phone, a.fullAddress, a.city, a.postalCode)
                    }
                }
            }
        }
    }

    fun onChange(field: String, value: String) = _form.update {
        when (field) {
            "recipient" -> it.copy(recipient = value)
            "phone" -> it.copy(phone = value)
            "full_address" -> it.copy(fullAddress = value)
            "city" -> it.copy(city = value)
            else -> it.copy(postalCode = value.filter(Char::isDigit).take(5))
        }.copy(errors = it.errors - field)
    }

    fun save() {
        val f = _form.value
        val errors = buildMap {
            AuthValidator.required(f.recipient, "Nama penerima")?.let { put("recipient", it) }
            AuthValidator.phone(f.phone)?.let { put("phone", it) }
            AuthValidator.required(f.fullAddress, "Alamat lengkap")?.let { put("full_address", it) }
            AuthValidator.required(f.city, "Kota")?.let { put("city", it) }
            AuthValidator.postalCode(f.postalCode)?.let { put("postal_code", it) }
        }
        if (errors.isNotEmpty()) {
            _form.update { it.copy(errors = errors) }
            return
        }
        _state.value = UiState.Loading
        viewModelScope.launch {
            val request = AddressRequest(f.recipient.trim(), f.phone.trim(), f.fullAddress.trim(), f.city.trim(), f.postalCode)
            val result = if (isEdit) repository.updateAddress(addressId, request) else repository.addAddress(request)
            result
                .onSuccess { _state.value = UiState.Success(Unit) }
                .onFailure { e ->
                    _form.update { it.copy(errors = e.fieldErrors()) }
                    _state.value = UiState.Error(e.userMessage())
                }
        }
    }

    fun dismissError() {
        if (_state.value is UiState.Error) _state.value = UiState.Idle
    }
}
