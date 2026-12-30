package com.example.data

import com.example.model.*

object MockDataProvider {

    val initialVideos: List<VideoItem> = listOf(
        // USER'S OWN UPLOADED SHORT
        VideoItem(
            id = "vid_my_upload_1",
            title = "زما ویډیو: د پېښور ماښام او قصه خواني چای | Sunset at Qissa Khwani",
            description = "Evening tea and heritage vibes in Peshawar! Sharing my daily KPK life on PakShorts. #Peshawar #PashtoLife #KPKVibes #MyVideo",
            category = VideoCategory.PASHTO,
            language = "Pashto",
            creator = Creator(
                id = "my_user_profile",
                username = "@pak_creator_2026",
                displayName = "Pakistani Creator",
                avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80",
                isVerified = true,
                location = "Peshawar, KPK",
                bio = "🇵🇰 Pashto & Urdu Video Creator | Sharing authentic KPK culture, Rubab melodies & village traditions.",
                followersCount = 1420
            ),
            soundTitle = "Qissa Khwani Evening Ambience",
            soundArtist = "Original Sound - Pakistani Creator",
            likesCount = 894,
            commentsCount = 68,
            sharesCount = 145,
            viewsCount = 5400,
            durationSeconds = 42,
            tags = listOf("#Peshawar", "#PashtoShorts", "#MyUpload"),
            isLiked = true,
            gradientStartHex = 0xFF00695C,
            gradientEndHex = 0xFF00251A,
            badgeLabel = "زما ویډیو • MY UPLOAD"
        ),

        // PASHTO VIDEOS
        VideoItem(
            id = "vid_pashto_1",
            title = "د رباب او منګي خوږه نغمه | Karan Khan Style Rubab Session",
            description = "پېښور کې د ماښام محفل! د پښتو کلاسیک ټپې او رباب خوږه نغمه چې زړه اراموي. #PashtoShorts #KPK #RababMelody #PeshawarVibes",
            category = VideoCategory.PASHTO,
            language = "Pashto",
            creator = Creator(
                id = "c_pashto_1",
                username = "@rubab_khan_pk",
                displayName = "Khan Ustad (Rubab)",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150&auto=format&fit=crop&q=80",
                isVerified = true,
                location = "Peshawar, KPK",
                bio = "Traditional Pashto Rubab & Folk music preservation artist 🎵",
                followersCount = 84500
            ),
            soundTitle = "Rabab Mast Naghma - Ustad Homayoun",
            soundArtist = "Peshawar Heritage Folk",
            likesCount = 38400,
            commentsCount = 1420,
            sharesCount = 5900,
            viewsCount = 210000,
            durationSeconds = 54,
            tags = listOf("#PashtoShorts", "#Peshawar", "#Rabab", "#KPKTradition"),
            isLiked = false,
            comments = listOf(
                Comment("c1", "Farhan Afridi", "@farhanafridi", "", "ډېر زبردست استاد! زړه مو تازه کړو وروره ❤️", "2h ago", 124),
                Comment("c2", "Zubair Khattak", "@zkhattak", "", "SubhanAllah, pure KPK traditional music soul 🎶", "4h ago", 89),
                Comment("c3", "Rashid Minhas", "@rashid_lahore", "", "Much love from Lahore! Pashto music is magical.", "1d ago", 45)
            ),
            gradientStartHex = 0xFF004D40,
            gradientEndHex = 0xFF00241B,
            badgeLabel = "پښتو مست ټپې"
        ),
        VideoItem(
            id = "vid_pashto_2",
            title = "سوات کالام روایتي اتڼ | Traditional Swat Valley Attan",
            description = "د سوات په ښکلي دره کې د ځوانانو روایتي خټک اتڼ! زمونږ پښتون کلتور او مېړانه. #SwatAttan #PashtoCulture #Kalam #PakhtunVibes",
            category = VideoCategory.PASHTO,
            language = "Pashto",
            creator = Creator(
                id = "c_pashto_2",
                username = "@swat_youth_attan",
                displayName = "Swat Folk Troupe",
                avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150&auto=format&fit=crop&q=80",
                isVerified = true,
                location = "Swat, KPK",
                bio = "Living the proud Pashtun culture through traditional Attan dances.",
                followersCount = 112000
            ),
            soundTitle = "Dhol & Surnai - Attan Beats Live",
            soundArtist = "Swat Cultural Dholak",
            likesCount = 56200,
            commentsCount = 2300,
            sharesCount = 12400,
            viewsCount = 340000,
            durationSeconds = 60,
            tags = listOf("#Swat", "#Attan", "#PashtoShorts", "#KPK"),
            isLiked = false,
            comments = listOf(
                Comment("c4", "Gulalai Shinwari", "@gulalai_s", "", "د اتڼ ښکلا او د سوات دره! ژوندي اوسئ ځوانانو", "1h ago", 310),
                Comment("c5", "Bilal Ahmad", "@bilal_swati", "", "Proud of our heritage! Nobody can beat Pashto Attan energy.", "3h ago", 188)
            ),
            gradientStartHex = 0xFF1B5E20,
            gradientEndHex = 0xFF082E0D,
            badgeLabel = "روایتي اتڼ"
        ),
        VideoItem(
            id = "vid_pashto_3",
            title = "د رحمان بابا ښکلي کلام | Rehman Baba Poetry Recitation",
            description = "که زه بد یم نو بدبه یم له تانه څه... د خوشحال خان او رحمان بابا ژور فکر او پښتو شاعري. #RahmanBaba #PashtoShayari #SufiVibes",
            category = VideoCategory.PASHTO,
            language = "Pashto",
            creator = Creator(
                id = "c_pashto_3",
                username = "@pashto_adab",
                displayName = "د پښتو ادب ملګري",
                avatarUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150&auto=format&fit=crop&q=80",
                location = "Mardan, KPK",
                bio = "Classical & modern Pashto literary masterpieces recitations.",
                followersCount = 49000
            ),
            soundTitle = "Nai (Flute) Meditation for Poetry",
            soundArtist = "Sufi Strings Ensemble",
            likesCount = 29100,
            commentsCount = 980,
            sharesCount = 4200,
            viewsCount = 180000,
            durationSeconds = 48,
            tags = listOf("#PashtoPoetry", "#RehmanBaba", "#PashtoAdab"),
            gradientStartHex = 0xFF311B92,
            gradientEndHex = 0xFF140742,
            badgeLabel = "پښتو شاعري"
        ),

        // TALENT STAR VIDEOS
        VideoItem(
            id = "vid_talent_1",
            title = "Talent Star Week #14 Entry: Jawad's Soulful Pashto & Urdu Fusion Singing!",
            description = "Voting is live for Talent Star Weekly Competition! Vote for me if you love classical vocal acoustic cover. #TalentStarPK #SingingTalent #VoiceOfPakistan #WeeklyContest",
            category = VideoCategory.TALENT_STAR,
            language = "Urdu / Pashto",
            creator = Creator(
                id = "c_talent_1",
                username = "@jawad_vocalist",
                displayName = "Jawad Tariq",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80",
                isTalentStarWinner = true,
                location = "Islamabad, Pakistan",
                bio = "Nominated for Talent Star Week #14! Help me reach the finals 🎤",
                followersCount = 67000
            ),
            soundTitle = "Original Acoustic Voice - Jawad Live",
            soundArtist = "Talent Star Studio Auditions",
            likesCount = 45900,
            commentsCount = 3800,
            sharesCount = 8900,
            viewsCount = 290000,
            durationSeconds = 58,
            tags = listOf("#TalentStarPK", "#SingingContest", "#Audition", "#TalentHunt"),
            isTalentCompetitionEntry = true,
            talentCompetitionVotes = 12450,
            comments = listOf(
                Comment("c6", "Sara Malik", "@sara_islamabad", "", "Bro what a control on high notes!! Definitely voted ⭐️⭐️⭐️", "30m ago", 215),
                Comment("c7", "Hamza Abbasi", "@hamza_talent", "", "Winner material! Talent Star Week 14 trophy is yours brother.", "1h ago", 130)
            ),
            gradientStartHex = 0xFFE65100,
            gradientEndHex = 0xFF4E1D00,
            badgeLabel = "⭐ WEEKLY CONTENDER #1"
        ),
        VideoItem(
            id = "vid_talent_2",
            title = "Dancing Star Audition: Fusion Dholak & Hip-Hop Street Attan!",
            description = "Can we mix traditional Pakistani Punjabi Dhol with modern street dance? Weekly Talent Competition entry #TalentStar #StreetDancePK #AttanFusion",
            category = VideoCategory.TALENT_STAR,
            language = "Urdu",
            creator = Creator(
                id = "c_talent_2",
                username = "@dance_crew_lhr",
                displayName = "Lahore Street Dancers",
                avatarUrl = "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=150&auto=format&fit=crop&q=80",
                location = "Lahore, Punjab",
                bio = "Pushing Pakistani street dancing to international stages! Vote for us in Talent Star.",
                followersCount = 93000
            ),
            soundTitle = "Desi Bass & Dholak Beats 128BPM",
            soundArtist = "DJ Shahrukh Lahore",
            likesCount = 62100,
            commentsCount = 4120,
            sharesCount = 15300,
            viewsCount = 420000,
            durationSeconds = 50,
            tags = listOf("#TalentStarPK", "#DanceCompetition", "#DesiDance"),
            isTalentCompetitionEntry = true,
            talentCompetitionVotes = 9880,
            comments = listOf(
                Comment("c8", "Ali Raza", "@aliraza_pk", "", "The footwork at 0:25 was completely insane 🔥", "45m ago", 95)
            ),
            gradientStartHex = 0xFF880E4F,
            gradientEndHex = 0xFF38001F,
            badgeLabel = "⭐ AUDITION TOP 3"
        ),

        // VILLAGE LIFE SHORTS
        VideoItem(
            id = "vid_village_1",
            title = "صبح دی سویر تے دیسی مکھن | Morning in Chak 42 Punjab Village",
            description = "صبح 5 بجے تازہ مکھن، مٹی دا چولہا، تے لسی دا گلاس! پاکستان دے پنڈاں دی پرسکون زندگی. #VillageLifeShorts #DehatiZindagi #DesiFood #PunjabVillages",
            category = VideoCategory.VILLAGE_LIFE,
            language = "Punjabi / Urdu",
            creator = Creator(
                id = "c_village_1",
                username = "@desi_village_diaries",
                displayName = "Baba Ji Dera Vlogs",
                avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150&auto=format&fit=crop&q=80",
                location = "Chakwal, Punjab",
                bio = "Showing the authentic beauty, farms, and peace of Pakistani villages 🌾",
                followersCount = 145000
            ),
            soundTitle = "Morning Birds & Desi Tubewell Sounds",
            soundArtist = "Village Nature Soundscape",
            likesCount = 78400,
            commentsCount = 3450,
            sharesCount = 16200,
            viewsCount = 580000,
            durationSeconds = 52,
            tags = listOf("#VillageLife", "#DehatiSafar", "#DesiBreakfast", "#Punjab"),
            comments = listOf(
                Comment("c9", "Kashif overseas", "@kashif_uk", "", "Sitting in London watching this, missed my village home so deeply. MashAllah ❤️", "2h ago", 540),
                Comment("c10", "Usman Gujjar", "@usman_g", "", "Desi saag te makki di roti da swaad hi wakhra ae!", "5h ago", 220)
            ),
            gradientStartHex = 0xFF558B2F,
            gradientEndHex = 0xFF1B3B00,
            badgeLabel = "🌾 دیہاتی روایات"
        ),
        VideoItem(
            id = "vid_village_2",
            title = "د دیر کوهستان کلیوال ژوند او د مڼو فصل | Dir Kohistan Mountain Village",
            description = "د خېبر پښتونخوا د دیر په لوړو غرونو کې د مڼو ټولول او د کلیوالو مېلمستیا. پاکه هوا او تازه چینې. #KPKVillages #DirKohistan #PashtoVillage #AgriculturePK",
            category = VideoCategory.VILLAGE_LIFE,
            language = "Pashto",
            creator = Creator(
                id = "c_village_2",
                username = "@kpk_village_vibes",
                displayName = "Dir Farmers Guild",
                avatarUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=150&auto=format&fit=crop&q=80",
                location = "Upper Dir, KPK",
                bio = "Documenting pure life, farming, and mountains of Pakhtun villages.",
                followersCount = 58000
            ),
            soundTitle = "Mountain Stream & Sheep Bells",
            soundArtist = "Kohistan Acoustic Ambient",
            likesCount = 41200,
            commentsCount = 1890,
            sharesCount = 6700,
            viewsCount = 260000,
            durationSeconds = 56,
            tags = listOf("#KPKVillage", "#DirKohistan", "#FarmingPakistan", "#Mountains"),
            gradientStartHex = 0xFF2E7D32,
            gradientEndHex = 0xFF00330C,
            badgeLabel = "🏞️ کلیوال ژوند"
        ),

        // LEARN 60 SECONDS
        VideoItem(
            id = "vid_learn_1",
            title = "60 Seconds Spoken English: Stop Saying 'Very Good' in Interviews!",
            description = "Improve your communication for online freelancing and job interviews in 60 seconds! Use 'Exceptional', 'Stellar', and 'Praiseworthy'. #Learn60 #EnglishSpeaking #CareerTips #PakistanSkill",
            category = VideoCategory.LEARN_60,
            language = "Urdu / English",
            creator = Creator(
                id = "c_learn_1",
                username = "@sir_asim_english",
                displayName = "Sir Asim Qureshi",
                avatarUrl = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?w=150&auto=format&fit=crop&q=80",
                isVerified = true,
                location = "Karachi, Sindh",
                bio = "Learn daily professional skills in 60 seconds sharp! 📚",
                followersCount = 210000
            ),
            soundTitle = "Lo-Fi Study Beats for Fast Learning",
            soundArtist = "EdTech Sound Library",
            likesCount = 89000,
            commentsCount = 5200,
            sharesCount = 31000,
            viewsCount = 670000,
            durationSeconds = 60,
            tags = listOf("#Learn60", "#EnglishTips", "#SelfImprovement", "#EducationPK"),
            comments = listOf(
                Comment("c11", "Tariq Mahmood", "@tariq_m", "", "Sir this helped me in my client interview today! Saved and shared.", "1h ago", 380),
                Comment("c12", "Ayesha Khan", "@ayesha_k", "", "Best educational creator in Pakistan, straightforward and clear! 👍", "3h ago", 195)
            ),
            gradientStartHex = 0xFF1565C0,
            gradientEndHex = 0xFF051B40,
            badgeLabel = "⏱️ LEARN IN 60s"
        ),
        VideoItem(
            id = "vid_learn_2",
            title = "موبائل سے آن لائن کمانے کے 3 آسان طریقے (60 سیکنڈز گائیڈ)",
            description = "صرف موبائل فون کا استعمال کر کے کینوا ڈیزائن، ڈیٹا اینٹری اور وائس اوور کے ذریعے حلال کمائی کیسے شروع کریں؟ #Learn60 #EarningTips #FreelancingPakistan #OnlineKamai",
            category = VideoCategory.LEARN_60,
            language = "Urdu",
            creator = Creator(
                id = "c_learn_2",
                username = "@digital_pakistan_tips",
                displayName = "Danyal Tech Tips",
                avatarUrl = "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?w=150&auto=format&fit=crop&q=80",
                location = "Rawalpindi, Punjab",
                bio = "Helping Pakistani youth build digital skills and remote freelancing careers.",
                followersCount = 185000
            ),
            soundTitle = "Upbeat Tech Focus Synth",
            soundArtist = "Digital Skills Audio",
            likesCount = 104000,
            commentsCount = 6700,
            sharesCount = 44000,
            viewsCount = 820000,
            durationSeconds = 59,
            tags = listOf("#Learn60", "#FreelancingPK", "#OnlineEarning", "#MobileSkills"),
            gradientStartHex = 0xFF0277BD,
            gradientEndHex = 0xFF00223D,
            badgeLabel = "💡 آن لائن ارننگ"
        ),

        // FUNNY CLIPS PK
        VideoItem(
            id = "vid_funny_1",
            title = "جب مہمان آئیں اور امی کا خفیہ اشارہ مل جائے! 😂",
            description = "Desi households during tea time when guests bring bakery biscuits! Nobody is allowed to touch until guests finish. #FunnyClipsPK #DesiComedy #PakistanMemes #Relatable",
            category = VideoCategory.FUNNY_PK,
            language = "Urdu",
            creator = Creator(
                id = "c_funny_1",
                username = "@shoaib_funny_vines",
                displayName = "Shoaib & Brothers Comedy",
                avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80",
                location = "Faisalabad, Punjab",
                bio = "100% Pure Desi Pakistani street comedy and viral sketches 😂",
                followersCount = 320000
            ),
            soundTitle = "Desi Laugh Track & Sitar Boing",
            soundArtist = "PK Funny Soundboard",
            likesCount = 142000,
            commentsCount = 8900,
            sharesCount = 52000,
            viewsCount = 1100000,
            durationSeconds = 42,
            tags = listOf("#FunnyClipsPK", "#DesiMemes", "#UrduComedy", "#ViralVideo"),
            comments = listOf(
                Comment("c13", "Naveed Butt", "@naveed_b", "", "امی کی وہ گھورتی ہوئی آنکھیں سارا نقشہ سمجھا دیتی ہیں ہاہاہا 😂😂😂", "30m ago", 710),
                Comment("c14", "Zainab R.", "@zainab_r", "", "Literally every Pakistani household ever! 10/10 acting", "1h ago", 420)
            ),
            gradientStartHex = 0xFFC2185B,
            gradientEndHex = 0xFF4A001E,
            badgeLabel = "😂 وائرل کامیڈی"
        ),
        VideoItem(
            id = "vid_funny_2",
            title = "پشاور قصہ خوانی میں چپل کی سودے بازی | Peshawari Chappal Bargaining Masterclass",
            description = "دکاندار: 5000 روپے۔ گاہک: بھائی 800 روپے دوں گا، حلال کا سودا کرو! 😂 #PeshawarBargain #FunnyClipsPK #PeshawariChappal #DesiShopping",
            category = VideoCategory.FUNNY_PK,
            language = "Pashto / Urdu",
            creator = Creator(
                id = "c_funny_2",
                username = "@kpk_humor_club",
                displayName = "Qissa Khwani Comedy",
                avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150&auto=format&fit=crop&q=80",
                location = "Peshawar, KPK",
                bio = "Peshawari street humor and lighthearted market banter 🎭",
                followersCount = 89000
            ),
            soundTitle = "Peshawar Bazar Ambience & Funny Rabab",
            soundArtist = "Desi Parody Records",
            likesCount = 76000,
            commentsCount = 4300,
            sharesCount = 28000,
            viewsCount = 610000,
            durationSeconds = 46,
            tags = listOf("#FunnyClipsPK", "#Peshawar", "#DesiBargain", "#ComedyShorts"),
            gradientStartHex = 0xFFD81B60,
            gradientEndHex = 0xFF400018,
            badgeLabel = "😂 پېښور ټوکې"
        )
    )

    val sampleCompetition = TalentCompetition(
        id = "talent_comp_w14",
        weekNumber = 14,
        title = "Talent Star: Folk Music, Shayari & Dance Hunt",
        pashtoTitle = "د ټیلنټ ستوری ۱۴مه اونۍ: غږ، اتڼ او شاعري",
        theme = "Traditional & Modern Pakistani Performing Arts (Singing, Dancing, Poetry, Comedy Hosting)",
        endsIn = "2 Days 14 Hours",
        prizePool = "Rs. 100,000 + Golden Star Verified Badge",
        totalEntries = 1840,
        topContestants = listOf(
            ContestantEntry(
                rank = 1,
                creatorName = "Jawad Tariq",
                talentType = "Soulful Pashto & Urdu Singing",
                votesCount = 12450,
                videoTitle = "Acoustic Vocal Audition",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80"
            ),
            ContestantEntry(
                rank = 2,
                creatorName = "Lahore Street Dancers",
                talentType = "Dholak & Hip-Hop Fusion Dance",
                votesCount = 9880,
                videoTitle = "Street Attan Battle",
                avatarUrl = "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?w=150&auto=format&fit=crop&q=80"
            ),
            ContestantEntry(
                rank = 3,
                creatorName = "Ayesha Noor",
                talentType = "Emotional Urdu & Pashto Poetry",
                votesCount = 8620,
                videoTitle = "Kalam-e-Watan Recitation",
                avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&auto=format&fit=crop&q=80"
            ),
            ContestantEntry(
                rank = 4,
                creatorName = "Shahid Malang",
                talentType = "Rubab Speed Solo & Harmonium",
                votesCount = 7340,
                videoTitle = "Peshawar Folk Strings",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150&auto=format&fit=crop&q=80"
            )
        )
    )
}
