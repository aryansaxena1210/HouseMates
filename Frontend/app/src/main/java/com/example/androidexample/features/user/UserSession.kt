package com.example.androidexample.features.user


import androidx.compose.runtime.mutableStateOf
object UserSession {
    @JvmField var userId: Long? = null
    @JvmField var userName: String? = null
    @JvmField var userEmail: String? = null
    @JvmField var houseId: Long? = null
    @JvmField var role = mutableStateOf<String?>(null)


    // ---- Java-friendly helpers (no other changes needed) ----
    @JvmStatic fun setRoleString(value: String?) { role.value = value }
    @JvmStatic fun getRoleString(): String? = role.value
}

