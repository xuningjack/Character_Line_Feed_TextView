package com.example.mtextview.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mtextview.domain.HighlightRange
import com.example.mtextview.ui.theme.CharacterLineFeedTheme

private val CharacterPanel = Color(0xFFD4F5A8)
private val SystemPanel = Color(0xFFD0E2FF)
private val Ink = Color(0xFF1A1A1A)
private val HeroColumnWidth = 168.dp

@Composable
fun CharacterLineFeedScreen() {
    var textSizeSp by rememberSaveable { mutableFloatStateOf(20f) }
    val scroll = rememberScrollState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("逐字换行") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(scroll)
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(
                    text = "行尾的英文按字符断开，不再整词掉到下一行。表情符号和国旗仍作为一整簇保留。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HeroComparison(textSizeSp)
                TextSizeControl(
                    textSizeSp = textSizeSp,
                    onChange = { textSizeSp = it },
                )
                SectionTitle("原示例，铺满栏宽")
                Text(
                    text = "同一段 2014 年的中英混排。绿色逐字排，蓝色走系统断行。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FullWidthComparison(
                    text = ORIGINAL_TEXT,
                    textSizeSp = textSizeSp,
                )
                SectionTitle("段间距和表情簇")
                SamplePanel(
                    label = "逐字换行 · 段间距",
                    container = CharacterPanel,
                ) {
                    CharacterWrapText(
                        text = PARAGRAPH_TEXT,
                        modifier = Modifier.fillMaxWidth(),
                        style = sampleStyle(textSizeSp),
                        lineSpacing = 4.dp,
                        paragraphSpacing = 16.dp,
                    )
                }
                SamplePanel(
                    label = "逐字换行 · 表情不拆开",
                    container = CharacterPanel,
                ) {
                    CharacterWrapText(
                        text = EMOJI_TEXT,
                        modifier = Modifier.fillMaxWidth(),
                        style = sampleStyle(textSizeSp),
                        lineSpacing = 4.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroComparison(textSizeSp: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("固定 168dp 栏")
        Text(
            text = "黄色是 comeonbaby。逐字换行会从它中间断开，系统换行会把整个单词挪到下一行。",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NarrowSample(
                label = "逐字换行",
                container = CharacterPanel,
                width = HeroColumnWidth,
            ) {
                CharacterWrapText(
                    text = HERO_TEXT,
                    modifier = Modifier.fillMaxWidth(),
                    style = sampleStyle(textSizeSp),
                    lineSpacing = 3.dp,
                    highlights = listOf(HERO_HIGHLIGHT),
                )
            }
            NarrowSample(
                label = "系统换行",
                container = SystemPanel,
                width = HeroColumnWidth,
            ) {
                Text(
                    text = HERO_TEXT,
                    modifier = Modifier.fillMaxWidth(),
                    style = sampleStyle(textSizeSp),
                )
            }
        }
    }
}

@Composable
private fun FullWidthComparison(text: String, textSizeSp: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SamplePanel(label = "逐字换行", container = CharacterPanel) {
            CharacterWrapText(
                text = text,
                modifier = Modifier.fillMaxWidth(),
                style = sampleStyle(textSizeSp),
                lineSpacing = 4.dp,
            )
        }
        SamplePanel(label = "系统换行", container = SystemPanel) {
            Text(
                text = text,
                modifier = Modifier.fillMaxWidth(),
                style = sampleStyle(textSizeSp),
            )
        }
    }
}

@Composable
private fun TextSizeControl(textSizeSp: Float, onChange: (Float) -> Unit) {
    val sliderState = rememberSliderState(
        value = textSizeSp,
        trackRange = 14f..28f,
    )
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "字号 ${textSizeSp.toInt()} sp",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Slider(
            state = sliderState,
            onValueChange = onChange,
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun SamplePanel(
    label: String,
    container: Color,
    content: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(container)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            color = Ink,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )
        content()
    }
}

@Composable
private fun NarrowSample(
    label: String,
    container: Color,
    width: Dp,
    content: @Composable () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Box(
            Modifier
                .width(width)
                .background(container)
                .padding(vertical = 8.dp),
        ) {
            content()
        }
    }
}

private fun sampleStyle(textSizeSp: Float): TextStyle {
    return TextStyle(
        color = Ink,
        fontSize = textSizeSp.sp,
        fontFamily = FontFamily.SansSerif,
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CharacterLineFeedPreview() {
    CharacterLineFeedTheme {
        CharacterLineFeedScreen()
    }
}
