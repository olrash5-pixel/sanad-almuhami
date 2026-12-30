package com.sanadalmuhami.app.data

import com.sanadalmuhami.app.model.DelegationRequest
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.VerificationStatus

object SampleData {
    val sudanStates = listOf(
        "الكل",
        "الخرطوم",
        "البحر الأحمر",
        "نهر النيل",
        "الشمالية",
        "كسلا",
        "القضارف",
        "الجزيرة",
        "سنار",
        "النيل الأزرق",
        "النيل الأبيض",
        "شمال كردفان",
        "جنوب كردفان",
        "غرب كردفان",
        "شمال دارفور",
        "جنوب دارفور",
        "شرق دارفور",
        "وسط دارفور",
        "غرب دارفور"
    )

    val stateLocalities: Map<String, List<String>> = mapOf(
        "الخرطوم" to listOf("الخرطوم", "أم درمان", "بحري", "شرق النيل", "جبل أولياء", "كرري", "أم بدة"),
        "البحر الأحمر" to listOf("بورتسودان", "سواكن", "طوكر", "سنكات", "هيا", "جبيت المعادن", "حلايب", "عقيق"),
        "نهر النيل" to listOf("عطبرة", "الدامر", "شندي", "بربر", "المتمة", "أبو حمد", "البحيرة"),
        "الشمالية" to listOf("دنقلا", "مروي", "وادي حلفا", "الدبة", "البرقيق", "دلقو", "القولد"),
        "كسلا" to listOf("كسلا", "حلفا الجديدة", "خشم القربة", "نهر عطبرة", "تلكوك", "همشكوريب", "أروما"),
        "القضارف" to listOf("القضارف", "الفاو", "المفازة", "القريشة", "القلابات الشرقية", "القلابات الغربية", "الرهد"),
        "الجزيرة" to listOf("ود مدني", "المناقل", "الحصاحيصا", "رفاعة", "الكاملين", "أم القرى", "جنوب الجزيرة"),
        "سنار" to listOf("سنار", "سنجة", "السوكي", "الدندر", "أبو حجار", "الدالي والمزموم"),
        "النيل الأزرق" to listOf("الدمازين", "الروصيرص", "باو", "التضامن", "الكرمك", "قيسان"),
        "النيل الأبيض" to listOf("كوستي", "ربك", "الدويم", "القطينة", "تندلتي", "الجبلين", "السلام"),
        "شمال كردفان" to listOf("الأبيض", "الرهد", "أم روابة", "بارا", "جبرة الشيخ", "سودري", "شيكان"),
        "جنوب كردفان" to listOf("كادوقلي", "الدلنج", "أبو جبيهة", "العباسية", "رشاد", "تالودي"),
        "غرب كردفان" to listOf("الفولة", "النهود", "أبيي", "المجلد", "بابنوسة", "غبيش", "ود بندة"),
        "شمال دارفور" to listOf("الفاشر", "كبكابية", "كتم", "مليط", "الطينة", "اللعيت", "أم كدادة"),
        "جنوب دارفور" to listOf("نيالا", "برام", "رهيد البردي", "كاس", "تلس", "شعيرية"),
        "شرق دارفور" to listOf("الضعين", "بحر العرب", "عديلة", "عسلاية", "الفردوس", "ياسين"),
        "وسط دارفور" to listOf("زالنجي", "نيرتتي", "وادي صالح", "مكجر", "أم دخن", "بندسي"),
        "غرب دارفور" to listOf("الجنينة", "كرينك", "فوربرنقا", "سربا", "بيضة", "كلبس")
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

    val libraryCategories = listOf(
        "الكل",
        "قوانين سودانية",
        "نماذج عقود",
        "عرائض ومذكرات",
        "سوابق قضائية"
    )

    val sampleLibraryItems = listOf(
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib1",
            title = "قانون المعاملات المدنية السوداني لسنة 1984",
            category = "قوانين سودانية",
            summary = "النص الكامل المنظم للعقود، الالتزامات، البيع، الإيجار، والضمانات المدنية في السودان."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib2",
            title = "القانون الجنائي السوداني لسنة 1991 (مع التعديلات)",
            category = "قوانين سودانية",
            summary = "المواد الجنائية الأساسية، الجرائم والعقوبات، وأحكام المسؤولية الجنائية."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib3",
            title = "قانون الإجراءات المدنية السوداني لسنة 1983",
            category = "قوانين سودانية",
            summary = "إجراءات رفع الدعوى، الإعلان، الجلسات، الطعون، والتنفيذ المدني."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib4",
            title = "نموذج عقد إيجار عقار (قابل للتعديل)",
            category = "نماذج عقود",
            summary = "صيغة قانونية جاهزة لعقد إيجار سكني أو تجاري متوافقة مع القانون السوداني.",
            fileType = "DOCX"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib5",
            title = "نموذج عقد بيع ابتدائي لعقار / أرض",
            category = "نماذج عقود",
            summary = "صيغة متكاملة تشمل الثمن، التسليم، التزامات البائع والمشتري، والشرط الجزائي.",
            fileType = "DOCX"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib6",
            title = "نموذج عريضة دعوى مدنية / مطالبة مالية",
            category = "عرائض ومذكرات",
            summary = "هيكل جاهز لصياغة عريضة دعوى مطالبة بمبلغ مالي أو تنفيذ عقد أمام المحكمة الجزئية.",
            fileType = "DOCX"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib7",
            title = "نموذج مذكرة استئناف مدني",
            category = "عرائض ومذكرات",
            summary = "نموذج منظم لعرض الوقائع، أسباب الاستئناف، والطلبات الختامية.",
            fileType = "DOCX"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib8",
            title = "ملخص مبادئ وسوابق قضائية مختارة",
            category = "سوابق قضائية",
            summary = "مجموعة من المبادئ المهمة الصادرة عن المحكمة العليا في المنازعات المدنية والعقارية."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib9",
            title = "قانون الإجراءات الجنائية السوداني لسنة 1991",
            category = "قوانين سودانية",
            summary = "إجراءات التحري، القبض، الضمان، المحاكمة، الاستئناف، وتنفيذ الأحكام الجنائية."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib10",
            title = "قانون الأحوال الشخصية للمسلمين لسنة 1991",
            category = "قوانين سودانية",
            summary = "أحكام الزواج، الطلاق، النفقة، الحضانة، الوصية، والمواريث."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib11",
            title = "قانون الإثبات السوداني لسنة 1994",
            category = "قوانين سودانية",
            summary = "وسائل الإثبات، الشهادة، الإقرار، المستندات، والقرينة القضائية."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib12",
            title = "قانون الشركات السوداني لسنة 2015",
            category = "قوانين سودانية",
            summary = "تأسيس الشركات، الإدارة، الجمعيات العمومية، والتصفية."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib13",
            title = "قانون العمل السوداني لسنة 1997",
            category = "قوانين سودانية",
            summary = "عقود العمل، الأجور، الإجازات، إنهاء الخدمة، ومكافأة نهاية الخدمة."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib14",
            title = "قانون المحاماة السوداني لسنة 1983 وتعديلاته",
            category = "قوانين سودانية",
            summary = "شروط القيد، حقوق وواجبات المحامي، آداب المهنة، والمساءلة."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib15",
            title = "قانون تسوية الأراضي وتسجيلها لسنة 1925",
            category = "قوانين سودانية",
            summary = "أسس تسجيل الأراضي، نقل الملكية، الرهن، والمنازعات العقارية."
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib16",
            title = "قانون التحكيم السوداني لسنة 2016",
            category = "قوانين سودانية",
            summary = "اتفاق التحكيم، تشكيل الهيئة، إصدار القرار، وتنفيذه."
        )
    )

    val sampleSessions = listOf(
        com.sanadalmuhami.app.model.SessionReminder(
            id = "s1",
            caseTitle = "دعوى مطالبة مالية رقم 104/2026",
            court = "محكمة بورتسودان الجزئية",
            date = "الأحد 2027-01-03",
            time = "10:00 ص",
            notes = "مرافعة ختامية وتجهيز حافظة المستندات."
        ),
        com.sanadalmuhami.app.model.SessionReminder(
            id = "s2",
            caseTitle = "نزاع عقاري - حي المطار",
            court = "محكمة عطبرة الجزئية",
            date = "الثلاثاء 2027-01-05",
            time = "09:30 ص",
            notes = "سماع شهود المدعي."
        )
    )
}
