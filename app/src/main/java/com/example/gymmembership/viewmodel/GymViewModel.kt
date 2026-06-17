package com.example.gymmembership.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymmembership.data.db.AppDatabase
import com.example.gymmembership.data.model.Member
import com.example.gymmembership.data.model.MemberPackage
import com.example.gymmembership.data.model.Session
import com.example.gymmembership.data.model.User
import com.example.gymmembership.data.model.UserRole
import com.example.gymmembership.data.repository.GymRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class LoginState(
    val isLoading: Boolean = false,
    val error: String? = null
)

data class EditProfileState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

data class CheckInState(
    val alreadyCheckedIn: Boolean = false,
    val justCheckedIn: Boolean = false
)

class GymViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GymRepository(AppDatabase.getInstance(application))
    private val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState

    private val _editProfileState = MutableStateFlow(EditProfileState())
    val editProfileState: StateFlow<EditProfileState> = _editProfileState

    private val _checkInState = MutableStateFlow(CheckInState())
    val checkInState: StateFlow<CheckInState> = _checkInState

    val isAdmin: Boolean get() = _currentUser.value?.role == UserRole.ADMIN.name

    val members: StateFlow<List<Member>> = repo.getAllMembers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repo.ensureAdminExists()
        }
    }

    fun getMember(id: Int): Flow<Member?> = repo.getMemberById(id)
    fun getSessions(memberId: Int): Flow<List<Session>> = repo.getSessionsByMember(memberId)
    fun getSessionCount(memberId: Int): Flow<Int> = repo.getSessionCount(memberId)

    fun login(username: String, password: String, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            _loginState.value = LoginState(isLoading = true)
            val user = repo.login(username.trim(), password.trim())
            if (user != null) {
                _currentUser.value = user
                _loginState.value = LoginState()
                onSuccess(user)
            } else {
                _loginState.value = LoginState(error = "Username atau password salah")
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _loginState.value = LoginState()
        _editProfileState.value = EditProfileState()
        _checkInState.value = CheckInState()
    }

    fun updateProfile(newUsername: String, newPassword: String, confirmPassword: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (newUsername.isBlank()) {
                _editProfileState.value = EditProfileState(error = "Username tidak boleh kosong")
                return@launch
            }
            if (newPassword.isBlank()) {
                _editProfileState.value = EditProfileState(error = "Password tidak boleh kosong")
                return@launch
            }
            if (newPassword != confirmPassword) {
                _editProfileState.value = EditProfileState(error = "Konfirmasi password tidak cocok")
                return@launch
            }
            val existing = repo.getUserByUsername(newUsername.trim())
            if (existing != null && existing.id != user.id) {
                _editProfileState.value = EditProfileState(error = "Username sudah digunakan")
                return@launch
            }
            _editProfileState.value = EditProfileState(isLoading = true)
            val updatedUser = user.copy(username = newUsername.trim(), password = newPassword.trim())
            repo.updateUser(updatedUser)
            _currentUser.value = updatedUser
            _editProfileState.value = EditProfileState(success = true)
        }
    }

    fun resetEditProfileState() {
        _editProfileState.value = EditProfileState()
    }

    // Cek status check in hari ini untuk member
    fun checkTodayStatus(memberId: Int) {
        viewModelScope.launch {
            val today = LocalDate.now().format(formatter)
            val already = repo.hasCheckedInToday(memberId, today)
            _checkInState.value = CheckInState(alreadyCheckedIn = already)
        }
    }

    // Check in via QR (dipanggil setelah QR ditampilkan & member konfirmasi)
    fun doCheckIn(memberId: Int, notes: String = "", onResult: (success: Boolean, message: String) -> Unit) {
        viewModelScope.launch {
            val today = LocalDate.now().format(formatter)
            val already = repo.hasCheckedInToday(memberId, today)
            if (already) {
                onResult(false, "Kamu sudah check in hari ini!")
            } else {
                repo.insertSession(
                    Session(
                        memberId = memberId,
                        checkInDate = today,
                        notes = notes
                    )
                )
                _checkInState.value = CheckInState(justCheckedIn = true)
                onResult(true, "Check in berhasil!")
            }
        }
    }

    // Admin check in (tetap ada batasan 1x per hari)
    fun checkIn(memberId: Int, notes: String = "", onResult: ((Boolean, String) -> Unit)? = null) {
        viewModelScope.launch {
            val today = LocalDate.now().format(formatter)
            val already = repo.hasCheckedInToday(memberId, today)
            if (already) {
                onResult?.invoke(false, "Member sudah check in hari ini!")
            } else {
                repo.insertSession(
                    Session(
                        memberId = memberId,
                        checkInDate = today,
                        notes = notes
                    )
                )
                onResult?.invoke(true, "Check in berhasil!")
            }
        }
    }

    fun renewMember(member: Member, pkg: MemberPackage, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val baseDate = try {
                val expiredDate = LocalDate.parse(member.expiredDate, formatter)
                if (expiredDate.isAfter(today)) expiredDate else today
            } catch (e: Exception) { today }
            val newExpired = baseDate.plusMonths(pkg.durationMonths.toLong())
            val updatedMember = member.copy(
                packageType = pkg.name,
                expiredDate = newExpired.format(formatter)
            )
            repo.updateMember(updatedMember)
            onDone()
        }
    }

    fun addMember(
        name: String,
        email: String,
        phone: String,
        pkg: MemberPackage,
        onDone: (memberId: Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val today = LocalDate.now()
            val expired = today.plusMonths(pkg.durationMonths.toLong())
            val newId = repo.insertMember(
                Member(
                    name = name,
                    email = email,
                    phone = phone,
                    packageType = pkg.name,
                    startDate = today.format(formatter),
                    expiredDate = expired.format(formatter)
                )
            )
            repo.insertUser(
                User(
                    username = email,
                    password = phone,
                    role = UserRole.MEMBER.name,
                    memberId = newId.toInt()
                )
            )
            onDone(newId.toInt())
        }
    }

    fun deleteMember(member: Member) {
        viewModelScope.launch { repo.deleteMember(member) }
    }

    fun isExpired(expiredDate: String): Boolean {
        return try {
            LocalDate.parse(expiredDate, formatter).isBefore(LocalDate.now())
        } catch (e: Exception) { false }
    }
}
