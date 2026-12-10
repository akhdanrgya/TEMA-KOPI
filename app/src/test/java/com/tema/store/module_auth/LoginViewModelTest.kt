package com.tema.store.module_auth

import com.tema.store.MainDispatcherRule
import com.tema.store.core.network.ApiException
import com.tema.store.core.network.UserDto
import com.tema.store.core.ui.UiState
import com.tema.store.module_auth.data.AuthRepository
import com.tema.store.module_auth.data.AuthValidator
import com.tema.store.module_auth.ui.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repository = mockk<AuthRepository>()
    private val user = UserDto(2, "Rico Roastery", "roastery@tema.id", "081234567890", "BUYER")

    @Test
    fun `input kosong tidak memanggil repository dan menampilkan error field`() {
        val vm = LoginViewModel(repository)
        vm.login()

        assertNotNull(vm.form.value.emailError)
        assertNotNull(vm.form.value.passwordError)
        coVerify(exactly = 0) { repository.login(any(), any()) }
    }

    @Test
    fun `format email salah ditolak di sisi aplikasi`() {
        val vm = LoginViewModel(repository)
        vm.onEmailChange("roastery@tema")
        vm.onPasswordChange("password123")
        vm.login()

        assertEquals("Format email tidak valid", vm.form.value.emailError)
    }

    @Test
    fun `login sukses menghasilkan UiState Success`() {
        coEvery { repository.login("roastery@tema.id", "password123") } returns Result.success(user)
        val vm = LoginViewModel(repository)
        vm.onEmailChange("roastery@tema.id")
        vm.onPasswordChange("password123")
        vm.login()

        assertEquals(UiState.Success(user), vm.state.value)
    }

    @Test
    fun `login gagal dari server menghasilkan UiState Error dengan pesan server`() {
        coEvery { repository.login(any(), any()) } returns Result.failure(ApiException("Email/nomor HP atau kata sandi salah", 401))
        val vm = LoginViewModel(repository)
        vm.onEmailChange("081234567890")
        vm.onPasswordChange("salah")
        vm.login()

        val state = vm.state.value
        assertTrue(state is UiState.Error)
        assertEquals("Email/nomor HP atau kata sandi salah", (state as UiState.Error).message)
    }

    @Test
    fun `validator auth`() {
        assertNull(AuthValidator.phone("081234567890"))
        assertNotNull(AuthValidator.phone("12345"))
        assertNotNull(AuthValidator.password("pendek"))
        assertNull(AuthValidator.postalCode("40115"))
        assertNotNull(AuthValidator.postalCode("401"))
    }
}
