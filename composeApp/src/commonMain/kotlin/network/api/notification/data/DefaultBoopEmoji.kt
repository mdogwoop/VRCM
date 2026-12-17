package io.github.vrcmteam.vrcm.network.api.notification.data

/**
 * VRChat picker order. IDs follow vrchatapi/specification DefaultEmojiID.yaml, including
 * non-obvious spellings such as default_cantsee. Glyphs are for text-only notifications.
 */
internal enum class DefaultBoopEmoji(val id: String, val glyph: String, vararg files: String) {
    Angry("default_angry", "😠", "Angry.webp"),
    Blushing("default_blushing", "😊", "Blush.webp"),
    Crying("default_crying", "😭", "Crying.webp"),
    Frown("default_frown", "☹️", "Frown.webp"),
    HandWave("default_hand_wave", "👋", "Handwave.webp"),
    HangTen("default_hang_ten", "🤙", "Summer_Hangten.webp"),
    InLove("default_in_love", "😍", "Inlove.webp"),
    JackOLantern("default_jack_o_lantern", "🎃", "Fall_Jackolantern.webp"),
    Kiss("default_kiss", "😘", "Kiss.webp"),
    Laugh("default_laugh", "😆", "Laugh.webp"),
    Skull("default_skull", "💀", "Fall_Skull.webp"),
    Smile("default_smile", "😄", "Smile.webp"),
    SpookyGhost("default_spooky_ghost", "👻", "Fall_Ghost.webp"),
    Stoic("default_stoic", "😐", "Stoic.webp"),
    Sunglasses("default_sunglasses", "😎", "Sunglasses.webp"),
    Thinking("default_thinking", "🤔", "Thinking.webp"),
    ThumbsDown("default_thumbs_down", "👎", "Dislike.webp"),
    ThumbsUp("default_thumbs_up", "👍", "Like.webp"),
    TongueOut("default_tongue_out", "😛", "Tongue.webp"),
    Wow("default_wow", "😮", "Wow.webp"),
    ArrowPoint("default_arrowpoint", "⬆️", "Accessibility_Arrow.webp"),
    CantSee("default_cantsee", "🙈", "Accessibility_Blind.webp"),
    Hourglass("default_hourglass", "⏳", "Accessibility_Hourglass.webp"),
    Keyboard("default_keyboard", "⌨️", "Accessibility_Keyboard.webp", "Accessibility_Keyboard_Tap.webp"),
    NoHeadphones("default_noheadphones", "🎧", "Accessibility_Deafened.webp"),
    NoMic("default_nomic", "🔇", "Accessibility_Muted.webp"),
    Portal("default_portal", "🌀", "Accessibility_Portal.webp"),
    Shush("default_shush", "🤫", "Accessibility_Shush.webp"),
    Bats("default_bats", "🦇", "Fall_Bat.webp"),
    Cloud("default_cloud", "☁️", "Cloud.webp"),
    Fire("default_fire", "🔥", "Fire.webp"),
    SnowFall("default_snow_fall", "❄️", "Winter_Snowflake.webp"),
    Snowball("default_snowball", "⚪", "Emoji_Winter_Snowball.webp"),
    Splash("default_splash", "💦", "Summer_Splash.webp"),
    Web("default_web", "🕸️", "Fall_Web.webp"),
    Beer("default_beer", "🍺", "Beer.webp"),
    Candy("default_candy", "🍬", "Fall_Candy.webp"),
    CandyCane("default_candy_cane", "🍬", "Winter_Candycane.webp"),
    CandyCorn("default_candy_corn", "🍬", "Fall_CandyCorn.webp"),
    Champagne("default_champagne", "🥂", "Winter_Champagneclink.webp"),
    Drink("default_drink", "🍹", "Summer_Coconut_Drink.webp"),
    Gingerbread("default_gingerbread", "🍪", "Winter_Gingerbreadman.webp"),
    IceCream("default_ice_cream", "🍦", "Summer_Icecream.webp"),
    Pineapple("default_pineapple", "🍍", "Summer_Pineapple.webp"),
    Pizza("default_pizza", "🍕", "Pizza.webp"),
    Tomato("default_tomato", "🍅", "Tomato.webp"),
    Beachball("default_beachball", "🏖️", "Summer_Beachball.webp"),
    Coal("default_coal", "🪨", "Winter_Coal.webp"),
    Confetti("default_confetti", "🎉", "Winter_ConfettiPopper.webp"),
    Gift("default_gift", "🎁", "Gift.webp"),
    Gifts("default_gifts", "🎁", "Winter_Gifts.webp"),
    LifeRing("default_life_ring", "🛟", "Lifering.webp"),
    Mistletoe("default_mistletoe", "🌿", "Winter_Mistletoe.webp"),
    Money("default_money", "💸", "Money.webp"),
    NeonShades("default_neon_shades", "🕶️", "Summer_Neonshades.webp"),
    SunLotion("default_sun_lotion", "🧴", "Summer_Sunlotion.webp"),
    Boo("default_boo", "👻", "Fall_BOO.webp"),
    BrokenHeart("default_broken_heart", "💔", "Brokenheart.webp"),
    Exclamation("default_exclamation", "❗", "Exclaim.webp"),
    Go("default_go", "🟢", "Go.webp"),
    Heart("default_heart", "❤️", "Love.webp"),
    MusicNote("default_music_note", "🎵", "Music.webp"),
    Question("default_question", "❓", "Question.webp"),
    Stop("default_stop", "🚫", "Stop.webp"),
    Zzz("default_zzz", "💤", "ZZZZ.webp");

    // https://wiki.vrchat.com/wiki/Emojis — the extra Keyboard Tap frame has no Boop ID.
    val frameUrls: List<String> = files.map { "https://wiki-files.vrchat.com/$it" }

    companion object {
        private val byId = entries.associateBy { it.id }

        fun fromId(id: String?): DefaultBoopEmoji? = byId[id?.trim()?.lowercase()]
    }
}
