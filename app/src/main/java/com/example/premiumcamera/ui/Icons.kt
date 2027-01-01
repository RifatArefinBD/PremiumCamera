package com.example.premiumcamera.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.tint
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.premiumcamera.R

/**
 * Centralized icon system using Material Icons (vector-based, crisp on all devices).
 * No emojis or raster PNGs used for UI icons – guarantees sharp rendering on old low-density screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
object Icons {

    // -----------------------------------------------------------------
    // Core camera icons
    // -----------------------------------------------------------------
    @Composable
    fun CameraIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Camera,
            contentDescription = "Camera",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun FlashOnIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.FlashOn,
            contentDescription = "Flash On",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun FlashOffIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.FlashOff,
            contentDescription = "Flash Off",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun FlashAutoIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.FlashAuto,
            contentDescription = "Flash Auto",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun ZoomInIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.ZoomIn,
            contentDescription = "Zoom In",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun ZoomOutIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.ZoomOut,
            contentDescription = "Zoom Out",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun LockIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Lock",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun LockOpenIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.LockOpen,
            contentDescription = "Unlock",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun ExposureIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Exposure,
            contentDescription = "Exposure",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun SettingsIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun GalleryIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.PhotoLibrary,
            contentDescription = "Gallery",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun SaveIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Save,
            contentDescription = "Save",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun UndoIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Undo,
            contentDescription = "Undo",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun FilterIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.FilterList,
            contentDescription = "Filter",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun NightLightIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.NightLight,
            contentDescription = "Night",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun HdrIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.HdrOn,
            contentDescription = "HDR",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun PortraitIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Portrait,
            contentDescription = "Portrait",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun VideoCameraIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Videocam,
            contentDescription = "Video",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun QrCodeIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.QrCodeScanner,
            contentDescription = "QR Scanner",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun ShareIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "Share",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun CloseIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun BackIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun InfoIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Info",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun StarIcon(modifier: Modifier = Modifier, filled: Boolean = false, tint: Color? = null) {
        Icon(
            imageVector = if (filled) Icons.Default.Star else Icons.Default.StarBorder,
            contentDescription = if (filled) "Favorite" else "Not Favorite",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun EditIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Edit",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun RefreshIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Refresh",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun CropIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Crop,
            contentDescription = "Crop",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun RotateIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.RotateLeft,
            contentDescription = "Rotate",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun BrightnessIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Brightness6,
            contentDescription = "Brightness",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun ContrastIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Contrast,
            contentDescription = "Contrast",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun SaturationIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Saturation,
            contentDescription = "Saturation",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun SharpenIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Sharpness,
            contentDescription = "Sharpness",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun VignetteIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Vignette,
            contentDescription = "Vignette",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun GrainIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Grain,
            contentDescription = "Grain",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun CurveIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.ShowChart,
            contentDescription = "Curves",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun ResetIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Restore,
            contentDescription = "Reset",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun TrimIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Trim,
            contentDescription = "Trim",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun PlayIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Play",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun PauseIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Pause,
            contentDescription = "Pause",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun StopIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.Stop,
            contentDescription = "Stop",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun RecordIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.RecordVoiceOver,
            contentDescription = "Record",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun SwitchCameraIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.SwitchCamera,
            contentDescription = "Switch Camera",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    @Composable
    fun FlashlightIcon(modifier: Modifier = Modifier, tint: Color? = null) {
        Icon(
            imageVector = Icons.Default.FlashlightOn,
            contentDescription = "Screen Flash",
            modifier = modifier.size(24.dp),
            tint = tint ?: LocalContentColor.current
        )
    }

    // -----------------------------------------------------------------
    // IconButton wrappers with haptic feedback support
    // -----------------------------------------------------------------
    @Composable
    fun HapticIconButton(
        onClick: () -> Unit,
        icon: @Composable (() -> Unit),
        modifier: Modifier = Modifier,
        enabled: Boolean = true
    ) {
        IconButton(
            onClick = { onClick() },
            modifier = modifier,
            enabled = enabled
        ) {
            icon()
        }
    }

    // -----------------------------------------------------------------
    // Helper: tinted image vector with cache for performance
    // -----------------------------------------------------------------
    @Composable
    fun TintedIcon(
        imageVector: androidx.compose.ui.graphics.vector.ImageVector,
        contentDescription: String?,
        modifier: Modifier = Modifier,
        tint: Color? = null,
        size: Dp = 24.dp
    ) {
        val color = remember { tint ?: LocalContentColor.current }
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier.size(size),
            tint = color
        )
    }
}

/** Extension to apply a color filter to a painter for older device compatibility. */
fun androidx.compose.ui.graphics.Painter.tinted(color: Color): androidx.compose.ui.graphics.Painter =
    this.tint(ColorFilter.tint(color))
