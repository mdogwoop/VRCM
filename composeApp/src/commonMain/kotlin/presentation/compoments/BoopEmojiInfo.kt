package io.github.vrcmteam.vrcm.presentation.compoments

import io.github.vrcmteam.vrcm.network.api.notification.data.DefaultBoopEmoji
import io.github.vrcmteam.vrcm.presentation.compoments.BoopFilter.*
import io.github.vrcmteam.vrcm.presentation.settings.locale.LocaleStrings

internal enum class BoopFilter(val label: (LocaleStrings) -> String) {
    All(LocaleStrings::boopFilterAll),
    Recent(LocaleStrings::boopFilterRecent),
    People(LocaleStrings::boopFilterPeople),
    Accessibility(LocaleStrings::boopFilterAccessibility),
    Nature(LocaleStrings::boopFilterNature),
    Food(LocaleStrings::boopFilterFood),
    Objects(LocaleStrings::boopFilterObjects),
    Symbols(LocaleStrings::boopFilterSymbols),
    Summer(LocaleStrings::boopFilterSummer),
    Fall(LocaleStrings::boopFilterFall),
    Winter(LocaleStrings::boopFilterWinter),
}

/** Each emoji belongs to one group and can also appear in a seasonal filter. */
internal class BoopEmojiInfo(
    val label: (LocaleStrings) -> String,
    val group: BoopFilter,
    val season: BoopFilter? = null,
)

private val infoByEmoji = DefaultBoopEmoji.entries.associateWith { emoji ->
    when (emoji) {
        DefaultBoopEmoji.Angry -> BoopEmojiInfo(LocaleStrings::boopEmojiAngry, People)
        DefaultBoopEmoji.Blushing -> BoopEmojiInfo(LocaleStrings::boopEmojiBlushing, People)
        DefaultBoopEmoji.Crying -> BoopEmojiInfo(LocaleStrings::boopEmojiCrying, People)
        DefaultBoopEmoji.Frown -> BoopEmojiInfo(LocaleStrings::boopEmojiFrown, People)
        DefaultBoopEmoji.HandWave -> BoopEmojiInfo(LocaleStrings::boopEmojiWave, People)
        DefaultBoopEmoji.HangTen -> BoopEmojiInfo(LocaleStrings::boopEmojiHangTen, People, Summer)
        DefaultBoopEmoji.InLove -> BoopEmojiInfo(LocaleStrings::boopEmojiInLove, People)
        DefaultBoopEmoji.JackOLantern -> BoopEmojiInfo(LocaleStrings::boopEmojiJackOLantern, People, Fall)
        DefaultBoopEmoji.Kiss -> BoopEmojiInfo(LocaleStrings::boopEmojiKiss, People)
        DefaultBoopEmoji.Laugh -> BoopEmojiInfo(LocaleStrings::boopEmojiLaugh, People)
        DefaultBoopEmoji.Skull -> BoopEmojiInfo(LocaleStrings::boopEmojiSkull, People, Fall)
        DefaultBoopEmoji.Smile -> BoopEmojiInfo(LocaleStrings::boopEmojiSmile, People)
        DefaultBoopEmoji.SpookyGhost -> BoopEmojiInfo(LocaleStrings::boopEmojiSpookyGhost, People, Fall)
        DefaultBoopEmoji.Stoic -> BoopEmojiInfo(LocaleStrings::boopEmojiStoic, People)
        DefaultBoopEmoji.Sunglasses -> BoopEmojiInfo(LocaleStrings::boopEmojiSunglasses, People)
        DefaultBoopEmoji.Thinking -> BoopEmojiInfo(LocaleStrings::boopEmojiThink, People)
        DefaultBoopEmoji.ThumbsDown -> BoopEmojiInfo(LocaleStrings::boopEmojiThumbsDown, People)
        DefaultBoopEmoji.ThumbsUp -> BoopEmojiInfo(LocaleStrings::boopEmojiLike, People)
        DefaultBoopEmoji.TongueOut -> BoopEmojiInfo(LocaleStrings::boopEmojiTongueOut, People)
        DefaultBoopEmoji.Wow -> BoopEmojiInfo(LocaleStrings::boopEmojiSurprise, People)
        DefaultBoopEmoji.ArrowPoint -> BoopEmojiInfo(LocaleStrings::boopEmojiArrowPoint, Accessibility)
        DefaultBoopEmoji.CantSee -> BoopEmojiInfo(LocaleStrings::boopEmojiCantSee, Accessibility)
        DefaultBoopEmoji.Hourglass -> BoopEmojiInfo(LocaleStrings::boopEmojiHourglass, Accessibility)
        DefaultBoopEmoji.Keyboard -> BoopEmojiInfo(LocaleStrings::boopEmojiKeyboard, Accessibility)
        DefaultBoopEmoji.NoHeadphones -> BoopEmojiInfo(LocaleStrings::boopEmojiNoHeadphones, Accessibility)
        DefaultBoopEmoji.NoMic -> BoopEmojiInfo(LocaleStrings::boopEmojiNoMic, Accessibility)
        DefaultBoopEmoji.Portal -> BoopEmojiInfo(LocaleStrings::boopEmojiPortal, Accessibility)
        DefaultBoopEmoji.Shush -> BoopEmojiInfo(LocaleStrings::boopEmojiShush, Accessibility)
        DefaultBoopEmoji.Bats -> BoopEmojiInfo(LocaleStrings::boopEmojiBats, Nature, Fall)
        DefaultBoopEmoji.Cloud -> BoopEmojiInfo(LocaleStrings::boopEmojiCloud, Nature)
        DefaultBoopEmoji.Fire -> BoopEmojiInfo(LocaleStrings::boopEmojiFire, Nature)
        DefaultBoopEmoji.SnowFall -> BoopEmojiInfo(LocaleStrings::boopEmojiSnowFall, Nature, Winter)
        DefaultBoopEmoji.Snowball -> BoopEmojiInfo(LocaleStrings::boopEmojiSnowball, Nature, Winter)
        DefaultBoopEmoji.Splash -> BoopEmojiInfo(LocaleStrings::boopEmojiSplash, Nature, Summer)
        DefaultBoopEmoji.Web -> BoopEmojiInfo(LocaleStrings::boopEmojiWeb, Nature, Fall)
        DefaultBoopEmoji.Beer -> BoopEmojiInfo(LocaleStrings::boopEmojiBeer, Food)
        DefaultBoopEmoji.Candy -> BoopEmojiInfo(LocaleStrings::boopEmojiCandy, Food, Fall)
        DefaultBoopEmoji.CandyCane -> BoopEmojiInfo(LocaleStrings::boopEmojiCandyCane, Food, Winter)
        DefaultBoopEmoji.CandyCorn -> BoopEmojiInfo(LocaleStrings::boopEmojiCandyCorn, Food, Fall)
        DefaultBoopEmoji.Champagne -> BoopEmojiInfo(LocaleStrings::boopEmojiChampagne, Food, Winter)
        DefaultBoopEmoji.Drink -> BoopEmojiInfo(LocaleStrings::boopEmojiDrink, Food, Summer)
        DefaultBoopEmoji.Gingerbread -> BoopEmojiInfo(LocaleStrings::boopEmojiGingerbread, Food, Winter)
        DefaultBoopEmoji.IceCream -> BoopEmojiInfo(LocaleStrings::boopEmojiIceCream, Food, Summer)
        DefaultBoopEmoji.Pineapple -> BoopEmojiInfo(LocaleStrings::boopEmojiPineapple, Food, Summer)
        DefaultBoopEmoji.Pizza -> BoopEmojiInfo(LocaleStrings::boopEmojiPizza, Food)
        DefaultBoopEmoji.Tomato -> BoopEmojiInfo(LocaleStrings::boopEmojiTomato, Food)
        DefaultBoopEmoji.Beachball -> BoopEmojiInfo(LocaleStrings::boopEmojiBeachball, Objects, Summer)
        DefaultBoopEmoji.Coal -> BoopEmojiInfo(LocaleStrings::boopEmojiCoal, Objects, Winter)
        DefaultBoopEmoji.Confetti -> BoopEmojiInfo(LocaleStrings::boopEmojiConfetti, Objects, Winter)
        DefaultBoopEmoji.Gift -> BoopEmojiInfo(LocaleStrings::boopEmojiGift, Objects)
        DefaultBoopEmoji.Gifts -> BoopEmojiInfo(LocaleStrings::boopEmojiGifts, Objects, Winter)
        DefaultBoopEmoji.LifeRing -> BoopEmojiInfo(LocaleStrings::boopEmojiLifeRing, Objects)
        DefaultBoopEmoji.Mistletoe -> BoopEmojiInfo(LocaleStrings::boopEmojiMistletoe, Objects, Winter)
        DefaultBoopEmoji.Money -> BoopEmojiInfo(LocaleStrings::boopEmojiMoney, Objects)
        DefaultBoopEmoji.NeonShades -> BoopEmojiInfo(LocaleStrings::boopEmojiNeonShades, Objects, Summer)
        DefaultBoopEmoji.SunLotion -> BoopEmojiInfo(LocaleStrings::boopEmojiSunLotion, Objects, Summer)
        DefaultBoopEmoji.Boo -> BoopEmojiInfo(LocaleStrings::boopEmojiBoo, Symbols, Fall)
        DefaultBoopEmoji.BrokenHeart -> BoopEmojiInfo(LocaleStrings::boopEmojiBrokenHeart, Symbols)
        DefaultBoopEmoji.Exclamation -> BoopEmojiInfo(LocaleStrings::boopEmojiExclamation, Symbols)
        DefaultBoopEmoji.Go -> BoopEmojiInfo(LocaleStrings::boopEmojiGo, Symbols)
        DefaultBoopEmoji.Heart -> BoopEmojiInfo(LocaleStrings::boopEmojiHeart, Symbols)
        DefaultBoopEmoji.MusicNote -> BoopEmojiInfo(LocaleStrings::boopEmojiMusicNote, Symbols)
        DefaultBoopEmoji.Question -> BoopEmojiInfo(LocaleStrings::boopEmojiQuestion, Symbols)
        DefaultBoopEmoji.Stop -> BoopEmojiInfo(LocaleStrings::boopEmojiStop, Symbols)
        DefaultBoopEmoji.Zzz -> BoopEmojiInfo(LocaleStrings::boopEmojiZzz, Symbols)
    }
}

internal val DefaultBoopEmoji.info: BoopEmojiInfo
    get() = infoByEmoji.getValue(this)
