package com.sanadalmuhami.app.data

import android.app.Activity
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage
import com.sanadalmuhami.app.model.DelegationRequest
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.LegalResource
import com.sanadalmuhami.app.model.SessionReminder
import com.sanadalmuhami.app.model.VerificationStatus

object FirebaseRepository {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private const val COLLECTION_REQUESTS = "delegation_requests"
    private const val COLLECTION_LAWYERS = "lawyers"

    fun currentUser(): FirebaseUser? = auth.currentUser

    fun signInWithGoogle(
        activity: Activity,
        onResult: (Boolean, String?) -> Unit
    ) {
        val provider = OAuthProvider.newBuilder("google.com").build()
        auth.startActivityForSignInWithProvider(activity, provider)
            .addOnSuccessListener {
                subscribeToGeneralAlerts()
                onResult(true, null)
            }
            .addOnFailureListener { e ->
                onResult(false, e.localizedMessage)
            }
    }

    fun signOut() {
        auth.signOut()
    }

    fun subscribeToGeneralAlerts() {
        runCatching {
            FirebaseMessaging.getInstance().subscribeToTopic("delegations_all")
        }
    }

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
            "ownerId" to (auth.currentUser?.uid ?: "guest"),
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

    fun updateLawyerVerification(
        lawyerId: String,
        newStatus: VerificationStatus,
        onComplete: (Boolean) -> Unit
    ) {
        db.collection(COLLECTION_LAWYERS)
            .document(lawyerId)
            .update("verificationStatus", newStatus.name)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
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
                "ownerId" to (auth.currentUser?.uid ?: "guest"),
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
                    saveLawyerDoc("")
                }
        } else {
            saveLawyerDoc("")
        }
    }

    // ---- المكتبة القانونية (legal_library) ----
    fun listenToLibrary(
        onResult: (List<LegalResource>) -> Unit
    ): ListenerRegistration {
        return db.collection("legal_library")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || snapshot.isEmpty) {
                    onResult(SampleData.sampleLibraryItems)
                    return@addSnapshotListener
                }
                val list = snapshot.documents.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    LegalResource(
                        id = doc.id,
                        title = title,
                        category = doc.getString("category") ?: "قوانين سودانية",
                        summary = doc.getString("summary") ?: "",
                        fileType = doc.getString("fileType") ?: "PDF",
                        isFree = doc.getBoolean("isFree") ?: true,
                        url = doc.getString("url") ?: ""
                    )
                }
                onResult(if (list.isEmpty()) SampleData.sampleLibraryItems else list)
            }
    }

    fun addLibraryResource(
        resource: LegalResource,
        onComplete: (Boolean) -> Unit
    ) {
        val data = hashMapOf(
            "title" to resource.title,
            "category" to resource.category,
            "summary" to resource.summary,
            "fileType" to resource.fileType,
            "isFree" to resource.isFree,
            "url" to resource.url,
            "ownerId" to (auth.currentUser?.uid ?: "guest"),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection("legal_library")
            .add(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    // ---- أجندة الجلسات والتذكيرات (sessions) ----
    fun listenToSessions(
        onResult: (List<SessionReminder>) -> Unit
    ): ListenerRegistration {
        return db.collection("sessions")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || snapshot.isEmpty) {
                    onResult(SampleData.sampleSessions)
                    return@addSnapshotListener
                }
                val uid = auth.currentUser?.uid
                val list = snapshot.documents.mapNotNull { doc ->
                    val owner = doc.getString("ownerId")
                    if (uid != null && owner != null && owner != uid && owner != "guest") {
                        return@mapNotNull null
                    }
                    val title = doc.getString("caseTitle") ?: return@mapNotNull null
                    SessionReminder(
                        id = doc.id,
                        caseTitle = title,
                        court = doc.getString("court") ?: "",
                        date = doc.getString("date") ?: "",
                        time = doc.getString("time") ?: "",
                        notes = doc.getString("notes") ?: ""
                    )
                }
                onResult(if (list.isEmpty()) SampleData.sampleSessions else list)
            }
    }

    fun addSession(
        session: SessionReminder,
        onComplete: (Boolean) -> Unit
    ) {
        val data = hashMapOf(
            "caseTitle" to session.caseTitle,
            "court" to session.court,
            "date" to session.date,
            "time" to session.time,
            "notes" to session.notes,
            "ownerId" to (auth.currentUser?.uid ?: "guest"),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection("sessions")
            .add(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun deleteSession(sessionId: String) {
        if (!sessionId.startsWith("s")) {
            db.collection("sessions").document(sessionId).delete()
        }
    }
}
