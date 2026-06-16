package com.example.chomp

import androidx.compose.ui.graphics.Color

data class BadgeData(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val rarity: String,
    val dateEarned: String? = null,
    val xpReward: Int,
    val progress: Int = 0,
    val total: Int = 0
)

data class MilestoneData(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val progress: Int,
    val total: Int,
    val reward: String,
    val completed: Boolean
)

object AchievementRepository {
    val allBadges = listOf(
        // Cuisine Mastery
        BadgeData("it-1", "Pasta Apprentice", "Complete 1 Italian lesson", "🍝", "common", xpReward = 100),
        BadgeData("it-2", "Risotto Rookie", "Complete 3 Italian lessons", "🍚", "uncommon", xpReward = 200),
        BadgeData("it-3", "Pizza Passion", "Master the perfect pizza dough", "🍕", "rare", xpReward = 500),
        BadgeData("it-4", "Italian Stallion", "Complete all Italian lessons", "🇮🇹", "epic", xpReward = 1000),
        BadgeData("jp-1", "Sushi Starter", "Complete 1 Japanese lesson", "🍣", "common", xpReward = 100),
        BadgeData("jp-2", "Ramen Ranger", "Make your first traditional broth", "🍜", "uncommon", xpReward = 200),
        BadgeData("jp-3", "Tempura Technician", "Achieve the perfect crunch", "🍤", "rare", xpReward = 500),
        BadgeData("jp-4", "Shogun of the Kitchen", "Complete all Japanese lessons", "🇯🇵", "epic", xpReward = 1000),
        BadgeData("vn-1", "Pho Fanatic", "Complete 1 Vietnamese lesson", "🥣", "common", xpReward = 100),
        BadgeData("vn-2", "Spring Roll Specialist", "Master the rice paper wrap", "🌯", "uncommon", xpReward = 200),
        BadgeData("vn-3", "Banh Mi Boss", "Make the perfect Vietnamese sandwich", "🥖", "rare", xpReward = 500),
        BadgeData("vn-4", "Lotus Master", "Complete all Vietnamese lessons", "🇻🇳", "epic", xpReward = 1000),
        BadgeData("mx-1", "Taco Trainee", "Complete 1 Mexican lesson", "🌮", "common", xpReward = 100),
        BadgeData("mx-2", "Burrito Builder", "Wrap 5 burritos perfectly", "🌯", "uncommon", xpReward = 200),
        BadgeData("mx-3", "Salsa Sorcerer", "Make 3 different types of salsa", "🥣", "rare", xpReward = 500),
        BadgeData("mx-4", "Aztec Chef", "Complete all Mexican lessons", "🇲🇽", "epic", xpReward = 1000),
        BadgeData("in-1", "Curry Cadet", "Complete 1 Indian lesson", "🍛", "common", xpReward = 100),
        BadgeData("in-2", "Naan Novice", "Bake your first Naan bread", "🫓", "uncommon", xpReward = 200),
        BadgeData("in-3", "Masala Master", "Create your own spice blend", "🧂", "rare", xpReward = 500),
        BadgeData("in-4", "Maharaja of Meals", "Complete all Indian lessons", "🇮🇳", "epic", xpReward = 1000),
        BadgeData("es-1", "Tapas Taster", "Complete 1 Spanish lesson", "🍢", "common", xpReward = 100),
        BadgeData("es-2", "Paella Partner", "Cook your first Paella", "🥘", "uncommon", xpReward = 200),
        BadgeData("es-3", "Churro Champion", "Perfect the Spanish dough", "🥨", "rare", xpReward = 500),
        BadgeData("es-4", "Conquistador of Cooking", "Complete all Spanish lessons", "🇪🇸", "epic", xpReward = 1000),
        BadgeData("de-1", "Pretzel Pupil", "Complete 1 German lesson", "🥨", "common", xpReward = 100),
        BadgeData("de-2", "Sausage Sage", "Cook 3 different German sausages", "🌭", "uncommon", xpReward = 200),
        BadgeData("de-3", "Schnitzel Star", "Achieve the perfect golden breading", "🥩", "rare", xpReward = 500),
        BadgeData("de-4", "Kaiser of Kitchens", "Complete all German lessons", "🇩🇪", "epic", xpReward = 1000),

        // Skill Mastery
        BadgeData("sk-1", "Knife Safety First", "Complete the Knife Safety lesson", "🔪", "common", xpReward = 150),
        BadgeData("sk-2", "Dice Doctor", "Perform 100 perfect dices", "🎲", "uncommon", xpReward = 300),
        BadgeData("sk-3", "Julienne Genius", "Master the thin strip cut", "🥕", "rare", xpReward = 600),
        BadgeData("sk-4", "Samurai Slicer", "Master all knife techniques", "⚔️", "epic", xpReward = 1200),
        BadgeData("sk-5", "Heat Handler", "Master the low-heat scramble", "🔥", "uncommon", xpReward = 250),
        BadgeData("sk-6", "Sear Specialist", "Get the perfect crust on a steak", "🥩", "rare", xpReward = 550),
        BadgeData("sk-7", "Deglaze Diva", "Create your first pan sauce", "🍳", "rare", xpReward = 550),
        BadgeData("sk-8", "Blanching Beauty", "Keep those veggies bright green", "🥦", "uncommon", xpReward = 250),
        BadgeData("sk-9", "Plating Picasso", "Get 5 plating approvals", "🎨", "rare", xpReward = 600),
        BadgeData("sk-10", "Taste Tester", "Season 10 dishes to perfection", "👅", "common", xpReward = 150),

        // Progress & Milestones
        BadgeData("pr-1", "Day One", "Login for the first time", "👋", "common", xpReward = 50),
        BadgeData("pr-2", "Week One", "Complete 7 days of training", "🗓️", "uncommon", xpReward = 300),
        BadgeData("pr-3", "Month One", "Complete 30 days of training", "📅", "rare", xpReward = 800),
        BadgeData("pr-4", "Year One", "Stay with Chomp for a whole year", "🎆", "legendary", xpReward = 5000),
        BadgeData("pr-5", "XP Earner", "Earn your first 1,000 XP", "💰", "uncommon", xpReward = 200),
        BadgeData("pr-6", "XP Mogul", "Earn 10,000 XP", "💎", "rare", xpReward = 1000),
        BadgeData("pr-7", "XP Legend", "Earn 100,000 XP", "👑", "legendary", xpReward = 10000),
        BadgeData("pr-8", "Level Up!", "Reach Level 5", "🆙", "uncommon", xpReward = 250),
        BadgeData("pr-9", "Rising Star", "Reach Level 10", "⭐", "rare", xpReward = 600),
        BadgeData("pr-10", "Iron Chef Status", "Reach Level 50", "⚒️", "legendary", xpReward = 5000),

        // Social
        BadgeData("so-1", "Social Butterfly", "Add your first friend", "🦋", "common", xpReward = 100),
        BadgeData("so-2", "Popular Chef", "Have 10 friends in your list", "👥", "uncommon", xpReward = 300),
        BadgeData("so-3", "Influencer", "Have 50 friends in your list", "📣", "rare", xpReward = 700),
        BadgeData("so-4", "Helper", "Give 5 cooking tips to friends", "🤝", "uncommon", xpReward = 250),
        BadgeData("so-5", "Competitive Spirit", "Beat a friend's high score", "🥊", "uncommon", xpReward = 300),

        // Special / Secret
        BadgeData("sp-1", "Early Bird", "Complete a lesson before 7 AM", "🌅", "uncommon", xpReward = 200),
        BadgeData("sp-2", "Night Owl", "Complete a lesson after midnight", "🦉", "uncommon", xpReward = 200),
        BadgeData("sp-3", "Perfectionist", "Get 100% on 5 mini-games in a row", "💯", "rare", xpReward = 500),
        BadgeData("sp-4", "Speed Runner", "Complete a 15min lesson in under 10min", "⚡", "rare", xpReward = 500),
        BadgeData("sp-5", "Double Trouble", "Complete 2 different cuisines in one day", "👯", "rare", xpReward = 600),
        BadgeData("sp-6", "Sunday Bruncher", "Cook every Sunday for a month", "🥂", "rare", xpReward = 700),
        BadgeData("sp-7", "Healthy Habit", "Cook 5 healthy-tagged meals", "🥗", "uncommon", xpReward = 300),
        BadgeData("sp-8", "Kitchen Cleanup", "Finish a lesson with 0 errors", "🧹", "rare", xpReward = 400),
        BadgeData("sp-9", "Master of All", "Complete a lesson in every category", "🏆", "legendary", xpReward = 2500),
        BadgeData("sp-10", "Chomp Fanatic", "Open the app 100 times", "💖", "rare", xpReward = 500)
    )

    val allMilestones = listOf(
        MilestoneData("ms-1", "The Beginning", "Complete 1 recipe", "🌱", 0, 1, "Welcome Pack", false),
        MilestoneData("ms-2", "Ten Course Meal", "Complete 10 recipes", "🍽️", 0, 10, "Chef Hat Skin", false),
        MilestoneData("ms-3", "Centurion", "Complete 100 recipes", "💯", 0, 100, "Golden Spatula", false),
        MilestoneData("ms-4", "XP Novice", "Earn 5,000 XP", "✨", 0, 5000, "Silver Frame", false),
        MilestoneData("ms-5", "XP Pro", "Earn 20,000 XP", "🌟", 0, 20000, "Gold Frame", false),
        MilestoneData("ms-6", "XP Deity", "Earn 100,000 XP", "🌌", 0, 100000, "Nebula Frame", false),
        MilestoneData("ms-7", "Streak Starter", "3 Day Streak", "🔥", 0, 3, "Fire Emoji Pack", false),
        MilestoneData("ms-8", "Streak Master", "30 Day Streak", "🎆", 0, 30, "Infinite Streak Freeze", false),
        MilestoneData("ms-9", "Friendship", "Add 5 friends", "🫂", 0, 5, "Social Badge", false),
        MilestoneData("ms-10", "Global Chef", "Master 5 cuisines", "🗺️", 0, 5, "World Map Tablecloth", false),
        MilestoneData("ms-11", "Photo Master", "Get 20 photo approvals", "📸", 0, 20, "DSLR Camera Icon", false),
        MilestoneData("ms-12", "Skill Collector", "Unlock 15 skills", "🏅", 0, 15, "Veteran Status", false),
        MilestoneData("ms-13", "Mini-Game Maniac", "Play 50 mini-games", "🎮", 0, 50, "Gamer Apron", false),
        MilestoneData("ms-14", "Theory Scholar", "Read 20 theory lessons", "📖", 0, 20, "Scholar's Cap", false),
        MilestoneData("ms-15", "Top of the World", "Reach Level 100", "⛰️", 0, 100, "Hall of Fame Entry", false)
    )
}
