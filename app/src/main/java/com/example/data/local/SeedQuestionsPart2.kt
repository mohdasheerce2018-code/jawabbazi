package com.example.data.local

object SeedQuestionsPart2 {
    val groups: List<SeedGroupSpec> = listOf(
        // GROUP 3: Bollywood, OTT & Memes (18 questions: 9 Hinglish, 9 English)
        SeedGroupSpec(
            name = "Bollywood, OTT & Memes",
            description = "Iconic dialogues, evergreen songs, binge-worthy Indian OTT shows, and pop culture.",
            iconKey = "movie",
            questions = listOf(
                // Hinglish Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Bollywood ka sabse famous dialogue jise har koi repeat karta hai?",
                    answers = listOf(
                        SeedAnswerSpec("Kitne aadmi the? (Sholay)", 30, "Gabbar / Sholay / Basanti"),
                        SeedAnswerSpec("Bade bade deshon mein... (DDLJ)", 23, "Senorita / SRK / Raj"),
                        SeedAnswerSpec("Mogambo khush hua (Mr. India)", 18, "Amrish Puri / Villain"),
                        SeedAnswerSpec("Picture abhi baaki hai mere dost", 13, "Om Shanti Om / SRK"),
                        SeedAnswerSpec("Pushpa, I hate tears / Jhukega nahi", 10, "Rajesh Khanna / Allu Arjun"),
                        SeedAnswerSpec("Utha le re baba (Hera Pheri)", 6, "Babu Bhaiya / Paresh Rawal")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Road trip par play hone wala sabse pehla Bollywood gaana?",
                    answers = listOf(
                        SeedAnswerSpec("Dil Chahta Hai", 32, "Goa trip / Aamir Saif Akshaye"),
                        SeedAnswerSpec("Ilahi / Kabira (YJHD)", 23, "Yeh Jawaani Hai Deewani / Ranbir"),
                        SeedAnswerSpec("Khwabon Ke Parindey / Senorita (ZNMD)", 18, "Zindagi Na Milegi Dobara / Spain"),
                        SeedAnswerSpec("Chaiyya Chaiyya", 12, "Dil Se / Train song / AR Rahman"),
                        SeedAnswerSpec("Safarnama (Tamasha)", 9, "Lucky Ali / Imtiaz Ali"),
                        SeedAnswerSpec("Patakha Guddi / Hairat", 6, "Highway / Anjaana Anjaani")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Sabse zyada rewatch ki jaane wali Bollywood comedy film?",
                    answers = listOf(
                        SeedAnswerSpec("Hera Pheri / Phir Hera Pheri", 36, "Raju Shyam Baburao / Akshay"),
                        SeedAnswerSpec("3 Idiots", 22, "Rancho / Chatur / Aamir Khan"),
                        SeedAnswerSpec("Andaz Apna Apna", 15, "Amar Prem / Crime Master Gogo"),
                        SeedAnswerSpec("Dhamaal", 12, "10 crore / W / Goa"),
                        SeedAnswerSpec("Welcome", 9, "Majnu Bhai / Uday Shetty / Nana"),
                        SeedAnswerSpec("Golmaal / Chup Chup Ke", 6, "Rohit Shetty / Rajpal Yadav")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: 90s aur 2000s ka kaunsa TV serial poora parivaar saath dekhta tha?",
                    answers = listOf(
                        SeedAnswerSpec("Taarak Mehta Ka Ooltah Chashmah", 35, "Jethalal / Gokuldham / TMKOC"),
                        SeedAnswerSpec("Shaktimaan", 21, "Gangadhar / Mukesh Khanna / Superhero"),
                        SeedAnswerSpec("CID", 17, "ACP Pradyuman / Daya darwaza tod do"),
                        SeedAnswerSpec("Sarabhai vs Sarabhai", 12, "Maya / Monisha / Indravadan"),
                        SeedAnswerSpec("Kaun Banega Crorepati (KBC)", 9, "Amitabh Bachchan / Lock kiya jaye"),
                        SeedAnswerSpec("Khichdi / Office Office", 6, "Hansa / Praful / Mussaddi Lal")
                    )
                ),
                // Hinglish Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Welcome film mein Majnu Bhai ki famous painting mein ghode ke upar kya bana hua tha?",
                    directAnswer = "Ek gadha (donkey standing on a horse)"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "India ki Top-3 most-watched Hindi OTT web series rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Mirzapur", 100, "Kaleen Bhaiya / Guddu Pandit"),
                        SeedAnswerSpec("Panchayat", 80, "Sachiv ji / Pradhan ji / Phulera"),
                        SeedAnswerSpec("The Family Man", 65, "Srikant Tiwari / Manoj Bajpayee"),
                        SeedAnswerSpec("Scam 1992", 50, "Harshad Mehta / Pratik Gandhi"),
                        SeedAnswerSpec("Sacred Games", 35, "Gaitonde / Sartaj Singh"),
                        SeedAnswerSpec("Kota Factory", 20, "Jeetu Bhaiya / Vaibhav")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Bollywood shaadi movies ke Top-3 classic cliches rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Dulha-Dulhan ka grand sangeet dance", 100, "Choreographed family dance"),
                        SeedAnswerSpec("Hero ka aakhiri minute par mandap mein entry", 80, "Stop the wedding / Climax run"),
                        SeedAnswerSpec("Naraz fufaji ya strict father ka maan jaana", 65, "Ja Simran ja / Emotional hug"),
                        SeedAnswerSpec("Slow-motion dupatte ka hawa mein udna", 50, "Wind machine / Romantic gaze"),
                        SeedAnswerSpec("Foreign location mein song montage", 35, "Switzerland / Snow / Saree"),
                        SeedAnswerSpec("Baraat mein poora mohalla naachna", 20, "Dhol / Flash mob")
                    )
                ),
                // English Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a Bollywood villain everyone secretly loves quoting.",
                    answers = listOf(
                        SeedAnswerSpec("Gabbar Singh", 33, "Sholay / Amjad Khan"),
                        SeedAnswerSpec("Mogambo", 24, "Mr. India / Amrish Puri"),
                        SeedAnswerSpec("Crime Master Gogo", 18, "Shakti Kapoor / Andaz Apna Apna"),
                        SeedAnswerSpec("Shakaal / Shakuni", 11, "Shaan / Bald villain"),
                        SeedAnswerSpec("Kancha Cheena", 8, "Agneepath / Danny / Sanjay Dutt"),
                        SeedAnswerSpec("Virus (Dr. Viru Sahastrabuddhe)", 6, "Boman Irani / 3 Idiots")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a movie scene that instantly reminds you of college days.",
                    answers = listOf(
                        SeedAnswerSpec("3 Idiots hostel & exam scenes", 36, "All Izz Well / Rancho / Exam paper"),
                        SeedAnswerSpec("Chhichhore hostel championship", 22, "H4 / Losers / Sushant"),
                        SeedAnswerSpec("Yeh Jawaani Hai Deewani Manali trek", 16, "Bunny Naina / Snow / Friends trip"),
                        SeedAnswerSpec("Rang De Basanti campus song", 11, "Masti Ki Paathshala / Delhi Univ"),
                        SeedAnswerSpec("Jaane Tu Ya Jaane Na airport run", 9, "Rats / Meow / Pappu Can't Dance"),
                        SeedAnswerSpec("Munna Bhai MBBS anatomy class", 6, "Jaadu Ki Jhappi / Dr. Asthana")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name an Indian playback singer who is on every playlist.",
                    answers = listOf(
                        SeedAnswerSpec("Arijit Singh", 34, "Tum Hi Ho / Kesariya / Channa Mereya"),
                        SeedAnswerSpec("Shreya Ghoshal", 22, "Teri Ore / Sun Raha Hai"),
                        SeedAnswerSpec("Kishore Kumar", 16, "Mere Sapno Ki Rani / Retro classic"),
                        SeedAnswerSpec("Sonu Nigam", 12, "Kal Ho Naa Ho / Abhi Mujh Mein Kahin"),
                        SeedAnswerSpec("Lata Mangeshkar", 10, "Lag Ja Gale / Nightingale of India"),
                        SeedAnswerSpec("KK / Sunidhi Chauhan", 6, "Pal / Yaaron / Beedi")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name an Indian film composer whose music everyone knows by heart.",
                    answers = listOf(
                        SeedAnswerSpec("A. R. Rahman", 37, "Mozart of Madras / Oscar / Roja / Rockstar"),
                        SeedAnswerSpec("Pritam", 22, "YJHD / Barfi / Jab We Met"),
                        SeedAnswerSpec("R. D. Burman (Pancham Da)", 16, "Sholay / Retro beats / Kishore"),
                        SeedAnswerSpec("Shankar-Ehsaan-Loy", 11, "Dil Chahta Hai / Kal Ho Naa Ho"),
                        SeedAnswerSpec("Vishal-Shekhar", 8, "Om Shanti Om / Student of the Year"),
                        SeedAnswerSpec("Ilaiyaraaja / Amit Trivedi", 6, "Dev D / Queen / South classics")
                    )
                ),
                // English Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which legendary Indian filmmaker directed the Apu Trilogy (Pather Panchali) and received an Honorary Oscar?",
                    directAnswer = "Satyajit Ray"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 iconic Indian meme templates used in everyday chats:",
                    answers = listOf(
                        SeedAnswerSpec("Baburao Ganpatrao Apte (Hera Pheri)", 100, "Ye Baburao ka style hai / Mast plan"),
                        SeedAnswerSpec("Control Uday Control (Welcome)", 80, "Nana Patekar / Majnu"),
                        SeedAnswerSpec("Dekh Raha Hai Binod (Panchayat)", 65, "Banrakas / Bhushan"),
                        SeedAnswerSpec("Yeh Bik Gayi Hai Gormint", 50, "Aunty meme / Viral interview"),
                        SeedAnswerSpec("Risk Hai Toh Ishq Hai (Scam 1992)", 35, "Harshad Mehta / Stock market"),
                        SeedAnswerSpec("Aaiyen? Baingan", 20, "Viral kid / School subject")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 genres Indian audiences binge most on weekends:",
                    answers = listOf(
                        SeedAnswerSpec("Crime Thriller & Suspense", 100, "Murder mystery / Detective / Police"),
                        SeedAnswerSpec("Lighthearted Family Comedy", 80, "Sitcom / Slice of life / Feel-good"),
                        SeedAnswerSpec("Romantic Drama", 65, "Love story / Rom-com"),
                        SeedAnswerSpec("True-Story Biopics", 50, "Sports biopic / Historical"),
                        SeedAnswerSpec("Action Blockbusters", 35, "Mass action / Spy universe"),
                        SeedAnswerSpec("Stand-Up Comedy Specials", 20, "Live comedy / Comics")
                    )
                )
            )
        ),

        // GROUP 4: Cricket & Indian Sports (18 questions: 9 Hinglish, 9 English)
        SeedGroupSpec(
            name = "Cricket & Indian Sports",
            description = "IPL rivalries, World Cup memories, gully cricket laws, and Indian sporting legends.",
            iconKey = "sports_cricket",
            questions = listOf(
                // Hinglish Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Gully cricket ka sabse famous unwritten rule kya hai?",
                    answers = listOf(
                        SeedAnswerSpec("One tip, one hand out", 34, "One bounce catch / Ek tip ek haath"),
                        SeedAnswerSpec("Jiska bat, uski pehli batting", 25, "Bat owner bats first / Opening"),
                        SeedAnswerSpec("Deewar ya window pe laga toh out", 16, "Direct six out / Neighbour house"),
                        SeedAnswerSpec("Pehli ball trial ball hoti hai", 12, "Try ball / Warmup delivery"),
                        SeedAnswerSpec("Ball jahan gayi, maarne wala khud layega", 8, "Fetch the ball / Nali / Terrace"),
                        SeedAnswerSpec("Last man batting allowed hai", 5, "Single player finish / Runner")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: India vs Pakistan match ke time ghar mein kya scene hota hai?",
                    answers = listOf(
                        SeedAnswerSpec("Koi apni seat se nahi hilega (superstition)", 32, "Lucky chair / Don't move / Jinx"),
                        SeedAnswerSpec("TV ke saamne poora parivaar jam jata hai", 24, "Living room crowd / Family together"),
                        SeedAnswerSpec("Snacks aur pizza/samosa order hota hai", 17, "Chai pakode / Cold drink / Party"),
                        SeedAnswerSpec("Har ball pe expert commentary shuru", 13, "Coaching from sofa / Captaincy advice"),
                        SeedAnswerSpec("Close over mein TV mute ya band karna", 8, "Heart rate / Last over tension"),
                        SeedAnswerSpec("Jeetne ke baad patakhe ya dhol", 6, "Celebration / Crackers / Status upload")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: IPL ki sabse loyal fan army kis team ki maani jati hai?",
                    answers = listOf(
                        SeedAnswerSpec("Royal Challengers Bengaluru (RCB)", 34, "Ee Sala Cup Namde / Kohli / Chinnaswamy"),
                        SeedAnswerSpec("Chennai Super Kings (CSK)", 30, "Whistle Podu / Thala Dhoni / Yellow army"),
                        SeedAnswerSpec("Mumbai Indians (MI)", 18, "Rohit Sharma / Wankhede / 5 titles"),
                        SeedAnswerSpec("Kolkata Knight Riders (KKR)", 9, "Korbo Lorbo Jeetbo / SRK / Eden"),
                        SeedAnswerSpec("Sunrisers Hyderabad (SRH)", 5, "Orange Army / Hyderabad"),
                        SeedAnswerSpec("Rajasthan Royals (RR)", 4, "Halla Bol / Jaipur")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Cricket commentary mein sabse zyada sunne ko milne wala phrase?",
                    answers = listOf(
                        SeedAnswerSpec("What a shot / Tracer bullet!", 33, "Ravi Shastri / Clean hit / Boundary"),
                        SeedAnswerSpec("In the air... and taken!", 23, "Catch / High up / Out"),
                        SeedAnswerSpec("Dhoni finishes off in style!", 18, "World Cup 2011 / Magnificent strike"),
                        SeedAnswerSpec("That's huge — into the crowd!", 12, "Maximum / Sixer / Out of the park"),
                        SeedAnswerSpec("Edged and gone!", 8, "Nick / Slip catch / Wicketkeeper"),
                        SeedAnswerSpec("Run-out appeal — going upstairs", 6, "Third umpire / Direct hit / DRS")
                    )
                ),
                // Hinglish Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Test cricket mein India ke liye pehla triple century (309) kis batsman ne banaya tha?",
                    directAnswer = "Virender Sehwag (Multan, 2004)"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Indian cricket ke Top-3 unforgettable World Cup moments rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Dhoni ka 2011 World Cup winning six at Wankhede", 100, "2011 final / Mumbai"),
                        SeedAnswerSpec("Kapil Dev ki 1983 Lord's balcony trophy lift", 80, "1983 Prudential Cup / First title"),
                        SeedAnswerSpec("Suryakumar Yadav ka 2024 T20 World Cup boundary catch", 65, "Barbados / David Miller catch"),
                        SeedAnswerSpec("Sreesanth ka 2007 T20 final catch off Misbah", 50, "Johannesburg / Joginder Sharma"),
                        SeedAnswerSpec("Sachin ka 2003 World Cup Centurion upper-cut", 35, "Shoaib Akhtar six / 98 runs"),
                        SeedAnswerSpec("Virat Kohli ka 2022 MCG 82* against Pakistan", 20, "Haris Rauf straight six / Melbourne")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Cricket ke alawa India mein sabse zyada pasand kiye jaane wale Top-3 sports rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Kabaddi (Pro Kabaddi League)", 100, "PKL / Raid / Pardeep Narwal"),
                        SeedAnswerSpec("Badminton", 80, "PV Sindhu / Lakshya Sen / Shuttle"),
                        SeedAnswerSpec("Football", 65, "ISL / Sunil Chhetri / Soccer"),
                        SeedAnswerSpec("Hockey", 50, "Olympic bronze / Dhyan Chand"),
                        SeedAnswerSpec("Chess", 35, "Viswanathan Anand / Gukesh / Praggnanandhaa"),
                        SeedAnswerSpec("Wrestling / Javelin Athletics", 20, "Neeraj Chopra / Kushti")
                    )
                ),
                // English Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a nickname of a famous Indian cricketer.",
                    answers = listOf(
                        SeedAnswerSpec("Captain Cool / Mahi (MS Dhoni)", 31, "Thala / MSD / Finisher"),
                        SeedAnswerSpec("King Kohli / Cheeku (Virat Kohli)", 24, "Run Machine / Chase Master"),
                        SeedAnswerSpec("Master Blaster (Sachin Tendulkar)", 19, "Little Master / God of Cricket"),
                        SeedAnswerSpec("Hitman (Rohit Sharma)", 12, "Ro / Pull shot"),
                        SeedAnswerSpec("The Wall (Rahul Dravid)", 8, "Jammy / Mr. Dependable"),
                        SeedAnswerSpec("Dada (Sourav Ganguly)", 6, "Prince of Kolkata / Boom Boom Bumrah")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What stops a gully cricket match immediately?",
                    answers = listOf(
                        SeedAnswerSpec("Ball breaks a neighbour's glass window", 34, "Broken glass / Run away"),
                        SeedAnswerSpec("Angry uncle confiscates the ball", 24, "Aunty / Society guard / No ball"),
                        SeedAnswerSpec("Ball falls into a drain or locked terrace", 17, "Nali / Gutter / Bush / Lost ball"),
                        SeedAnswerSpec("Sunset / too dark to see the ball", 12, "Evening / Mummy calling home"),
                        SeedAnswerSpec("Argument over an LBW or run-out", 8, "Fight / Umpire bias / Bat owner leaves"),
                        SeedAnswerSpec("Car parked right in the middle of the pitch", 5, "Traffic / Scooter passing")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name an Indian Olympic medallist outside cricket.",
                    answers = listOf(
                        SeedAnswerSpec("Neeraj Chopra (Javelin)", 35, "Tokyo Gold / Paris Silver / Athletics"),
                        SeedAnswerSpec("P. V. Sindhu (Badminton)", 24, "Two-time medallist / Shuttle"),
                        SeedAnswerSpec("Mary Kom (Boxing)", 15, "Magnificent Mary / London 2012"),
                        SeedAnswerSpec("Abhinav Bindra (Shooting)", 11, "Beijing 2008 Gold / Rifle"),
                        SeedAnswerSpec("Manu Bhaker (Shooting)", 9, "Paris 2024 Double Bronze / Pistol"),
                        SeedAnswerSpec("Mirabai Chanu (Weightlifting)", 6, "Tokyo Silver / Sushil / Saina")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a classic indoor board or tabletop game played in Indian homes.",
                    answers = listOf(
                        SeedAnswerSpec("Carrom Board", 35, "Striker / Queen / Boric powder"),
                        SeedAnswerSpec("Ludo", 25, "Dice / Four colours / Snakes and Ladders"),
                        SeedAnswerSpec("Chess", 16, "Shatranj / Checkmate"),
                        SeedAnswerSpec("Playing Cards (Rummy / Teen Patti)", 11, "Bluff / Mendikot / Uno"),
                        SeedAnswerSpec("Business / Monopoly", 8, "Trade / Property / Dice"),
                        SeedAnswerSpec("Antakshari / Housie (Tambola)", 5, "Bingo / Word games")
                    )
                ),
                // English Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "Which Indian hockey legend is known as 'The Wizard' and has India's National Sports Day celebrated on his birthday (29 August)?",
                    directAnswer = "Major Dhyan Chand"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 things fans shout at an Indian cricket stadium:",
                    answers = listOf(
                        SeedAnswerSpec("India! India! (with claps)", 100, "Three claps / Bharat Mata"),
                        SeedAnswerSpec("Sachin! Sachin! / Kohli! Kohli!", 80, "Dhoni! Dhoni! / Player chant"),
                        SeedAnswerSpec("Jeetega Bhai Jeetega, India Jeetega", 65, "Victory chant"),
                        SeedAnswerSpec("RCB! RCB! / Whistle Podu!", 50, "IPL franchise chant"),
                        SeedAnswerSpec("Sixer! Sixer!", 35, "Boundary cheer"),
                        SeedAnswerSpec("Howzat!", 20, "Wicket appeal")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 classic items needed for an impromptu street cricket match:",
                    answers = listOf(
                        SeedAnswerSpec("Rubber or Tennis Ball (Vicky / Cosco)", 100, "Stumper / Tape ball"),
                        SeedAnswerSpec("Wooden Bat (even taped handle)", 80, "Kashmir willow / Street bat"),
                        SeedAnswerSpec("Stack of bricks or plastic chair as wickets", 65, "Stumps / Wall chalk wickets"),
                        SeedAnswerSpec("Chalk to draw the crease line", 50, "Stone / Brick line"),
                        SeedAnswerSpec("Tree or parked bike as boundary marker", 35, "Electric pole / Gate"),
                        SeedAnswerSpec("Coin or bat-flip for the toss", 20, "Heads or tails / Flat or ridge")
                    )
                )
            )
        ),

        // GROUP 5: Dosti, College & Office (18 questions: 9 Hinglish, 9 English)
        SeedGroupSpec(
            name = "Dosti, College & Office",
            description = "Late-night plans, exam excuses, corporate jargon, and WhatsApp group chaos.",
            iconKey = "groups",
            questions = listOf(
                // Hinglish Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Doston ka Goa trip plan har baar kyun cancel ho jata hai?",
                    answers = listOf(
                        SeedAnswerSpec("Gharwale / Parents permission nahi dete", 33, "Papa mana kar dete hain / Ghar se permission"),
                        SeedAnswerSpec("Budget aur paise ki kami", 24, "Salary khatam / Expensive / Month end"),
                        SeedAnswerSpec("Office leave ya exam clash ho jana", 19, "Manager reject / Chhutti nahi mili"),
                        SeedAnswerSpec("Ek dost aakhiri minute par ditch kar deta hai", 12, "Cancel / Flake / Domino effect"),
                        SeedAnswerSpec("Sirf WhatsApp group banakar bhool jaana", 7, "No booking / Only talking"),
                        SeedAnswerSpec("Flight aur hotel mehnga ho jaana", 5, "Train waiting list / Tickets sold out")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Office mein Monday subah sabse common bahana ya line kya hoti hai?",
                    answers = listOf(
                        SeedAnswerSpec("Traffic bahut zyada tha", 31, "Jam / Cab late / Metro rush"),
                        SeedAnswerSpec("Wi-Fi / Internet down hai", 23, "Network issue / Router restart"),
                        SeedAnswerSpec("Chai/Coffee pi ke call join karta hoon", 17, "5 minute / Canteen / Pantry"),
                        SeedAnswerSpec("Tabiyat thodi down lag rahi hai (WFH)", 14, "Fever / Headache / Sick leave"),
                        SeedAnswerSpec("Weekend pata hi nahi chala kab khatam hua", 9, "Monday blues / Sleepy"),
                        SeedAnswerSpec("Laptop update ho raha hai", 6, "Windows update / Restarting / VPN issue")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: Exam se ek raat pehle college students kya karte hain?",
                    answers = listOf(
                        SeedAnswerSpec("YouTube par 2x speed mein one-shot lecture", 34, "Online video / Last minute playlist"),
                        SeedAnswerSpec("Chai ya coffee pikar all-nighter maarna", 22, "Maggi / Red Bull / Jagna"),
                        SeedAnswerSpec("Topper dost se important topics poochna", 18, "Notes / PDF / Passing marks"),
                        SeedAnswerSpec("Pichle 5 saal ke question papers ratna", 13, "PYQs / Past papers / Imp questions"),
                        SeedAnswerSpec("Syllabus dekhkar panic karna", 8, "Kitna bacha hai / Stress"),
                        SeedAnswerSpec("Agle semester se roz padhne ki kasam khaana", 5, "Promise / Next sem topper")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.HINGLISH,
                    promptText = "100 Indians se poocha: College canteen mein sabse zyada kya order hota hai?",
                    answers = listOf(
                        SeedAnswerSpec("Samosa aur Cutting Chai", 35, "Chai samosa / Bread pakora"),
                        SeedAnswerSpec("Masala Maggi", 24, "Cheese Maggi / Egg Maggi"),
                        SeedAnswerSpec("Cold Coffee / Cold Drink", 16, "Coke / Thums Up / Iced tea"),
                        SeedAnswerSpec("Chole Bhature / Rajma Chawal", 11, "Lunch plate / Thali"),
                        SeedAnswerSpec("Veg Puff / Patty / Sandwich", 8, "Aloo patty / Grilled toast"),
                        SeedAnswerSpec("Chowmein / Fried Rice", 6, "Chilli potato / Momos / Noodles")
                    )
                ),
                // Hinglish Direct Q&A (3)
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Jab koi dost bole 'Bas 5 minute mein pahunch raha hoon', toh Indian Standard Time mein uska asli matlab kya hota hai?",
                    directAnswer = "Abhi ghar se nikla bhi nahi hai — kam se kam 30 se 45 minute lagenge"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "College mein bina lecture attend kiye dost ki attendance lagwane ko kya kehte hain?",
                    directAnswer = "Proxy lagwana"
                ),
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.HINGLISH,
                    promptText = "Exam hall mein jab dost peeche se pen ya answer poochne ke liye halka sa awaaz lagata hai, us famous whisper sound ko kya kehte hain?",
                    directAnswer = "'Oye!' ya 'Psst!' (ya 'Bhai question 3 ka B batana')"
                ),
                // Hinglish Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Corporate office ki Top-3 most overused English lines rank karo:",
                    answers = listOf(
                        SeedAnswerSpec("Let's circle back / connect offline", 100, "Touch base / Follow up"),
                        SeedAnswerSpec("PFA / Gentle reminder", 80, "Please find attached / Follow-up mail"),
                        SeedAnswerSpec("Am I audible? Can you see my screen?", 65, "Zoom / Teams / Video call"),
                        SeedAnswerSpec("As per my last email", 50, "Polite anger / Mail thread"),
                        SeedAnswerSpec("Let's take a quick 5-minute sync", 35, "Huddle / Standup call"),
                        SeedAnswerSpec("We are like a family here", 20, "HR speech / Overtime")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.HINGLISH,
                    promptText = "Doston ke saath bill split karte waqt Top-3 characters kaun hote hain?",
                    answers = listOf(
                        SeedAnswerSpec("Splitwise pe 2 rupaye bhi add karne wala", 100, "Exact calculator / Accountant friend"),
                        SeedAnswerSpec("Washroom jaane ka bahana karne wala", 80, "Disappears when bill comes"),
                        SeedAnswerSpec("Main toh sirf paani aur starter khaya tha bolne wala", 65, "Veg-only split / Itemized bill"),
                        SeedAnswerSpec("Aaj main pay karta hoon, baad mein UPI kar dena wala", 50, "Credit card points / Rich friend"),
                        SeedAnswerSpec("Network nahi aa raha, UPI fail ho gaya wala", 35, "Server down / Bank error"),
                        SeedAnswerSpec("Discount coupon dhoondhne wala", 20, "Zomato Gold / Dineout / Cashback")
                    )
                ),
                // English Survey (4)
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is the first thing people check on payday?",
                    answers = listOf(
                        SeedAnswerSpec("Bank SMS / Salary credited notification", 34, "Balance check / Account alert"),
                        SeedAnswerSpec("Rent and EMI deductions", 23, "Home loan / Bills / Auto-debit"),
                        SeedAnswerSpec("Online shopping cart or wishlist", 17, "Amazon / Myntra / Sneakers"),
                        SeedAnswerSpec("Friends demanding a dinner treat", 12, "Party / Team lunch"),
                        SeedAnswerSpec("Credit card bill due", 8, "Statement / Repayment"),
                        SeedAnswerSpec("SIP or savings transfer", 6, "Mutual fund / Investment")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name something guaranteed to happen on a video work call.",
                    answers = listOf(
                        SeedAnswerSpec("Someone speaks while on mute", 35, "You are on mute / Mic off"),
                        SeedAnswerSpec("Pressure cooker or street vendor noise", 22, "Background sound / Sabziwala / Horn"),
                        SeedAnswerSpec("Frozen video with 'You are breaking up'", 17, "Lag / Bad Wi-Fi / Voice cracking"),
                        SeedAnswerSpec("Meeting that could have been an email", 12, "Long call / Dragging past time"),
                        SeedAnswerSpec("Camera accidentally turns on", 8, "Pyjamas / Messy room"),
                        SeedAnswerSpec("Pet or family member walks behind", 6, "Mom brings tea / Kid waves")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: What is a classic college hostel survival essential?",
                    answers = listOf(
                        SeedAnswerSpec("Electric kettle (for Maggi & tea)", 34, "Water boiler / Illegal kettle"),
                        SeedAnswerSpec("Extension board / multi-plug", 22, "Spike guard / Charger strip"),
                        SeedAnswerSpec("Emergency biscuit & namkeen stash", 17, "Midnight snacks / Home dabba"),
                        SeedAnswerSpec("Shared Wi-Fi hotspot or LAN cable", 12, "Internet / Data pack"),
                        SeedAnswerSpec("Borrowed pen & notebook", 9, "Stationery / Photocopy notes"),
                        SeedAnswerSpec("Bucket and immersion heating rod", 6, "Hot water / Mug / Bath")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.SURVEY,
                    language = AppLanguage.ENGLISH,
                    promptText = "We asked 100 Indians: Name a skill everyone exaggerates on their first resume.",
                    answers = listOf(
                        SeedAnswerSpec("MS Excel / PowerPoint expert", 35, "Pivot tables / MS Office / VLOOKUP"),
                        SeedAnswerSpec("Works well under pressure / Multitasking", 23, "Fast learner / Deadline friendly"),
                        SeedAnswerSpec("Team player & leadership skills", 17, "Communication / Club captain"),
                        SeedAnswerSpec("Coding language learned in one weekend", 12, "Python / Java / HTML basics"),
                        SeedAnswerSpec("Hobbies like reading & chess", 8, "Travelling / Music / Listening"),
                        SeedAnswerSpec("Fluency in a third language", 5, "Basic French / German / Regional")
                    )
                ),
                // English Direct Q&A (3)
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
                SeedQuestionSpec(
                    type = QuestionType.DIRECT_QA,
                    language = AppLanguage.ENGLISH,
                    promptText = "In Indian corporate emails, what does 'Revert back' or 'Do the needful' usually mean?",
                    directAnswer = "Please reply / Please take the necessary action"
                ),
                // English Top-3 (2)
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 things colleagues discuss during an office tea break:",
                    answers = listOf(
                        SeedAnswerSpec("Upcoming long weekends and leave plans", 100, "Holidays / Vacation / Trips"),
                        SeedAnswerSpec("Boss, deadlines, and appraisals", 80, "Hike / Promotion / Office gossip"),
                        SeedAnswerSpec("What to order for lunch", 65, "Swiggy / Zomato / Cafeteria menu"),
                        SeedAnswerSpec("Latest cricket match or OTT show", 50, "IPL / Netflix / Weekend movie"),
                        SeedAnswerSpec("Commute traffic and rent prices", 35, "Metro / Landlord / Flatmates"),
                        SeedAnswerSpec("Switching jobs or startups", 20, "Interviews / LinkedIn / Notice period")
                    )
                ),
                SeedQuestionSpec(
                    type = QuestionType.TOP3,
                    language = AppLanguage.ENGLISH,
                    promptText = "Rank the Top-3 classic excuses for skipping a 9 AM college lecture:",
                    answers = listOf(
                        SeedAnswerSpec("Overslept / Alarm didn't ring", 100, "Late night study / Too sleepy"),
                        SeedAnswerSpec("Attendance is already above 75 percent", 80, "Safe buffer / Bunk margin"),
                        SeedAnswerSpec("Friend promised to mark proxy", 65, "Roll call / Attendance cover"),
                        SeedAnswerSpec("Stuck in traffic or rain", 50, "Bus missed / Metro delay"),
                        SeedAnswerSpec("Went to the canteen instead", 35, "Breakfast / Chai with friends"),
                        SeedAnswerSpec("Finishing another subject's assignment", 20, "Lab record / Submission")
                    )
                )
            )
        )
    )
}
