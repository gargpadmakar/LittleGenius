package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.domain.model.ActivityHabitGroup
import com.example.domain.model.DailyActivityHabitItem
import com.example.domain.model.EmotionItem
import com.example.domain.model.FamilyMemberItem
import com.example.domain.model.PhonicsSoundItem
import com.example.domain.model.TransportCategory
import com.example.domain.model.VehicleItem
import com.example.ui.theme.*

object ExtendedCurriculumCatalog {

    private val pastelCardPairs = listOf(
        CoralContainer to CoralBerry,
        SkyBlueContainer to SkyBlue,
        SunnyContainer to SunnyGold,
        MintContainer to MintMeadow,
        PeriwinkleContainer to PeriwinklePrimary,
        PeachContainer to PeachApricot,
        LeafContainer to LeafGreen,
        BerryContainer to BerryPurple
    )

    private fun cardColors(index: Int): Pair<Color, Color> =
        pastelCardPairs[index % pastelCardPairs.size]

    val familyMembers: List<FamilyMemberItem> = listOf(
        FamilyMemberItem(
            id = "family_mother",
            englishName = "Mother",
            hindiName = "माँ",
            hindiVariationsNote = "Also called मम्मी / माता",
            warmDescription = "Mother loves, hugs, and cares for us every day.",
            spokenEnglish = "Mother! In Hindi we say Maa!",
            spokenHindi = "माँ",
            whoQuestion = "Who gives warm hugs and cares for you?",
            illustrationKey = "family_mother",
            cardColor = cardColors(0).first,
            accentColor = cardColors(0).second
        ),
        FamilyMemberItem(
            id = "family_father",
            englishName = "Father",
            hindiName = "पिता",
            hindiVariationsNote = "Also called पापा / बाबा",
            warmDescription = "Father plays with us, guides us, and keeps us safe.",
            spokenEnglish = "Father! In Hindi we say Pitaa or Papa!",
            spokenHindi = "पिता",
            whoQuestion = "Who plays, helps, and guides us with love?",
            illustrationKey = "family_father",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        FamilyMemberItem(
            id = "family_brother",
            englishName = "Brother",
            hindiName = "भाई",
            hindiVariationsNote = "Elder brother: भैया (Bhaiya)",
            warmDescription = "Brother is a fun buddy to laugh, share, and play with!",
            spokenEnglish = "Brother! In Hindi we say Bhaai!",
            spokenHindi = "भाई",
            whoQuestion = "Who is a boy sibling who plays and shares with you?",
            illustrationKey = "family_brother",
            cardColor = cardColors(2).first,
            accentColor = cardColors(2).second
        ),
        FamilyMemberItem(
            id = "family_sister",
            englishName = "Sister",
            hindiName = "बहन",
            hindiVariationsNote = "Elder sister: दीदी (Didi)",
            warmDescription = "Sister is a sweet friend who smiles and helps every day.",
            spokenEnglish = "Sister! In Hindi we say Behen!",
            spokenHindi = "बहन",
            whoQuestion = "Who is a girl sibling who smiles and helps with love?",
            illustrationKey = "family_sister",
            cardColor = cardColors(3).first,
            accentColor = cardColors(3).second
        ),
        FamilyMemberItem(
            id = "family_baby",
            englishName = "Baby",
            hindiName = "शिशु / बच्चा",
            hindiVariationsNote = "Cute little baby: नन्हा बच्चा",
            warmDescription = "Baby giggles, crawls softly, and loves gentle peek-a-boo!",
            spokenEnglish = "Baby! In Hindi we say Shishu or Chhota Bachcha!",
            spokenHindi = "छोटा बच्चा",
            whoQuestion = "Who is tiny, giggles, and loves peek-a-boo?",
            illustrationKey = "family_baby",
            cardColor = cardColors(5).first,
            accentColor = cardColors(5).second
        ),
        FamilyMemberItem(
            id = "family_grandmother",
            englishName = "Grandmother",
            hindiName = "दादी / नानी",
            hindiVariationsNote = "Father's mom: दादी · Mother's mom: नानी",
            warmDescription = "Grandmother tells cozy bedtime stories and shares warm smiles.",
            spokenEnglish = "Grandmother! Dadi or Nani!",
            spokenHindi = "दादी और नानी",
            whoQuestion = "Who tells cozy bedtime stories with gentle smiles?",
            illustrationKey = "family_grandmother",
            cardColor = cardColors(4).first,
            accentColor = cardColors(4).second
        ),
        FamilyMemberItem(
            id = "family_grandfather",
            englishName = "Grandfather",
            hindiName = "दादा / नाना",
            hindiVariationsNote = "Father's dad: दादा · Mother's dad: नाना",
            warmDescription = "Grandfather walks with us in the park and shares kind wisdom.",
            spokenEnglish = "Grandfather! Dada or Nana!",
            spokenHindi = "दादा और नाना",
            whoQuestion = "Who goes on happy park walks with you?",
            illustrationKey = "family_grandfather",
            cardColor = cardColors(6).first,
            accentColor = cardColors(6).second
        ),
        FamilyMemberItem(
            id = "family_uncle",
            englishName = "Uncle",
            hindiName = "चाचा / मामा",
            hindiVariationsNote = "Father's brother: चाचा / ताऊ · Mother's brother: मामा",
            warmDescription = "Uncle brings cheerful jokes, games, and happy surprises!",
            spokenEnglish = "Uncle! Chacha or Mama!",
            spokenHindi = "चाचा और मामा",
            whoQuestion = "Who is your parent's brother who plays fun games?",
            illustrationKey = "family_uncle",
            cardColor = cardColors(7).first,
            accentColor = cardColors(7).second
        ),
        FamilyMemberItem(
            id = "family_aunt",
            englishName = "Aunt",
            hindiName = "चाची / बुआ / मौसी",
            hindiVariationsNote = "Father's sister: बुआ · Mother's sister: मौसी · Uncle's wife: चाची",
            warmDescription = "Aunt gives sweet encouragement and warm family hugs.",
            spokenEnglish = "Aunt! Chachi, Buaa, or Mausi!",
            spokenHindi = "चाची, बुआ और मौसी",
            whoQuestion = "Who is your parent's sister or uncle's loving partner?",
            illustrationKey = "family_aunt",
            cardColor = cardColors(0).first,
            accentColor = cardColors(0).second
        ),
        FamilyMemberItem(
            id = "family_all",
            englishName = "Family",
            hindiName = "परिवार",
            hindiVariationsNote = "All our loved ones together",
            warmDescription = "Family means loving, helping, and caring for each other together!",
            spokenEnglish = "Family! In Hindi we say Parivaar!",
            spokenHindi = "परिवार",
            whoQuestion = "What do we call all our loved ones together?",
            illustrationKey = "family_hero",
            cardColor = cardColors(2).first,
            accentColor = cardColors(2).second
        )
    )

    val vehicles: List<VehicleItem> = listOf(
        // Road Transport (8)
        VehicleItem(
            id = "veh_car",
            englishName = "Car",
            hindiName = "कार",
            transportCategory = TransportCategory.ROAD,
            soundDescription = "Beep-Beep!",
            vehicleSfxKey = "car",
            spokenEnglish = "Car! A car goes beep beep on the road!",
            spokenHindi = "कार! सड़क पर चलने वाली चार पहियों की कार!",
            funFact = "A car has four wheels to drive safely on roads.",
            illustrationKey = "car",
            cardColor = cardColors(0).first,
            accentColor = cardColors(0).second
        ),
        VehicleItem(
            id = "veh_bus",
            englishName = "Bus",
            hindiName = "बस",
            transportCategory = TransportCategory.ROAD,
            soundDescription = "Honk-Honk!",
            vehicleSfxKey = "bus",
            spokenEnglish = "Bus! Many friends ride together in a bus!",
            spokenHindi = "बस! कई दोस्त एक साथ बस में सफर करते हैं!",
            funFact = "A big yellow or city bus carries lots of passengers.",
            illustrationKey = "bus",
            cardColor = cardColors(2).first,
            accentColor = cardColors(2).second
        ),
        VehicleItem(
            id = "veh_bicycle",
            englishName = "Bicycle",
            hindiName = "साइकिल",
            transportCategory = TransportCategory.ROAD,
            soundDescription = "Tring-Tring!",
            vehicleSfxKey = "bicycle",
            spokenEnglish = "Bicycle! Ring the little bell, tring tring!",
            spokenHindi = "साइकिल! ट्रिंग-ट्रिंग घंटी बजाने वाली साइकिल!",
            funFact = "We pedal with our feet to ride a bicycle.",
            illustrationKey = "bicycle",
            cardColor = cardColors(3).first,
            accentColor = cardColors(3).second
        ),
        VehicleItem(
            id = "veh_motorcycle",
            englishName = "Motorcycle",
            hindiName = "मोटरसाइकिल",
            transportCategory = TransportCategory.ROAD,
            soundDescription = "Vroom-Vroom!",
            vehicleSfxKey = "motorcycle",
            spokenEnglish = "Motorcycle! Always wear a helmet on a motorcycle!",
            spokenHindi = "मोटरसाइकिल! दो पहियों पर चलते समय हमेशा हेलमेट पहनें!",
            funFact = "A fast two-wheeler—riders always wear a safe helmet.",
            illustrationKey = "motorcycle",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        VehicleItem(
            id = "veh_truck",
            englishName = "Truck",
            hindiName = "ट्रक",
            transportCategory = TransportCategory.ROAD,
            soundDescription = "Toot-Toot!",
            vehicleSfxKey = "truck",
            spokenEnglish = "Truck! A strong truck carries big boxes!",
            spokenHindi = "ट्रक! बड़ा ट्रक भारी सामान लेकर जाता है!",
            funFact = "Big trucks help deliver food and toys to stores.",
            illustrationKey = "truck",
            cardColor = cardColors(5).first,
            accentColor = cardColors(5).second
        ),
        VehicleItem(
            id = "veh_auto_rickshaw",
            englishName = "Auto Rickshaw",
            hindiName = "ऑटो रिक्शा",
            transportCategory = TransportCategory.ROAD,
            soundDescription = "Pee-Pee!",
            vehicleSfxKey = "auto_rickshaw",
            spokenEnglish = "Auto Rickshaw! A friendly three-wheeler!",
            spokenHindi = "ऑटो रिक्शा! तीन पहियों वाला प्यारा ऑटो रिक्शा!",
            funFact = "An auto rickshaw has three wheels for fun short city rides.",
            illustrationKey = "auto_rickshaw",
            cardColor = cardColors(6).first,
            accentColor = cardColors(6).second
        ),
        VehicleItem(
            id = "veh_ambulance",
            englishName = "Ambulance",
            hindiName = "एम्बुलेंस (रोगी वाहन)",
            transportCategory = TransportCategory.ROAD,
            soundDescription = "Wee-Woo!",
            vehicleSfxKey = "ambulance",
            spokenEnglish = "Ambulance! An ambulance helps people reach the doctor fast!",
            spokenHindi = "एम्बुलेंस! यह रोगियों को जल्दी डॉक्टर के पास पहुँचाती है!",
            funFact = "Kind medical helpers ride in the ambulance to help people feel better.",
            illustrationKey = "ambulance",
            cardColor = cardColors(7).first,
            accentColor = cardColors(7).second
        ),
        VehicleItem(
            id = "veh_fire_truck",
            englishName = "Fire Truck",
            hindiName = "दमकल गाड़ी",
            transportCategory = TransportCategory.ROAD,
            soundDescription = "Nee-Naw!",
            vehicleSfxKey = "fire_truck",
            spokenEnglish = "Fire Truck! Brave firefighters keep everyone safe!",
            spokenHindi = "दमकल गाड़ी! आग बुझाने और सबकी रक्षा करने वाली गाड़ी!",
            funFact = "A red fire truck carries ladders and water hoses to help out.",
            illustrationKey = "fire_truck",
            cardColor = cardColors(0).first,
            accentColor = cardColors(0).second
        ),

        // Air Transport (3)
        VehicleItem(
            id = "veh_aeroplane",
            englishName = "Aeroplane",
            hindiName = "हवाई जहाज",
            transportCategory = TransportCategory.AIR,
            soundDescription = "Whoosh-Zoom!",
            vehicleSfxKey = "aeroplane",
            spokenEnglish = "Aeroplane! Look up high, it flies in the sky!",
            spokenHindi = "हवाई जहाज! बादलों के ऊपर आसमान में उड़ता है!",
            funFact = "Big wings help the aeroplane glide smoothly through the clouds.",
            illustrationKey = "aeroplane",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        VehicleItem(
            id = "veh_helicopter",
            englishName = "Helicopter",
            hindiName = "हेलीकॉप्टर",
            transportCategory = TransportCategory.AIR,
            soundDescription = "Whir-Whir!",
            vehicleSfxKey = "helicopter",
            spokenEnglish = "Helicopter! Its spinning rotor lifts it straight up!",
            spokenHindi = "हेलीकॉप्टर! इसके घूमते पंख इसे आसमान में उठाते हैं!",
            funFact = "A helicopter has spinning blades on top like a giant fan.",
            illustrationKey = "helicopter",
            cardColor = cardColors(3).first,
            accentColor = cardColors(3).second
        ),
        VehicleItem(
            id = "veh_hot_air_balloon",
            englishName = "Hot Air Balloon",
            hindiName = "गर्म हवा का गुब्बारा",
            transportCategory = TransportCategory.AIR,
            soundDescription = "Float-Float!",
            vehicleSfxKey = "hot_air_balloon",
            spokenEnglish = "Hot Air Balloon! Floating gently in the colorful sky!",
            spokenHindi = "गर्म हवा का गुब्बारा! रंग-बिरंगे आसमान में धीरे-धीरे तैरता है!",
            funFact = "A bright giant balloon floats softly above the hills.",
            illustrationKey = "hot_air_balloon",
            cardColor = cardColors(4).first,
            accentColor = cardColors(4).second
        ),

        // Water Transport (3)
        VehicleItem(
            id = "veh_boat",
            englishName = "Boat",
            hindiName = "नाव",
            transportCategory = TransportCategory.WATER,
            soundDescription = "Row-Splash!",
            vehicleSfxKey = "boat",
            spokenEnglish = "Boat! Row, row, row your boat gently on the water!",
            spokenHindi = "नाव! शांत नदी और झील में चलने वाली नाव!",
            funFact = "Small boats glide across calm lakes and rivers.",
            illustrationKey = "boat",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        VehicleItem(
            id = "veh_ship",
            englishName = "Ship",
            hindiName = "जहाज",
            transportCategory = TransportCategory.WATER,
            soundDescription = "Toot-Splash!",
            vehicleSfxKey = "ship",
            spokenEnglish = "Ship! A big ship sails across the blue ocean!",
            spokenHindi = "जहाज! बड़े समुद्र की लहरों पर चलने वाला जहाज!",
            funFact = "Giant ships travel far across wide oceans.",
            illustrationKey = "ship",
            cardColor = cardColors(5).first,
            accentColor = cardColors(5).second
        ),
        VehicleItem(
            id = "veh_submarine",
            englishName = "Submarine",
            hindiName = "पनडुब्बी",
            transportCategory = TransportCategory.WATER,
            soundDescription = "Bloop-Bubble!",
            vehicleSfxKey = "submarine",
            spokenEnglish = "Submarine! It explores deep under the sea with fish!",
            spokenHindi = "पनडुब्बी! गहरे समुद्र के नीचे चलने वाली पनडुब्बी!",
            funFact = "A submarine dives beneath the waves to see underwater ocean friends.",
            illustrationKey = "submarine",
            cardColor = cardColors(2).first,
            accentColor = cardColors(2).second
        ),

        // Railway Transport (2)
        VehicleItem(
            id = "veh_train",
            englishName = "Train",
            hindiName = "रेलगाड़ी",
            transportCategory = TransportCategory.RAILWAY,
            soundDescription = "Choo-Choo!",
            vehicleSfxKey = "train",
            spokenEnglish = "Train! Chugga chugga choo choo on the tracks!",
            spokenHindi = "रेलगाड़ी! छुक-छुक करती पटरी पर चलती रेलगाड़ी!",
            funFact = "Trains roll smoothly on long iron railway tracks.",
            illustrationKey = "train",
            cardColor = cardColors(6).first,
            accentColor = cardColors(6).second
        ),
        VehicleItem(
            id = "veh_metro",
            englishName = "Metro",
            hindiName = "मेट्रो रेल",
            transportCategory = TransportCategory.RAILWAY,
            soundDescription = "Ding-Whoosh!",
            vehicleSfxKey = "metro",
            spokenEnglish = "Metro! A sleek city train on shiny tracks!",
            spokenHindi = "मेट्रो रेल! शहर में तेज़ चलने वाली आधुनिक रेल!",
            funFact = "The metro carries families cleanly across busy cities.",
            illustrationKey = "metro",
            cardColor = cardColors(4).first,
            accentColor = cardColors(4).second
        )
    )

    val dailyActivitiesAndHabits: List<DailyActivityHabitItem> = listOf(
        // Daily Activities (11)
        DailyActivityHabitItem(
            id = "act_wake_up",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 1,
            englishTitle = "Wake Up",
            hindiTitle = "उठना",
            simpleExplanation = "Good morning sunshine! Stretch your arms and start a happy day.",
            hindiExplanation = "सुबह मुस्कुराकर उठना",
            spokenEnglish = "Wake up! Good morning! Stretch and smile!",
            spokenHindi = "सुबह उठना",
            illustrationKey = "wake_up",
            cardColor = cardColors(2).first,
            accentColor = cardColors(2).second
        ),
        DailyActivityHabitItem(
            id = "act_brush_teeth",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 2,
            englishTitle = "Brush Teeth",
            hindiTitle = "दाँत साफ करना",
            simpleExplanation = "Brush up and down gently so your teeth sparkle like stars!",
            hindiExplanation = "अपने दाँत अच्छे से साफ करना",
            spokenEnglish = "Brush your teeth! Sparkle and shine!",
            spokenHindi = "दाँत साफ करना",
            illustrationKey = "brush_teeth",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        DailyActivityHabitItem(
            id = "act_take_bath",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 3,
            englishTitle = "Take a Bath",
            hindiTitle = "नहाना",
            simpleExplanation = "Splash warm water and bubbles to feel fresh and bright!",
            hindiExplanation = "ताज़गी के लिए नहाना",
            spokenEnglish = "Take a bath! Splish splash fresh and clean!",
            spokenHindi = "नहाना",
            illustrationKey = "take_bath",
            cardColor = cardColors(3).first,
            accentColor = cardColors(3).second
        ),
        DailyActivityHabitItem(
            id = "act_wash_hands",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 4,
            englishTitle = "Wash Hands",
            hindiTitle = "हाथ धोना",
            simpleExplanation = "Wash with soap and water before meals and after playing.",
            hindiExplanation = "खाने से पहले हाथ धोना",
            spokenEnglish = "Wash hands with bubbly soap and water!",
            spokenHindi = "हाथ धोना",
            illustrationKey = "wash_hands",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        DailyActivityHabitItem(
            id = "act_get_dressed",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 5,
            englishTitle = "Get Dressed",
            hindiTitle = "कपड़े पहनना",
            simpleExplanation = "Put on clean, comfy clothes ready for your fun day!",
            hindiExplanation = "साफ कपड़े पहनना",
            spokenEnglish = "Get dressed in cozy clean clothes!",
            spokenHindi = "कपड़े पहनना",
            illustrationKey = "get_dressed",
            cardColor = cardColors(4).first,
            accentColor = cardColors(4).second
        ),
        DailyActivityHabitItem(
            id = "act_eat_food",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 6,
            englishTitle = "Eat Food",
            hindiTitle = "खाना / नाश्ता करना",
            simpleExplanation = "Enjoy yummy breakfast, fruits, and healthy food to grow strong!",
            hindiExplanation = "स्वस्थ खाना और नाश्ता करना",
            spokenEnglish = "Eat healthy food and yummy breakfast to grow strong!",
            spokenHindi = "खाना खाना और नाश्ता करना",
            illustrationKey = "eat_food",
            cardColor = cardColors(5).first,
            accentColor = cardColors(5).second
        ),
        DailyActivityHabitItem(
            id = "act_drink_water",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 7,
            englishTitle = "Drink Water",
            hindiTitle = "पानी पीना",
            simpleExplanation = "Sip cool fresh water through the day to feel energetic!",
            hindiExplanation = "प्यार से साफ पानी पीना",
            spokenEnglish = "Drink fresh water to stay happy and active!",
            spokenHindi = "पानी पीना",
            illustrationKey = "drink_water",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        DailyActivityHabitItem(
            id = "act_go_school",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 8,
            englishTitle = "Go to School",
            hindiTitle = "स्कूल जाना",
            simpleExplanation = "Wave hello to friends and teachers at preschool!",
            hindiExplanation = "खुशी-खुशी स्कूल जाना",
            spokenEnglish = "Go to school to meet friends and learn!",
            spokenHindi = "स्कूल जाना",
            illustrationKey = "go_school",
            cardColor = cardColors(0).first,
            accentColor = cardColors(0).second
        ),
        DailyActivityHabitItem(
            id = "act_play",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 9,
            englishTitle = "Play",
            hindiTitle = "खेलना",
            simpleExplanation = "Run, giggle, build blocks, and enjoy fun playtime!",
            hindiExplanation = "दोस्तों के साथ खेलना",
            spokenEnglish = "Play! Have joyful playtime!",
            spokenHindi = "खेलना",
            illustrationKey = "play_toys",
            cardColor = cardColors(6).first,
            accentColor = cardColors(6).second
        ),
        DailyActivityHabitItem(
            id = "act_read_book",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 10,
            englishTitle = "Read a Book",
            hindiTitle = "किताब पढ़ना",
            simpleExplanation = "Look at bright story pictures and discover wonderful words.",
            hindiExplanation = "मज़ेदार किताब पढ़ना",
            spokenEnglish = "Read a book! Discover colorful stories!",
            spokenHindi = "किताब पढ़ना",
            illustrationKey = "book",
            cardColor = cardColors(4).first,
            accentColor = cardColors(4).second
        ),
        DailyActivityHabitItem(
            id = "act_sleep",
            group = ActivityHabitGroup.DAILY_ACTIVITY,
            sequenceOrder = 11,
            englishTitle = "Sleep",
            hindiTitle = "सोना",
            simpleExplanation = "Snuggle in bed under starry dreams so your body rests peacefully.",
            hindiExplanation = "मीठे सपनों के साथ सोना",
            spokenEnglish = "Sleep peacefully! Good night, sweet dreams!",
            spokenHindi = "सोना",
            illustrationKey = "sleep_bed",
            cardColor = cardColors(7).first,
            accentColor = cardColors(7).second
        ),

        // Good Habits (8)
        DailyActivityHabitItem(
            id = "hab_say_please",
            group = ActivityHabitGroup.GOOD_HABIT,
            sequenceOrder = 1,
            englishTitle = "Say Please",
            hindiTitle = "कृपया बोलें",
            simpleExplanation = "When asking for something, saying Please sounds sweet and polite!",
            hindiExplanation = "प्यार से 'कृपया' बोलना",
            spokenEnglish = "Say Please! That is a magical polite word!",
            spokenHindi = "कृपया बोलें",
            illustrationKey = "habit_please",
            cardColor = cardColors(0).first,
            accentColor = cardColors(0).second
        ),
        DailyActivityHabitItem(
            id = "hab_say_thank_you",
            group = ActivityHabitGroup.GOOD_HABIT,
            sequenceOrder = 2,
            englishTitle = "Say Thank You",
            hindiTitle = "धन्यवाद कहें",
            simpleExplanation = "Saying Thank You makes people smile when they help or share.",
            hindiExplanation = "मदद मिलने पर धन्यवाद कहना",
            spokenEnglish = "Say Thank You! Gratitude brings bright smiles!",
            spokenHindi = "धन्यवाद कहें",
            illustrationKey = "habit_thankyou",
            cardColor = cardColors(2).first,
            accentColor = cardColors(2).second
        ),
        DailyActivityHabitItem(
            id = "hab_share_toys",
            group = ActivityHabitGroup.GOOD_HABIT,
            sequenceOrder = 3,
            englishTitle = "Share Toys",
            hindiTitle = "खिलौने बाँटना",
            simpleExplanation = "Playing together and taking turns makes games twice as fun!",
            hindiExplanation = "मिल-जुलकर खिलौने बाँटना",
            spokenEnglish = "Share toys with friends so everyone has fun!",
            spokenHindi = "खिलौने बाँटना",
            illustrationKey = "habit_share",
            cardColor = cardColors(3).first,
            accentColor = cardColors(3).second
        ),
        DailyActivityHabitItem(
            id = "hab_keep_organized",
            group = ActivityHabitGroup.GOOD_HABIT,
            sequenceOrder = 4,
            englishTitle = "Keep Toys Organized",
            hindiTitle = "खिलौने समेटकर रखना",
            simpleExplanation = "Put toys back in their basket after play so no one trips!",
            hindiExplanation = "खेलने के बाद खिलौने जगह पर रखना",
            spokenEnglish = "Keep toys organized in their basket!",
            spokenHindi = "खिलौने समेटकर रखना",
            illustrationKey = "habit_organize",
            cardColor = cardColors(5).first,
            accentColor = cardColors(5).second
        ),
        DailyActivityHabitItem(
            id = "hab_cover_mouth",
            group = ActivityHabitGroup.GOOD_HABIT,
            sequenceOrder = 5,
            englishTitle = "Cover Mouth While Coughing",
            hindiTitle = "खाँसते समय मुँह ढकना",
            simpleExplanation = "Cough or sneeze softly into your elbow to keep friends healthy.",
            hindiExplanation = "खाँसते समय कोहनी से मुँह ढकना",
            spokenEnglish = "Cover your mouth with your elbow while coughing!",
            spokenHindi = "खाँसते समय मुँह ढकना",
            illustrationKey = "habit_cover_mouth",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        DailyActivityHabitItem(
            id = "hab_clean_hands",
            group = ActivityHabitGroup.GOOD_HABIT,
            sequenceOrder = 6,
            englishTitle = "Keep Hands Clean",
            hindiTitle = "हाथ साफ रखना",
            simpleExplanation = "Clean hands keep germs away after messy painting or garden play.",
            hindiExplanation = "हमेशा हाथ साफ रखना",
            spokenEnglish = "Keep hands clean and shiny!",
            spokenHindi = "हाथ साफ रखना",
            illustrationKey = "wash_hands",
            cardColor = cardColors(6).first,
            accentColor = cardColors(6).second
        ),
        DailyActivityHabitItem(
            id = "hab_respect_others",
            group = ActivityHabitGroup.GOOD_HABIT,
            sequenceOrder = 7,
            englishTitle = "Respect Others",
            hindiTitle = "सबका सम्मान करना",
            simpleExplanation = "Listen kindly to parents, elders, teachers, and friends.",
            hindiExplanation = "बड़ों और दोस्तों का सम्मान करना",
            spokenEnglish = "Respect others with warm listening and kind words!",
            spokenHindi = "सबका सम्मान करना",
            illustrationKey = "habit_respect",
            cardColor = cardColors(4).first,
            accentColor = cardColors(4).second
        ),
        DailyActivityHabitItem(
            id = "hab_be_kind",
            group = ActivityHabitGroup.GOOD_HABIT,
            sequenceOrder = 8,
            englishTitle = "Be Kind",
            hindiTitle = "दयालु बनना",
            simpleExplanation = "A gentle pat, smile, or helping hand fills the world with kindness.",
            hindiExplanation = "सबके प्रति दयालु बनना",
            spokenEnglish = "Be kind! Gentle hearts make everyone happy!",
            spokenHindi = "दयालु बनना",
            illustrationKey = "habit_kind",
            cardColor = cardColors(7).first,
            accentColor = cardColors(7).second
        )
    )

    val dailyActivitiesOnly: List<DailyActivityHabitItem> =
        dailyActivitiesAndHabits.filter { it.group == ActivityHabitGroup.DAILY_ACTIVITY }
    val goodHabitsOnly: List<DailyActivityHabitItem> =
        dailyActivitiesAndHabits.filter { it.group == ActivityHabitGroup.GOOD_HABIT }

    val emotions: List<EmotionItem> = listOf(
        EmotionItem(
            id = "emo_happy",
            englishName = "Happy",
            hindiName = "खुश",
            supportiveExplanation = "Feeling happy makes your cheeks glow and your heart sing!",
            lifeSituation = "When you play with bubbles or hug someone you love.",
            comfortingTip = "Share a big bright smile!",
            spokenEnglish = "Happy! Feeling bright and joyful! In Hindi, Khush!",
            spokenHindi = "खुश! मुस्कुराता हुआ और प्रसन्न मन!",
            illustrationKey = "emotion_happy",
            cardColor = cardColors(2).first,
            accentColor = cardColors(2).second
        ),
        EmotionItem(
            id = "emo_sad",
            englishName = "Sad",
            hindiName = "उदास",
            supportiveExplanation = "Sometimes we feel sad, and it is completely okay to cry or ask for a hug.",
            lifeSituation = "When your favorite toy falls down or a friend goes home.",
            comfortingTip = "Take a cozy hug and talk to someone who loves you.",
            spokenEnglish = "Sad! It is okay to feel sad sometimes. A warm hug helps!",
            spokenHindi = "उदास! कभी-कभी उदास लगना सामान्य है, अपनों से गले लगना अच्छा लगता है।",
            illustrationKey = "emotion_sad",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        EmotionItem(
            id = "emo_angry",
            englishName = "Angry",
            hindiName = "गुस्सा",
            supportiveExplanation = "Feeling angry is normal too. We can pause, breathe slowly, and use gentle words.",
            lifeSituation = "When your block tower tumbles down or you have to wait.",
            comfortingTip = "Breathe in like smelling a flower, blow out like a candle!",
            spokenEnglish = "Angry! Everyone feels frustrated sometimes. Slow breaths help us feel better!",
            spokenHindi = "गुस्सा! गुस्सा आने पर धीरे से गहरी साँस लें और शांत हो जाएँ।",
            illustrationKey = "emotion_angry",
            cardColor = cardColors(5).first,
            accentColor = cardColors(5).second
        ),
        EmotionItem(
            id = "emo_excited",
            englishName = "Excited",
            hindiName = "उत्साहित",
            supportiveExplanation = "Feeling excited means bouncy energy for something fun coming soon!",
            lifeSituation = "Before a birthday cake, park trip, or seeing grandparents.",
            comfortingTip = "Do a happy little wiggle and cheer!",
            spokenEnglish = "Excited! Yay, so much happy energy! In Hindi, Utsaahit!",
            spokenHindi = "उत्साहित! किसी मज़ेदार बात के लिए मन में बहुत उमंग!",
            illustrationKey = "emotion_excited",
            cardColor = cardColors(0).first,
            accentColor = cardColors(0).second
        ),
        EmotionItem(
            id = "emo_surprised",
            englishName = "Surprised",
            hindiName = "हैरान",
            supportiveExplanation = "Surprised happens when something unexpected pops up right in front of you!",
            lifeSituation = "When a butterfly lands gently near your flower.",
            comfortingTip = "Say Whoa! Look at that wonder!",
            spokenEnglish = "Surprised! Oh wow! Something new happened!",
            spokenHindi = "हैरान! अरे वाह, जब कोई नई और अनोखी चीज़ दिखे!",
            illustrationKey = "emotion_surprised",
            cardColor = cardColors(4).first,
            accentColor = cardColors(4).second
        ),
        EmotionItem(
            id = "emo_scared",
            englishName = "Scared",
            hindiName = "डरा हुआ",
            supportiveExplanation = "Everyone feels scared sometimes, and holding a trusted hand helps you feel safe.",
            lifeSituation = "When there is loud thunder or a dark room at bedtime.",
            comfortingTip = "Hold a cozy teddy or parent's hand — you are safe!",
            spokenEnglish = "Scared! All feelings are normal. Holding a loved one's hand helps you feel safe!",
            spokenHindi = "डरा हुआ! डर लगने पर मम्मी-पापा का हाथ पकड़ लें, आप सुरक्षित हैं!",
            illustrationKey = "emotion_scared",
            cardColor = cardColors(7).first,
            accentColor = cardColors(7).second
        ),
        EmotionItem(
            id = "emo_sleepy",
            englishName = "Sleepy",
            hindiName = "नींद आना",
            supportiveExplanation = "Feeling sleepy is your body gently saying it is time to rest and recharge.",
            lifeSituation = "After a big busy day of running and learning.",
            comfortingTip = "Yawn softly and cuddle under your blanket.",
            spokenEnglish = "Sleepy! Time for cozy rest and sweet dreams!",
            spokenHindi = "नींद आना! अब आराम करने और मीठे सपने देखने का समय है!",
            illustrationKey = "emotion_sleepy",
            cardColor = cardColors(4).first,
            accentColor = cardColors(4).second
        ),
        EmotionItem(
            id = "emo_confused",
            englishName = "Confused",
            hindiName = "उलझन में",
            supportiveExplanation = "Feeling confused just means we are curious and learning something brand new!",
            lifeSituation = "When a puzzle piece doesn't fit yet.",
            comfortingTip = "Ask a question — asking helps us learn!",
            spokenEnglish = "Confused! Asking questions helps our brain grow!",
            spokenHindi = "उलझन में! कोई बात समझ न आए तो सवाल पूछकर सीखें!",
            illustrationKey = "emotion_confused",
            cardColor = cardColors(1).first,
            accentColor = cardColors(1).second
        ),
        EmotionItem(
            id = "emo_calm",
            englishName = "Calm",
            hindiName = "शांत",
            supportiveExplanation = "Feeling calm is peaceful and relaxed like soft floating clouds.",
            lifeSituation = "While listening to a lullaby or painting softly.",
            comfortingTip = "Take one peaceful deep breath in and out.",
            spokenEnglish = "Calm! Peaceful and gentle inside. In Hindi, Shaant!",
            spokenHindi = "शांत! मन के भीतर आराम और शांति महसूस करना!",
            illustrationKey = "emotion_calm",
            cardColor = cardColors(3).first,
            accentColor = cardColors(3).second
        ),
        EmotionItem(
            id = "emo_proud",
            englishName = "Proud",
            hindiName = "गर्व",
            supportiveExplanation = "Feeling proud shines when you try your best and learn something new!",
            lifeSituation = "When you put away your toys or zip your jacket yourself.",
            comfortingTip = "Pat your own shoulder and say I tried my best!",
            spokenEnglish = "Proud! You worked hard and did great!",
            spokenHindi = "गर्व! शाबाश, जब आप मेहनत करके कुछ नया सीखते हैं!",
            illustrationKey = "emotion_proud",
            cardColor = cardColors(6).first,
            accentColor = cardColors(6).second
        )
    )

    private data class PhonicsSeed(
        val letter: String,
        val ipa: String,
        val soundHint: String,
        val soundSpoken: String,
        val word: String,
        val tip: String,
        val illKey: String
    )

    val phonicsSounds: List<PhonicsSoundItem> = listOf(
        PhonicsSeed("A", "/æ/", "\"ah\" sound", "ah, ah, ah", "Apple", "Open wide and say 'ah' like Apple!", "apple"),
        PhonicsSeed("B", "/b/", "\"buh\" sound", "buh, buh, buh", "Ball", "Pop your lips softly: buh for Ball!", "ball"),
        PhonicsSeed("C", "/k/", "\"kuh\" sound", "kuh, kuh, kuh", "Cat", "Quick gentle 'kuh' sound in Cat!", "cat"),
        PhonicsSeed("D", "/d/", "\"duh\" sound", "duh, duh, duh", "Dog", "Tap your tongue behind teeth: duh for Dog!", "dog"),
        PhonicsSeed("E", "/ɛ/", "\"eh\" sound", "eh, eh, eh", "Elephant", "Smile gently and say 'eh' for Elephant!", "elephant"),
        PhonicsSeed("F", "/f/", "\"fff\" sound", "fff, fff, fff", "Fish", "Blow soft air like wind: fff for Fish!", "fish"),
        PhonicsSeed("G", "/ɡ/", "\"guh\" sound", "guh, guh, guh", "Goat", "Gently say 'guh' for Goat!", "goat"),
        PhonicsSeed("H", "/h/", "\"huh\" sound", "huh, huh, huh", "Hat", "Breathe warm air onto your hand: huh for Hat!", "hat"),
        PhonicsSeed("I", "/aɪ/", "\"eye\" sound", "eye, eye, eye", "Ice Cream", "Says 'eye' in Ice Cream (and 'ih' in Igloo)!", "ice_cream"),
        PhonicsSeed("J", "/dʒ/", "\"juh\" sound", "juh, juh, juh", "Jug", "Bouncy 'juh' sound for Jug!", "jug"),
        PhonicsSeed("K", "/k/", "\"kuh\" sound", "kuh, kuh, kuh", "Kite", "Crisp 'kuh' sound soaring like a Kite!", "kite"),
        PhonicsSeed("L", "/l/", "\"lll\" sound", "lll, lll, lll", "Lion", "Lift your tongue tip: lll for Lion!", "lion"),
        PhonicsSeed("M", "/m/", "\"mmm\" sound", "mmm, mmm, mmm", "Mango", "Yummy humming 'mmm' sound for Mango!", "mango"),
        PhonicsSeed("N", "/n/", "\"nnn\" sound", "nnn, nnn, nnn", "Nest", "Gentle nose hum: nnn for Nest!", "nest"),
        PhonicsSeed("O", "/ɒ/", "\"aw\" sound", "aw, aw, aw", "Orange", "Round your lips like a circle: aw for Orange!", "orange"),
        PhonicsSeed("P", "/p/", "\"puh\" sound", "puh, puh, puh", "Parrot", "Soft puff of air: puh for Parrot!", "parrot"),
        PhonicsSeed("Q", "/kw/", "\"kwuh\" sound", "kwuh, kwuh, kwuh", "Queen", "Q and U team up to say 'kwuh' in Queen!", "queen"),
        PhonicsSeed("R", "/r/", "\"rrr\" sound", "rrr, rrr, rrr", "Rabbit", "Smooth 'rrr' sound hopping like a Rabbit!", "rabbit"),
        PhonicsSeed("S", "/s/", "\"sss\" sound", "sss, sss, sss", "Sun", "Sunny hiss sound: sss for Sun!", "sun"),
        PhonicsSeed("T", "/t/", "\"tuh\" sound", "tuh, tuh, tuh", "Tiger", "Tiny tap sound: tuh for Tiger!", "tiger"),
        PhonicsSeed("U", "/ʌ/", "\"uh\" sound", "uh, uh, uh", "Umbrella", "Short 'uh' sound under an Umbrella!", "umbrella"),
        PhonicsSeed("V", "/v/", "\"vvv\" sound", "vvv, vvv, vvv", "Van", "Tickly lip buzz: vvv for Van!", "van"),
        PhonicsSeed("W", "/w/", "\"wuh\" sound", "wuh, wuh, wuh", "Watch", "Round lips whisper: wuh for Watch!", "watch"),
        PhonicsSeed("X", "/z/ /ks/", "\"zzz / ks\" sound", "zzz, like in Xylophone", "Xylophone", "Says 'zzz' at the start of Xylophone, and 'ks' in Box!", "xylophone"),
        PhonicsSeed("Y", "/j/", "\"yuh\" sound", "yuh, yuh, yuh", "Yak", "Cheerful 'yuh' sound for Yak!", "yak"),
        PhonicsSeed("Z", "/z/", "\"zzz\" sound", "zzz, zzz, zzz", "Zebra", "Happy bee buzz: zzz for Zebra!", "zebra")
    ).mapIndexed { idx, seed ->
        val (bg, accent) = cardColors(idx)
        val rest = seed.word.drop(1)
        PhonicsSoundItem(
            id = "phonics_${seed.letter.lowercase()}",
            uppercase = seed.letter,
            lowercase = seed.letter.lowercase(),
            ipaSymbol = seed.ipa,
            phonemeLabel = seed.soundHint,
            phonemeSpoken = seed.soundSpoken,
            exampleWord = seed.word,
            highlightedRestOfWord = rest,
            phonicsTip = seed.tip,
            spokenFull = "${seed.soundSpoken}! ${seed.word}!",
            illustrationKey = seed.illKey,
            cardColor = bg,
            accentColor = accent
        )
    }
}
