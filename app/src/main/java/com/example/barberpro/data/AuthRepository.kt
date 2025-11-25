package com.example.barberpro.data

import com.example.barberpro.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import android.util.Log
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersCol = firestore.collection("users")

    // REGISTER USER (Customer) DENGAN FIELD TAMBAHAN
    suspend fun register(
        name: String,
        email: String,
        password: String,
        gender: String?,
        address: String?,
        phone: String?
    ): UserProfile {
        try {
            Log.d("AuthRepo", "Starting register for email=$email")

            val result = try {
                withTimeout(15_000) {
                    auth.createUserWithEmailAndPassword(email, password).await()
                }
            } catch (t: TimeoutCancellationException) {
                Log.e("AuthRepo", "createUserWithEmailAndPassword timeout", t)
                throw Exception("Network timeout saat membuat akun. Coba lagi.")
            }

            val firebaseUser = result.user ?: throw Exception("Gagal membuat user (null)")
            Log.d("AuthRepo", "User created uid=${firebaseUser.uid}")

            val profileUpdates = userProfileChangeRequest { displayName = name }
            try {
                withTimeout(8_000) {
                    firebaseUser.updateProfile(profileUpdates).await()
                }
            } catch (t: Exception) {
                Log.w("AuthRepo", "updateProfile warning – continuing", t)
            }

            val userProfile = UserProfile(
                uid = firebaseUser.uid,
                name = name,
                email = email,
                role = "customer",
                gender = gender,
                address = address,
                phone = phone
            )

            try {
                withTimeout(20_000) {
                    usersCol.document(firebaseUser.uid).set(userProfile).await()
                }
            } catch (t: TimeoutCancellationException) {
                Log.e("AuthRepo", "Firestore set timeout", t)
                throw Exception("Network timeout saat menyimpan profil. Coba lagi.")
            } catch (t: Exception) {
                Log.e("AuthRepo", "Firestore set failed", t)
                throw t
            }

            Log.d("AuthRepo", "User saved to Firestore uid=${firebaseUser.uid}")
            return userProfile
        } catch (e: Exception) {
            Log.e("AuthRepo", "register failed", e)
            throw e
        }
    }

    // REGISTER ADMIN
    suspend fun registerAdmin(
        name: String,
        email: String,
        password: String
    ): UserProfile {
        try {
            Log.d("AuthRepo", "Starting admin register for email=$email")

            val result = try {
                withTimeout(15_000) {
                    auth.createUserWithEmailAndPassword(email, password).await()
                }
            } catch (t: TimeoutCancellationException) {
                Log.e("AuthRepo", "createUserWithEmailAndPassword timeout", t)
                throw Exception("Network timeout saat membuat akun. Coba lagi.")
            }

            val firebaseUser = result.user ?: throw Exception("Gagal membuat user (null)")
            Log.d("AuthRepo", "Admin created uid=${firebaseUser.uid}")

            val profileUpdates = userProfileChangeRequest { displayName = name }
            try {
                withTimeout(8_000) {
                    firebaseUser.updateProfile(profileUpdates).await()
                }
            } catch (t: Exception) {
                Log.w("AuthRepo", "updateProfile warning – continuing", t)
            }

            val userProfile = UserProfile(
                uid = firebaseUser.uid,
                name = name,
                email = email,
                role = "admin" // <-- Ini yang membedakan dengan customer
            )

            try {
                withTimeout(20_000) {
                    usersCol.document(firebaseUser.uid).set(userProfile).await()
                }
            } catch (t: TimeoutCancellationException) {
                Log.e("AuthRepo", "Firestore set timeout", t)
                throw Exception("Network timeout saat menyimpan profil. Coba lagi.")
            } catch (t: Exception) {
                Log.e("AuthRepo", "Firestore set failed", t)
                throw t
            }

            Log.d("AuthRepo", "Admin saved to Firestore uid=${firebaseUser.uid}")
            return userProfile
        } catch (e: Exception) {
            Log.e("AuthRepo", "admin register failed", e)
            throw e
        }
    }

    // LOGIN
    suspend fun login(email: String, password: String): UserProfile {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: throw Exception("Gagal login")

        val snap = usersCol.document(firebaseUser.uid).get().await()
        val profile = snap.toObject(UserProfile::class.java)

        return profile ?: UserProfile(
            uid = firebaseUser.uid,
            name = firebaseUser.displayName ?: "",
            email = firebaseUser.email ?: "",
            role = "customer"
        )
    }

    // GET USER YANG SEDANG LOGIN
    suspend fun getCurrentUserProfile(): UserProfile? {
        val firebaseUser = auth.currentUser ?: return null
        val snap = usersCol.document(firebaseUser.uid).get().await()
        return snap.toObject(UserProfile::class.java)
    }

    // LOGOUT
    fun signOut() {
        auth.signOut()
    }
}