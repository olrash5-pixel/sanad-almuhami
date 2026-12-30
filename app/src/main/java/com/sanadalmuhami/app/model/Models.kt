package com.sanadalmuhami.app.model

enum class VerificationStatus(val label: String) {
    VERIFIED("موثّق"),
    PENDING("قيد المراجعة"),
    REJECTED("مرفوض")
}

data class Lawyer(
    val id: String,
    val fullName: String,
    val barNumber: String,
    val state: String,
    val city: String,
    val courts: List<String>,
    val specialties: List<String>,
    val phone: String,
    val whatsapp: String,
    val officeAddress: String,
    val cardImageUrl: String = "",
    val cardImageBase64: String = "",
    val rejectionReason: String = "",
    val isAvailableForDelegation: Boolean = true,
    val isPro: Boolean = false,
    val proPlan: String = "",
    val proExpiresAt: Long = 0L,
    val isFounder: Boolean = false,
    val verificationStatus: VerificationStatus = VerificationStatus.VERIFIED,
    val completedDelegations: Int = 0,
    val ratingSum: Double = 0.0,
    val ratingCount: Int = 0,
    val ownerId: String = ""
)

data class DelegationRequest(
    val id: String,
    val title: String,
    val state: String,
    val city: String,
    val court: String,
    val taskType: String,
    val date: String,
    val details: String,
    val requesterName: String,
    val requesterCity: String,
    val contactPhone: String,
    val offeredFee: String? = null,
    val status: String = "مفتوح",
    val ownerId: String = ""
)

data class RequestComment(
    val id: String,
    val authorName: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class LegalResource(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val fileType: String = "PDF",
    val isFree: Boolean = true,
    val url: String = ""
)

data class SessionReminder(
    val id: String,
    val caseTitle: String,
    val court: String,
    val date: String,
    val time: String,
    val notes: String = ""
)

data class SupportTicket(
    val id: String,
    val type: String,
    val message: String,
    val senderName: String,
    val senderEmail: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class SubscriptionRequest(
    val id: String,
    val senderName: String,
    val senderEmail: String,
    val plan: String,
    val paymentMethod: String,
    val receiptBase64: String = "",
    val status: String = "PENDING",
    val ownerId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Formats any Sudanese phone number into international WhatsApp format (249XXXXXXXXX).
 */
fun formatSudanWhatsApp(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        digits.startsWith("249") -> digits
        digits.startsWith("00249") -> digits.removePrefix("00")
        digits.startsWith("0") -> "249" + digits.removePrefix("0")
        digits.length == 9 -> "249$digits"
        else -> digits
    }
}
