package com.example.data.local

object SeedQuestionsPart2 {
    val groups: List<SeedGroupSpec> = listOf(
        // GROUP 5: Dosti, College & Office (14 questions)
        SeedGroupSpec(
            name = "Dosti, College & Office",
            description = "Late-night plans, exam excuses, corporate jargon, and WhatsApp group chaos.",
            iconKey = "groups",
            questions = listOf(
                // Hinglish Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Doston ka Goa trip plan har baar kyun cancel ho jata hai?",
                    answers = listOf(
                        "Gharwale / Parents permission nahi dete" to 33,
                        "Budget aur paise ki kami" to 24,
                        "Office leave ya exam clash ho jana" to 19,
                        "Ek dost aakhiri minute par ditch kar deta hai" to 12,
                        "Sirf WhatsApp group banakar bhool jaana" to 7,
                        "Flight aur hotel mehnga ho jaana" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Office mein Monday subah sabse common bahana ya line kya hoti hai?",
                    answers = listOf(
                        "Traffic bahut zyada tha" to 30,
                        "Wi-Fi / Internet down hai" to 24,
                        "Chai/Coffee pi ke call join karta hoon" to 17,
                        "Tabiyat thodi down lag rahi hai (WFH)" to 14,
                        "Weekend pata hi nahi chala kab khatam hua" to 9,
                        "Laptop update ho raha hai" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Exam se ek raat pehle college students kya karte hain?",
                    answers = listOf(
                        "YouTube par 2x speed mein one-shot lecture" to 34,
                        "Chai ya coffee pikar all-nighter maarna" to 22,
                        "Topper dost se important topics poochna" to 18,
                        "Pichle 5 saal ke question papers ratna" to 13,
                        "Syllabus dekhkar panic karna" to 8,
                        "Agle semester se roz padhne ki kasam khaana" to 5
                    )
                ),
                // Hinglish Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Jab koi dost bole 'Bas 5 minute mein pahunch raha hoon', toh Indian Standard Time mein uska asli matlab kya hota hai?",
                    directAnswer = "Abhi ghar se nikla bhi nahi hai — kam se kam 30 se 45 minute lagenge!"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "College mein bina lecture attend kiye dost ki attendance lagwane ko kya kehte hain?",
                    directAnswer = "Proxy lagwana"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Corporate office ki Top-3 most overused English lines rank karo:",
                    answers = listOf(
                        "Let's circle back / connect offline" to 100,
                        "PFA / Gentle reminder" to 80,
                        "Am I audible? Can you see my screen?" to 65,
                        "As per my last email" to 50,
                        "Let's take a quick 5-minute sync" to 35,
                        "We are like a family here" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Doston ke saath bill split karte waqt Top-3 characters kaun hote hain?",
                    answers = listOf(
                        "Splitwise pe 2 rupaye bhi add karne wala" to 100,
                        "Washroom jaane ka bahana karne wala" to 80,
                        "Main toh sirf paani aur starter khaya tha bolne wala" to 65,
                        "Aaj main pay karta hoon, baad mein UPI kar dena wala" to 50,
                        "Network nahi aa raha, UPI fail ho gaya wala" to 35,
                        "Discount coupon dhoondhne wala" to 20
                    )
                ),
                // English Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is the first thing people check on payday?",
                    answers = listOf(
                        "Bank SMS / Salary credited notification" to 34,
                        "Rent and EMI deductions" to 23,
                        "Online shopping cart or wishlist" to 17,
                        "Friends demanding a dinner treat" to 12,
                        "Credit card bill due" to 8,
                        "SIP or savings transfer" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name something guaranteed to happen on a video work call.",
                    answers = listOf(
                        "Someone speaks while on mute" to 35,
                        "Pressure cooker or street vendor noise in background" to 22,
                        "Frozen video with 'You are breaking up'" to 17,
                        "Meeting that could have been an email" to 12,
                        "Camera accidentally turns on" to 8,
                        "Pet or family member walks behind" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is a classic college hostel survival essential?",
                    answers = listOf(
                        "Electric kettle (for Maggi & tea)" to 33,
                        "Extension board / multi-plug" to 22,
                        "Emergency biscuit & namkeen stash" to 17,
                        "Shared LAN cable or hotspot" to 12,
                        "Borrowed pen & notebook" to 9,
                        "Bucket and immersion rod" to 7
                    )
                ),
                // English Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "What does the popular office acronym 'OOO' stand for in emails and calendars?",
                    directAnswer = "Out Of Office"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "What is the informal Indian term for studying intensely at the very last minute before an exam?",
                    directAnswer = "Mugging up / Ratta maarna"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 things colleagues discuss during an office tea break:",
                    answers = listOf(
                        "Upcoming long weekends and leave plans" to 100,
                        "Boss, deadlines, and appraisals" to 80,
                        "What to order for lunch" to 65,
                        "Latest cricket match or OTT show" to 50,
                        "Commute traffic and rent prices" to 35,
                        "Switching jobs or startups" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 classic excuses for skipping a 9 AM college lecture:",
                    answers = listOf(
                        "Overslept / Alarm didn't ring" to 100,
                        "Attendance is already above 75 percent" to 80,
                        "Friend promised to mark proxy" to 65,
                        "Stuck in traffic or rain" to 50,
                        "Went to the canteen instead" to 35,
                        "Finishing another subject's assignment" to 20
                    )
                )
            )
        ),

        // GROUP 6: Shaadi, Tyohaar & Travel (14 questions)
        SeedGroupSpec(
            name = "Shaadi, Tyohaar & Travel",
            description = "Big fat Indian weddings, Diwali & Holi traditions, train journeys, and hill stations.",
            iconKey = "celebration",
            questions = listOf(
                // Hinglish Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Indian shaadi mein log sabse pehle kahan jaate hain?",
                    answers = listOf(
                        "Khaane / Chaat & Golgappa counter par" to 40,
                        "Stage par Dulha-Dulhan se milne" to 21,
                        "Welcome drink / Coffee stall par" to 15,
                        "Photo booth ya selfie click karwane" to 11,
                        "Shagun ka lifafa dene" to 8,
                        "DJ floor par dance karne" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Diwali se pehle ghar mein sabse bada kaam kya hota hai?",
                    answers = listOf(
                        "Poore ghar ki safai aur pankhe saaf karna" to 38,
                        "Fairy lights aur diyas lagana" to 22,
                        "Mithai aur gifts ki shopping" to 16,
                        "Rangoli banana" to 11,
                        "Naye kapde khareedna" to 8,
                        "Soan Papdi ke dibbe aage pass karna" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Indian train journey mein sabse common cheez kya hoti hai?",
                    answers = listOf(
                        "Ghar se laaya hua Poori-Sabzi / Thepla khulna" to 32,
                        "Lower berth ke liye request karna" to 24,
                        "Station par Chai-Chai aur Samosa ki awaaz" to 18,
                        "Window seat ke liye ladai" to 12,
                        "Anjaan uncle se politics ya cricket par charcha" to 8,
                        "Charging point ke liye wait karna" to 6
                    )
                ),
                // Hinglish Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Shaadi ki rasam mein jab saaliyan dulhe ke joote chhupati hain, use kya kehte hain?",
                    directAnswer = "Joota Chhupai"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Diwali par sabse zyada re-gift ki jaane wali mithai kaunsi mani jati hai?",
                    directAnswer = "Soan Papdi"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Baraat dance mein sabse zyada bajne wale Top-3 gaane rank karo:",
                    answers = listOf(
                        "Nagin Dance tune" to 100,
                        "London Thumakda / Gallan Goodiyaan" to 80,
                        "Aaj Mere Yaar Ki Shaadi Hai" to 65,
                        "Sapne Mein Milti Hai / Mehndi Laga Ke Rakhna" to 50,
                        "Badtameez Dil" to 35,
                        "Kala Chashma" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "India mein long weekend par sabse zyada crowd wale Top-3 destinations rank karo:",
                    answers = listOf(
                        "Goa" to 100,
                        "Manali / Shimla" to 80,
                        "Jaipur / Udaipur" to 65,
                        "Rishikesh / Mussoorie" to 50,
                        "Coorg / Ooty" to 35,
                        "Lonavala / Mahabaleshwar" to 20
                    )
                ),
                // English Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a question relatives always ask at weddings.",
                    answers = listOf(
                        "When are you getting married? (Beta, tumhara number kab?)" to 38,
                        "What is your job and salary package?" to 23,
                        "Do you remember me? I held you as a baby!" to 16,
                        "Have you put on weight / lost weight?" to 11,
                        "Which city are you settled in now?" to 7,
                        "Why aren't you eating more?" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name something essential for playing Holi.",
                    answers = listOf(
                        "Gulaal / Dry colours" to 34,
                        "Pichkari and water balloons" to 24,
                        "Gujiya and Thandai" to 17,
                        "Old white T-shirt or kurta" to 12,
                        "Coconut oil on skin and hair beforehand" to 8,
                        "Loudspeaker with Balam Pichkari" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What happens the moment a flight lands in India?",
                    answers = listOf(
                        "Passengers immediately stand up in the aisle" to 39,
                        "Phones switch off airplane mode instantly" to 22,
                        "Everyone reaches for overhead cabin bags" to 17,
                        "Calls home saying 'Just landed!'" to 11,
                        "Crew announces 'Please remain seated'" to 7,
                        "Clapping after a smooth landing" to 4
                    )
                ),
                // English Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which Indian state is famous for celebrating the nine-night Garba festival during Navratri?",
                    directAnswer = "Gujarat"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "What is the traditional harvest festival celebrated in Kerala with a grand Sadya feast and boat races?",
                    directAnswer = "Onam"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 items Indian families always pack for a vacation:",
                    answers = listOf(
                        "Home snacks (Thepla, Namkeen, Mathri)" to 100,
                        "Power bank and multiple phone chargers" to 80,
                        "Basic medicine pouch (Digene, Crocin, Band-Aid)" to 65,
                        "Extra shawl or light jacket" to 50,
                        "Reusable steel water bottle" to 35,
                        "Deck of playing cards or Uno" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 moments everyone waits for at a big Indian wedding:",
                    answers = listOf(
                        "Varmala / Jaimala exchange" to 100,
                        "Baraat dance procession" to 80,
                        "Sangeet family performances" to 65,
                        "Opening the dessert and chaat buffet" to 50,
                        "Bride's grand entry" to 35,
                        "Joota Chhupai negotiation" to 20
                    )
                )
            )
        ),

        // GROUP 7: India GK & Smart Trivia (14 questions)
        SeedGroupSpec(
            name = "India GK & Smart Trivia",
            description = "Cities, landmarks, space milestones, inventions, and clever everyday trivia.",
            iconKey = "public",
            questions = listOf(
                // Hinglish Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: India ka sabse famous historical monument kaunsa hai?",
                    answers = listOf(
                        "Taj Mahal (Agra)" to 42,
                        "Red Fort / Lal Qila (Delhi)" to 19,
                        "India Gate (Delhi)" to 14,
                        "Gateway of India (Mumbai)" to 10,
                        "Qutub Minar / Hawa Mahal" to 9,
                        "Charminar (Hyderabad)" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: India ki kisi aisi invention ya gift ka naam jo poori duniya use karti hai?",
                    answers = listOf(
                        "Zero (Shunya)" to 35,
                        "Yoga & Ayurveda" to 24,
                        "Chess (Chaturanga)" to 16,
                        "UPI Digital Payments" to 11,
                        "Shampoo" to 8,
                        "Snakes & Ladders / Buttons" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: India ki sabse famous nadi (river) ka naam batao.",
                    answers = listOf(
                        "Ganga" to 45,
                        "Yamuna" to 20,
                        "Brahmaputra" to 12,
                        "Godavari" to 9,
                        "Narmada" to 8,
                        "Kaveri" to 6
                    )
                ),
                // Hinglish Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "ISRO ke Chandrayaan-3 mission ne August 2023 mein Moon ke kis region mein historic soft landing ki thi?",
                    directAnswer = "Moon ke South Pole region (Shiv Shakti Point)"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Kis Indian city ko 'Pink City' ke naam se jaana jata hai?",
                    directAnswer = "Jaipur (Rajasthan)"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Area ke hisaab se India ke Top-3 sabse bade states rank karo:",
                    answers = listOf(
                        "Rajasthan" to 100,
                        "Madhya Pradesh" to 80,
                        "Maharashtra" to 65,
                        "Uttar Pradesh" to 50,
                        "Gujarat" to 35,
                        "Karnataka" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "India ke Top-3 IT / Tech hubs rank karo:",
                    answers = listOf(
                        "Bengaluru" to 100,
                        "Hyderabad" to 80,
                        "Pune" to 65,
                        "Gurugram / Noida (NCR)" to 50,
                        "Chennai" to 35,
                        "Mumbai" to 20
                    )
                ),
                // English Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a famous Indian city known by a colour nickname.",
                    answers = listOf(
                        "Jaipur (Pink City)" to 40,
                        "Jodhpur (Blue City)" to 24,
                        "Udaipur (White City)" to 16,
                        "Jaisalmer (Golden City)" to 10,
                        "Nagpur (Orange City)" to 6,
                        "Bengaluru (Garden / Green City)" to 4
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name an Indian national symbol every schoolchild learns.",
                    answers = listOf(
                        "Royal Bengal Tiger (Animal)" to 31,
                        "Indian Peacock (Bird)" to 25,
                        "Lotus (Flower)" to 17,
                        "Mango (Fruit)" to 12,
                        "Banyan Tree (Tree)" to 9,
                        "Ashoka Chakra / Lion Capital" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a classical Indian dance form.",
                    answers = listOf(
                        "Bharatanatyam" to 32,
                        "Kathak" to 26,
                        "Kathakali" to 16,
                        "Odissi" to 11,
                        "Kuchipudi" to 9,
                        "Manipuri / Mohiniyattam" to 6
                    )
                ),
                // English Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which Indian scientist won the 1930 Nobel Prize in Physics for discovering the scattering of light?",
                    directAnswer = "Sir C. V. Raman (The Raman Effect)"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "What is the name of the world's tallest statue, located in Kevadia, Gujarat?",
                    directAnswer = "Statue of Unity (182 metres, dedicated to Sardar Vallabhbhai Patel)"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 highest mountain peaks located in or bordering India:",
                    answers = listOf(
                        "Kangchenjunga (8,586 m)" to 100,
                        "Nanda Devi (7,816 m)" to 80,
                        "Kamet (7,756 m)" to 65,
                        "Saltoro Kangri (7,742 m)" to 50,
                        "Saser Kangri (7,672 m)" to 35,
                        "Trisul (7,120 m)" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 busiest Indian airports by passenger traffic:",
                    answers = listOf(
                        "Indira Gandhi International, Delhi (DEL)" to 100,
                        "Chhatrapati Shivaji Maharaj, Mumbai (BOM)" to 80,
                        "Kempegowda International, Bengaluru (BLR)" to 65,
                        "Rajiv Gandhi International, Hyderabad (HYD)" to 50,
                        "Chennai International (MAA)" to 35,
                        "Netaji Subhas Chandra Bose, Kolkata (CCU)" to 20
                    )
                )
            )
        )
    )
}
