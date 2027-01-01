package com.sanadalmuhami.app.data

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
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
import com.sanadalmuhami.app.model.RequestComment
import com.sanadalmuhami.app.model.SessionReminder
import com.sanadalmuhami.app.model.SubscriptionRequest
import com.sanadalmuhami.app.model.SupportTicket
import com.sanadalmuhami.app.model.VerificationStatus
import com.sanadalmuhami.app.model.formatSudanWhatsApp

object FirebaseRepository {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private const val COLLECTION_REQUESTS = "delegation_requests"
    private const val COLLECTION_LAWYERS = "lawyers"

    // Only these admin accounts can see and use the Admin Review Panel
    private val ADMIN_EMAILS = setOf("olrash5@gmail.com")

    fun currentUser(): FirebaseUser? = auth.currentUser

    fun isCurrentUserAdmin(): Boolean {
        val email = auth.currentUser?.email?.lowercase()?.trim() ?: return false
        return ADMIN_EMAILS.contains(email)
    }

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
                        offeredFee = doc.getString("offeredFee"),
                        status = doc.getString("status") ?: "مفتوح",
                        ownerId = doc.getString("ownerId") ?: ""
                    )
                }

                onResult(if (list.isEmpty()) SampleData.sampleRequests else list)
            }
    }

    fun addDelegationRequest(
        request: DelegationRequest,
        onComplete: (Boolean) -> Unit
    ) {
        val formattedPhone = formatSudanWhatsApp(request.contactPhone)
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
            "contactPhone" to formattedPhone,
            "offeredFee" to (request.offeredFee ?: "حسب الاتفاق"),
            "ownerId" to (auth.currentUser?.uid ?: "guest"),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection(COLLECTION_REQUESTS)
            .add(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    // ---- تعليقات واستفسارات طلب الإنابة ----
    fun listenToComments(
        requestId: String,
        onResult: (List<RequestComment>) -> Unit
    ): ListenerRegistration {
        return db.collection(COLLECTION_REQUESTS)
            .document(requestId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.mapNotNull { doc ->
                    val text = doc.getString("text") ?: return@mapNotNull null
                    RequestComment(
                        id = doc.id,
                        authorName = doc.getString("authorName") ?: "محامٍ",
                        text = text,
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }
                onResult(list)
            }
    }

    fun addComment(
        requestId: String,
        authorName: String,
        text: String,
        onComplete: (Boolean) -> Unit
    ) {
        val data = hashMapOf(
            "authorName" to authorName,
            "text" to text.trim(),
            "ownerId" to (auth.currentUser?.uid ?: "guest"),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection(COLLECTION_REQUESTS)
            .document(requestId)
            .collection("comments")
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
                        whatsapp = formatSudanWhatsApp(doc.getString("whatsapp") ?: doc.getString("phone") ?: ""),
                        officeAddress = doc.getString("officeAddress") ?: "",
                        cardImageUrl = doc.getString("cardImageUrl") ?: "",
                        cardImageBase64 = doc.getString("cardImageBase64") ?: "",
                        rejectionReason = doc.getString("rejectionReason") ?: "",
                        isAvailableForDelegation = doc.getBoolean("isAvailableForDelegation") ?: true,
                        isPro = doc.getBoolean("isPro") ?: false,
                        proPlan = doc.getString("proPlan") ?: "",
                        proExpiresAt = doc.getLong("proExpiresAt") ?: 0L,
                        isFounder = doc.getBoolean("isFounder") ?: false,
                        verificationStatus = status,
                        completedDelegations = (doc.getLong("completedDelegations") ?: 0L).toInt(),
                        ratingSum = doc.getDouble("ratingSum") ?: 0.0,
                        ratingCount = (doc.getLong("ratingCount") ?: 0L).toInt(),
                        ownerId = doc.getString("ownerId") ?: ""
                    )
                }

                onResult(if (list.isEmpty()) SampleData.sampleLawyers else list)
            }
    }

    fun updateLawyerVerification(
        lawyerId: String,
        newStatus: VerificationStatus,
        reason: String = "",
        onComplete: (Boolean) -> Unit
    ) {
        val updates = hashMapOf<String, Any>(
            "verificationStatus" to newStatus.name,
            "rejectionReason" to if (newStatus == VerificationStatus.REJECTED) reason.trim() else ""
        )
        if (newStatus == VerificationStatus.VERIFIED || newStatus == VerificationStatus.REJECTED) {
            // حذف صورة البطاقة تلقائياً بعد البت في الطلب لتوفير المساحة وحماية الخصوصية
            updates["cardImageBase64"] = ""
        }
        db.collection(COLLECTION_LAWYERS)
            .document(lawyerId)
            .update(updates)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun compressImageToBase64(context: Context, uri: Uri): String {
        return runCatching {
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            val maxDim = 720
            var sampleSize = 1
            while (boundsOptions.outWidth / sampleSize > maxDim * 2 ||
                boundsOptions.outHeight / sampleSize > maxDim * 2
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val original = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return ""

            val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height))
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    maxOf(1, (original.width * scale).toInt()),
                    maxOf(1, (original.height * scale).toInt()),
                    true
                )
            } else {
                original
            }

            val output = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 55, output)
            Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
        }.getOrDefault("")
    }

    fun registerLawyer(
        context: Context,
        fullName: String,
        barNumber: String,
        state: String,
        city: String,
        phone: String,
        officeAddress: String,
        cardUri: Uri?,
        onResult: (Boolean, String?) -> Unit
    ) {
        val sudanWa = formatSudanWhatsApp(phone)
        val base64Card = if (cardUri != null) compressImageToBase64(context, cardUri) else ""

        val data = hashMapOf(
            "fullName" to fullName,
            "barNumber" to barNumber,
            "state" to state,
            "city" to city,
            "phone" to phone.trim(),
            "whatsapp" to sudanWa,
            "officeAddress" to officeAddress,
            "courts" to emptyList<String>(),
            "specialties" to emptyList<String>(),
            "cardImageUrl" to "",
            "cardImageBase64" to base64Card,
            "rejectionReason" to "",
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
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(emptyList())
            return ListenerRegistration { }
        }
        return db.collection("sessions")
            .whereEqualTo("ownerId", uid)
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
        if (sessionId !in setOf("s1", "s2")) {
            db.collection("sessions").document(sessionId).delete()
        }
    }

    // ---- دوال تحكم الأدمن ----
    fun updateDelegationStatus(requestId: String, newStatus: String) {
        if (requestId.isBlank() || requestId in setOf("r1", "r2", "r3")) return
        db.collection("delegation_requests")
            .document(requestId)
            .update("status", newStatus)
    }

    fun deleteDelegationRequest(requestId: String) {
        if (requestId !in setOf("r1", "r2", "r3")) {
            db.collection(COLLECTION_REQUESTS).document(requestId).delete()
        }
    }

    fun deleteLibraryResource(resourceId: String) {
        if (resourceId.length > 6) {
            db.collection("legal_library").document(resourceId).delete()
        }
    }

    data class AnnouncementData(
        val text: String = "",
        val imageBase64: String = "",
        val imageUrl: String = "",
        val isMarquee: Boolean = true
    )

    fun listenToAnnouncement(onResult: (String) -> Unit): ListenerRegistration {
        return db.collection("app_config")
            .document("announcement")
            .addSnapshotListener { snapshot, _ ->
                onResult(snapshot?.getString("text") ?: "")
            }
    }

    fun listenToAnnouncementData(onResult: (AnnouncementData) -> Unit): ListenerRegistration {
        return db.collection("app_config")
            .document("announcement")
            .addSnapshotListener { snapshot, _ ->
                onResult(
                    AnnouncementData(
                        text = snapshot?.getString("text") ?: "",
                        imageBase64 = snapshot?.getString("imageBase64") ?: "",
                        imageUrl = snapshot?.getString("imageUrl") ?: "",
                        isMarquee = snapshot?.getBoolean("isMarquee") ?: true
                    )
                )
            }
    }

    fun setAnnouncement(
        text: String,
        imageBase64: String = "",
        imageUrl: String = "",
        isMarquee: Boolean = true,
        onComplete: (Boolean) -> Unit
    ) {
        val data = hashMapOf(
            "text" to text.trim(),
            "imageBase64" to imageBase64,
            "imageUrl" to imageUrl.trim(),
            "isMarquee" to isMarquee,
            "updatedAt" to System.currentTimeMillis()
        )
        db.collection("app_config")
            .document("announcement")
            .set(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    // ---- الاقتراحات والشكاوى والإبلاغ عن المخالفات (support_tickets) ----
    fun submitSupportTicket(
        type: String,
        message: String,
        onComplete: (Boolean) -> Unit
    ) {
        val user = auth.currentUser
        val data = hashMapOf(
            "type" to type,
            "message" to message.trim(),
            "senderName" to (user?.displayName ?: user?.email?.substringBefore("@") ?: "محامٍ"),
            "senderEmail" to (user?.email ?: ""),
            "ownerId" to (user?.uid ?: "guest"),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection("support_tickets")
            .add(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun listenToSupportTickets(
        onResult: (List<SupportTicket>) -> Unit
    ): ListenerRegistration {
        return db.collection("support_tickets")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.mapNotNull { doc ->
                    val msg = doc.getString("message") ?: return@mapNotNull null
                    SupportTicket(
                        id = doc.id,
                        type = doc.getString("type") ?: "اقتراح",
                        message = msg,
                        senderName = doc.getString("senderName") ?: "محامٍ",
                        senderEmail = doc.getString("senderEmail") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }
                onResult(list)
            }
    }

    fun deleteSupportTicket(ticketId: String) {
        db.collection("support_tickets").document(ticketId).delete()
    }

    // ---- إحصائية عدد الزوار / فتح التطبيق (app_config/stats) ----
    fun recordAppVisit() {
        val data = hashMapOf<String, Any>(
            "visits" to com.google.firebase.firestore.FieldValue.increment(1),
            "lastVisitAt" to System.currentTimeMillis()
        )
        db.collection("app_config")
            .document("stats")
            .set(data, com.google.firebase.firestore.SetOptions.merge())
    }

    fun listenToAppVisits(onResult: (Long) -> Unit): ListenerRegistration {
        return db.collection("app_config")
            .document("stats")
            .addSnapshotListener { snapshot, _ ->
                onResult(snapshot?.getLong("visits") ?: 0L)
            }
    }

    // ---- طلبات الاشتراك والترقية (subscription_requests) ----
    fun submitSubscriptionRequest(
        context: Context,
        plan: String,
        paymentMethod: String,
        receiptUri: Uri?,
        onResult: (Boolean, String?) -> Unit
    ) {
        val user = auth.currentUser
        val base64Receipt = if (receiptUri != null) compressImageToBase64(context, receiptUri) else ""
        val data = hashMapOf(
            "senderName" to (user?.displayName ?: user?.email?.substringBefore("@") ?: "محامٍ"),
            "senderEmail" to (user?.email ?: ""),
            "plan" to plan,
            "paymentMethod" to paymentMethod,
            "receiptBase64" to base64Receipt,
            "status" to "PENDING",
            "ownerId" to (user?.uid ?: "guest"),
            "createdAt" to System.currentTimeMillis()
        )
        db.collection("subscription_requests")
            .add(data)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { e -> onResult(false, e.localizedMessage) }
    }

    fun listenToSubscriptionRequests(
        onResult: (List<SubscriptionRequest>) -> Unit
    ): ListenerRegistration {
        return db.collection("subscription_requests")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    onResult(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot.documents.mapNotNull { doc ->
                    val plan = doc.getString("plan") ?: return@mapNotNull null
                    SubscriptionRequest(
                        id = doc.id,
                        senderName = doc.getString("senderName") ?: "محامٍ",
                        senderEmail = doc.getString("senderEmail") ?: "",
                        plan = plan,
                        paymentMethod = doc.getString("paymentMethod") ?: "بنكك",
                        receiptBase64 = doc.getString("receiptBase64") ?: "",
                        status = doc.getString("status") ?: "PENDING",
                        ownerId = doc.getString("ownerId") ?: "",
                        createdAt = doc.getLong("createdAt") ?: 0L
                    )
                }
                onResult(list)
            }
    }

    fun updateSubscriptionStatus(
        requestId: String,
        newStatus: String,
        ownerId: String = "",
        selectedPlan: String = "",
        durationDays: Int = 30,
        onComplete: (Boolean) -> Unit
    ) {
        db.collection("subscription_requests")
            .document(requestId)
            .update(
                mapOf(
                    "status" to newStatus,
                    "receiptBase64" to "" // حذف صورة الإيصال تلقائياً لتوفير المساحة
                )
            )
            .addOnSuccessListener {
                if (ownerId.isNotBlank() && ownerId != "guest") {
                    val isPro = (newStatus == "APPROVED")
                    val expiresAt = if (isPro) System.currentTimeMillis() + (durationDays * 86_400_000L) else 0L
                    val updates = hashMapOf<String, Any>(
                        "isPro" to isPro,
                        "proPlan" to if (isPro) selectedPlan else "",
                        "proExpiresAt" to expiresAt
                    )
                    db.collection("lawyers")
                        .whereEqualTo("ownerId", ownerId)
                        .get()
                        .addOnSuccessListener { querySnapshot ->
                            for (doc in querySnapshot.documents) {
                                doc.reference.update(updates)
                            }
                            onComplete(true)
                        }
                        .addOnFailureListener { onComplete(true) }
                } else {
                    onComplete(true)
                }
            }
            .addOnFailureListener { onComplete(false) }
    }

    fun deleteSubscriptionRequest(requestId: String) {
        db.collection("subscription_requests").document(requestId).delete()
    }

    fun updateLawyerPro(lawyerId: String, isPro: Boolean) {
        if (lawyerId.isBlank() || lawyerId in setOf("1", "2", "3", "4")) return
        db.collection("lawyers").document(lawyerId).update("isPro", isPro)
    }

    fun updateLawyerFounder(lawyerId: String, isFounder: Boolean) {
        if (lawyerId.isBlank() || lawyerId in setOf("1", "2", "3", "4")) return
        db.collection("lawyers").document(lawyerId).update("isFounder", isFounder)
    }

    fun rateLawyer(lawyerId: String, stars: Int, onComplete: (Boolean) -> Unit) {
        if (lawyerId.isBlank() || lawyerId in setOf("1", "2", "3", "4") || stars !in 1..5) {
            onComplete(false)
            return
        }
        db.collection("lawyers")
            .document(lawyerId)
            .update(
                mapOf(
                    "ratingSum" to com.google.firebase.firestore.FieldValue.increment(stars.toDouble()),
                    "ratingCount" to com.google.firebase.firestore.FieldValue.increment(1L)
                )
            )
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    // ---- بيانات حسابات التحويل المحلي (app_config/payment) ----
    data class PaymentInfo(
        val accountName: String = "",
        val bankakNumber: String = "",
        val fawryNumber: String = "",
        val ocashNumber: String = ""
    )

    fun listenToPaymentInfo(onResult: (PaymentInfo) -> Unit): ListenerRegistration {
        return db.collection("app_config")
            .document("payment")
            .addSnapshotListener { snapshot, _ ->
                onResult(
                    PaymentInfo(
                        accountName = snapshot?.getString("accountName") ?: "",
                        bankakNumber = snapshot?.getString("bankakNumber") ?: "",
                        fawryNumber = snapshot?.getString("fawryNumber") ?: "",
                        ocashNumber = snapshot?.getString("ocashNumber") ?: ""
                    )
                )
            }
    }

    fun setPaymentInfo(info: PaymentInfo, onComplete: (Boolean) -> Unit) {
        val data = hashMapOf(
            "accountName" to info.accountName.trim(),
            "bankakNumber" to info.bankakNumber.trim(),
            "fawryNumber" to info.fawryNumber.trim(),
            "ocashNumber" to info.ocashNumber.trim(),
            "updatedAt" to System.currentTimeMillis()
        )
        db.collection("app_config")
            .document("payment")
            .set(data)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}
