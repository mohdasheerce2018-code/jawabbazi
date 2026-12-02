package com.example.data.local

object SeedQuestionsPart1 {
    val groups: List<SeedGroupSpec> = listOf(
        // GROUP 1: Desi Ghar & Family (14 questions)
        SeedGroupSpec(
            name = "Desi Ghar & Family",
            description = "Everyday Indian household habits, classic parent dialogues, and Sunday routines.",
            iconKey = "home",
            questions = listOf(
                // Hinglish Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Subah uthte hi sabse pehle kya karte hain?",
                    answers = listOf(
                        "Phone / WhatsApp check karna" to 34,
                        "Chai ya Coffee peena" to 24,
                        "Brush / Freshen up hona" to 18,
                        "Garam paani peena" to 10,
                        "Alarm snooze karke wapas sona" to 8,
                        "Bhagwan ko yaad karna / Prayer" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Mummy ka sabse classic dialogue kya hota hai?",
                    answers = listOf(
                        "Saara din phone mein ghuse rehte ho" to 32,
                        "Jab dekho tab bahar ka khaana" to 21,
                        "Sharma ji ke bete / beti ko dekho" to 17,
                        "Main koi naukar hoon kya is ghar ki?" to 13,
                        "Pankha aur light kaun band karega?" to 10,
                        "Subah jaldi utho, sab theek ho jayega" to 7
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Mehmaan aane se 10 minute pehle ghar mein kya chhupaya jata hai?",
                    answers = listOf(
                        "Bikhre hue kapde / laundry" to 31,
                        "Purane akhbaar aur bills" to 22,
                        "Chappal aur joote" to 18,
                        "Kitchen ke jhoothe bartan" to 14,
                        "Bachhon ke khilaune" to 9,
                        "TV remote aur chargers" to 6
                    )
                ),
                // Hinglish Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Har Indian kitchen mein purane biscuit ya ice-cream ke dibbe mein aksar kya milta hai?",
                    directAnswer = "Silai ka samaan (needle & thread), dal/masale, ya bacha hua khaana"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Indian gharon mein TV remote kaam na kare toh sabse pehla desi jugaad kya hota hai?",
                    directAnswer = "Remote ko haath par thokna ya cell ghumakar wapas lagana"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Sunday subah Indian family ka Top-3 favorite kaam rank karo:",
                    answers = listOf(
                        "Late uthna aur heavy nashta (Aloo Paratha / Chole Bhature)" to 100,
                        "Baalon mein tel malish aur ghoomna" to 80,
                        "Ghar ki safai aur kapde dhona" to 65,
                        "Family ke saath purani movie dekhna" to 50,
                        "Sabzi mandi ya mall jaana" to 35,
                        "Dopahar ki lambi neend lena" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Papa jab electricity bill dekhte hain toh Top-3 reactions kya hote hain?",
                    answers = listOf(
                        "AC kam chalao, pankha kaafi hai" to 100,
                        "Kamre se niklo toh light band kiya karo" to 80,
                        "Geyser poora din kyun chalu chhodte ho?" to 65,
                        "Meter kharab ho gaya hai shayad" to 50,
                        "Agle mahine se sabka budget cut" to 35,
                        "Solar panel lagwa lena chahiye" to 20
                    )
                ),
                // English Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is always found inside the plastic-bag drawer at home?",
                    answers = listOf(
                        "A giant bag full of smaller plastic bags" to 36,
                        "Rubber bands and twist ties" to 21,
                        "Old warranties and paper bills" to 16,
                        "Spare batteries and loose coins" to 12,
                        "Extra ketchup and oregano sachets" to 9,
                        "Scissors and cello tape" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is the classic thing parents refuse to remove from a new appliance?",
                    answers = listOf(
                        "Plastic cover on TV remote" to 30,
                        "Seat covers on a new car" to 26,
                        "Protective film on fridge or TV bezel" to 19,
                        "Sofa slipcovers before guests arrive" to 13,
                        "Energy star sticker on the AC" to 7,
                        "Cardboard box kept in the loft forever" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a household sound everyone recognizes instantly.",
                    answers = listOf(
                        "Pressure cooker whistle" to 35,
                        "Mixer grinder running at 7 AM" to 23,
                        "Ceiling fan clicking on speed 5" to 16,
                        "Morning milkman or newspaper bell" to 12,
                        "Tadka sizzling in hot oil" to 8,
                        "Inverter beep during a power cut" to 6
                    )
                ),
                // English Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "What universal home remedy do Indian mothers recommend for almost every minor ailment from a cold to a headache?",
                    directAnswer = "Haldi Doodh (turmeric milk), ginger tea, or Vicks / balm"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "In Indian homes, what happens to an old cotton T-shirt once it can no longer be worn outside?",
                    directAnswer = "It becomes homewear, then a dusting cloth, and finally a floor mop (pocha)"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 things Indian parents immediately check when you return home from a trip:",
                    answers = listOf(
                        "Have you eaten properly or lost weight?" to 100,
                        "Did you bring back all your tiffin boxes and chargers?" to 80,
                        "How much did everything cost?" to 65,
                        "Did you take photos with everyone?" to 50,
                        "Put your dirty clothes straight in the wash" to 35,
                        "Did you bring sweets for the neighbours?" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 reasons an Indian family group chat blows up on WhatsApp:",
                    answers = listOf(
                        "Good Morning flower forwards" to 100,
                        "Festival wishes and countdowns" to 80,
                        "Wedding or vacation photo dumps" to 65,
                        "Health tips and home remedies" to 50,
                        "Birthday reminders at midnight" to 35,
                        "Cricket match score debates" to 20
                    )
                )
            )
        ),

        // GROUP 2: Chai, Khaana & Street Food (14 questions)
        SeedGroupSpec(
            name = "Chai, Khaana & Street Food",
            description = "Pani puri, monsoon snacks, biryani debates, and iconic Indian kitchen staples.",
            iconKey = "restaurant",
            questions = listOf(
                // Hinglish Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Baarish ke mausam mein chai ke saath sabse best kya lagta hai?",
                    answers = listOf(
                        "Garama-garam Pakode / Bhajiya" to 38,
                        "Samosa aur Hari Chutney" to 24,
                        "Roasted Bhutta (Corn)" to 15,
                        "Masala Maggi" to 11,
                        "Vada Pav / Bread Pakoda" to 7,
                        "Parle-G ya Rusk biscuit" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Pani Puri khaane ke baad bhaiya se kya maanga jata hai?",
                    answers = listOf(
                        "Sukhi Papdi / Sukha Puri" to 44,
                        "Extra Teekha Paani" to 22,
                        "Meetha Paani / Saunth" to 14,
                        "Thoda aur Masala / Aloo" to 9,
                        "Dahi Puri ka ek piece" to 6,
                        "Tissue paper ya paani" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Adrak wali chai mein sabse zaroori cheez kya hoti hai?",
                    answers = listOf(
                        "Koota hua Adrak (Ginger)" to 33,
                        "Elaichi (Cardamom)" to 24,
                        "Kadak Chai Patti" to 19,
                        "Full Cream Doodh" to 12,
                        "Sahi meetha / Cheeni" to 7,
                        "Tulsi ya Kali Mirch" to 5
                    )
                ),
                // Hinglish Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Kolkata mein Pani Puri ko kis naam se bulaya jata hai?",
                    directAnswer = "Puchka"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Biryani lovers ke beech sabse bada debate kis ingredient ko lekar hota hai?",
                    directAnswer = "Biryani mein Elaichi (cardamom) ya Aloo hona chahiye ya nahi — aur Veg Biryani vs Pulao!"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "India ke Top-3 late-night craving foods rank karo:",
                    answers = listOf(
                        "Masala Maggi" to 100,
                        "Biryani" to 80,
                        "Momos with Red Chutney" to 65,
                        "Paratha with Butter & Pickle" to 50,
                        "Cold Coffee / Ice Cream" to 35,
                        "Bun Maska & Cutting Chai" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Dhaba highway stop par sabse zyada order ki jaane wali Top-3 dishes rank karo:",
                    answers = listOf(
                        "Dal Tadka / Dal Makhani" to 100,
                        "Aloo Paratha with White Butter" to 80,
                        "Tandoori Chai in Kulhad" to 65,
                        "Paneer Butter Masala & Naan" to 50,
                        "Chole Bhature" to 35,
                        "Sweet Lassi in tall glass" to 20
                    )
                ),
                // English Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name the most iconic street food across India.",
                    answers = listOf(
                        "Pani Puri / Golgappa" to 35,
                        "Samosa" to 22,
                        "Vada Pav" to 16,
                        "Chole Bhature" to 12,
                        "Steamed or Fried Momos" to 9,
                        "Aloo Tikki Chaat" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is your go-to comfort meal after a tiring day?",
                    answers = listOf(
                        "Dal Chawal with Ghee & Pickle" to 36,
                        "Moong Dal Khichdi" to 21,
                        "Rajma Chawal" to 17,
                        "Curd Rice / Dahi Chawal" to 12,
                        "Masala Maggi" to 8,
                        "Hot Roti & Aloo Sabzi" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a sweet served at almost every Indian celebration.",
                    answers = listOf(
                        "Gulab Jamun" to 31,
                        "Kaju Katli" to 25,
                        "Jalebi" to 17,
                        "Motichoor Ladoo" to 13,
                        "Rasmalai" to 8,
                        "Gajar ka Halwa" to 6
                    )
                ),
                // English Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which South Indian city is famous for inventing the crisp, buttery Benne Masala Dosa?",
                    directAnswer = "Davanagere (Karnataka)"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "What does the word 'Tadka' refer to in Indian cooking?",
                    directAnswer = "Tempering whole spices in hot oil or ghee to release aroma before pouring over a dish"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 Indian breakfast dishes ordered at restaurants:",
                    answers = listOf(
                        "Masala Dosa with Sambar & Chutney" to 100,
                        "Chole Bhature" to 80,
                        "Poha & Jalebi" to 65,
                        "Idli Vada Combo" to 50,
                        "Stuffed Aloo Paratha" to 35,
                        "Poori Bhaji" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 accompaniments that make an Indian thali feel complete:",
                    answers = listOf(
                        "Roasted Papad" to 100,
                        "Mango Pickle (Achaar)" to 80,
                        "Mint-Coriander Chutney" to 65,
                        "Boondi Raita" to 50,
                        "Sliced Onion with Lemon" to 35,
                        "Sweet Chaas / Buttermilk" to 20
                    )
                )
            )
        ),

        // GROUP 3: Bollywood, OTT & Memes (14 questions)
        SeedGroupSpec(
            name = "Bollywood, OTT & Memes",
            description = "Iconic dialogues, evergreen songs, binge-worthy Indian OTT shows, and pop culture.",
            iconKey = "movie",
            questions = listOf(
                // Hinglish Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Bollywood ka sabse famous dialogue jise har koi repeat karta hai?",
                    answers = listOf(
                        "Kitne aadmi the? (Sholay)" to 29,
                        "Bade bade deshon mein... (DDLJ)" to 24,
                        "Mogambo khush hua (Mr. India)" to 18,
                        "Picture abhi baaki hai mere dost" to 13,
                        "Pushpa, I hate tears / Jhukega nahi" to 9,
                        "Utha le re baba (Hera Pheri)" to 7
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Road trip par play hone wala sabse pehla Bollywood gaana?",
                    answers = listOf(
                        "Dil Chahta Hai" to 31,
                        "Ilahi / Kabira (YJHD)" to 23,
                        "Senorita / Khwabon Ke Parindey (ZNMD)" to 18,
                        "Chaiyya Chaiyya" to 12,
                        "Safarnama (Tamasha)" to 9,
                        "Patakha Guddi / Hairat" to 7
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Sabse zyada rewatch ki jaane wali Bollywood comedy film?",
                    answers = listOf(
                        "Hera Pheri / Phir Hera Pheri" to 37,
                        "3 Idiots" to 22,
                        "Andaz Apna Apna" to 14,
                        "Dhamaal" to 11,
                        "Welcome" to 9,
                        "Chup Chup Ke / Golmaal" to 7
                    )
                ),
                // Hinglish Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Hera Pheri mein Babu Bhaiya ke garage ka naam kya tha?",
                    directAnswer = "Star Garage"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Panchayat web series mein Abhishek Tripathi jis gaon ke Sachiv bante hain uska naam kya hai?",
                    directAnswer = "Phulera"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "India ki Top-3 most-watched Hindi OTT web series rank karo:",
                    answers = listOf(
                        "Mirzapur" to 100,
                        "Panchayat" to 80,
                        "The Family Man" to 65,
                        "Scam 1992" to 50,
                        "Sacred Games" to 35,
                        "Kota Factory" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Bollywood shaadi movies ke Top-3 classic cliches rank karo:",
                    answers = listOf(
                        "Dulha-Dulhan ka grand sangeet dance" to 100,
                        "Hero ka aakhiri minute par mandap mein entry" to 80,
                        "Naraz fufaji ya strict father ka maan jaana" to 65,
                        "Slow-motion dupatte ka hawa mein udna" to 50,
                        "Foreign location mein honeymoon montage" to 35,
                        "Baraat mein poora mohalla naachna" to 20
                    )
                ),
                // English Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a Bollywood villain everyone secretly loves quoting.",
                    answers = listOf(
                        "Gabbar Singh" to 33,
                        "Mogambo" to 24,
                        "Crime Master Gogo" to 18,
                        "Shakuni / Shakaal" to 11,
                        "Kancha Cheena" to 8,
                        "Virus (Dr. Viru Sahastrabuddhe)" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a movie scene that instantly reminds you of college days.",
                    answers = listOf(
                        "3 Idiots hostel & exam scenes" to 36,
                        "Chhichhore hostel championship" to 22,
                        "Yeh Jawaani Hai Deewani Manali trek" to 16,
                        "Rang De Basanti campus song" to 11,
                        "Jaane Tu Ya Jaane Na airport run" to 9,
                        "Munna Bhai MBBS anatomy class" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name an Indian playback singer who is on every playlist.",
                    answers = listOf(
                        "Arijit Singh" to 34,
                        "Shreya Ghoshal" to 22,
                        "Kishore Kumar" to 16,
                        "Sonu Nigam" to 12,
                        "Lata Mangeshkar" to 9,
                        "KK / Sunidhi Chauhan" to 7
                    )
                ),
                // English Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which Indian song won the Academy Award (Oscar) for Best Original Song in 2023?",
                    directAnswer = "Naatu Naatu from RRR (composed by M. M. Keeravani)"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "In 3 Idiots, what was Rancho's actual full name revealed at the end of the film?",
                    directAnswer = "Phunsukh Wangdu"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 iconic Indian meme templates used in everyday chats:",
                    answers = listOf(
                        "Baburao Ganpatrao Apte (Hera Pheri)" to 100,
                        "Control Uday Control (Welcome)" to 80,
                        "Dekh Raha Hai Binod (Panchayat)" to 65,
                        "Yeh Bik Gayi Hai Gormint" to 50,
                        "Risk Hai Toh Ishq Hai (Scam 1992)" to 35,
                        "Aaiyen? Baingan" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 genres Indian audiences binge most on weekends:",
                    answers = listOf(
                        "Crime Thriller & Suspense" to 100,
                        "Lighthearted Family Comedy" to 80,
                        "Romantic Drama" to 65,
                        "True-Story Biopics" to 50,
                        "Action Blockbusters" to 35,
                        "Stand-Up Comedy Specials" to 20
                    )
                )
            )
        ),

        // GROUP 4: Cricket & Indian Sports (14 questions)
        SeedGroupSpec(
            name = "Cricket & Indian Sports",
            description = "IPL rivalries, World Cup memories, gully cricket laws, and Indian sporting legends.",
            iconKey = "sports_cricket",
            questions = listOf(
                // Hinglish Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Gully cricket ka sabse famous unwritten rule kya hai?",
                    answers = listOf(
                        "One tip, one hand out" to 34,
                        "Jiska bat, uski pehli batting" to 25,
                        "Deewar ya window pe laga toh out" to 16,
                        "Pehli ball trial ball hoti hai" to 12,
                        "Ball jahan gayi, maarne wala khud layega" to 8,
                        "Last man batting allowed hai" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: India vs Pakistan match ke time ghar mein kya scene hota hai?",
                    answers = listOf(
                        "Koi apni seat se nahi hilega (superstition)" to 32,
                        "TV ke saamne poora parivaar jam jata hai" to 24,
                        "Snacks aur pizza/samosa order hota hai" to 17,
                        "Har ball pe expert commentary shuru" to 13,
                        "Close over mein TV mute ya band karna" to 8,
                        "Jeetne ke baad patakhe ya dhol" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: IPL ki sabse loyal fan army kis team ki maani jati hai?",
                    answers = listOf(
                        "Royal Challengers Bengaluru (RCB)" to 34,
                        "Chennai Super Kings (CSK)" to 31,
                        "Mumbai Indians (MI)" to 18,
                        "Kolkata Knight Riders (KKR)" to 9,
                        "Sunrisers Hyderabad (SRH)" to 5,
                        "Rajasthan Royals (RR)" to 3
                    )
                ),
                // Hinglish Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "2011 ODI World Cup final mein MS Dhoni ne winning six kis bowler ki ball par maara tha?",
                    directAnswer = "Nuwan Kulasekara (Sri Lanka)"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "2007 T20 World Cup mein Yuvraj Singh ne ek over mein 6 chhakke kis bowler ko maare the?",
                    directAnswer = "Stuart Broad (England)"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Indian cricket ke Top-3 unforgettable World Cup moments rank karo:",
                    answers = listOf(
                        "Dhoni ka 2011 World Cup winning six at Wankhede" to 100,
                        "Kapil Dev ki 1983 Lord's balcony trophy lift" to 80,
                        "Suryakumar Yadav ka 2024 T20 World Cup boundary catch" to 65,
                        "Sreesanth ka 2007 T20 final catch off Misbah" to 50,
                        "Sachin ka 2003 World Cup Centurion upper-cut" to 35,
                        "Virat Kohli ka 2022 MCG 82* against Pakistan" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Cricket ke alawa India mein sabse zyada pasand kiye jaane wale Top-3 sports rank karo:",
                    answers = listOf(
                        "Kabaddi (Pro Kabaddi League)" to 100,
                        "Badminton" to 80,
                        "Football" to 65,
                        "Hockey" to 50,
                        "Chess" to 35,
                        "Wrestling / Javelin Athletics" to 20
                    )
                ),
                // English Survey (3)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a nickname of a famous Indian cricketer.",
                    answers = listOf(
                        "Captain Cool / Mahi (MS Dhoni)" to 31,
                        "King Kohli / Cheeku (Virat Kohli)" to 24,
                        "Master Blaster (Sachin Tendulkar)" to 19,
                        "Hitman (Rohit Sharma)" to 12,
                        "The Wall (Rahul Dravid)" to 8,
                        "Dada (Sourav Ganguly)" to 6
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What stops a gully cricket match immediately?",
                    answers = listOf(
                        "Ball breaks a neighbour's glass window" to 33,
                        "Angry uncle confiscates the ball" to 25,
                        "Ball falls into a drain or locked terrace" to 17,
                        "Sunset / too dark to see the ball" to 12,
                        "Argument over an LBW or run-out" to 8,
                        "Car parked right in the middle of the pitch" to 5
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name an Indian Olympic medallist outside cricket.",
                    answers = listOf(
                        "Neeraj Chopra (Javelin)" to 35,
                        "P. V. Sindhu (Badminton)" to 24,
                        "Mary Kom (Boxing)" to 15,
                        "Abhinav Bindra (Shooting)" to 11,
                        "Manu Bhaker (Shooting)" to 9,
                        "Mirabai Chanu (Weightlifting)" to 6
                    )
                ),
                // English Direct Q&A (2)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Who became the youngest World Chess Champion in history from India in December 2024?",
                    directAnswer = "D. Gukesh (Gukesh Dommaraju)"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which Indian stadium is the largest cricket stadium in the world by seating capacity?",
                    directAnswer = "Narendra Modi Stadium, Ahmedabad"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 things fans shout at an Indian cricket stadium:",
                    answers = listOf(
                        "India! India! (with claps)" to 100,
                        "Sachin! Sachin! / Kohli! Kohli!" to 80,
                        "Jeetega Bhai Jeetega, India Jeetega" to 65,
                        "RCB! RCB! / Whistle Podu!" to 50,
                        "Sixer! Sixer!" to 35,
                        "Howzat!" to 20
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 classic items needed for an impromptu street cricket match:",
                    answers = listOf(
                        "Rubber or Tennis Ball (Vicky / Cosco)" to 100,
                        "Wooden Bat (even taped handle)" to 80,
                        "Stack of bricks or plastic chair as wickets" to 65,
                        "Chalk to draw the crease line" to 50,
                        "Tree or parked bike as boundary marker" to 35,
                        "Coin or bat-flip for the toss" to 20
                    )
                )
            )
        )
    )
}
