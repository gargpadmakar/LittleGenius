package com.example.data.curriculum

import com.example.domain.model.BodySafetyRule
import com.example.domain.model.BodySafetyZone
import com.example.domain.model.BodySafetyZoneLevel
import com.example.domain.model.SafeTouchScenario
import com.example.domain.model.TouchSafetyType

/**
 * Age-appropriate, non-scary, bilingual (English + Hindi) Good Touch & Bad Touch curriculum
 * designed around pediatric child-safety principles: the Swimsuit Rule and NO -> Move Away -> Tell.
 */
object BodySafetyCatalog {

    val bodySafetyZones: List<BodySafetyZone> = listOf(
        BodySafetyZone(
            id = "zone_hands",
            englishTitle = "Hands (High-Five!)",
            hindiTitle = "हाथ (हाई-फाइव)",
            zoneLevel = BodySafetyZoneLevel.SAFE,
            ruleSummary = "Hands are great for friendly high-fives and holding Mummy or Daddy's hand safely!",
            hindiSummary = "हाथ से हम दोस्त को हाई-फाइव देते हैं और मम्मी-पापा का हाथ पकड़कर चलते हैं।",
            spokenEnglish = "Hands! Safe for friendly high-fives and holding Mummy or Daddy's hand!",
            spokenHindi = "हाथ सुरक्षित हिस्सा हैं, हाई-फाइव और मम्मी-पापा का हाथ पकड़ने के लिए।",
            anchorX = 0.276f,
            anchorY = 0.530f,
            isSymmetric = true
        ),
        BodySafetyZone(
            id = "zone_head",
            englishTitle = "Head (Gentle Pat)",
            hindiTitle = "सिर (प्यार भरी शाबाशी)",
            zoneLevel = BodySafetyZoneLevel.SAFE,
            ruleSummary = "A soft, kind pat on the head for doing a great job feels warm and happy!",
            hindiSummary = "अच्छा काम करने पर मम्मी-पापा या टीचर की प्यार भरी शाबाशी अच्छा स्पर्श है।",
            spokenEnglish = "Head! A gentle pat on the head for good work is a warm safe touch!",
            spokenHindi = "अच्छा काम करने पर सिर पर प्यार भरी शाबाशी अच्छा स्पर्श है।",
            anchorX = 0.500f,
            anchorY = 0.128f,
            isSymmetric = false
        ),
        BodySafetyZone(
            id = "zone_shoulders",
            englishTitle = "Shoulders (Side Hug)",
            hindiTitle = "कंधे (प्यारी झप्पी)",
            zoneLevel = BodySafetyZoneLevel.SAFE,
            ruleSummary = "A friendly tap on the shoulder or a warm hug from parents makes you feel safe!",
            hindiSummary = "मम्मी-पापा की प्यारी झप्पी या दोस्त की हल्की थपथपी सुरक्षित स्पर्श है।",
            spokenEnglish = "Shoulders! A kind hug from Mummy or Daddy makes you feel happy and safe!",
            spokenHindi = "कंधे और मम्मी-पापा की प्यार भरी झप्पी सुरक्षित स्पर्श है।",
            anchorX = 0.382f,
            anchorY = 0.305f,
            isSymmetric = true
        ),
        BodySafetyZone(
            id = "zone_cheeks_mouth",
            englishTitle = "Cheeks & Mouth",
            hindiTitle = "गाल और मुँह",
            zoneLevel = BodySafetyZoneLevel.ASK_FIRST,
            ruleSummary = "Your face belongs to you! If anyone tries to kiss or pinch your cheeks and you don't like it, say No thank you!",
            hindiSummary = "आपका चेहरा आपका है! अगर कोई गाल खींचे या ज़बरदस्ती चूमना चाहे तो प्यार से नहीं बोलें।",
            spokenEnglish = "Cheeks and Mouth! Your face is yours. You can always say no to kisses or cheek pinches!",
            spokenHindi = "गाल और मुँह आपके हैं। अगर अच्छा न लगे तो आप हमेशा नहीं कह सकते हैं।",
            anchorX = 0.498f,
            anchorY = 0.228f,
            isSymmetric = false
        ),
        BodySafetyZone(
            id = "zone_chest_swimsuit",
            englishTitle = "Chest (Swimsuit Rule)",
            hindiTitle = "सीना (निजी हिस्सा)",
            zoneLevel = BodySafetyZoneLevel.PRIVATE_NO_TOUCH,
            ruleSummary = "Private zone covered by your shirt and swimsuit! Only YOU touch here, or Mummy/Daddy and a Doctor with parents beside you.",
            hindiSummary = "कपड़ों से ढका निजी हिस्सा! यहाँ सिर्फ आप, या मम्मी-पापा के सामने डॉक्टर जाँच के लिए छू सकते हैं।",
            spokenEnglish = "Chest! Private swimsuit zone! Nobody should touch here except Mummy, Daddy, or a doctor with your parents there.",
            spokenHindi = "सीना कपड़ों से ढका निजी हिस्सा है। मम्मी-पापा के बिना कोई इसे नहीं छू सकता।",
            anchorX = 0.498f,
            anchorY = 0.385f,
            isSymmetric = false
        ),
        BodySafetyZone(
            id = "zone_bottom_swimsuit",
            englishTitle = "Bottom (Swimsuit Rule)",
            hindiTitle = "निजी हिस्सा (शॉर्ट्स)",
            zoneLevel = BodySafetyZoneLevel.PRIVATE_NO_TOUCH,
            ruleSummary = "Private zone covered by your swimsuit or shorts! If anyone touches here, say NO loudly, move away, and tell Mummy or Daddy!",
            hindiSummary = "शॉर्ट्स से ढका आपका निजी हिस्सा! अगर कोई इसे छुए तो जोर से नहीं बोलें, दूर हटें और मम्मी-पापा को बताएं।",
            spokenEnglish = "Swimsuit bottom zone is private! Only Mummy or Daddy to help you stay clean. If anyone else touches, say NO and tell Mummy!",
            spokenHindi = "शॉर्ट्स से ढका हिस्सा निजी है। कोई और छुए तो जोर से नहीं बोलें और मम्मी-पापा को बताएं।",
            anchorX = 0.498f,
            anchorY = 0.625f,
            isSymmetric = false
        ),
        BodySafetyZone(
            id = "zone_knees_feet",
            englishTitle = "Legs & Feet (Play Safely)",
            hindiTitle = "पैर (खेलना और दौड़ना)",
            zoneLevel = BodySafetyZoneLevel.SAFE,
            ruleSummary = "Strong legs and feet help you run, jump, and play games safely with friends!",
            hindiSummary = "मज़बूत पैर खेलने, कूदने और दौड़ने के लिए हैं। चोट लगे तो तुरंत बताएं।",
            spokenEnglish = "Legs and feet! For running, jumping, and playing safely!",
            spokenHindi = "पैर खेलने और दौड़ने के लिए हैं।",
            anchorX = 0.420f,
            anchorY = 0.822f,
            isSymmetric = true
        )
    )

    val bodySafetyRules: List<BodySafetyRule> = listOf(
        BodySafetyRule(
            stepNumber = 1,
            id = "rule_say_no",
            englishTitle = "1. Say \"NO!\" Loudly",
            hindiTitle = "१. जोर से \"नहीं!\" बोलो",
            description = "If a touch feels scary, yucky, or hurts, look up and say \"NO! Stop!\"",
            hindiDescription = "अगर कोई स्पर्श बुरा या डरावना लगे तो तुरंत बोलें — नहीं! रुक जाओ!",
            spokenEnglish = "Step 1: Say NO loudly! I do not like this!",
            spokenHindi = "पहला कदम: जोर से नहीं बोलो!"
        ),
        BodySafetyRule(
            stepNumber = 2,
            id = "rule_move_away",
            englishTitle = "2. Move Away Fast",
            hindiTitle = "२. तुरंत दूर हट जाओ",
            description = "Walk or run right away to a bright, safe place near Mummy, Daddy, or a teacher.",
            hindiDescription = "तुरंत वहाँ से हटकर मम्मी-पापा, टीचर या सुरक्षित जगह पर चले जाओ।",
            spokenEnglish = "Step 2: Move away fast to a safe place!",
            spokenHindi = "दूसरा कदम: तुरंत सुरक्षित जगह पर चले जाओ!"
        ),
        BodySafetyRule(
            stepNumber = 3,
            id = "rule_tell_adult",
            englishTitle = "3. Tell a Trusted Grown-Up",
            hindiTitle = "३. मम्मी-पापा को तुरंत बताओ",
            description = "Tell Mummy, Daddy, Dadi, Dada, or your teacher right away. Never hide body secrets!",
            hindiDescription = "मम्मी, पापा, दादी-दादा या टीचर को सब बताएं। कोई भी बात न छुपाएं!",
            spokenEnglish = "Step 3: Tell Mummy, Daddy, or your teacher! Never keep unsafe secrets!",
            spokenHindi = "तीसरा कदम: मम्मी-पापा या टीचर को तुरंत बताएं!"
        )
    )

    val safeTouchScenarios: List<SafeTouchScenario> = listOf(
        SafeTouchScenario(
            id = "st_parent_hug",
            englishTitle = "Warm Bedtime Hug",
            hindiTitle = "मम्मी-पापा की प्यारी झप्पी",
            situation = "Mummy or Daddy gives you a warm, gentle bedtime hug that makes you smile.",
            hindiSituation = "सोने से पहले मम्मी या पापा आपको प्यार से गले लगाते हैं और आप खुश होते हैं।",
            safetyType = TouchSafetyType.GOOD_TOUCH,
            actionAdvice = "Good Touch! It makes your heart feel happy, safe, and loved.",
            hindiActionAdvice = "अच्छा स्पर्श! यह आपको सुरक्षित और खुश महसूस कराता है।",
            spokenEnglish = "Warm bedtime hug from Mummy or Daddy! That is a Good Touch!",
            spokenHindi = "मम्मी-पापा की प्यारी झप्पी अच्छा स्पर्श है।",
            illustrationTag = "hug"
        ),
        SafeTouchScenario(
            id = "st_private_swimsuit",
            englishTitle = "Touching Swimsuit Parts",
            hindiTitle = "निजी हिस्से को छूना",
            situation = "Someone tries to touch parts of your body covered by your swimsuit or shorts.",
            hindiSituation = "कोई आपके कपड़ों या स्विमसूट से ढके निजी हिस्से को छूने की कोशिश करता है।",
            safetyType = TouchSafetyType.BAD_TOUCH,
            actionAdvice = "Bad Touch! Say \"NO!\" loudly, move away fast, and tell Mummy or Daddy!",
            hindiActionAdvice = "बुरा स्पर्श! जोर से नहीं बोलें, दूर हटें और मम्मी-पापा को तुरंत बताएं।",
            spokenEnglish = "Someone touching your private swimsuit parts is a Bad Touch! Say NO, run away, and tell Mummy or Daddy!",
            spokenHindi = "निजी हिस्से को छूना बुरा स्पर्श है! जोर से नहीं बोलो और मम्मी-पापा को बताओ।",
            illustrationTag = "swimsuit"
        ),
        SafeTouchScenario(
            id = "st_high_five",
            englishTitle = "Friendly High-Five",
            hindiTitle = "दोस्त के साथ हाई-फाइव",
            situation = "Your friend or teacher gives you a joyful high-five when you solve a puzzle!",
            hindiSituation = "पहेली सुलझाने पर आपके दोस्त या टीचर खुशी से हाई-फाइव देते हैं।",
            safetyType = TouchSafetyType.GOOD_TOUCH,
            actionAdvice = "Good Touch! High-fives celebrate good work and feel friendly and fun.",
            hindiActionAdvice = "अच्छा स्पर्श! हाई-फाइव खुशी और दोस्ती का सुरक्षित स्पर्श है।",
            spokenEnglish = "A cheerful high-five on your hand is a Good Touch!",
            spokenHindi = "दोस्त या टीचर का हाई-फाइव अच्छा स्पर्श है।",
            illustrationTag = "highfive"
        ),
        SafeTouchScenario(
            id = "st_secret_touch",
            englishTitle = "\"Keep This a Secret!\" Touch",
            hindiTitle = "\"मम्मी-पापा से छुपाना\" स्पर्श",
            situation = "Someone touches you and says, \"Don't tell Mummy or Daddy! Keep this our secret!\"",
            hindiSituation = "कोई आपको छूकर कहता है कि \"यह बात मम्मी या पापा को मत बताना!\"",
            safetyType = TouchSafetyType.BAD_TOUCH,
            actionAdvice = "Bad Touch! Safe grown-ups NEVER ask you to keep secrets from Mummy or Daddy!",
            hindiActionAdvice = "बुरा स्पर्श! अच्छे बड़े कभी मम्मी-पापा से बात छुपाने को नहीं कहते। तुरंत बताएं!",
            spokenEnglish = "A secret touch is a Bad Touch! Never keep body secrets—always tell Mummy or Daddy!",
            spokenHindi = "मम्मी-पापा से छुपाने वाला स्पर्श बुरा स्पर्श है। तुरंत मम्मी-पापा को बताएं!",
            illustrationTag = "secret"
        ),
        SafeTouchScenario(
            id = "st_holding_hands",
            englishTitle = "Holding Hands Crossing Road",
            hindiTitle = "सड़क पार करते समय हाथ पकड़ना",
            situation = "Daddy holds your hand firmly and gently while crossing a busy street.",
            hindiSituation = "सड़क पार करते समय पापा आपका हाथ सुरक्षित रखने के लिए पकड़ते हैं।",
            safetyType = TouchSafetyType.GOOD_TOUCH,
            actionAdvice = "Good Touch! Holding hands with parents keeps you safe around traffic.",
            hindiActionAdvice = "अच्छा स्पर्श! सड़क पर मम्मी-पापा का हाथ पकड़ना आपको सुरक्षित रखता है।",
            spokenEnglish = "Daddy holding your hand while crossing the road is a Good Touch!",
            spokenHindi = "सड़क पार करते समय पापा का हाथ पकड़ना अच्छा स्पर्श है।",
            illustrationTag = "road"
        ),
        SafeTouchScenario(
            id = "st_hitting_pinching",
            englishTitle = "Hitting, Pinching or Pushing",
            hindiTitle = "मारना, चिकोटी काटना या धक्का देना",
            situation = "Someone pinches your cheek hard, hits you, or pushes you and it hurts.",
            hindiSituation = "कोई आपको जोर से चिकोटी काटता है, मारता है या धक्का देता है जिससे दर्द होता है।",
            safetyType = TouchSafetyType.BAD_TOUCH,
            actionAdvice = "Bad Touch! Nobody is allowed to hurt your body. Say \"NO!\" and tell a trusted grown-up!",
            hindiActionAdvice = "बुरा स्पर्श! किसी को भी आपको चोट पहुँचाने का हक नहीं है। नहीं बोलें और बताएं!",
            spokenEnglish = "Hitting, pinching, or hurting your body is a Bad Touch! Say NO and tell an adult!",
            spokenHindi = "मारना, चिकोटी काटना या चोट पहुँचाना बुरा स्पर्श है। नहीं बोलें और बड़ों को बताएं!",
            illustrationTag = "hurt"
        ),
        SafeTouchScenario(
            id = "st_doctor_with_parent",
            englishTitle = "Doctor Checkup With Mummy",
            hindiTitle = "मम्मी के सामने डॉक्टर की जाँच",
            situation = "A doctor listens to your heartbeat while Mummy or Daddy holds your hand right beside you.",
            hindiSituation = "मम्मी या पापा के पास खड़े रहते हुए डॉक्टर आपकी धड़कन सुनते हैं।",
            safetyType = TouchSafetyType.GOOD_TOUCH,
            actionAdvice = "Good Touch! Doctors check your health ONLY when Mummy or Daddy is right there with you.",
            hindiActionAdvice = "अच्छा स्पर्श! डॉक्टर मम्मी-पापा की मौजूदगी में आपकी सेहत की जाँच करते हैं।",
            spokenEnglish = "A doctor checkup with Mummy or Daddy right beside you is a Good Touch!",
            spokenHindi = "मम्मी-पापा के सामने डॉक्टर की जाँच अच्छा स्पर्श है।",
            illustrationTag = "doctor"
        ),
        SafeTouchScenario(
            id = "st_forced_kiss",
            englishTitle = "Unwanted Forced Hug or Kiss",
            hindiTitle = "ज़बरदस्ती गले लगाना या चूमना",
            situation = "Someone wants to kiss or squeeze you even when you feel uncomfortable and shy.",
            hindiSituation = "आपका मन न होने पर भी कोई आपको ज़बरदस्ती गले लगाने या चूमने की कोशिश करता है।",
            safetyType = TouchSafetyType.BAD_TOUCH,
            actionAdvice = "Bad Touch! Your body is yours! Say \"No thank you, high-five instead!\" and step back.",
            hindiActionAdvice = "बुरा स्पर्श! आपका शरीर आपका है। आप प्यार से \"नहीं, सिर्फ हाई-फाइव\" बोलकर पीछे हट सकते हैं।",
            spokenEnglish = "If a hug or kiss makes you uncomfortable, it is okay to say NO and offer a wave or high-five!",
            spokenHindi = "अगर गले लगना या चूमना अच्छा न लगे, तो आप हमेशा नहीं बोल सकते हैं!",
            illustrationTag = "uncomfortable"
        )
    )
}
