package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Reviews
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppTab
import com.example.data.model.GrammarAndDialogueData
import com.example.data.model.VocabData
import com.example.viewmodel.LearningUiState

private data class HomeModule(
    val title: String, val subtitle: String, val tab: AppTab,
    val icon: ImageVector, val colors: List<Color>, val tag: String
)

@Composable
fun HomeScreen(
    uiState: LearningUiState,
    onNavigate: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalWords = VocabData.items.size
    val learned = uiState.learnedVocabIds.size
    val totalDialogues = GrammarAndDialogueData.dialogues.size
    val doneDialogues = uiState.completedDialogueIds.size
    val modules = listOf(
        HomeModule("الحوارات اليومية المسموعة", "في الشارع والمطعم والسوق والمواصلات", AppTab.DIALOGUES, Icons.Rounded.Headphones, listOf(Color(0xFF0875E8), Color(0xFF0646B8)), "home_card_dialogues"),
        HomeModule("الرومانسية والحب", "عبارات الغزل والتعارف والمشاعر الرقيقة", AppTab.ROMANCE, Icons.Rounded.Favorite, listOf(Color(0xFFFF4568), Color(0xFFC51248)), "home_card_romance"),
        HomeModule("العلاقة الزوجية", "الحوار بين الزوجين والحياة اليومية السعيدة", AppTab.ROMANCE, Icons.Rounded.FavoriteBorder, listOf(Color(0xFF43B832), Color(0xFF087A31)), "home_card_marriage"),
        HomeModule("الإنشاءات والبناء", "مصطلحات الموقع وجمل العمل في البناء", AppTab.WORK, Icons.Rounded.Construction, listOf(Color(0xFFFFA21A), Color(0xFFE75A00)), "home_card_construction"),
        HomeModule("الحديد والتسليح", "حديد الأعمدة والكمرات والقواعد والكانات", AppTab.WORK, Icons.Rounded.Engineering, listOf(Color(0xFF9255E8), Color(0xFF4A20A5)), "home_card_steel"),
        HomeModule("العمارة والهندسة", "المصطلحات الهندسية والتصميم والمعمار", AppTab.WORK, Icons.Rounded.Draw, listOf(Color(0xFF13B8D5), Color(0xFF087B83)), "home_card_architecture"),
        HomeModule("قراءة المخططات والاستوديو", "قراءة الرسومات والمخططات الهندسية", AppTab.WORK, Icons.Rounded.MenuBook, listOf(Color(0xFF2878D9), Color(0xFF06468F)), "home_card_blueprints"),
        HomeModule("المراجعة اليومية الذكية", "مراجعة سريعة واختبارات لتثبيت المعلومات", AppTab.DAILY_REVIEW, Icons.Rounded.Reviews, listOf(Color(0xFF71C82B), Color(0xFF087B28)), "home_card_daily_review")
    )
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { HeroBanner() }
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Metric(Modifier.weight(1f), "الكلمات المحفوظة", "$learned / $totalWords", Icons.Rounded.Star, Color(0xFFFFA900))
                    Box(Modifier.width(1.dp).height(62.dp).background(MaterialTheme.colorScheme.outlineVariant))
                    Metric(Modifier.weight(1f), "مراجعة الحوارات", "$doneDialogues / $totalDialogues", Icons.Rounded.Reviews, Color(0xFF168D38))
                    Box(Modifier.width(1.dp).height(62.dp).background(MaterialTheme.colorScheme.outlineVariant))
                    Metric(Modifier.weight(1f), "مستوى التقدم", "${(learned * 100 / totalWords.coerceAtLeast(1))}%", Icons.Rounded.AutoAwesome, Color(0xFF0875D1))
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(start = 4.dp, top = 2.dp)) {
                Text("ابدأ التعلّم", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                Text("اختر القسم الذي تريد تطوير مهاراتك فيه", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(4) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(2) { col ->
                    val module = modules[row * 2 + col]
                    ModuleTile(module, onClick = { onNavigate(module.tab) }, modifier = Modifier.weight(1f))
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UtilityChip("الإعدادات", Icons.Rounded.Settings, Modifier.weight(1f))
                UtilityChip("المفضلة", Icons.Rounded.Star, Modifier.weight(1f))
                UtilityChip("إحصائياتي", Icons.Rounded.AutoAwesome, Modifier.weight(1f))
                UtilityChip("مساعدة", Icons.Rounded.Help, Modifier.weight(1f))
            }
        }
        item {
            Surface(shape = RoundedCornerShape(22.dp), color = Color(0xFF073B79), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Text("🇬🇷", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(10.dp))
                    Text("تعلّم اليونانية... خطوة بخطوة نحو حياة أفضل في اليونان", color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun HeroBanner() {
    Box(Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(24.dp))) {
        Image(painterResource(R.drawable.img_aegean_hero), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xAA062B59), Color(0x33052B55), Color(0xCC062B59)))))
        Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("🇬🇷", style = MaterialTheme.typography.displaySmall)
                Surface(color = Color(0xCCFFFFFF), shape = RoundedCornerShape(50)) {
                    Text("تعلم اليونانية بسهولة واحترافية", color = Color(0xFF073B79), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
                Text("🏛️", style = MaterialTheme.typography.displaySmall)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Greek Learn", style = MaterialTheme.typography.displayLarge, color = Color.White, fontWeight = FontWeight.Black)
                Text("لغة الحياة والعمل والمستقبل", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text("تعلم • استمع • تدرّب • أتقن", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
        }
    }
}

@Composable
private fun Metric(modifier: Modifier, title: String, value: String, icon: ImageVector, tint: Color) {
    Column(modifier.padding(horizontal = 3.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp))
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2)
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun ModuleTile(module: HomeModule, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(158.dp).testTag(module.tag).clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = module.colors.first()),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(module.colors))) {
            Icon(module.icon, null, tint = Color.White.copy(alpha = .16f), modifier = Modifier.align(Alignment.BottomStart).padding(5.dp).size(74.dp))
            Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
                Icon(module.icon, null, tint = Color.White, modifier = Modifier.size(30.dp))
                Text(module.title, color = Color.White, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, maxLines = 2)
                Text(module.subtitle, color = Color.White.copy(alpha = .94f), style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 2)
                Surface(color = Color.White.copy(alpha = .92f), shape = RoundedCornerShape(50)) {
                    Text("ابدأ التعلّم  ▶", color = module.colors.last(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                }
            }
        }
    }
}

@Composable
private fun UtilityChip(text: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
        Column(Modifier.padding(vertical = 10.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        }
    }
}
