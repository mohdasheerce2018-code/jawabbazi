package com.example.data.local

object SeedQuestionsPart1 {
    val groups: List<SeedGroupSpec> = listOf(
        // GROUP 1: Desi Ghar & Family (18 questions: 9 Hinglish, 9 English)
        SeedGroupSpec(
            name = "Desi Ghar & Family",
            description = "Everyday Indian household habits, classic parent dialogues, and Sunday routines.",
            iconKey = "home",
            questions = listOf(
                // Hinglish Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Subah uthte hi sabse pehle kya karte hain?",
                    answers = listOf(
                        SeedAnswerSpec("Phone / WhatsApp check karna", 34, "Mobile / Instagram / Notifications / Messages"),
                        SeedAnswerSpec("Chai ya Coffee peena", 24, "Bed Tea / Morning Chai / Filter Coffee"),
                        SeedAnswerSpec("Brush / Freshen up hona", 17, "Toothbrush / Washroom / Muh dhona"),
                        SeedAnswerSpec("Garam paani peena", 12, "Warm water / Nimbu paani / Detox water"),
                        SeedAnswerSpec("Alarm snooze karke wapas sona", 8, "5 minute aur / Nap / Snooze button"),
                        SeedAnswerSpec("Bhagwan ko yaad karna", 5, "Prayer / Pooja / Morning mantra")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Mummy ka sabse classic dialogue kya hota hai?",
                    answers = listOf(
                        SeedAnswerSpec("Saara din phone mein ghuse rehte ho", 33, "Aag laga do phone ko / Mobile chhodo"),
                        SeedAnswerSpec("Jab dekho tab bahar ka khaana", 22, "Junk food / Ghar ka khaana khao / Swiggy Zomato"),
                        SeedAnswerSpec("Sharma ji ke bete / beti ko dekho", 17, "Dusron ke bachhe / Padosi / Cousin comparison"),
                        SeedAnswerSpec("Main koi naukar hoon kya is ghar ki?", 13, "Maid / Sab kaam mujhe hi karna padta hai"),
                        SeedAnswerSpec("Pankha aur light kaun band karega?", 9, "Bijli ka bill / Switch off / Fan AC"),
                        SeedAnswerSpec("Subah jaldi utho, sab theek ho jayega", 6, "Late uthna / Neend / Morning routine")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Mehmaan aane se 10 minute pehle ghar mein kya chhupaya jata hai?",
                    answers = listOf(
                        SeedAnswerSpec("Bikhre hue kapde / Laundry", 32, "Clothes chair / Sukhaye kapde / Bed pe kapde"),
                        SeedAnswerSpec("Purane akhbaar aur bills", 21, "Newspapers / Clutter / Paperwork"),
                        SeedAnswerSpec("Chappal aur joote", 18, "Footwear / Shoes at door / Slippers"),
                        SeedAnswerSpec("Kitchen ke jhoothe bartan", 14, "Dirty dishes / Sink / Utensils"),
                        SeedAnswerSpec("Bachhon ke khilaune", 9, "Toys / School bags / Books"),
                        SeedAnswerSpec("TV remote aur chargers", 6, "Wires / Cables / Sofa clutter")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Papa ki sabse badi pet peeve (gussa dilane wali baat) kya hoti hai?",
                    answers = listOf(
                        SeedAnswerSpec("Khali kamre mein light ya AC chalna", 36, "Electricity bill / Fan on / Bijli waste"),
                        SeedAnswerSpec("Subah late tak sona", 23, "Uthne ka time / 10 baje uthna"),
                        SeedAnswerSpec("Gaadi ki chaabi ya chashma na milna", 16, "Keys / Specs / Wallet misplaced"),
                        SeedAnswerSpec("Faltu online shopping parcels", 12, "Amazon Flipkart / Delivery / Paise udana"),
                        SeedAnswerSpec("TV channel badal dena news ke time", 8, "Remote control / News anchor / Match"),
                        SeedAnswerSpec("Raat ko der se ghar aana", 5, "Curfew / Late night outing")
                    )
                ),
                // Hinglish Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Ghar mein kisi bhi badi safai ya shopping ke baad Mummy sabse sambhal kar kaunsi cheez drawer mein rakhti hain?",
                    directAnswer = "Plastic polythene bags (ek bade bag ke andar chhote bags) ya mithai ke dibbe"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Sunday subah Indian family ka Top-3 favorite kaam rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Late uthna aur heavy nashta (Paratha / Chole Bhature)", 100, "Brunch / Sunday breakfast / Puri sabzi"),
                        SeedAnswerSpec("Baalon mein tel malish aur ghoomna", 80, "Champi / Oil massage / Relaxing"),
                        SeedAnswerSpec("Ghar ki safai aur kapde dhona", 65, "Laundry / Cleaning / Washing machine"),
                        SeedAnswerSpec("Family ke saath purani movie dekhna", 50, "TV / Cinema / Afternoon movie"),
                        SeedAnswerSpec("Sabzi mandi ya mall jaana", 35, "Grocery shopping / Market / Outing"),
                        SeedAnswerSpec("Dopahar ki lambi neend lena", 20, "Afternoon nap / Siesta")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Papa jab electricity bill dekhte hain toh Top-3 reactions kya hote hain?",
                    answers = listOf(
                        SeedAnswerSpec("AC kam chalao, pankha kaafi hai", 100, "26 degree / Switch off AC / Cooler"),
                        SeedAnswerSpec("Kamre se niklo toh light band kiya karo", 80, "Switch off lights / Bijli bachao"),
                        SeedAnswerSpec("Geyser poora din kyun chalu chhodte ho?", 65, "Water heater / Bathroom switch"),
                        SeedAnswerSpec("Meter kharab ho gaya hai shayad", 50, "Reading error / Electricity board"),
                        SeedAnswerSpec("Agle mahine se sabka budget cut", 35, "Pocket money / Kharcha kam"),
                        SeedAnswerSpec("Solar panel lagwa lena chahiye", 20, "Rooftop solar / Inverter")
                    )
                ),
                // English Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is always found inside the plastic-bag drawer at home?",
                    answers = listOf(
                        SeedAnswerSpec("A giant bag full of smaller plastic bags", 35, "Polythene bags / Carry bags / Grocery bags"),
                        SeedAnswerSpec("Rubber bands and twist ties", 22, "Elastics / Hair ties / Clips"),
                        SeedAnswerSpec("Old warranties and paper bills", 16, "Receipts / Manuals / Guarantees"),
                        SeedAnswerSpec("Spare batteries and loose coins", 12, "AA cells / Change / Keys"),
                        SeedAnswerSpec("Extra ketchup and oregano sachets", 9, "Pizza seasoning / Chilli flakes / Sauce packets"),
                        SeedAnswerSpec("Scissors and cello tape", 6, "Stationery / Glue / Stapler")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is the classic thing parents refuse to remove from a new purchase?",
                    answers = listOf(
                        SeedAnswerSpec("Plastic cover on TV remote", 31, "Remote wrap / Polythene / Silicone cover"),
                        SeedAnswerSpec("Plastic seat covers on a new car", 25, "Car seats / New vehicle plastic"),
                        SeedAnswerSpec("Protective film on fridge or TV bezel", 18, "Screen guard / Peel film / Appliance plastic"),
                        SeedAnswerSpec("Sofa slipcovers before guests arrive", 13, "Cushion covers / Furniture cloth"),
                        SeedAnswerSpec("Energy star sticker on the AC", 8, "BEE rating label / Fridge sticker"),
                        SeedAnswerSpec("Cardboard box kept in the loft forever", 5, "Packaging box / Storage attic")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a household sound everyone recognizes instantly.",
                    answers = listOf(
                        SeedAnswerSpec("Pressure cooker whistle", 36, "Seeti / Dal cooking / Cooker"),
                        SeedAnswerSpec("Mixer grinder running at 7 AM", 22, "Mixie / Chutney grinding / Blender"),
                        SeedAnswerSpec("Ceiling fan clicking on full speed", 16, "Pankha / Fan hum / Regulator"),
                        SeedAnswerSpec("Morning milkman or newspaper bell", 12, "Doorbell / Gate bell / Delivery"),
                        SeedAnswerSpec("Tadka sizzling in hot oil", 8, "Tempering / Frying / Curry leaves"),
                        SeedAnswerSpec("Inverter beep during a power cut", 6, "UPS alarm / Light gone / Generator")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What do grandparents insist on giving you before you leave their house?",
                    answers = listOf(
                        SeedAnswerSpec("Secret cash note folded in your hand", 38, "Shagun / Pocket money / 500 note"),
                        SeedAnswerSpec("Homemade pickles or laddoos", 24, "Achaar / Sweets / Dabba / Snacks"),
                        SeedAnswerSpec("Extra tiffin box of fresh food", 16, "Packed meal / Paratha / Sabzi"),
                        SeedAnswerSpec("Blessings and 'Call once you reach'", 11, "Aashirwad / Reach safely text"),
                        SeedAnswerSpec("Fresh fruits from the market", 6, "Mangoes / Bananas / Dry fruits"),
                        SeedAnswerSpec("Warm shawl or extra sweater", 5, "Jacket / Clothes / Blanket")
                    )
                ),
                // English Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "What iconic blue-capped tin of petroleum jelly or herbal balm is found in almost every Indian bedside drawer?",
                    directAnswer = "Vicks VapoRub / Vaseline / Zandu Balm / Tiger Balm"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 things Indian parents immediately check when you return home from a trip:",
                    answers = listOf(
                        SeedAnswerSpec("Have you eaten properly or lost weight?", 100, "Thin / Food / Health check"),
                        SeedAnswerSpec("Did you bring back all your tiffin boxes and chargers?", 80, "Belongings / Dabba / Luggage"),
                        SeedAnswerSpec("How much did everything cost?", 65, "Budget / Expenses / Ticket price"),
                        SeedAnswerSpec("Did you take photos with everyone?", 50, "Pictures / Memories / Gallery"),
                        SeedAnswerSpec("Put your dirty clothes straight in the wash", 35, "Laundry / Unpack bag"),
                        SeedAnswerSpec("Did you bring sweets for the neighbours?", 20, "Souvenirs / Mithai / Gifts")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 reasons an Indian family group chat blows up on WhatsApp:",
                    answers = listOf(
                        SeedAnswerSpec("Good Morning flower forwards", 100, "Rose images / Suprabhat / Quotes"),
                        SeedAnswerSpec("Festival wishes and countdowns", 80, "Diwali / Holi / Eid / New Year"),
                        SeedAnswerSpec("Wedding or vacation photo dumps", 65, "Shaadi pictures / Trip albums"),
                        SeedAnswerSpec("Health tips and home remedies", 50, "Doctor forwards / Ayurveda tips"),
                        SeedAnswerSpec("Birthday reminders at midnight", 35, "Happy Birthday / Cake gifs"),
                        SeedAnswerSpec("Cricket match score debates", 20, "IPL / India match / Commentary")
                    )
                )
            )
        ),

        // GROUP 2: Chai, Khaana & Street Food (18 questions: 9 Hinglish, 9 English)
        SeedGroupSpec(
            name = "Chai, Khaana & Street Food",
            description = "Pani puri, monsoon snacks, biryani debates, and iconic Indian kitchen staples.",
            iconKey = "restaurant",
            questions = listOf(
                // Hinglish Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Baarish ke mausam mein chai ke saath sabse best kya lagta hai?",
                    answers = listOf(
                        SeedAnswerSpec("Garama-garam Pakode / Bhajiya", 38, "Kanda bhaji / Aloo pakora / Fritters"),
                        SeedAnswerSpec("Samosa aur Hari Chutney", 24, "Punjabi samosa / Chole samosa"),
                        SeedAnswerSpec("Roasted Bhutta (Corn)", 15, "Nimbu masala corn / Makai"),
                        SeedAnswerSpec("Masala Maggi", 11, "Noodles / Pahadon wali Maggi"),
                        SeedAnswerSpec("Vada Pav / Bread Pakoda", 7, "Mumbai vada pav / Bun maska"),
                        SeedAnswerSpec("Parle-G ya Rusk biscuit", 5, "Dip biscuit / Toast / Khari")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Pani Puri khaane ke baad bhaiya se kya maanga jata hai?",
                    answers = listOf(
                        SeedAnswerSpec("Sukhi Papdi / Sukha Puri", 43, "Free sukha / Crisp puri / Last piece"),
                        SeedAnswerSpec("Extra Teekha Paani", 22, "Spicy water / Pudina paani / Glass"),
                        SeedAnswerSpec("Meetha Paani / Saunth", 14, "Sweet chutney / Imli / Tamarind"),
                        SeedAnswerSpec("Thoda aur Masala / Aloo", 10, "Chana / Boondi / Pyaaz"),
                        SeedAnswerSpec("Dahi Puri ka ek piece", 6, "Sev puri / Curd puri"),
                        SeedAnswerSpec("Tissue paper ya paani", 5, "Napkin / Drinking water")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Adrak wali chai mein sabse zaroori cheez kya hoti hai?",
                    answers = listOf(
                        SeedAnswerSpec("Koota hua Adrak (Ginger)", 34, "Crushed ginger / Fresh adrak"),
                        SeedAnswerSpec("Elaichi (Cardamom)", 23, "Hari elaichi / Masala"),
                        SeedAnswerSpec("Kadak Chai Patti", 18, "Assam tea / Strong leaves"),
                        SeedAnswerSpec("Full Cream Doodh", 12, "Thick milk / Malai"),
                        SeedAnswerSpec("Sahi meetha / Cheeni", 8, "Sugar / Gur / Jaggery"),
                        SeedAnswerSpec("Tulsi ya Kali Mirch", 5, "Herbs / Black pepper / Laung")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: School ya office tiffin kholte hi sabse khushi kis dish ko dekhkar hoti hai?",
                    answers = listOf(
                        SeedAnswerSpec("Aloo Paratha aur Achaar", 35, "Stuffed paratha / Butter / Curd"),
                        SeedAnswerSpec("Rajma Chawal ya Chole", 23, "Kidney beans / Punjabi lunch"),
                        SeedAnswerSpec("Paneer ki Sabzi", 17, "Shahi paneer / Paneer bhurji / Matar paneer"),
                        SeedAnswerSpec("Poori aur Aloo Bhaji", 12, "Halwa poori / Jeera aloo"),
                        SeedAnswerSpec("Pav Bhaji / Sandwich", 8, "Cheese toast / Grilled sandwich"),
                        SeedAnswerSpec("Biryani ya Pulao", 5, "Veg pulao / Fried rice / Tehri")
                    )
                ),
                // Hinglish Direct Q&A (3)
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
                    directAnswer = "Biryani mein Elaichi (cardamom) ya Aloo hona chahiye ya nahi — aur Veg Biryani vs Pulao"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Indore ka sabse famous subah ka nashta combo kya hai?",
                    directAnswer = "Indori Poha aur Jalebi (with Ratlami Sev)"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "India ke Top-3 late-night craving foods rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Masala Maggi", 100, "2-minute noodles / Cheese Maggi"),
                        SeedAnswerSpec("Biryani", 80, "Hyderabadi / Lucknowi / Dum Biryani"),
                        SeedAnswerSpec("Momos with Red Chutney", 65, "Steamed / Tandoori / Fried momos"),
                        SeedAnswerSpec("Paratha with Butter & Pickle", 50, "Dhaba paratha / Makhan"),
                        SeedAnswerSpec("Cold Coffee / Ice Cream", 35, "Dessert / Brownie / Shake"),
                        SeedAnswerSpec("Bun Maska & Cutting Chai", 20, "Irani cafe / Tapri chai")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Dhaba highway stop par sabse zyada order ki jaane wali Top-3 dishes rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Dal Tadka / Dal Makhani", 100, "Yellow dal / Black dal / Tadka"),
                        SeedAnswerSpec("Aloo Paratha with White Butter", 80, "Tandoori paratha / Makhan"),
                        SeedAnswerSpec("Tandoori Chai in Kulhad", 65, "Clay cup tea / Masala chai"),
                        SeedAnswerSpec("Paneer Butter Masala & Naan", 50, "Kadhai paneer / Garlic naan"),
                        SeedAnswerSpec("Chole Bhature", 35, "Amritsari kulcha / Chana"),
                        SeedAnswerSpec("Sweet Lassi in tall glass", 20, "Patiala lassi / Malai lassi")
                    )
                ),
                // English Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name the most iconic street food across India.",
                    answers = listOf(
                        SeedAnswerSpec("Pani Puri / Golgappa", 35, "Puchka / Gupchup / Batasha"),
                        SeedAnswerSpec("Samosa", 22, "Aloo samosa / Chaat samosa"),
                        SeedAnswerSpec("Vada Pav", 16, "Mumbai burger / Batata vada"),
                        SeedAnswerSpec("Chole Bhature", 12, "Chana bhatura / Delhi classic"),
                        SeedAnswerSpec("Steamed or Fried Momos", 9, "Dumplings / Tandoori momos"),
                        SeedAnswerSpec("Aloo Tikki Chaat", 6, "Dahi bhalla / Papdi chaat")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is your go-to comfort meal after a tiring day?",
                    answers = listOf(
                        SeedAnswerSpec("Dal Chawal with Ghee & Pickle", 36, "Lentils and rice / Achaar / Papad"),
                        SeedAnswerSpec("Moong Dal Khichdi", 21, "Ghee khichdi / Curd / Kadhi"),
                        SeedAnswerSpec("Rajma Chawal", 17, "Red kidney beans and rice"),
                        SeedAnswerSpec("Curd Rice / Dahi Chawal", 12, "Thayir sadam / Tadka curd rice"),
                        SeedAnswerSpec("Masala Maggi", 8, "Instant noodles / Soupy Maggi"),
                        SeedAnswerSpec("Hot Roti & Aloo Sabzi", 6, "Phulka / Jeera aloo / Home meal")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a sweet served at almost every Indian celebration.",
                    answers = listOf(
                        SeedAnswerSpec("Gulab Jamun", 32, "Hot jamun / Kala jamun / Rabri"),
                        SeedAnswerSpec("Kaju Katli", 24, "Cashew barfi / Silver foil sweet"),
                        SeedAnswerSpec("Jalebi", 17, "Crisp jalebi / Rabdi jalebi"),
                        SeedAnswerSpec("Motichoor Ladoo", 13, "Boondi ladoo / Besan ladoo"),
                        SeedAnswerSpec("Rasmalai", 8, "Rasgulla / Bengali sweet"),
                        SeedAnswerSpec("Gajar ka Halwa", 6, "Carrot halwa / Moong dal halwa")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a drink Indians love ordering in peak summer heat.",
                    answers = listOf(
                        SeedAnswerSpec("Nimbu Paani / Shikanji", 34, "Lemonade / Masala soda / Lime juice"),
                        SeedAnswerSpec("Sugarcane Juice (Ganne ka Ras)", 23, "Fresh cane juice / Ginger mint"),
                        SeedAnswerSpec("Mango Shake / Aamras", 17, "Alphonso shake / Mango lassi"),
                        SeedAnswerSpec("Sweet or Salted Lassi / Chaas", 12, "Buttermilk / Mattha / Curd drink"),
                        SeedAnswerSpec("Tender Coconut Water", 9, "Nariyal paani / Green coconut"),
                        SeedAnswerSpec("Rooh Afza / Aam Panna", 5, "Rose sharbat / Raw mango drink")
                    )
                ),
                // English Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which famous Goan dessert is traditionally baked in thin layers using coconut milk, jaggery, and eggs?",
                    directAnswer = "Bebinca"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 Indian breakfast dishes ordered at restaurants:",
                    answers = listOf(
                        SeedAnswerSpec("Masala Dosa with Sambar & Chutney", 100, "Rava dosa / Paper dosa / South Indian"),
                        SeedAnswerSpec("Chole Bhature", 80, "Punjabi breakfast / Chana"),
                        SeedAnswerSpec("Poha & Jalebi", 65, "Kanda poha / Indori poha"),
                        SeedAnswerSpec("Idli Vada Combo", 50, "Medu vada / Steamed idli"),
                        SeedAnswerSpec("Stuffed Aloo Paratha", 35, "Paneer paratha / Gobhi paratha"),
                        SeedAnswerSpec("Poori Bhaji", 20, "Bedmi poori / Halwa poori")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 accompaniments that make an Indian thali feel complete:",
                    answers = listOf(
                        SeedAnswerSpec("Roasted Papad", 100, "Masala papad / Fryums / Crisp"),
                        SeedAnswerSpec("Mango Pickle (Achaar)", 80, "Lime pickle / Mixed achaar"),
                        SeedAnswerSpec("Mint-Coriander Chutney", 65, "Green chutney / Hari chutney"),
                        SeedAnswerSpec("Boondi Raita", 50, "Cucumber raita / Dahi / Curd"),
                        SeedAnswerSpec("Sliced Onion with Lemon", 35, "Laccha pyaaz / Green chilli / Salad"),
                        SeedAnswerSpec("Sweet Chaas / Buttermilk", 20, "Masala chaas / Lassi")
                    )
                )
            )
        )
    )
}
