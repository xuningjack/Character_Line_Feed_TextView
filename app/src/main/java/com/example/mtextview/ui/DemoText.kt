package com.example.mtextview.ui

import com.example.mtextview.domain.HighlightRange

/** Original sample from the 2014 demo. The long Latin runs are what word wrap used to swallow. */
internal const val ORIGINAL_TEXT =
    "撒反对飞王瑞芳芳vfxdsdf司法所我日xunignjackisverygood太地方个的服务4个的服务34太过分的电饭锅电饭锅打come on baby三国杀个的服务34太过分的电饭锅电饭锅打三国杀太过分的电饭锅电饭锅打三国杀水电费歌曲筒袜上课5乳房炎啊啊。"

/**
 * Fixed 168dp column at 20sp: the five CJK characters fill most of the first line,
 * so the following Latin run is cut mid-word. System word wrap moves that whole run down.
 */
internal const val HERO_TEXT = "一二三四五comeonbaby六七八九十"

internal const val HERO_LATIN_START = 5
internal const val HERO_LATIN_END = 15

internal const val PARAGRAPH_TEXT =
    "第一段说明段间距。换行符单独成段。\n第二段里的 stillBreaksInsideTheWord 会在栏宽不够时从单词中间断开。"

internal const val EMOJI_TEXT = "你好👋 家庭👨‍👩‍👧‍👦 旗子🇨🇳 肤色👍🏻 英文supercalifragilistic"

internal val HERO_HIGHLIGHT = HighlightRange(
    start = HERO_LATIN_START,
    endExclusive = HERO_LATIN_END,
    argb = 0xFFFFF3A1.toInt(),
)
