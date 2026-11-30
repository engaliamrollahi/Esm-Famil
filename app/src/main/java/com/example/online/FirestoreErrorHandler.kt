package com.example.online

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE,
}

data class FirestoreErrorInfo(
    val error: String,
    val operationType: OperationType,
    val path: String,
    val authUid: String?,
    val providerIds: List<String>,
)

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String,
): Nothing {
    val auth = Firebase.auth
    val user = auth.currentUser
    val info = FirestoreErrorInfo(
        error = error.message ?: error.toString(),
        operationType = operationType,
        path = path,
        authUid = user?.uid,
        providerIds = user?.providerData?.map { it.providerId }.orEmpty(),
    )
    Log.e("FirestoreError", "Operation=${info.operationType} Path=${info.path} Info=$info", error)
    throw RuntimeException(friendlyFirestoreMessage(error), error)
}

fun friendlyFirestoreMessage(error: Throwable): String {
    val code = (error as? FirebaseFirestoreException)?.code
    return when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "دسترسی مجاز نیست. لطفاً مطمئن شوید وارد حساب گوگل شده‌اید و اتاق در وضعیت مناسب است."
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "اتصال به سرور ابری برقرار نشد. لطفاً اینترنت خود را بررسی کنید."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "اتاق مورد نظر پیدا نشد یا بسته شده است."
        else -> error.localizedMessage?.takeIf { it.isNotBlank() } ?: "خطا در ارتباط با سرور آنلاین."
    }
}
