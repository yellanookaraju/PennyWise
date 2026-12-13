package com.nookaraju.pennywise.data.receipt

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import java.security.MessageDigest
import java.util.UUID

class ReceiptStorage(
    context: Context,
    private val userId: String
) {

    private val applicationContext =
        context.applicationContext

    private val firebaseAuth =
        FirebaseAuth.getInstance()

    private val accountHash =
        MessageDigest.getInstance("SHA-256")
            .digest(userId.toByteArray(Charsets.UTF_8))
            .joinToString("") {
                "%02x".format(it.toInt() and 0xff)
            }

    private val receiptDirectory =
        File(
            applicationContext.filesDir,
            "receipts/$accountHash"
        )

    private val validFileName = Regex(
        "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.jpg"
    )

    private fun ensureActiveSession() {

        check(userId.isNotBlank())

        check(firebaseAuth.currentUser?.uid == userId) {
            "An authenticated session is required."
        }
    }

    fun createReceiptFile(): File {

        ensureActiveSession()

        check(
            receiptDirectory.isDirectory ||
                receiptDirectory.mkdirs()
        ) {
            "Unable to create receipt directory."
        }

        val file = File(
            receiptDirectory,
            "${UUID.randomUUID()}.jpg"
        )

        check(file.createNewFile()) {
            "Unable to create receipt file."
        }

        return file
    }

    fun getReceiptFile(fileName: String): File {

        ensureActiveSession()

        require(validFileName.matches(fileName)) {
            "Invalid receipt filename."
        }

        return File(receiptDirectory, fileName)
    }

    fun receiptExists(fileName: String): Boolean {

        val file = getReceiptFile(fileName)

        return file.isFile && file.length() > 0
    }

    fun deleteReceipt(fileName: String): Boolean {

        val file = getReceiptFile(fileName)

        return !file.exists() || file.delete()
    }
}