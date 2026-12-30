package com.sanadalmuhami.app.data

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.sanadalmuhami.app.model.DelegationRequest
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.VerificationStatus

object FirebaseRepository {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    private const val COLLECTION_REQUESTS = "delegation_requests"
    private const val COLLECTION_LAWYERS = "lawyers"

    fun listenToDelegationRequests(
        onResult: (List<DelegationRequest>) -> Unit
    ): ListenerRegistration {
        return db.collection(COLLECTION_REQUESTS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || snapshot.isEmpty) {
                    onResult(SampleData.sampleRequests)
                    return@addSnapshotListener
                }

                val list = snapshot.documents.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    DelegationRequest(
                        id = doc.id,
                        title = title,
                        state = doc.getString("state") ?: "",
                        city = doc.getString("city") ?: "",
                        court = doc.getString("court") ?: "",
                        taskType = doc.getString("taskType") ?: "إنابة قانونية",
                        date = doc.getString("date") ?: "",
                        details = doc.getString("details") ?: "",
                        requesterName = doc.getString("requesterName") ?: "",
                        requesterCity = doc.getString("requesterCity") ?: "",
                        contactPhone = doc.getString("contactPhone") ?: "",
                        offeredFee = doc.getString("offeredFee")
                    )
                }

                onResult(if (list.isEmpty()) SampleData.sampleRequests else list)
            }
    }

    fun addDelegationRequest(
        request: DelegationRequest,
        onComplete: (Boolean) -> Unit
    ) {
        val data = hashMapOf(
            "title" to request.title,
            "state" to request.state,
            "city" to request.city,
            "court" to request.court,
            "taskType" to request.taskType,
            "date" to request.date,
            "details" to request.details,
            "requesterName" to request.requesterName,
            "requesterCity" to request.requesterCity,
            "contactPhone" to request.contactPhone,
            "offeredFee" to (request.offeredFee ?: "حسب الاتفاق"),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection(COLLECTION_REQUESTS)
            .add(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun listenToLawyers(
        onResult: (List<Lawyer>) -> Unit
    ): ListenerRegistration {
        return db.collection(COLLECTION_LAWYERS)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || snapshot.isEmpty) {
                    onResult(SampleData.sampleLawyers)
                    return@addSnapshotListener
                }

                val list = snapshot.documents.mapNotNull { doc ->
                    val name = doc.getString("fullName") ?: return@mapNotNull null
                    val statusStr = doc.getString("verificationStatus") ?: "PENDING"
                    val status = runCatching { VerificationStatus.valueOf(statusStr) }
                        .getOrDefault(VerificationStatus.PENDING)
                    @Suppress("UNCHECKED_CAST")
                    Lawyer(
                        id = doc.id,
                        fullName = name,
                        barNumber = doc.getString("barNumber") ?: "",
                        state = doc.getString("state") ?: "",
                        city = doc.getString("city") ?: "",
                        courts = (doc.get("courts") as? List<String>) ?: emptyList(),
                        specialties = (doc.get("specialties") as? List<String>) ?: emptyList(),
                        phone = doc.getString("phone") ?: "",
                        whatsapp = doc.getString("whatsapp") ?: "",
                        officeAddress = doc.getString("officeAddress") ?: "",
                        isAvailableForDelegation = doc.getBoolean("isAvailableForDelegation") ?: true,
                        verificationStatus = status,
                        completedDelegations = (doc.getLong("completedDelegations") ?: 0L).toInt()
                    )
                }

                onResult(if (list.isEmpty()) SampleData.sampleLawyers else list)
            }
    }

    fun registerLawyer(
        fullName: String,
        barNumber: String,
        state: String,
        city: String,
        phone: String,
        officeAddress: String,
        cardUri: Uri?,
        onResult: (Boolean, String?) -> Unit
    ) {
        fun saveLawyerDoc(cardUrl: String) {
            val data = hashMapOf(
                "fullName" to fullName,
                "barNumber" to barNumber,
                "state" to state,
                "city" to city,
                "phone" to phone,
                "whatsapp" to phone.replace("+", "").trim(),
                "officeAddress" to officeAddress,
                "courts" to emptyList<String>(),
                "specialties" to emptyList<String>(),
                "cardImageUrl" to cardUrl,
                "isAvailableForDelegation" to true,
                "verificationStatus" to VerificationStatus.PENDING.name,
                "completedDelegations" to 0L,
                "createdAt" to System.currentTimeMillis()
            )
            db.collection(COLLECTION_LAWYERS)
                .add(data)
                .addOnSuccessListener { onResult(true, null) }
                .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
        }

        if (cardUri != null) {
            val ref = storage.reference.child("bar_cards/${barNumber}_${System.currentTimeMillis()}.jpg")
            ref.putFile(cardUri)
                .continueWithTask { task ->
                    if (!task.isSuccessful) {
                        throw task.exception ?: Exception("فشل رفع صورة البطاقة")
                    }
                    ref.downloadUrl
                }
                .addOnSuccessListener { downloadUri ->
                    saveLawyerDoc(downloadUri.toString())
                }
                .addOnFailureListener {
                    // Save registration even if Storage isn't enabled yet in Firebase Console
                    saveLawyerDoc("")
                }
        } else {
            saveLawyerDoc("")
        }
    }
}
