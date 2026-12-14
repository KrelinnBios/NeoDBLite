package com.krelinnbios.neodblite.ui.component

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.krelinnbios.neodblite.R
import com.krelinnbios.neodblite.data.AuthRepository
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import com.krelinnbios.neodblite.util.Browser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream

private const val AFDIAN_SUPPORT_URL = "https://ifdian.net/a/krelinnbios"

@Composable
fun SupportProjectDialog(onDismiss: () -> Unit) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var savingCode by remember { mutableStateOf(false) }
    var showWeChatCode by remember { mutableStateOf(false) }

    val saveCode: () -> Unit = {
        if (!savingCode) {
            savingCode = true
            scope.launch {
                try {
                    val saved = withContext(Dispatchers.IO) {
                        runCatching { saveAppreciationCode(context.applicationContext) }.isSuccess
                    }
                    AppToast.show(if (saved) strings.saved else strings.saveImageFailed)
                } finally {
                    savingCode = false
                }
            }
        }
    }
    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) saveCode() else AppToast.show(strings.saveImagePermissionRequired)
    }
    val onSaveCode by rememberUpdatedState {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            storagePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            saveCode()
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.supportProject) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.supportMessage)
                SupportMethodRow(
                    title = strings.supportOnAfdian,
                    icon = R.drawable.ic_support_afdian,
                    onClick = { Browser.open(context, AFDIAN_SUPPORT_URL) }
                )
                SupportMethodRow(
                    title = strings.supportOnWeChat,
                    icon = R.drawable.ic_support_wechat,
                    expanded = showWeChatCode,
                    onClick = { showWeChatCode = !showWeChatCode }
                )
                if (showWeChatCode) {
                    Image(
                        painter = painterResource(R.drawable.appreciation_code),
                        contentDescription = strings.wechatAppreciationCode,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .widthIn(max = 240.dp)
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(MaterialTheme.shapes.small)
                            .pointerInput(Unit) { detectTapGestures(onLongPress = { onSaveCode() }) }
                            .semantics {
                                onLongClick(label = strings.saveImage) {
                                    onSaveCode()
                                    true
                                }
                            }
                    )
                    Text(strings.wechatScanInstruction)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { Browser.open(context, AuthRepository.WEBSITE) },
                shape = CircleShape
            ) { Text(strings.starOnGitHub) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = CircleShape
            ) { Text(strings.close) }
        }
    )
}

@Composable
private fun SupportMethodRow(
    title: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    expanded: Boolean = false
) {
    // Match the PrismSelf support icons in both app themes.
    val iconColor = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        Color(0xFF43B88C)
    } else {
        Color(0xFF2B7A62)
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = RoundedCornerShape(9.dp),
                color = iconColor.copy(alpha = 0.13f),
                contentColor = iconColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(19.dp))
                }
            }
            Text(
                title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            val chevronColor = MaterialTheme.colorScheme.primary
            Canvas(Modifier.size(16.dp).rotate(if (expanded) 90f else 0f)) {
                val chevron = Path().apply {
                    moveTo(size.width * 0.375f, size.height * 0.25f)
                    lineTo(size.width * 0.625f, size.height * 0.5f)
                    lineTo(size.width * 0.375f, size.height * 0.75f)
                }
                drawPath(
                    path = chevron,
                    color = chevronColor,
                    style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

private fun saveAppreciationCode(context: Context) {
    val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.appreciation_code)
        ?: throw IOException("Cannot decode the appreciation code")
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        saveLegacyAppreciationCode(context, bitmap)
        return
    }

    val resolver = context.contentResolver
    val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "NeoDB-Lite-appreciation-code.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
        put(MediaStore.Images.Media.IS_PENDING, 1)
    }
    val uri = resolver.insert(collection, values) ?: throw IOException("Cannot create the gallery image")
    var saved = false
    try {
        val output = resolver.openOutputStream(uri) ?: throw IOException("Cannot open the gallery image")
        bitmap.writePng(output)
        val published = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
        if (resolver.update(uri, published, null, null) != 1) {
            throw IOException("Cannot publish the gallery image")
        }
        saved = true
    } finally {
        if (!saved) runCatching { resolver.delete(uri, null, null) }
    }
}

@Suppress("DEPRECATION")
private fun saveLegacyAppreciationCode(context: Context, bitmap: Bitmap) {
    val pictures = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
    if (!pictures.isDirectory && !pictures.mkdirs()) {
        throw IOException("Cannot create the Pictures directory")
    }
    val image = File.createTempFile("NeoDB-Lite-appreciation-code-", ".png", pictures)
    try {
        bitmap.writePng(image.outputStream())
        MediaScannerConnection.scanFile(context, arrayOf(image.absolutePath), arrayOf("image/png"), null)
    } catch (error: Exception) {
        image.delete()
        throw error
    }
}

private fun Bitmap.writePng(output: OutputStream) {
    output.use {
        if (!compress(Bitmap.CompressFormat.PNG, 100, it)) {
            throw IOException("Cannot write the appreciation code")
        }
    }
}
