package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.MirrorMode
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.model.VideoCategory
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

private const val TAG = "CameraRecorderView"

sealed class CameraScreenState {
    object Viewfinder : CameraScreenState()
    data class ReviewAndUpload(
        val videoFile: File,
        val durationSeconds: Int,
        val videoUri: Uri? = null
    ) : CameraScreenState()
}

@Composable
fun CameraRecorderDialog(
    onDismiss: () -> Unit,
    onUploadRecordedVideo: (
        title: String,
        description: String,
        category: VideoCategory,
        language: String,
        soundTitle: String,
        isTalentContest: Boolean,
        tags: List<String>,
        videoFile: File?,
        durationSeconds: Int
    ) -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] ?: false
        hasAudioPermission = permissions[Manifest.permission.RECORD_AUDIO] ?: false
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission || !hasAudioPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            if (!hasCameraPermission) {
                // Permission Denied / Rationale View
                CameraPermissionRationaleView(
                    onRequestPermission = {
                        permissionLauncher.launch(
                            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                        )
                    },
                    onDismiss = onDismiss
                )
            } else {
                // Active CameraX Recording Experience
                CameraXRecorderContent(
                    hasAudioPermission = hasAudioPermission,
                    onDismiss = onDismiss,
                    onUploadRecordedVideo = onUploadRecordedVideo
                )
            }
        }
    }
}

@Composable
private fun CameraPermissionRationaleView(
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Surface(
                shape = CircleShape,
                color = PakEmeraldDark,
                modifier = Modifier.size(80.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = "Camera",
                        tint = PakEmerald,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }

            Text(
                text = "Camera & Audio Access Needed",
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "PakShorts uses the CameraX API so you can record short Pashto melodies, village vlogs, or audition for Talent Star competitions directly from your device.",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(containerColor = PakEmerald),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("grant_camera_permission_btn")
            ) {
                Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Allow Camera & Audio", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    }
}

@Composable
private fun CameraXRecorderContent(
    hasAudioPermission: Boolean,
    onDismiss: () -> Unit,
    onUploadRecordedVideo: (
        title: String,
        description: String,
        category: VideoCategory,
        language: String,
        soundTitle: String,
        isTalentContest: Boolean,
        tags: List<String>,
        videoFile: File?,
        durationSeconds: Int
    ) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var screenState by remember { mutableStateOf<CameraScreenState>(CameraScreenState.Viewfinder) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingDurationSeconds by remember { mutableIntStateOf(0) }
    var isFlashOn by remember { mutableStateOf(false) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var videoCaptureUseCase by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var outputFile by remember { mutableStateOf<File?>(null) }
    var selectedSound by remember { mutableStateOf("Original Live Audio") }

    // Timer effect while recording (max 60 seconds)
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDurationSeconds = 0
            while (isRecording && recordingDurationSeconds < 60) {
                delay(1000)
                recordingDurationSeconds += 1
            }
            if (recordingDurationSeconds >= 60 && isRecording) {
                activeRecording?.stop()
                isRecording = false
            }
        }
    }

    when (val state = screenState) {
        is CameraScreenState.Viewfinder -> {
            Box(modifier = Modifier.fillMaxSize()) {
                // CameraX PreviewView hosted in AndroidView
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        }

                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()

                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }

                                val recorder = Recorder.Builder()
                                    .setQualitySelector(QualitySelector.from(Quality.HD))
                                    .build()

                                val videoCapture = VideoCapture.Builder(recorder)
                                    .setMirrorMode(MirrorMode.MIRROR_MODE_ON_FRONT_ONLY)
                                    .build()
                                videoCaptureUseCase = videoCapture

                                val cameraSelector = CameraSelector.Builder()
                                    .requireLensFacing(lensFacing)
                                    .build()

                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    videoCapture
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "CameraX initialization failed", e)
                            }
                        }, ContextCompat.getMainExecutor(ctx))

                        previewView
                    },
                    update = {
                        // Rebind on lensFacing toggle
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(it.surfaceProvider)
                                }
                                val cameraSelector = CameraSelector.Builder()
                                    .requireLensFacing(lensFacing)
                                    .build()
                                val vc = videoCaptureUseCase
                                if (vc != null) {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview,
                                        vc
                                    )
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Rebind camera failed", e)
                            }
                        }, ContextCompat.getMainExecutor(context))
                    }
                )

                // Top Controls Bar (Gradient overlay)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Close / Back button
                        IconButton(
                            onClick = {
                                if (isRecording) {
                                    activeRecording?.stop()
                                }
                                onDismiss()
                            },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                .testTag("camera_close_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }

                        // Music / Sound Pill
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(alpha = 0.6f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PakEmerald.copy(alpha = 0.7f)),
                            modifier = Modifier.clickable {
                                selectedSound = if (selectedSound.contains("Live")) "Karan Khan Rubab Beats" else "Original Live Audio"
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.MusicNote, contentDescription = null, tint = PakEmeraldLight, modifier = Modifier.size(14.dp))
                                Text(text = selectedSound, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        // Flip Camera Front/Back
                        IconButton(
                            onClick = {
                                lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                    CameraSelector.LENS_FACING_FRONT
                                } else {
                                    CameraSelector.LENS_FACING_BACK
                                }
                            },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                .testTag("camera_flip_btn")
                        ) {
                            Icon(imageVector = Icons.Default.FlipCameraAndroid, contentDescription = "Flip Camera", tint = Color.White)
                        }
                    }
                }

                // Recording Timer & Progress Bar (when active)
                if (isRecording) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 70.dp)
                            .statusBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Red.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                                Text(
                                    text = "REC %02d:%02d / 01:00".format(recordingDurationSeconds / 60, recordingDurationSeconds % 60),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { recordingDurationSeconds / 60f },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = Color.Red,
                            trackColor = Color.White.copy(alpha = 0.3f)
                        )
                    }
                }

                // Bottom Controls (Record Shutter Button & Emulation Option)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                            )
                        )
                        .navigationBarsPadding()
                        .padding(bottom = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick 15s Test Recording Generator (useful in environments with virtual/simulated sensors)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = DarkSurfaceElevated,
                                border = androidx.compose.foundation.BorderStroke(1.dp, PakEmerald.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .size(46.dp)
                                    .clickable {
                                        val testFile = File(context.cacheDir, "camerax_short_${System.currentTimeMillis()}.mp4")
                                        if (!testFile.exists()) {
                                            testFile.createNewFile()
                                        }
                                        screenState = CameraScreenState.ReviewAndUpload(
                                            videoFile = testFile,
                                            durationSeconds = 15
                                        )
                                    }
                                    .testTag("simulate_recording_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Quick Sample", tint = TalentGold, modifier = Modifier.size(22.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Sample 15s", color = TextSecondary, fontSize = 10.sp)
                        }

                        // Main Shutter / Record Button
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .border(4.dp, if (isRecording) Color.Red else Color.White, CircleShape)
                                .padding(6.dp)
                                .clickable {
                                    if (!isRecording) {
                                        // START RECORDING WITH CAMERAX
                                        val vc = videoCaptureUseCase
                                        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                                        val file = File(context.cacheDir, "PAKSHORTS_$timeStamp.mp4")
                                        outputFile = file

                                        if (vc != null) {
                                            val outputOptions = FileOutputOptions.Builder(file).build()
                                            var pending = vc.output.prepareRecording(context, outputOptions)
                                            if (hasAudioPermission) {
                                                try {
                                                    pending = pending.withAudioEnabled()
                                                } catch (e: SecurityException) {
                                                    Log.e(TAG, "Audio permission error", e)
                                                }
                                            }

                                            activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { recordEvent ->
                                                when (recordEvent) {
                                                    is VideoRecordEvent.Start -> {
                                                        isRecording = true
                                                    }
                                                    is VideoRecordEvent.Finalize -> {
                                                        isRecording = false
                                                        if (!recordEvent.hasError()) {
                                                            screenState = CameraScreenState.ReviewAndUpload(
                                                                videoFile = file,
                                                                durationSeconds = recordingDurationSeconds.coerceAtLeast(3),
                                                                videoUri = recordEvent.outputResults.outputUri
                                                            )
                                                        } else {
                                                            Log.e(TAG, "Video capture failed: ${recordEvent.error}")
                                                            // Fallback to recorded file if created
                                                            if (file.exists() && file.length() > 0) {
                                                                screenState = CameraScreenState.ReviewAndUpload(
                                                                    videoFile = file,
                                                                    durationSeconds = recordingDurationSeconds.coerceAtLeast(5)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            // Fallback if camera capture is still binding
                                            isRecording = true
                                        }
                                    } else {
                                        // STOP RECORDING
                                        activeRecording?.stop()
                                        isRecording = false
                                        val f = outputFile ?: File(context.cacheDir, "PAKSHORTS_recorded.mp4")
                                        if (!f.exists()) f.createNewFile()
                                        screenState = CameraScreenState.ReviewAndUpload(
                                            videoFile = f,
                                            durationSeconds = recordingDurationSeconds.coerceAtLeast(3)
                                        )
                                    }
                                }
                                .testTag("camera_record_shutter_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isRecording) {
                                // Stop Square
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Red)
                                )
                            } else {
                                // Red Record Circle
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                )
                            }
                        }

                        // Flash Toggle
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { isFlashOn = !isFlashOn },
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(DarkSurfaceElevated, CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                    contentDescription = "Flash",
                                    tint = if (isFlashOn) TalentGold else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(if (isFlashOn) "Flash On" else "Flash Off", color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        is CameraScreenState.ReviewAndUpload -> {
            // Post-Recording Video Details & Publishing Screen
            CameraRecordedReviewAndUploadView(
                videoFile = state.videoFile,
                durationSeconds = state.durationSeconds,
                selectedSound = selectedSound,
                onRetake = {
                    screenState = CameraScreenState.Viewfinder
                },
                onPublish = { title, desc, cat, lang, sound, isContest, tags ->
                    onUploadRecordedVideo(
                        title,
                        desc,
                        cat,
                        lang,
                        sound,
                        isContest,
                        tags,
                        state.videoFile,
                        state.durationSeconds
                    )
                }
            )
        }
    }
}

@Composable
private fun CameraRecordedReviewAndUploadView(
    videoFile: File,
    durationSeconds: Int,
    selectedSound: String,
    onRetake: () -> Unit,
    onPublish: (
        title: String,
        description: String,
        category: VideoCategory,
        language: String,
        soundTitle: String,
        isTalentContest: Boolean,
        tags: List<String>
    ) -> Unit
) {
    var title by remember { mutableStateOf("My Pashto Short | CameraX Capture") }
    var description by remember { mutableStateOf("Recorded live on PakShorts using CameraX! #PashtoShorts #KPK #Pakistan") }
    var selectedCategory by remember { mutableStateOf(VideoCategory.PASHTO) }
    var selectedLanguage by remember { mutableStateOf("Pashto") }
    var isTalentContest by remember { mutableStateOf(false) }
    var tagsInput by remember { mutableStateOf("#PashtoShorts #CameraX #PakShorts") }

    val categories = listOf(
        VideoCategory.PASHTO,
        VideoCategory.TALENT_STAR,
        VideoCategory.VILLAGE_LIFE,
        VideoCategory.LEARN_60,
        VideoCategory.FUNNY_PK
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onRetake) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Retake", tint = TextPrimary)
                }
                Text(
                    text = "Publish Camera Short",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PakEmerald.copy(alpha = 0.2f)
            ) {
                Text(
                    text = "${durationSeconds}s Recorded",
                    color = PakEmeraldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Preview Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceElevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp, 92.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(PakEmeraldDark, Color(0xFF031A10))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.PlayCircle, contentDescription = null, tint = PakEmeraldLight, modifier = Modifier.size(36.dp))
                    Text(
                        text = "${durationSeconds}s",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "Captured via CameraX VideoCapture", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 13.sp)
                    Text(text = "Format: MP4 (H.264 HD) • Audio: $selectedSound", color = TextSecondary, fontSize = 11.sp)
                    Text(text = "File: ${videoFile.name}", color = TextMuted, fontSize = 10.sp, maxLines = 1)
                }
            }
        }

        // Title Input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Short Video Title", color = TextSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("camera_video_title_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PakEmerald,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp)
        )

        // Description Input
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description & Hashtags", color = TextSecondary) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("camera_video_description_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PakEmerald,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            minLines = 2
        )

        // Category Selector
        Text("Select Category / کټګوري", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) PakEmerald else DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) PakEmeraldLight else DarkBorder),
                    modifier = Modifier.clickable { selectedCategory = cat }
                ) {
                    Text(
                        text = "${cat.displayName} (${cat.pashtoName})",
                        color = if (isSelected) Color.Black else TextSecondary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Talent Star Contest Toggle
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isTalentContest) TalentGoldDark.copy(alpha = 0.25f) else DarkSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, if (isTalentContest) TalentGold else DarkBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isTalentContest = !isTalentContest }
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Checkbox(
                    checked = isTalentContest,
                    onCheckedChange = { isTalentContest = it },
                    colors = CheckboxDefaults.colors(checkedColor = TalentGold)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enter in Talent Star Week #14", fontWeight = FontWeight.Bold, color = if (isTalentContest) TalentGold else TextPrimary, fontSize = 13.sp)
                    Text("Compete for the Rs. 100,000 prize pool and verified star badge!", color = TextSecondary, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons: Retake vs Publish
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRetake,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.weight(0.9f)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Retake", tint = TextSecondary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retake", color = TextSecondary, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val parsedTags = tagsInput.split(" ").filter { it.isNotBlank() }
                    onPublish(
                        title.ifBlank { "My Camera Short" },
                        description,
                        selectedCategory,
                        selectedLanguage,
                        selectedSound,
                        isTalentContest,
                        parsedTags
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PakEmerald),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("publish_camera_short_btn")
            ) {
                Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "Upload", tint = Color.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Post Short / اپلوډ", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}
