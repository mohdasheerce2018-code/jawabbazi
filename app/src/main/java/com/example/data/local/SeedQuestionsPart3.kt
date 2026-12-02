package com.example.data.local

object SeedQuestionsPart3 {
    val groups: List<SeedGroupSpec> = listOf(
        // GROUP 6: Shaadi, Tyohaar & Travel (18 questions: 9 Hinglish, 9 English)
        SeedGroupSpec(
            name = "Shaadi, Tyohaar & Travel",
            description = "Big fat Indian weddings, Diwali & Holi traditions, train journeys, and hill stations.",
            iconKey = "celebration",
            questions = listOf(
                // Hinglish Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Indian shaadi mein log sabse pehle kahan jaate hain?",
                    answers = listOf(
                        SeedAnswerSpec("Khaane / Chaat & Golgappa counter par", 40, "Buffet / Snacks / Live counter"),
                        SeedAnswerSpec("Stage par Dulha-Dulhan se milne", 21, "Bride & Groom / Photo / Congratulations"),
                        SeedAnswerSpec("Welcome drink / Coffee stall par", 15, "Mocktail / Soup / Cold drink"),
                        SeedAnswerSpec("Photo booth ya selfie click karwane", 11, "Mirror selfie / Decor / Reels"),
                        SeedAnswerSpec("Shagun ka lifafa dene", 8, "Envelope / Gift / Cash"),
                        SeedAnswerSpec("DJ floor par dance karne", 5, "Dance floor / Baraat / Music")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Diwali se pehle ghar mein sabse bada kaam kya hota hai?",
                    answers = listOf(
                        SeedAnswerSpec("Poore ghar ki safai aur pankhe saaf karna", 38, "Deep cleaning / Jhadu / Declutter"),
                        SeedAnswerSpec("Fairy lights aur diyas lagana", 22, "Jhalar / Decoration / Candles"),
                        SeedAnswerSpec("Mithai aur gifts ki shopping", 16, "Dry fruits / Sweets / Relatives"),
                        SeedAnswerSpec("Rangoli banana", 11, "Doorstep art / Colours / Flowers"),
                        SeedAnswerSpec("Naye kapde khareedna", 8, "Ethnic wear / Kurta / Saree"),
                        SeedAnswerSpec("Soan Papdi ke dibbe aage pass karna", 5, "Re-gifting / Sweets exchange")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Indian train journey mein sabse common cheez kya hoti hai?",
                    answers = listOf(
                        SeedAnswerSpec("Ghar se laaya hua Poori-Sabzi / Thepla khulna", 32, "Home tiffin / Achaar / Foil paper"),
                        SeedAnswerSpec("Lower berth ke liye request karna", 24, "Seat exchange / Senior citizen / Side lower"),
                        SeedAnswerSpec("Station par Chai-Chai aur Samosa ki awaaz", 18, "Vendor / Cutlet / Tomato soup"),
                        SeedAnswerSpec("Window seat ke liye ladai", 12, "Side seat / View / Siblings"),
                        SeedAnswerSpec("Anjaan uncle se politics ya cricket par charcha", 8, "Co-passenger talk / News"),
                        SeedAnswerSpec("Charging point ke liye wait karna", 6, "Plug socket / Power bank / Phone")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Pahadon (Manali/Shimla) ki trip par log kya zaroor karte hain?",
                    answers = listOf(
                        SeedAnswerSpec("View ke saath Pahadon wali Maggi khaana", 36, "Hot Maggi / Chai / Dhaba"),
                        SeedAnswerSpec("Mall Road par ghoomna aur shopping", 23, "Woollens / Shawl / Cafe hopping"),
                        SeedAnswerSpec("Snowfall mein photos aur reels banana", 17, "Snow fight / Slow motion video"),
                        SeedAnswerSpec("Bonfire ke paas music aur antakshari", 11, "Guitar / Night party / Friends"),
                        SeedAnswerSpec("Paragliding ya River Rafting try karna", 8, "Adventure sports / Solang Valley"),
                        SeedAnswerSpec("Traffic jam mein fansna", 5, "Atal Tunnel / Long weekend rush")
                    )
                ),
                // Hinglish Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Indian Railways mein ticket confirm na hone par jo status dikhta hai (WL), uska full form kya hai?",
                    directAnswer = "Waiting List (aur RAC = Reservation Against Cancellation)"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Baraat dance mein sabse zyada bajne wale Top-3 gaane rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Nagin Dance tune", 100, "Been / Rumal / Floor dance"),
                        SeedAnswerSpec("London Thumakda / Gallan Goodiyaan", 80, "Punjabi wedding hits"),
                        SeedAnswerSpec("Aaj Mere Yaar Ki Shaadi Hai", 65, "Classic baraat anthem"),
                        SeedAnswerSpec("Mehndi Laga Ke Rakhna / Sapne Mein Milti Hai", 50, "DDLJ / 90s wedding"),
                        SeedAnswerSpec("Badtameez Dil", 35, "YJHD / DJ party"),
                        SeedAnswerSpec("Kala Chashma", 20, "Katrina / Baar Baar Dekho")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "India mein long weekend par sabse zyada crowd wale Top-3 destinations rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Goa", 100, "Beaches / North Goa / Baga"),
                        SeedAnswerSpec("Manali / Shimla", 80, "Himachal / Snow / Mountains"),
                        SeedAnswerSpec("Jaipur / Udaipur", 65, "Rajasthan / Forts / Lakes"),
                        SeedAnswerSpec("Rishikesh / Mussoorie", 50, "Uttarakhand / Rafting / Hills"),
                        SeedAnswerSpec("Coorg / Ooty", 35, "South hills / Coffee estates"),
                        SeedAnswerSpec("Lonavala / Mahabaleshwar", 20, "Mumbai-Pune weekend / Chikki")
                    )
                ),
                // English Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a question relatives always ask at weddings.",
                    answers = listOf(
                        SeedAnswerSpec("When are you getting married? (Tumhara number kab?)", 38, "Marriage / Shaadi / Next turn"),
                        SeedAnswerSpec("What is your job and salary package?", 23, "CTC / Company / Career"),
                        SeedAnswerSpec("Do you remember me? I held you as a baby!", 16, "Uncle aunty / Childhood"),
                        SeedAnswerSpec("Have you put on weight / lost weight?", 11, "Looks / Diet / Health"),
                        SeedAnswerSpec("Which city are you settled in now?", 7, "Location / Abroad / Work"),
                        SeedAnswerSpec("Why aren't you eating more?", 5, "Second helping / Empty plate")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name something essential for playing Holi.",
                    answers = listOf(
                        SeedAnswerSpec("Gulaal / Dry colours", 34, "Abir / Organic colour powder"),
                        SeedAnswerSpec("Pichkari and water balloons", 24, "Water gun / Gubbare / Bucket"),
                        SeedAnswerSpec("Gujiya and Thandai", 17, "Holi sweets / Badam milk / Snacks"),
                        SeedAnswerSpec("Old white T-shirt or kurta", 12, "Rough clothes / Disposable outfit"),
                        SeedAnswerSpec("Coconut oil on skin and hair beforehand", 8, "Mustard oil / Protection"),
                        SeedAnswerSpec("Loudspeaker with Balam Pichkari", 5, "Rang Barse / DJ / Music")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What happens the moment a flight lands in India?",
                    answers = listOf(
                        SeedAnswerSpec("Passengers immediately stand up in the aisle", 39, "Queue before doors open / Unbuckle"),
                        SeedAnswerSpec("Phones switch off airplane mode instantly", 22, "4G / 5G / Messages flood in"),
                        SeedAnswerSpec("Everyone reaches for overhead cabin bags", 17, "Luggage bin / Suitcase pull"),
                        SeedAnswerSpec("Calls home saying 'Just landed!'", 11, "Family update / Cab booking"),
                        SeedAnswerSpec("Crew announces 'Please remain seated'", 7, "Seatbelt sign / Air hostess"),
                        SeedAnswerSpec("Clapping after a smooth landing", 4, "Applause / Cheers")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a souvenir tourists love buying during an India trip.",
                    answers = listOf(
                        SeedAnswerSpec("Local sweets or snacks (Petha, Chikki, Halwa)", 33, "Agra petha / Lonavala chikki / Mysore pak"),
                        SeedAnswerSpec("Handloom saree, shawl, or kurta", 24, "Pashmina / Banarasi / Jaipur cotton"),
                        SeedAnswerSpec("Fridge magnets and keychains", 17, "Mini Taj Mahal / Souvenir shop"),
                        SeedAnswerSpec("Spices, tea leaves, or coffee powder", 12, "Darjeeling tea / Kerala spices / Coorg coffee"),
                        SeedAnswerSpec("Handicrafts or marble decor", 8, "Brass lamp / Wood carving / Pottery"),
                        SeedAnswerSpec("Juttis or Kolhapuri chappals", 6, "Footwear / Mojari / Bangles")
                    )
                ),
                // English Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which scenic mountain railway in West Bengal is a UNESCO World Heritage Site famously called the 'Toy Train'?",
                    directAnswer = "Darjeeling Himalayan Railway"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 items Indian families always pack for a vacation:",
                    answers = listOf(
                        SeedAnswerSpec("Home snacks (Thepla, Namkeen, Mathri)", 100, "Dry snacks / Khakhra / Chakli"),
                        SeedAnswerSpec("Power bank and multiple phone chargers", 80, "Adapter / Cable / Battery"),
                        SeedAnswerSpec("Basic medicine pouch (Digene, Crocin, Band-Aid)", 65, "First aid / Headache pill"),
                        SeedAnswerSpec("Extra shawl or light jacket", 50, "Sweater / Muffler / AC layer"),
                        SeedAnswerSpec("Reusable steel water bottle", 35, "Milton flask / Thermos"),
                        SeedAnswerSpec("Deck of playing cards or Uno", 20, "Travel games / Ludo")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 moments everyone waits for at a big Indian wedding:",
                    answers = listOf(
                        SeedAnswerSpec("Varmala / Jaimala exchange", 100, "Garland lift / Stage moment"),
                        SeedAnswerSpec("Baraat dance procession", 80, "Ghodi / Dhol / Groom dance"),
                        SeedAnswerSpec("Sangeet family performances", 65, "Couple dance / Cousins act"),
                        SeedAnswerSpec("Opening the dessert and chaat buffet", 50, "Dinner / Gulab jamun / Ice cream"),
                        SeedAnswerSpec("Bride's grand entry", 35, "Phoolon ki chadar / Spotlight"),
                        SeedAnswerSpec("Joota Chhupai negotiation", 20, "Shoe stealing / Cash bargaining")
                    )
                )
            )
        ),

        // GROUP 7: India GK & Smart Trivia (18 questions: 9 Hinglish, 9 English)
        SeedGroupSpec(
            name = "India GK & Smart Trivia",
            description = "Cities, landmarks, space milestones, inventions, and clever everyday trivia.",
            iconKey = "public",
            questions = listOf(
                // Hinglish Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: India ka sabse famous historical monument kaunsa hai?",
                    answers = listOf(
                        SeedAnswerSpec("Taj Mahal (Agra)", 41, "Shah Jahan / Marble wonder"),
                        SeedAnswerSpec("Red Fort / Lal Qila (Delhi)", 19, "Independence Day / Mughal fort"),
                        SeedAnswerSpec("India Gate (Delhi)", 14, "War memorial / Kartavya Path"),
                        SeedAnswerSpec("Gateway of India (Mumbai)", 11, "Taj Hotel / Seafront"),
                        SeedAnswerSpec("Qutub Minar / Hawa Mahal", 9, "Jaipur / Delhi tower"),
                        SeedAnswerSpec("Charminar (Hyderabad)", 6, "Telangana / Old City")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: India ki kisi aisi invention ya gift ka naam jo poori duniya use karti hai?",
                    answers = listOf(
                        SeedAnswerSpec("Zero (Shunya)", 35, "Aryabhata / Maths / Decimal"),
                        SeedAnswerSpec("Yoga & Ayurveda", 24, "Meditation / Pranayama / Wellness"),
                        SeedAnswerSpec("Chess (Chaturanga)", 16, "Board game / Shatranj"),
                        SeedAnswerSpec("UPI Digital Payments", 11, "QR code / Instant transfer / NPCI"),
                        SeedAnswerSpec("Shampoo", 8, "Champu / Hair wash"),
                        SeedAnswerSpec("Snakes & Ladders / Buttons", 6, "Moksha Patam / Cotton / USB")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: India ki sabse famous nadi (river) ka naam batao.",
                    answers = listOf(
                        SeedAnswerSpec("Ganga", 44, "Ganges / Haridwar / Varanasi"),
                        SeedAnswerSpec("Yamuna", 20, "Delhi / Agra / Sangam"),
                        SeedAnswerSpec("Brahmaputra", 13, "Assam / Northeast"),
                        SeedAnswerSpec("Godavari", 9, "Dakshin Ganga / Nashik"),
                        SeedAnswerSpec("Narmada", 8, "Madhya Pradesh / Gujarat"),
                        SeedAnswerSpec("Kaveri", 6, "Karnataka / Tamil Nadu / Krishna")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Indian currency notes (₹10 se ₹500) par kaunse iconic monuments ya symbols chhape hain?",
                    answers = listOf(
                        SeedAnswerSpec("Red Fort / Lal Qila (₹500)", 34, "500 note / Delhi"),
                        SeedAnswerSpec("Sanchi Stupa (₹200)", 21, "200 note / Madhya Pradesh"),
                        SeedAnswerSpec("Rani ki Vav (₹100)", 16, "100 note / Gujarat stepwell"),
                        SeedAnswerSpec("Hampi Chariot (₹50)", 12, "50 note / Karnataka"),
                        SeedAnswerSpec("Konark Sun Temple (₹10)", 10, "10 note / Odisha / Wheel"),
                        SeedAnswerSpec("Ellora Caves (₹20)", 7, "20 note / Maharashtra / Gandhi portrait")
                    )
                ),
                // Hinglish Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "India ke National Anthem 'Jana Gana Mana' ko kis mahan kavi ne likha tha?",
                    directAnswer = "Rabindranath Tagore"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Area ke hisaab se India ke Top-3 sabse bade states rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Rajasthan", 100, "Largest state / Thar Desert"),
                        SeedAnswerSpec("Madhya Pradesh", 80, "Second largest / Heart of India"),
                        SeedAnswerSpec("Maharashtra", 65, "Third largest / Mumbai Pune"),
                        SeedAnswerSpec("Uttar Pradesh", 50, "Fourth largest / Most populous"),
                        SeedAnswerSpec("Gujarat", 35, "Fifth largest / Longest coastline"),
                        SeedAnswerSpec("Karnataka", 20, "Sixth largest / Bengaluru")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "India ke Top-3 IT / Tech hubs rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Bengaluru", 100, "Silicon Valley of India / Electronic City"),
                        SeedAnswerSpec("Hyderabad", 80, "HITEC City / Cyberabad"),
                        SeedAnswerSpec("Pune", 65, "Hinjewadi / Magarpatta"),
                        SeedAnswerSpec("Gurugram / Noida (NCR)", 50, "Cyber City / Delhi NCR"),
                        SeedAnswerSpec("Chennai", 35, "OMR / Tidel Park"),
                        SeedAnswerSpec("Mumbai", 20, "Powai / BKC / Navi Mumbai")
                    )
                ),
                // English Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a famous Indian city known by a colour nickname.",
                    answers = listOf(
                        SeedAnswerSpec("Jaipur (Pink City)", 39, "Rajasthan capital / Hawa Mahal"),
                        SeedAnswerSpec("Jodhpur (Blue City)", 23, "Sun City / Mehrangarh"),
                        SeedAnswerSpec("Udaipur (White City)", 16, "City of Lakes"),
                        SeedAnswerSpec("Jaisalmer (Golden City)", 11, "Desert fort / Yellow sandstone"),
                        SeedAnswerSpec("Nagpur (Orange City)", 6, "Maharashtra / Santra"),
                        SeedAnswerSpec("Bengaluru (Garden / Green City)", 5, "Parks / Cubbon Park")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name an Indian national symbol every schoolchild learns.",
                    answers = listOf(
                        SeedAnswerSpec("Royal Bengal Tiger (Animal)", 31, "Tiger / National animal"),
                        SeedAnswerSpec("Indian Peacock (Bird)", 25, "Mor / National bird"),
                        SeedAnswerSpec("Lotus (Flower)", 17, "Kamal / National flower"),
                        SeedAnswerSpec("Mango (Fruit)", 12, "Aam / King of fruits"),
                        SeedAnswerSpec("Banyan Tree (Tree)", 9, "Bargad / National tree"),
                        SeedAnswerSpec("Ashoka Chakra / Lion Capital", 6, "24 spokes / National emblem")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a classical Indian dance form.",
                    answers = listOf(
                        SeedAnswerSpec("Bharatanatyam", 32, "Tamil Nadu / Temple dance"),
                        SeedAnswerSpec("Kathak", 25, "North India / Ghungroo / Spins"),
                        SeedAnswerSpec("Kathakali", 17, "Kerala / Painted face / Mask"),
                        SeedAnswerSpec("Odissi", 11, "Odisha / Sculptural poses"),
                        SeedAnswerSpec("Kuchipudi", 9, "Andhra Pradesh"),
                        SeedAnswerSpec("Manipuri / Mohiniyattam", 6, "Sattriya / Northeast / Kerala")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a major ISRO space mission everyone is proud of.",
                    answers = listOf(
                        SeedAnswerSpec("Chandrayaan-3 (Moon South Pole)", 38, "Vikram lander / Pragyan rover"),
                        SeedAnswerSpec("Mangalyaan (Mars Orbiter Mission)", 24, "MOM / First attempt Mars"),
                        SeedAnswerSpec("Aditya-L1 (Solar Mission)", 15, "Sun study / Lagrange point"),
                        SeedAnswerSpec("Gaganyaan (Human Spaceflight)", 11, "Indian astronauts / Vyommitra"),
                        SeedAnswerSpec("Chandrayaan-1 (Water on Moon)", 7, "2008 / Moon impact"),
                        SeedAnswerSpec("PSLV 104 Satellites Launch", 5, "World record / Rocket")
                    )
                ),
                // English Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which Indian mathematician, known as 'The Man Who Knew Infinity', made extraordinary contributions to number theory?",
                    directAnswer = "Srinivasa Ramanujan"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 highest mountain peaks located in or bordering India:",
                    answers = listOf(
                        SeedAnswerSpec("Kangchenjunga (8,586 m)", 100, "Sikkim / Highest in India"),
                        SeedAnswerSpec("Nanda Devi (7,816 m)", 80, "Uttarakhand / Garhwal"),
                        SeedAnswerSpec("Kamet (7,756 m)", 65, "Uttarakhand / Zanskar"),
                        SeedAnswerSpec("Saltoro Kangri (7,742 m)", 50, "Karakoram"),
                        SeedAnswerSpec("Saser Kangri (7,672 m)", 35, "Ladakh"),
                        SeedAnswerSpec("Trisul (7,120 m)", 20, "Kumaon Himalaya")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 busiest Indian airports by passenger traffic:",
                    answers = listOf(
                        SeedAnswerSpec("Indira Gandhi International, Delhi (DEL)", 100, "New Delhi / T3"),
                        SeedAnswerSpec("Chhatrapati Shivaji Maharaj, Mumbai (BOM)", 80, "Mumbai / T2"),
                        SeedAnswerSpec("Kempegowda International, Bengaluru (BLR)", 65, "Bangalore / Garden terminal"),
                        SeedAnswerSpec("Rajiv Gandhi International, Hyderabad (HYD)", 50, "Shamshabad"),
                        SeedAnswerSpec("Chennai International (MAA)", 35, "Tamil Nadu"),
                        SeedAnswerSpec("Netaji Subhas Chandra Bose, Kolkata (CCU)", 20, "Dum Dum")
                    )
                )
            )
        )
    )
}
