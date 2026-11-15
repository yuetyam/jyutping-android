package org.jyutping.jyutping.app.home

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Topic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import org.jyutping.jyutping.BuildConfig
import org.jyutping.jyutping.R
import org.jyutping.jyutping.Screen
import org.jyutping.jyutping.app.common.EnhancedHorizontalDivider
import org.jyutping.jyutping.app.common.NavigationLabel
import org.jyutping.jyutping.app.common.SearchField
import org.jyutping.jyutping.app.common.TextCard
import org.jyutping.jyutping.extensions.characterCount
import org.jyutping.jyutping.extensions.isIdeographicCodePoint
import org.jyutping.jyutping.extensions.negative
import org.jyutping.jyutping.presets.AppleColor
import org.jyutping.jyutping.presets.PresetColor
import org.jyutping.jyutping.presets.PresetString
import org.jyutping.jyutping.search.CantoDict1877
import org.jyutping.jyutping.search.CantoDict1877View
import org.jyutping.jyutping.search.CantoneseLexicon
import org.jyutping.jyutping.search.CantoneseLexiconView
import org.jyutping.jyutping.search.ChoHokView
import org.jyutping.jyutping.search.ChoHokYuetYamCitYiu
import org.jyutping.jyutping.search.FanWanCuetYiu
import org.jyutping.jyutping.search.FanWanView
import org.jyutping.jyutping.search.GwongWanCharacter
import org.jyutping.jyutping.search.GwongWanView
import org.jyutping.jyutping.search.YingWaaFanWan
import org.jyutping.jyutping.search.YingWaaView
import org.jyutping.jyutping.utilities.SearchHelper

private typealias Dict1877Lexicon = List<CantoDict1877>
private typealias YingWaaLexicon = List<YingWaaFanWan>
private typealias ChoHokLexicon = List<ChoHokYuetYamCitYiu>
private typealias FanWanLexicon = List<FanWanCuetYiu>
private typealias GwongWanLexicon = List<GwongWanCharacter>

@Composable
fun HomeScreen(navController: NavHostController) {
        val textState = remember { mutableStateOf(PresetString.EMPTY) }
        val lexicons = remember { mutableStateOf<List<CantoneseLexicon>>(listOf()) }
        val dict1877Lexicons = remember { mutableStateOf<List<Dict1877Lexicon>>(listOf()) }
        val yingWaaLexicons = remember { mutableStateOf<List<YingWaaLexicon>>(listOf()) }
        val choHokLexicons = remember { mutableStateOf<List<ChoHokLexicon>>(listOf()) }
        val fanWanLexicons = remember { mutableStateOf<List<FanWanLexicon>>(listOf()) }
        val gwongWanLexicons = remember { mutableStateOf<List<GwongWanLexicon>>(listOf()) }
        fun searchCantoneseLexicons(text: String): List<CantoneseLexicon> {
                val ideographicCodePoints = text.codePoints().toArray().filter { it.isIdeographicCodePoint }.distinct()
                if (ideographicCodePoints.isEmpty()) return listOf(CantoneseLexicon(text))
                val primary = SearchHelper.searchCantoneseLexicon(text)
                val shouldReturnEarly: Boolean = text.characterCount < 2 || ideographicCodePoints.size > 9
                if (shouldReturnEarly) return listOf(primary)
                val subLexicons = ideographicCodePoints.map { SearchHelper.searchCantoneseLexicon(Character.toString(it)) }
                return listOf(primary) + subLexicons
        }
        val isKeyboardEnabled: MutableState<Boolean> = remember { mutableStateOf(false) }
        val isKeyboardSelected: MutableState<Boolean> = remember { mutableStateOf(false) }
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_START) {
                                val manager = navController.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                                isKeyboardEnabled.value = manager.enabledInputMethodList.any { it.packageName == navController.context.packageName }
                                isKeyboardSelected.value = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                        manager.currentInputMethodInfo?.packageName == navController.context.packageName
                                } else {
                                        val selfKeyboardId = "org.jyutping.jyutping/.JyutpingInputMethodService"
                                        val defaultKeyboardId = Settings.Secure.getString(navController.context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
                                        defaultKeyboardId == selfKeyboardId
                                }
                        }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                }
        }
        SelectionContainer {
                LazyColumn(
                        contentPadding = PaddingValues(start = 14.dp, top = 8.dp, end = 14.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                        item {
                                SearchField(textState = textState) {
                                        val text = textState.value.trim()
                                        if (text.isEmpty()) {
                                                lexicons.value = emptyList()
                                        } else {
                                                lexicons.value = searchCantoneseLexicons(text)
                                        }
                                        val codePoints = text.codePoints().toArray().filter { it.isIdeographicCodePoint }.distinct()
                                        if (codePoints.isEmpty() || codePoints.size > 9) {
                                                dict1877Lexicons.value = emptyList()
                                                yingWaaLexicons.value = emptyList()
                                                choHokLexicons.value = emptyList()
                                                fanWanLexicons.value = emptyList()
                                                gwongWanLexicons.value = emptyList()
                                        } else {
                                                val characters = codePoints.map { Character.toString(it) }
                                                dict1877Lexicons.value = characters.map { SearchHelper.searchCantoDict1877(it) }.filter { it.isNotEmpty() }
                                                yingWaaLexicons.value = characters.map { SearchHelper.searchYingWaaFanWan(it) }.map { YingWaaFanWan.process(it) }.filter { it.isNotEmpty() }
                                                choHokLexicons.value = characters.map { SearchHelper.searchChoHokYuetYamCitYiu(it) }.filter { it.isNotEmpty() }
                                                fanWanLexicons.value = characters.map { SearchHelper.searchFanWanCuetYiu(it) }.filter { it.isNotEmpty() }
                                                gwongWanLexicons.value = characters.map { SearchHelper.searchGwongWan(it) }.filter { it.isNotEmpty() }
                                        }
                                }
                        }
                        items(lexicons.value) { lexicon ->
                                AnimatedContent(targetState = lexicon) {
                                        CantoneseLexiconView(it)
                                }
                        }
                        items(dict1877Lexicons.value) { lexicon ->
                                AnimatedContent(targetState = lexicon) {
                                        CantoDict1877View(it)
                                }
                        }
                        items(yingWaaLexicons.value) { lexicon ->
                                AnimatedContent(targetState = lexicon) {
                                        YingWaaView(it)
                                }
                        }
                        items(choHokLexicons.value) { lexicon ->
                                AnimatedContent(targetState = lexicon) {
                                        ChoHokView(it)
                                }
                        }
                        items(fanWanLexicons.value) { lexicon ->
                                AnimatedContent(targetState = lexicon) {
                                        FanWanView(it)
                                }
                        }
                        items(gwongWanLexicons.value) { lexicon ->
                                AnimatedContent(targetState = lexicon) {
                                        GwongWanView(it)
                                }
                        }
                        if (isKeyboardEnabled.value.negative) {
                                item {
                                        DisableSelection {
                                                Button(
                                                        onClick = {
                                                                val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                                                navController.context.startActivity(intent)
                                                        },
                                                        shape = CircleShape,
                                                        colors = ButtonDefaults.buttonColors(containerColor = PresetColor.blue, contentColor = Color.White),
                                                        contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
                                                ) {
                                                        Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(space = 14.dp, alignment = Alignment.CenterHorizontally),
                                                                verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                                Icon(
                                                                        imageVector = ImageVector.vectorResource(id = R.drawable.button_settings),
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(22.dp)
                                                                )
                                                                Text(
                                                                        text = stringResource(id = R.string.home_button_enable_keyboard),
                                                                        fontSize = 18.sp,
                                                                        fontWeight = FontWeight.Medium
                                                                )
                                                                Icon(
                                                                        imageVector = ImageVector.vectorResource(id = R.drawable.button_settings),
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(22.dp).alpha(0f)
                                                                )
                                                        }
                                                }
                                        }
                                }
                        } else if (isKeyboardSelected.value.negative) {
                                item {
                                        DisableSelection {
                                                Button(
                                                        onClick = {
                                                                (navController.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
                                                        },
                                                        shape = CircleShape,
                                                        colors = ButtonDefaults.buttonColors(containerColor = PresetColor.blue, contentColor = Color.White),
                                                        contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
                                                ) {
                                                        Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(space = 14.dp, alignment = Alignment.CenterHorizontally),
                                                                verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                                Icon(
                                                                        imageVector = Icons.Outlined.Keyboard,
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(26.dp)
                                                                )
                                                                Text(
                                                                        text = stringResource(id = R.string.home_button_select_keyboard),
                                                                        fontSize = 18.sp,
                                                                        fontWeight = FontWeight.Medium
                                                                )
                                                                Icon(
                                                                        imageVector = Icons.Outlined.Keyboard,
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(26.dp).alpha(0f)
                                                                )
                                                        }
                                                }
                                        }
                                }
                        }
                        item {
                                DisableSelection {
                                        Column(
                                                modifier = Modifier
                                                        .background(color = colorScheme.background, shape = CircleShape)
                                                        .fillMaxWidth()
                                        ) {
                                                NavigationLabel(
                                                        icon = Icons.Outlined.Info,
                                                        text = stringResource(id = R.string.home_label_tts)
                                                ) {
                                                        navController.navigate(route = Screen.TextToSpeech.route)
                                                }
                                        }
                                }
                        }
                        item {
                                TextCard(
                                        indicator = "#",
                                        indicatorColor = AppleColor.green,
                                        heading = stringResource(id = R.string.guide_abbreviated_input_heading),
                                        content = stringResource(id = R.string.guide_abbreviated_input_row1),
                                        subContent = stringResource(id = R.string.guide_abbreviated_input_row2)
                                )
                        }
                        item {
                                TextCard(
                                        indicator = "R",
                                        indicatorColor = AppleColor.red,
                                        heading = stringResource(id = R.string.guide_pinyin_reverse_lookup_heading),
                                        content = stringResource(id = R.string.guide_pinyin_reverse_lookup_body)
                                )
                        }
                        item {
                                TextCard(
                                        indicator = "V",
                                        indicatorColor = AppleColor.blue,
                                        heading = stringResource(id = R.string.guide_cangjie_reverse_lookup_heading),
                                        content = stringResource(id = R.string.guide_cangjie_reverse_lookup_body),
                                        subContent = stringResource(id = R.string.guide_cangjie_reverse_lookup_note)
                                )
                        }
                        item {
                                TextCard(
                                        indicator = "X",
                                        indicatorColor = AppleColor.purple,
                                        heading = stringResource(id = R.string.guide_stroke_reverse_lookup_heading),
                                        content = stringResource(id = R.string.guide_stroke_reverse_lookup_body)
                                )
                        }
                        item {
                                TextCard(
                                        indicator = "＊",
                                        indicatorColor = AppleColor.purple,
                                        heading = stringResource(id = R.string.guide_stroke_reverse_lookup_examples),
                                        content = "w = 橫(waang)\ns = 豎(syu)\na = 撇\nd = 點(dim)\nz = 折(zit)",
                                        shouldMonospaceContent = true
                                )
                        }
                        item {
                                TextCard(
                                        indicator = "Q",
                                        indicatorColor = AppleColor.indigo,
                                        heading = stringResource(id = R.string.guide_structure_reverse_lookup_heading),
                                        content = stringResource(id = R.string.guide_structure_reverse_lookup_body)
                                )
                        }
                        item {
                                TextCard(
                                        indicator = "6",
                                        indicatorColor = AppleColor.orange,
                                        heading = stringResource(id = R.string.guide_tones_input_heading),
                                        content = stringResource(id = R.string.guide_tones_input_body),
                                        subContent = stringResource(id = R.string.guide_tones_input_examples),
                                        shouldMonospaceContent = true
                                )
                        }
                        item {
                                DisableSelection {
                                        Column(
                                                modifier = Modifier
                                                        .background(color = colorScheme.background, shape = RoundedCornerShape(16.dp))
                                                        .fillMaxWidth()
                                        ) {
                                                NavigationLabel(
                                                        icon = Icons.Outlined.Info,
                                                        text = stringResource(id = R.string.home_label_more_introductions)
                                                ) {
                                                        navController.navigate(route = Screen.Introductions.route)
                                                }
                                                if (BuildConfig.DEBUG) {
                                                        // TODO: Enhance Display Language Switching
                                                        EnhancedHorizontalDivider()
                                                        NavigationLabel(
                                                                icon = Icons.Outlined.Public,
                                                                text = stringResource(id = R.string.home_label_display_languages)
                                                        ) {
                                                                navController.navigate(route = Screen.DisplayLanguages.route)
                                                        }
                                                }
                                                EnhancedHorizontalDivider()
                                                NavigationLabel(
                                                        icon = Icons.Outlined.Topic,
                                                        text = stringResource(id = R.string.home_label_input_memory)
                                                ) {
                                                        navController.navigate(route = Screen.InputMemory.route)
                                                }
                                        }
                                }
                        }
                }
        }
}
