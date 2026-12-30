package com.sanadalmuhami.app.data

import com.sanadalmuhami.app.model.DelegationRequest
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.VerificationStatus

object SampleData {
    val sudanStates = listOf(
        "الكل",
        "البحر الأحمر",
        "نهر النيل",
        "الخرطوم",
        "الجزيرة",
        "كسلا",
        "القضارف",
        "الشمالية",
        "شمال كردفان",
        "النيل الأبيض"
    )

    val specialties = listOf(
        "الكل",
        "مدني",
        "جنائي",
        "تجاري",
        "أحوال شخصية",
        "أراضٍ وعقارات"
    )

    val sampleLawyers = listOf(
        Lawyer(
            id = "1",
            fullName = "أ. محمد عثمان الحسن",
            barNumber = "SD-4120",
            state = "البحر الأحمر",
            city = "بورتسودان",
            courts = listOf("محكمة بورتسودان الجزئية", "المحكمة العامة البحر الأحمر", "محكمة الاستئناف"),
            specialties = listOf("مدني", "تجاري", "أراضٍ وعقارات"),
            phone = "0912345678",
            whatsapp = "249912345678",
            officeAddress = "بورتسودان - السوق الكبير - عمارة النيل",
            isAvailableForDelegation = true,
            verificationStatus = VerificationStatus.VERIFIED,
            completedDelegations = 14
        ),
        Lawyer(
            id = "2",
            fullName = "أ. سارة إبراهيم علي",
            barNumber = "SD-5893",
            state = "نهر النيل",
            city = "عطبرة",
            courts = listOf("محكمة عطبرة الجزئية", "محكمة الأحوال الشخصية عطبرة"),
            specialties = listOf("أحوال شخصية", "مدني"),
            phone = "0923456789",
            whatsapp = "249923456789",
            officeAddress = "عطبرة - حي المطار - قرب مجمع المحاكم",
            isAvailableForDelegation = true,
            verificationStatus = VerificationStatus.VERIFIED,
            completedDelegations = 9
        ),
        Lawyer(
            id = "3",
            fullName = "أ. خالد عبد الله الطيب",
            barNumber = "SD-3310",
            state = "كسلا",
            city = "كسلا",
            courts = listOf("محكمة كسلا الجزئية", "المحكمة الجنائية"),
            specialties = listOf("جنائي", "مدني"),
            phone = "0901122334",
            whatsapp = "249901122334",
            officeAddress = "كسلا - غرب السوق - شارع المحكمة",
            isAvailableForDelegation = true,
            verificationStatus = VerificationStatus.VERIFIED,
            completedDelegations = 21
        ),
        Lawyer(
            id = "4",
            fullName = "أ. فاطمة يوسف أحمد",
            barNumber = "SD-6204",
            state = "الشمالية",
            city = "دنقلا",
            courts = listOf("محكمة دنقلا الجزئية", "المحكمة العامة"),
            specialties = listOf("أحوال شخصية", "أراضٍ وعقارات"),
            phone = "0915566778",
            whatsapp = "249915566778",
            officeAddress = "دنقلا - وسط المدينة - مكتب العدالة",
            isAvailableForDelegation = false,
            verificationStatus = VerificationStatus.VERIFIED,
            completedDelegations = 6
        )
    )

    val sampleRequests = listOf(
        DelegationRequest(
            id = "r1",
            title = "إنابة لحضور جلسة مدنية",
            state = "البحر الأحمر",
            city = "بورتسودان",
            court = "محكمة بورتسودان الجزئية",
            taskType = "حضور جلسة",
            date = "الأحد القادم - 10:00 ص",
            details = "المطلوب حضور جلسة مرافعة وطلب تأجيل أو استلام صورة من محضر الجلسة وإرسالها واتساب.",
            requesterName = "أ. عمر صديق",
            requesterCity = "عطبرة",
            contactPhone = "0912000111",
            offeredFee = "حسب الاتفاق"
        ),
        DelegationRequest(
            id = "r2",
            title = "متابعة إعلان واستلام إيصال",
            state = "كسلا",
            city = "كسلا",
            court = "المحكمة العامة كسلا",
            taskType = "متابعة إجراء إداري",
            date = "الثلاثاء القادم",
            details = "مراجعة قلم المحكمة لاستخراج صورة طبق الأصل من حكم صادر في الدعوى رقم 215/2026.",
            requesterName = "أ. ندى حسن",
            requesterCity = "القضارف",
            contactPhone = "0922000333",
            offeredFee = "مجاني / تبادل منفعة"
        ),
        DelegationRequest(
            id = "r3",
            title = "إنابة في جلسة أحوال شخصية",
            state = "نهر النيل",
            city = "عطبرة",
            court = "محكمة الأحوال الشخصية عطبرة",
            taskType = "حضور جلسة",
            date = "الخميس القادم - 9:30 ص",
            details = "حضور جلسة صلح وإثبات حضور الموكل فقط، الأوراق جاهزة بصيغة PDF.",
            requesterName = "أ. ياسر بابكر",
            requesterCity = "بورتسودان",
            contactPhone = "0903000444",
            offeredFee = "حسب الاتفاق"
        )
    )
}
