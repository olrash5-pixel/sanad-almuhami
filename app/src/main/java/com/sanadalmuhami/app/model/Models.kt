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
    val isAvailableForDelegation: Boolean = true,
    val verificationStatus: VerificationStatus = VerificationStatus.VERIFIED,
    val completedDelegations: Int = 0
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
    val offeredFee: String? = null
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
