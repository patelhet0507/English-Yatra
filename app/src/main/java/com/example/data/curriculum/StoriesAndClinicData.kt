package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.data.model.LessonQuestion
import com.example.data.model.QuestionType

data class StoryGlossWord(
    val word: String,
    val gujarati: String,
    val pronunciation: String
)

data class BilingualStory(
    val id: String,
    val title: String,
    val titleGu: String,
    val levelLabel: String,
    val readTimeMin: Int,
    val emoji: String,
    val paragraphsEn: List<String>,
    val paragraphsGu: List<String>,
    val moralGu: String,
    val glossary: List<StoryGlossWord>,
    val quiz: List<LessonQuestion>
)

data class MistakeClinicItem(
    val id: String,
    val category: String,
    val wrongSentence: String,
    val rightSentence: String,
    val promptGu: String,
    val explanationGu: String,
    val options: List<String>,
    val correctOption: String
)

data class RoleplayScenario(
    val id: String,
    val title: String,
    val titleGu: String,
    val emoji: String,
    val difficulty: String,
    val partnerRole: String,
    val openingLine: String,
    val openingGu: String,
    val usefulPhrases: List<String>
)

data class MessageTemplate(
    val id: String,
    val kind: String,
    val title: String,
    val titleGu: String,
    val emoji: String,
    val placeholderPrompt: String,
    val starterDraft: String
)

enum class ShopItemKind { FREEZE, HEARTS, FRAME }

data class ShopItemDef(
    val id: String,
    val title: String,
    val titleGu: String,
    val description: String,
    val emoji: String,
    val costGems: Long,
    val kind: ShopItemKind,
    val accentColor: Color
)

object StoriesAndClinicData {

    val shopItems: List<ShopItemDef> = listOf(
        ShopItemDef("streak_freeze", "Streak Freeze", "સ્ટ્રીક ફ્રીઝ", "Protects your streak if you miss a day.", "❄️", 40L, ShopItemKind.FREEZE, Color(0xFF0288D1)),
        ShopItemDef("heart_refill", "Full Hearts Refill", "૫ હાર્ટ્સ રિફિલ", "Instantly restore all 5 practice hearts.", "❤️", 25L, ShopItemKind.HEARTS, Color(0xFFE53935)),
        ShopItemDef("frame_peacock", "Royal Peacock Frame", "મયુર ફ્રેમ", "Show off a teal & emerald avatar ring.", "🦚", 60L, ShopItemKind.FRAME, Color(0xFF0E8A73)),
        ShopItemDef("frame_gold", "Gold Scholar Frame", "સુવર્ણ વિદ્વાન ફ્રેમ", "Shine bright with a golden border.", "🏅", 100L, ShopItemKind.FRAME, Color(0xFFD99A1E)),
        ShopItemDef("frame_saffron", "Saffron Hero Frame", "કેસરી વીર ફ્રેમ", "Vibrant saffron energy for top learners.", "🔥", 80L, ShopItemKind.FRAME, Color(0xFFEF6C00)),
        ShopItemDef("frame_star", "Midnight Star Frame", "તારક ફ્રેમ", "Deep indigo star border for night owls.", "✨", 120L, ShopItemKind.FRAME, Color(0xFF3949AB))
    )

    val roleplayScenarios: List<RoleplayScenario> = listOf(
        RoleplayScenario(
            id = "interview",
            title = "Job Interview",
            titleGu = "નોકરી માટે ઈન્ટરવ્યૂ",
            emoji = "💼",
            difficulty = "Intermediate",
            partnerRole = "Hiring Manager at a tech company in Ahmedabad",
            openingLine = "Welcome! Please have a seat. Could you tell me a little about yourself and why you are interested in this role?",
            openingGu = "સ્વાગત છે! મહેરબાની કરીને બેસો. તમારા વિશે અને આ નોકરી માટે તમને કેમ રસ છે તે જણાવશો?",
            usefulPhrases = listOf("Thank you for this opportunity.", "I am a quick learner.", "In my previous project, I helped...")
        ),
        RoleplayScenario(
            id = "teashop",
            title = "Tea Stall & Café",
            titleGu = "ચાની દુકાન અને કાફે",
            emoji = "☕",
            difficulty = "Beginner",
            partnerRole = "Friendly café server",
            openingLine = "Good morning! Welcome to our café. What would you like to order today?",
            openingGu = "સુપ્રભાત! અમારા કાફેમાં સ્વાગત છે. આજે તમે શું ઓર્ડર કરશો?",
            usefulPhrases = listOf("I would like one masala tea, please.", "Less sugar, please.", "How much is the total bill?")
        ),
        RoleplayScenario(
            id = "doctor",
            title = "Doctor Visit",
            titleGu = "ડૉક્ટર સાથે વાતચીત",
            emoji = "🩺",
            difficulty = "Elementary",
            partnerRole = "Caring clinic doctor",
            openingLine = "Hello! How are you feeling today? What symptoms have you been having?",
            openingGu = "નમસ્તે! આજે તમને કેવું લાગે છે? તમને કયા લક્ષણો છે?",
            usefulPhrases = listOf("I have had a fever since yesterday.", "My throat hurts when I swallow.", "Should I take this after meals?")
        ),
        RoleplayScenario(
            id = "airport",
            title = "Airport Check-In",
            titleGu = "એરપોર્ટ ચેક-ઇન",
            emoji = "✈️",
            difficulty = "Intermediate",
            partnerRole = "Airline check-in agent",
            openingLine = "Good afternoon! May I see your passport and ticket, please? Are you checking any bags today?",
            openingGu = "શુભ બપોર! તમારો પાસપોર્ટ અને ટિકિટ બતાવશો? શું તમારી પાસે ચેક-ઇન બેગ છે?",
            usefulPhrases = listOf("Here is my passport.", "Could I have a window seat, please?", "Which gate does the flight board from?")
        ),
        RoleplayScenario(
            id = "client",
            title = "Client Phone Call",
            titleGu = "ક્લાયન્ટ સાથે ફોન કોલ",
            emoji = "📞",
            difficulty = "Advanced",
            partnerRole = "Business client asking for a project update",
            openingLine = "Hi there, I was calling to check the status of the delivery. Will it be ready by Friday?",
            openingGu = "હાય, હું ડિલિવરીની સ્થિતિ પૂછવા ફોન કરી રહ્યો છું. શું તે શુક્રવાર સુધી તૈયાર થશે?",
            usefulPhrases = listOf("Thank you for checking in.", "We are on track to finish by Thursday.", "I will send a written update shortly.")
        )
    )

    val messageTemplates: List<MessageTemplate> = listOf(
        MessageTemplate("leave", "Leave Request Email", "રજા માટે ઈમેલ", "રજાની અરજી", "📝", "Say why you need leave and which dates", "Dear Sir/Madam, I am not feeling well today so I want holiday for two days."),
        MessageTemplate("job_app", "Job Application", "નોકરી માટે અરજી", "જોબ ઈમેલ", "💼", "Mention the role, skills, and resume", "Hello, I saw your job post. I am very good in computer and want to apply."),
        MessageTemplate("followup", "Polite Follow-Up", "સભ્ય ફોલો-અપ", "રિમાઇન્ડર", "📬", "Remind a client or manager politely", "Hi, did you see my last email? Please reply fast."),
        MessageTemplate("whatsapp", "Friendly WhatsApp Reply", "મિત્રને વોટ્સએપ જવાબ", "કેઝ્યુઅલ", "💬", "Respond warmly and clearly", "Sorry brother I am busy today, we meet on Sunday maybe."),
        MessageTemplate("apology", "Apology Message", "માફી માટે સંદેશ", "સભ્ય માફી", "🙏", "Apologize professionally for a delay", "Sorry I came late to meeting because traffic was very big.")
    )

    val mistakesClinic: List<MistakeClinicItem> = listOf(
        MistakeClinicItem(
            "mc_01", "Prepositions",
            "I reached in the office on 9 AM.", "I reached the office at 9 AM.",
            "ચોક્કસ સમય માટે શું વપરાય?",
            "ચોક્કસ સમય (9 AM, 7:30) પહેલાં હંમેશા 'at' આવે. 'reached' પછી 'in' કે 'to' નથી આવતું.",
            listOf("at 9 AM", "on 9 AM", "in 9 AM"), "at 9 AM"
        ),
        MistakeClinicItem(
            "mc_02", "Say vs Tell",
            "He said me that he is coming.", "He told me that he was coming.",
            "'મને કહ્યું' માટે સાચું શું?",
            "'told' પછી સીધું વ્યક્તિ (me, him, her) આવે. 'said' વાપરવું હોય તો 'said to me' કહેવું પડે.",
            listOf("He told me", "He said me", "He told to me"), "He told me"
        ),
        MistakeClinicItem(
            "mc_03", "Since vs For",
            "I am living here since 3 years.", "I have been living here for 3 years.",
            "સમયગાળા (3 years) માટે શું વપરાય?",
            "ચોક્કસ શરૂઆત (2022, Monday) માટે 'since'. સમયગાળા (3 years, 2 hours) માટે 'for'.",
            listOf("for 3 years", "since 3 years", "from 3 years"), "for 3 years"
        ),
        MistakeClinicItem(
            "mc_04", "Past Tense",
            "Did you went to college yesterday?", "Did you go to college yesterday?",
            "'Did' પછી ક્રિયાપદનું કયું રૂપ આવે?",
            "'Did' પોતે ભૂતકાળ બતાવે છે, એટલે તેની સાથે હંમેશા મૂળ ક્રિયાપદ (V1: go, eat, see) આવે.",
            listOf("Did you go", "Did you went", "Did you gone"), "Did you go"
        ),
        MistakeClinicItem(
            "mc_05", "Agree",
            "I am agree with you.", "I agree with you.",
            "'હું તમારી સાથે સંમત છું' કેવી રીતે કહેવાય?",
            "'agree' પોતે ક્રિયાપદ (verb) છે, એટલે તેની આગળ 'am' ન આવે. સાચું: 'I agree with you.'",
            listOf("I agree with you.", "I am agree with you.", "I agreeing with you."), "I agree with you."
        ),
        MistakeClinicItem(
            "mc_06", "Do vs Make",
            "I need to do a mistake? No, do a cake?", "I made a mistake / Let's make a cake.",
            "'ભૂલ થઈ' માટે સાચું ક્રિયાપદ શું?",
            "ભૂલ, નિર્ણય, ચા કે કેક બનાવવા માટે 'make' વપરાય. હોમવર્ક કે કામ કરવા માટે 'do' વપરાય.",
            listOf("made a mistake", "did a mistake", "done a mistake"), "made a mistake"
        ),
        MistakeClinicItem(
            "mc_07", "Listen vs Hear",
            "Please hear to my song carefully.", "Please listen to my song carefully.",
            "ધ્યાનથી સાંભળવા માટે શું વપરાય?",
            "ધ્યાન આપીને સાંભળવું = 'listen to'. અચાનક કાનમાં અવાજ પડે = 'hear'.",
            listOf("listen to my song", "hear to my song", "hearing my song"), "listen to my song"
        ),
        MistakeClinicItem(
            "mc_08", "Word Order",
            "What you are doing?", "What are you doing?",
            "પ્રશ્ન પૂછવાનો સાચો ક્રમ કયો?",
            "અંગ્રેજી પ્રશ્નમાં સહાયક ક્રિયાપદ (are/is/do) કર્તા (you) પહેલાં આવે છે.",
            listOf("What are you doing?", "What you are doing?", "Doing what you are?"), "What are you doing?"
        ),
        MistakeClinicItem(
            "mc_09", "Return Back",
            "Please return back my book.", "Please return my book.",
            "'પાછું આપવું' માટે વધારાનો શબ્દ કયો છે?",
            "'return' નો અર્થ જ 'પાછું આપવું/આવવું' છે, એટલે સાથે 'back' લગાવવું ખોટું છે.",
            listOf("return my book", "return back my book", "revert back book"), "return my book"
        ),
        MistakeClinicItem(
            "mc_10", "Married",
            "She is married with Ravi.", "She is married to Ravi.",
            "'સાથે લગ્ન થયા છે' માં કયું preposition આવે?",
            "લગ્ન માટે 'married with' નહીં, પણ હંમેશા 'married to' વપરાય છે.",
            listOf("married to Ravi", "married with Ravi", "married by Ravi"), "married to Ravi"
        ),
        MistakeClinicItem(
            "mc_11", "In / On / At",
            "My birthday is at Monday.", "My birthday is on Monday.",
            "વાર (Monday) પહેલાં શું આવે?",
            "વાર અને તારીખ પહેલાં 'on', મહિના/વર્ષ પહેલાં 'in', અને ચોક્કસ સમય પહેલાં 'at' આવે.",
            listOf("on Monday", "at Monday", "in Monday"), "on Monday"
        ),
        MistakeClinicItem(
            "mc_12", "Good At",
            "He is good in English.", "He is good at English.",
            "કોઈ વિષયમાં હોશિયાર બતાવવા શું વપરાય?",
            "કૌશલ્ય કે વિષય માટે 'good at' વપરાય ('good in' સામાન્ય રીતે ખોટું ગણાય છે).",
            listOf("good at English", "good in English", "good for English"), "good at English"
        )
    )

    val stories: List<BilingualStory> = listOf(
        BilingualStory(
            id = "story_tea",
            title = "The Kind Tea Seller",
            titleGu = "દયાળુ ચાવાળો",
            levelLabel = "Level 0–1 • Beginner",
            readTimeMin = 2,
            emoji = "☕",
            paragraphsEn = listOf(
                "Every morning, Ramesh opens his small tea stall near the station. His masala tea smells fresh and warm.",
                "One rainy day, a nervous college student named Diya forgot her wallet. She looked worried because her exam was starting soon.",
                "Ramesh smiled and poured her a hot cup of tea. 'Pay me whenever you pass by again. Good luck for your exam!' he said warmly.",
                "A month later, Diya returned with her first scholarship prize and a box of sweets. Small kindness builds lifelong trust."
            ),
            paragraphsGu = listOf(
                "દરરોજ સવારે, રમેશ સ્ટેશન પાસે પોતાની નાની ચાની દુકાન ખોલે છે. તેની મસાલા ચાની સુગંધ તાજી અને ગરમાગરમ હોય છે.",
                "એક વરસાદી દિવસે, દિયા નામની એક ગભરાયેલી કોલેજ વિદ્યાર્થિની પોતાનું પાકીટ ભૂલી ગઈ. તેની પરીક્ષા જલ્દી શરૂ થવાની હોવાથી તે ચિંતિત લાગતી હતી.",
                "રમેશે હસીને તેને ગરમ ચાનો કપ આપ્યો. 'ફરી ક્યારેય અહીંથી નીકળો ત્યારે પૈસા આપજો. પરીક્ષા માટે શુભેચ્છા!' તેણે પ્રેમથી કહ્યું.",
                "એક મહિના પછી, દિયા પોતાની પહેલી શિષ્યવૃત્તિ અને મીઠાઈનું બોક્સ લઈને પાછી આવી. નાની દયા જીવનભરનો વિશ્વાસ બનાવે છે."
            ),
            moralGu = "નાની મદદ અને સદ્ભાવના જીવનમાં મોટા સંબંધો બાંધે છે.",
            glossary = listOf(
                StoryGlossWord("nervous", "ગભરાયેલું", "નર્વસ"),
                StoryGlossWord("wallet", "પાકીટ", "વોલેટ"),
                StoryGlossWord("poured", "રેડ્યું / આપ્યું", "પોર્ડ"),
                StoryGlossWord("scholarship", "શિષ્યવૃત્તિ", "સ્કોલરશિપ"),
                StoryGlossWord("trust", "વિશ્વાસ", "ટ્રસ્ટ")
            ),
            quiz = listOf(
                LessonQuestion("st1_q1", QuestionType.MULTIPLE_CHOICE, "What did Diya forget?", "દિયા શું ભૂલી ગઈ?", null, listOf("Her wallet", "Her umbrella", "Her phone", "Her shoes"), "Her wallet", explanationGu = "ફકરા મુજબ તે પોતાનું પાકીટ (wallet) ભૂલી ગઈ હતી.", skillTag = "Reading"),
                LessonQuestion("st1_q2", QuestionType.MULTIPLE_CHOICE, "How did Ramesh react?", "રમેશે શું કર્યું?", null, listOf("Gave her tea kindly", "Asked her to leave", "Got angry", "Called the police"), "Gave her tea kindly", explanationGu = "તેણે પ્રેમથી ચા આપી અને પરીક્ષાની શુભેચ્છા પાઠવી.", skillTag = "Reading")
            )
        ),
        BilingualStory(
            id = "story_kite",
            title = "Two Friends and One Kite",
            titleGu = "બે મિત્રો અને એક પતંગ",
            levelLabel = "Level 1–2 • Elementary",
            readTimeMin = 2,
            emoji = "🪁",
            paragraphsEn = listOf(
                "During Uttarayan, Aarav and Kabir stood on the terrace in Vadodara. The sky was filled with bright red, yellow, and blue kites.",
                "Aarav wanted to cut every kite quickly, while Kabir noticed a tiny paper kite struggling in the strong wind.",
                "Together, they adjusted the thread patiently. Instead of competing alone, they enjoyed flying the kite as a team.",
                "By sunset, they realized joy grows twice as big when you share it with a friend."
            ),
            paragraphsGu = listOf(
                "ઉત્તરાયણ દરમિયાન, આરવ અને કબીર વડોદરામાં અગાસી પર ઊભા હતા. આકાશ લાલ, પીળા અને વાદળી પતંગોથી ભરેલું હતું.",
                "આરવ જલ્દી બધી પતંગ કાપવા માંગતો હતો, જ્યારે કબીરે જોયું કે એક નાની પતંગ તેજ પવનમાં સંઘર્ષ કરી રહી હતી.",
                "બંનેએ ધીરજથી દોરો સંભાળ્યો. એકલા સ્પર્ધા કરવાને બદલે તેમણે ટીમ તરીકે પતંગ ઉડાડવાની મજા માણી.",
                "સાંજ સુધીમાં તેમને સમજાયું કે મિત્ર સાથે વહેંચવાથી ખુશી બમણી થઈ જાય છે."
            ),
            moralGu = "ટીમવર્ક અને મિત્રતાથી દરેક કામ વધુ આનંદદાયક બને છે.",
            glossary = listOf(
                StoryGlossWord("terrace", "અગાસી", "ટેરેસ"),
                StoryGlossWord("struggling", "સંઘર્ષ કરતી", "સ્ટ્રગલિંગ"),
                StoryGlossWord("patiently", "ધીરજથી", "પેશન્ટલી"),
                StoryGlossWord("competing", "સ્પર્ધા કરવી", "કોમ્પિટિંગ")
            ),
            quiz = listOf(
                LessonQuestion("st2_q1", QuestionType.MULTIPLE_CHOICE, "Where did Aarav and Kabir celebrate Uttarayan?", "તેઓ ક્યાં હતા?", null, listOf("On a terrace in Vadodara", "At a park in Delhi", "Inside a mall", "At the beach"), "On a terrace in Vadodara", explanationGu = "ફકરામાં વડોદરાની અગાસીનો ઉલ્લેખ છે.", skillTag = "Reading"),
                LessonQuestion("st2_q2", QuestionType.MULTIPLE_CHOICE, "What lesson did they learn?", "તેઓ શું શીખ્યા?", null, listOf("Shared joy doubles", "Always play alone", "Never fly kites", "Speed is everything"), "Shared joy doubles", explanationGu = "મિત્ર સાથે વહેંચવાથી આનંદ બમણો થાય છે.", skillTag = "Reading")
            )
        ),
        BilingualStory(
            id = "story_interview",
            title = "Maya's First Interview",
            titleGu = "માયાનો પહેલો ઈન્ટરવ્યૂ",
            levelLabel = "Level 2–3 • Intermediate",
            readTimeMin = 3,
            emoji = "🌟",
            paragraphsEn = listOf(
                "Maya graduated from a Gujarati-medium college and dreamed of working in an international office. For three months, she spoke English aloud for ten minutes every morning.",
                "She stopped worrying about having a perfect accent. Instead, she focused on speaking clearly, pausing calmly, and listening carefully.",
                "On interview day, she answered every question with honesty and a steady smile. When she did not understand one word, she politely asked, 'Could you please repeat that?'",
                "Two days later, she received the offer letter. Clarity and confidence mattered far more than perfection."
            ),
            paragraphsGu = listOf(
                "માયાએ ગુજરાતી માધ્યમની કોલેજમાંથી સ્નાતક કર્યું અને તેનું સપનું આંતરરાષ્ટ્રીય ઓફિસમાં કામ કરવાનું હતું. ત્રણ મહિના સુધી તેણે રોજ સવારે દસ મિનિટ મોટેથી અંગ્રેજી બોલવાનો અભ્યાસ કર્યો.",
                "તેણે પરફેક્ટ ઉચ્ચારણ (accent) ની ચિંતા છોડી દીધી. તેના બદલે તેણે સ્પષ્ટ બોલવા, શાંતિથી વિરામ લેવા અને ધ્યાનથી સાંભળવા પર ધ્યાન આપ્યું.",
                "ઈન્ટરવ્યૂના દિવસે તેણે પ્રામાણિકતા અને સ્મિત સાથે દરેક જવાબ આપ્યો. જ્યારે તેને એક શબ્દ ન સમજાયો, ત્યારે તેણે સભ્યતાથી પૂછ્યું, 'Could you please repeat that?'",
                "બે દિવસ પછી તેને ઓફર લેટર મળી ગયો. પરફેક્શન કરતાં સ્પષ્ટતા અને આત્મવિશ્વાસ વધારે મહત્વના સાબિત થયા."
            ),
            moralGu = "નિયમિત અભ્યાસ અને આત્મવિશ્વાસ કોઈ પણ મંઝિલ અપાવે છે.",
            glossary = listOf(
                StoryGlossWord("graduated", "સ્નાતક થયા", "ગ્રેજ્યુએટેડ"),
                StoryGlossWord("accent", "લહેકો / ઉચ્ચારણ", "એક્સેન્ટ"),
                StoryGlossWord("honesty", "પ્રામાણિકતા", "ઓનેસ્ટી"),
                StoryGlossWord("clarity", "સ્પષ્ટતા", "ક્લેરિટી"),
                StoryGlossWord("confidence", "આત્મવિશ્વાસ", "કોન્ફિડન્સ")
            ),
            quiz = listOf(
                LessonQuestion("st3_q1", QuestionType.MULTIPLE_CHOICE, "What polite phrase did Maya use?", "માયાએ કયું સભ્ય વાક્ય વાપર્યું?", null, listOf("Could you please repeat that?", "Say again fast!", "I don't care.", "Speak louder!"), "Could you please repeat that?", explanationGu = "ફરી સાંભળવા માટે 'Could you please repeat that?' સૌથી સભ્ય છે.", skillTag = "Conversation"),
                LessonQuestion("st3_q2", QuestionType.MULTIPLE_CHOICE, "What mattered most in the interview?", "સૌથી મહત્વનું શું હતું?", null, listOf("Clarity and confidence", "A foreign accent", "Speaking as fast as possible", "Memorizing big words"), "Clarity and confidence", explanationGu = "સ્પષ્ટતા અને આત્મવિશ્વાસ સૌથી અગત્યના છે.", skillTag = "Reading")
            )
        )
    )
}
