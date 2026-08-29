package com.sonexa.admin.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonexa.admin.ui.components.SpotifyPageHeader
import com.sonexa.admin.ui.components.SpotifyPrimaryButton
import com.sonexa.admin.ui.components.SpotifySectionCard
import com.sonexa.admin.ui.theme.AdminBg
import com.sonexa.admin.ui.theme.AdminBorder
import com.sonexa.admin.ui.theme.AdminCard
import com.sonexa.admin.ui.theme.AdminGreen
import com.sonexa.admin.ui.theme.AdminInput
import com.sonexa.admin.ui.theme.AdminMuted
import com.sonexa.admin.ui.theme.AdminPurple
import com.sonexa.admin.ui.theme.AdminPurpleLight
import com.sonexa.admin.ui.theme.AdminText
import com.sonexa.admin.ui.viewmodel.AdminUploadViewModel

private val FieldBg = AdminInput
private val FieldBorder = AdminBorder
private val HintColor = Color(0xFF7C8294)

private val UploadSteps = listOf("Details", "Audio", "Artwork", "Review")

@Composable
fun AdminUploadScreen(
    embedded: Boolean = false,
    onBack: () -> Unit,
    onUploaded: () -> Unit,
    viewModel: AdminUploadViewModel = viewModel()
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }
    var releaseType by remember { mutableStateOf("Single") }
    var releaseDate by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Pop") }
    var subgenre by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("English") }
    var explicit by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var trending by remember { mutableStateOf(false) }
    var audioUri by remember { mutableStateOf<Uri?>(null) }
    var coverUri by remember { mutableStateOf<Uri?>(null) }
    val busy by viewModel.busy.collectAsState()
    val message by viewModel.message.collectAsState()

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        if (it != null) audioUri = it
    }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        if (it != null) coverUri = it
    }

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    fun goNext() {
        when (step) {
            0 -> {
                if (title.isBlank()) {
                    Toast.makeText(context, "Title is required", Toast.LENGTH_SHORT).show()
                    return
                }
                step = 1
            }
            1 -> {
                if (audioUri == null) {
                    Toast.makeText(context, "Pick an audio file", Toast.LENGTH_SHORT).show()
                    return
                }
                step = 2
            }
            2 -> step = 3
            3 -> {
                val audio = audioUri ?: return
                val albumTitle = album.trim().ifBlank {
                    if (releaseType.equals("Single", true)) "Singles" else releaseType
                }
                viewModel.upload(
                    audioUri = audio,
                    coverUri = coverUri,
                    title = title.trim(),
                    artistName = artist.trim().ifBlank { "Unknown Artist" },
                    albumTitle = albumTitle,
                    trending = trending,
                    genre = genre.trim().ifBlank { null },
                    subgenre = subgenre.trim().ifBlank { null },
                    language = language.trim().ifBlank { null },
                    explicit = explicit,
                    description = description.trim().ifBlank { null },
                    tags = tags.trim().ifBlank { null },
                    releaseType = releaseType,
                    releaseDate = releaseDate.trim().ifBlank { null },
                    onSuccess = onUploaded
                )
            }
        }
    }

    Column(
        modifier = if (embedded) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxSize()
                .background(AdminBg)
        }
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (embedded) 0.dp else 20.dp)
                .padding(top = if (embedded) 0.dp else 8.dp, bottom = 16.dp)
        ) {
            if (!embedded) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AdminText)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            SpotifyPageHeader(
                title = "Upload a Song",
                subtitle = "Share your music with the world.",
                compact = embedded
            )
            Spacer(modifier = Modifier.height(20.dp))
            UploadStepper(current = step, steps = UploadSteps)
            Spacer(modifier = Modifier.height(22.dp))

            when (step) {
                0 -> DetailsStep(
                    title = title,
                    onTitle = { if (it.length <= 100) title = it },
                    artist = artist,
                    onArtist = { if (it.length <= 100) artist = it },
                    album = album,
                    onAlbum = { if (it.length <= 100) album = it },
                    releaseType = releaseType,
                    onReleaseType = { releaseType = it },
                    releaseDate = releaseDate,
                    onReleaseDate = { releaseDate = it },
                    genre = genre,
                    onGenre = { genre = it },
                    subgenre = subgenre,
                    onSubgenre = { subgenre = it },
                    language = language,
                    onLanguage = { language = it },
                    explicit = explicit,
                    onExplicit = { explicit = it },
                    description = description,
                    onDescription = { if (it.length <= 1000) description = it },
                    tags = tags,
                    onTags = { tags = it }
                )
                1 -> AudioStep(
                    audioUri = audioUri,
                    onPick = { audioPicker.launch("audio/*") }
                )
                2 -> ArtworkStep(
                    coverUri = coverUri,
                    onPick = { coverPicker.launch("image/*") }
                )
                else -> ReviewStep(
                    title = title,
                    artist = artist,
                    album = album,
                    releaseType = releaseType,
                    releaseDate = releaseDate,
                    genre = genre,
                    subgenre = subgenre,
                    language = language,
                    explicit = explicit,
                    description = description,
                    tags = tags,
                    hasAudio = audioUri != null,
                    hasCover = coverUri != null,
                    trending = trending,
                    onTrending = { trending = it }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (embedded) 0.dp else 20.dp)
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 0) {
                Box(
                    modifier = Modifier
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AdminCard)
                        .border(1.dp, AdminBorder, RoundedCornerShape(14.dp))
                        .clickable(enabled = !busy) { step -= 1 }
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Back", color = AdminText, fontWeight = FontWeight.SemiBold)
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                if (busy) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AdminPurple.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    }
                } else {
                    SpotifyPrimaryButton(
                        text = if (step == 3) "Upload to Sonexa" else "Save and Continue",
                        icon = if (step == 3) Icons.Default.CloudUpload else Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = ::goNext
                    )
                }
            }
        }
    }
}

@Composable
private fun UploadStepper(current: Int, steps: List<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, _ ->
                val done = index < current
                val selected = index == current
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                selected -> AdminPurple
                                done -> AdminGreen
                                else -> AdminCard
                            }
                        )
                        .border(1.dp, if (selected || done) Color.Transparent else AdminBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (done) {
                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    } else {
                        Text("${index + 1}", color = if (selected) Color.White else AdminMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (index < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .padding(horizontal = 6.dp)
                            .background(if (index < current) AdminPurple else AdminBorder)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, label ->
                Text(
                    label,
                    fontSize = 11.sp,
                    color = if (index == current) AdminPurpleLight else AdminMuted,
                    fontWeight = if (index == current) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    textAlign = when (index) {
                        0 -> TextAlign.Start
                        steps.lastIndex -> TextAlign.End
                        else -> TextAlign.Center
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailsStep(
    title: String,
    onTitle: (String) -> Unit,
    artist: String,
    onArtist: (String) -> Unit,
    album: String,
    onAlbum: (String) -> Unit,
    releaseType: String,
    onReleaseType: (String) -> Unit,
    releaseDate: String,
    onReleaseDate: (String) -> Unit,
    genre: String,
    onGenre: (String) -> Unit,
    subgenre: String,
    onSubgenre: (String) -> Unit,
    language: String,
    onLanguage: (String) -> Unit,
    explicit: Boolean,
    onExplicit: (Boolean) -> Unit,
    description: String,
    onDescription: (String) -> Unit,
    tags: String,
    onTags: (String) -> Unit
) {
    SpotifySectionCard(title = "Release details") {
        UploadTextField(
            value = title,
            onValueChange = onTitle,
            label = "Title",
            placeholder = "Enter song title",
            leadingIcon = Icons.Default.Title,
            counter = "${title.length}/100"
        )
        Spacer(modifier = Modifier.height(14.dp))
        UploadTextField(
            value = artist,
            onValueChange = onArtist,
            label = "Artist Name",
            placeholder = "Enter artist name",
            leadingIcon = Icons.Default.PersonOutline,
            counter = "${artist.length}/100"
        )
        Spacer(modifier = Modifier.height(14.dp))
        UploadTextField(
            value = album,
            onValueChange = onAlbum,
            label = "Album name (optional)",
            placeholder = "Enter album name",
            leadingIcon = Icons.Default.Album,
            counter = "${album.length}/100"
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                UploadDropdown(
                    label = "Release Type",
                    value = releaseType,
                    options = listOf("Single", "Album", "EP", "Live"),
                    icon = Icons.Outlined.TrackChanges,
                    onSelect = onReleaseType
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                UploadTextField(
                    value = releaseDate,
                    onValueChange = onReleaseDate,
                    label = "Release Date",
                    placeholder = "YYYY-MM-DD",
                    leadingIcon = Icons.Outlined.CalendarMonth,
                    counter = null
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                UploadDropdown(
                    label = "Genre",
                    value = genre,
                    options = listOf("Pop", "Hip-Hop", "R&B", "Rock", "Electronic", "Indie", "Classical", "Other"),
                    icon = Icons.Default.MusicNote,
                    onSelect = onGenre
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                UploadTextField(
                    value = subgenre,
                    onValueChange = onSubgenre,
                    label = "Subgenre",
                    placeholder = "Optional",
                    leadingIcon = Icons.Default.MusicNote,
                    counter = null
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        UploadDropdown(
            label = "Language",
            value = language,
            options = listOf("English", "Hindi", "Spanish", "French", "Korean", "Japanese", "Other"),
            icon = Icons.Default.Language,
            onSelect = onLanguage
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Explicit content", fontSize = 13.sp, color = AdminMuted, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = explicit,
                onClick = { onExplicit(true) },
                colors = RadioButtonDefaults.colors(selectedColor = AdminPurpleLight)
            )
            Text("Yes", color = AdminText, modifier = Modifier.clickable { onExplicit(true) })
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(
                selected = !explicit,
                onClick = { onExplicit(false) },
                colors = RadioButtonDefaults.colors(selectedColor = AdminPurpleLight)
            )
            Text("No", color = AdminText, modifier = Modifier.clickable { onExplicit(false) })
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    SpotifySectionCard(title = "More options") {
        UploadTextField(
            value = description,
            onValueChange = onDescription,
            label = "Description",
            placeholder = "Tell listeners about this release",
            leadingIcon = Icons.Default.Edit,
            counter = "${description.length}/1000",
            singleLine = false,
            minLines = 4
        )
        Spacer(modifier = Modifier.height(14.dp))
        UploadTextField(
            value = tags,
            onValueChange = onTags,
            label = "Tags",
            placeholder = "love, chill, vibes, pop",
            leadingIcon = Icons.Default.MusicNote,
            counter = null
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text("Up to 10 tags, comma separated", fontSize = 11.sp, color = HintColor)
    }
}

@Composable
private fun AudioStep(audioUri: Uri?, onPick: () -> Unit) {
    SpotifySectionCard(title = "Audio file") {
        UploadPickCard(
            modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp),
            icon = Icons.Default.AudioFile,
            title = if (audioUri != null) "Audio selected" else "Upload audio file",
            subtitle = "MP3, M4A up to 100MB",
            selected = audioUri != null,
            onClick = onPick,
            buttonLabel = "Choose File"
        )
    }
}

@Composable
private fun ArtworkStep(coverUri: Uri?, onPick: () -> Unit) {
    SpotifySectionCard(title = "Cover art") {
        UploadPickCard(
            modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp),
            icon = Icons.Default.Image,
            title = if (coverUri != null) "Cover selected" else "Upload cover art (optional)",
            subtitle = "JPG, PNG up to 10MB",
            selected = coverUri != null,
            onClick = onPick,
            buttonLabel = "Choose File"
        )
    }
}

@Composable
private fun ReviewStep(
    title: String,
    artist: String,
    album: String,
    releaseType: String,
    releaseDate: String,
    genre: String,
    subgenre: String,
    language: String,
    explicit: Boolean,
    description: String,
    tags: String,
    hasAudio: Boolean,
    hasCover: Boolean,
    trending: Boolean,
    onTrending: (Boolean) -> Unit
) {
    SpotifySectionCard(title = "Review") {
        ReviewLine("Title", title)
        ReviewLine("Artist", artist.ifBlank { "Unknown Artist" })
        ReviewLine("Album", album.ifBlank { "—" })
        ReviewLine("Release", "$releaseType ${releaseDate.ifBlank { "" }}".trim())
        ReviewLine("Genre", listOf(genre, subgenre).filter { it.isNotBlank() }.joinToString(" / ").ifBlank { "—" })
        ReviewLine("Language", language)
        ReviewLine("Explicit", if (explicit) "Yes" else "No")
        ReviewLine("Audio", if (hasAudio) "Ready" else "Missing")
        ReviewLine("Artwork", if (hasCover) "Attached" else "Optional — skipped")
        if (description.isNotBlank()) ReviewLine("Description", description.take(120))
        if (tags.isNotBlank()) ReviewLine("Tags", tags)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(FieldBg)
                .border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                .clickable { onTrending(!trending) }
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Mark trending", fontWeight = FontWeight.SemiBold, color = AdminText)
                Text("Show on Home trending rails", fontSize = 12.sp, color = AdminMuted)
            }
            Text(if (trending) "ON" else "OFF", color = if (trending) AdminGreen else AdminMuted, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ReviewLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = AdminMuted, fontSize = 13.sp)
        Text(
            value,
            color = AdminText,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 16.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun UploadPickCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    buttonLabel: String = "Choose File"
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(FieldBg)
            .border(
                width = 1.dp,
                color = if (selected) AdminPurpleLight.copy(alpha = 0.7f) else FieldBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(58.dp)) {
            Canvas(modifier = Modifier.size(58.dp)) {
                drawCircle(
                    color = AdminPurpleLight.copy(alpha = 0.55f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(AdminPurple.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = AdminPurpleLight, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(title, color = AdminText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            subtitle,
            color = HintColor,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            softWrap = true,
            modifier = Modifier.fillMaxWidth().heightIn(min = 18.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(AdminPurple.copy(alpha = 0.25f))
                .border(1.dp, AdminPurpleLight.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(buttonLabel, color = AdminPurpleLight, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun UploadDropdown(
    label: String,
    value: String,
    options: List<String>,
    icon: ImageVector,
    onSelect: (String) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 13.sp, color = AdminMuted, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(FieldBg)
                    .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
                    .clickable { open = true }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, null, tint = AdminPurpleLight, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(value, color = AdminText, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Icon(Icons.Default.KeyboardArrowDown, null, tint = AdminMuted)
            }
            DropdownMenu(
                expanded = open,
                onDismissRequest = { open = false },
                containerColor = AdminCard
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = AdminText) },
                        onClick = {
                            onSelect(option)
                            open = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun UploadTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    counter: String?,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 13.sp, color = AdminMuted, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            minLines = minLines,
            placeholder = { Text(placeholder, color = HintColor, fontSize = 15.sp) },
            leadingIcon = {
                Icon(leadingIcon, null, tint = AdminPurpleLight, modifier = Modifier.size(22.dp))
            },
            trailingIcon = {
                if (counter != null) Text(counter, color = HintColor, fontSize = 12.sp)
            },
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                disabledContainerColor = FieldBg,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                cursorColor = AdminPurpleLight,
                focusedTextColor = AdminText,
                unfocusedTextColor = AdminText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, FieldBorder, RoundedCornerShape(14.dp))
        )
    }
}
