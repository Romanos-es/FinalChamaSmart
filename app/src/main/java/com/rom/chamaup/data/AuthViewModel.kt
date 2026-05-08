package com.rom.chamaup.data

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavHostController
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.rom.chamaup.data.local.entity.User
import com.rom.chamaup.ui.navigation.ROUTE_DASHBOARD
import com.rom.chamaup.ui.navigation.ROUTE_LOGIN

class AuthViewModel(var navController: NavHostController, var context: Context) {
    var mAuth: FirebaseAuth = FirebaseAuth.getInstance()

    fun signup(fullname: String, email: String, password: String) {
        if (fullname.isBlank() || email.isBlank() || password.isBlank()) {
            Toast.makeText(context, "Fill all inputs", Toast.LENGTH_SHORT).show()
            return
        }
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener {
            if (it.isSuccessful) {
                val userId = mAuth.currentUser?.uid ?: ""
                // Fix: Use named parameters to match the User entity definition
                // id is auto-generated (Int), so we skip it.
                val userdata = User(
                    username = fullname,
                    email = email,
                    password = password,
                    role = "MEMBER"
                )
                val regRef = FirebaseDatabase.getInstance().getReference().child("users/$userId")
                regRef.setValue(userdata).addOnCompleteListener { regTask: Task<Void> ->
                    if (regTask.isSuccessful) {
                        Toast.makeText(context, "Registration Successful", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUTE_LOGIN)
                    } else {
                        Toast.makeText(context, "Registration Failed: ${regTask.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Sign up failed: ${it.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        mAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task: Task<AuthResult> ->
            if (task.isSuccessful) {
                Toast.makeText(context, "Successfully LoggedIn", Toast.LENGTH_SHORT).show()
                navController.navigate(ROUTE_DASHBOARD)
            } else {
                Toast.makeText(context, "Log In failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun logout() {
        mAuth.signOut()
        navController.navigate(ROUTE_LOGIN)
    }

    fun isloggedin(): Boolean {
        return mAuth.currentUser != null
    }
}