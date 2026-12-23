package com.krelinnbios.neodblite.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.krelinnbios.neodblite.data.model.Category
import com.krelinnbios.neodblite.data.model.ItemBrief
import com.krelinnbios.neodblite.data.model.MarkSchema
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import com.krelinnbios.neodblite.ui.theme.ratingStar
import com.krelinnbios.neodblite.util.Format

@Composable
internal fun SearchFieldSurface(
    modifier: Modifier = Modifier,
    focused: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
    // 全站搜索框以 50 dp 为基准，大字号时同步增加高度。
    val height = maxOf(50.dp, with(density) { lineHeight.toDp() } + 20.dp)
    Surface(
        modifier = modifier.fillMaxWidth().height(height),
        shape = MaterialTheme.shapes.small,
        color = Color.Transparent,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, if (focused) colors.primary else colors.outline.copy(alpha = 0.35f)),
        content = content
    )
}

/** 搜索输入区域共用字体、光标和占位文字的垂直对齐。 */
@Composable
internal fun SearchFieldInput(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.bodyLarge.centeredControlLabel()
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = style.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.text.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = style,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ErrorBox(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
            if (onRetry != null) {
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRetry, shape = CircleShape) {
                    Text(LocalAppStrings.current.retry)
                }
            }
        }
    }
}

@Composable
fun EmptyBox(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private val CenteredKeyboardArrowRight: ImageVector by lazy {
    ImageVector.Builder(
        name = "CenteredKeyboardArrowRight",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = true
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(8.295f, 16.59f)
            lineTo(12.875f, 12.0f)
            lineTo(8.295f, 7.41f)
            lineTo(9.705f, 6.0f)
            lineTo(15.705f, 12.0f)
            lineTo(9.705f, 18.0f)
            close()
        }
    }.build()
}

/** 通用的行尾展开/进入箭头，默认向右，展开时以几何中心平滑旋转向下，避免上下偏移。 */
@Composable
fun DisclosureArrow(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        label = "disclosureArrowRotation"
    )
    Icon(
        imageVector = CenteredKeyboardArrowRight,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.rotate(rotation)
    )
}

/** 封面图，固定圆角与占位底色。 */
@Composable
fun CoverImage(url: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (!url.isNullOrBlank()) {
            val context = LocalContext.current
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** 只读评分星（NeoDB 评分 0~10，对应 5 星，半星粒度）。 */
@Composable
fun RatingStars(rating: Double?, modifier: Modifier = Modifier) {
    val grade = ((rating ?: 0.0)).coerceIn(0.0, 10.0)
    val fullStars = (grade / 2).toInt()
    val hasHalf = (grade - fullStars * 2) >= 1.0
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { index ->
            val icon = when {
                index < fullStars -> Icons.Filled.Star
                index == fullStars && hasHalf -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Filled.StarBorder
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ratingStar,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** 发现页网格卡片：封面优先 + 标题 + 评分星。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ItemGridCard(
    item: ItemBrief,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        CoverImage(
            url = item.coverImageUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.bestTitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        // 有评分才显示星，未评分留空避免误读为 0 分。
        item.rating?.takeIf { it > 0.0 }?.let {
            RatingStars(rating = it)
        }
    }
}

/**
 * 书架行：封面 + 标题，然后依次是「我的评分（星 + 日期）」「我的标签（按宽度单行展示）」，最底为全站评分（数字/10）。
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MarkRow(
    mark: MarkSchema,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    showTags: Boolean = true,
    onLongClick: (() -> Unit)? = null
) {
    val item = mark.item ?: return
    val strings = LocalAppStrings.current
    val myGrade = mark.ratingGrade?.takeIf { it > 0 }

    Column(modifier = modifier.fillMaxWidth()) {
        val rowModifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
        Row(
            modifier = if (onLongClick != null) {
                rowModifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
            } else {
                rowModifier.clickable(onClick = onClick)
            }
        ) {
        CoverImage(
            url = item.coverImageUrl,
            modifier = Modifier.width(60.dp).height(84.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.bestTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (myGrade != null) {
                val myDate = mark.createdTime?.takeIf { it.length >= 10 }?.substring(0, 10)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RatingStars(rating = myGrade.toDouble())
                    if (myDate != null) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = myDate,
                            style = MaterialTheme.typography.labelSmall.copy(
                                lineHeight = 12.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            val myTags = if (showTags) {
                mark.tags.map { it.trim() }.filter { it.isNotBlank() }
            } else emptyList()
            if (myTags.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    maxLines = 1,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    myTags.forEach { tag ->
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            val cat = Category.fromApi(item.category ?: item.type)
                ?.let { strings.categoryLabel(it) }.orEmpty()
            val site = if (item.rating == null || item.rating <= 0.0) strings.noRating
            else "${Format.ratingText(item.rating)}/10" +
                (item.ratingCount?.let { " ($it${strings.peopleCountSuffix})" } ?: "")
            Text(
                text = if (cat.isNotBlank()) "$cat · $site" else site,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (onEdit != null) {
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = strings.editMark,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    }
}
/** 列表/网格中通用的条目行：封面 + 标题 + 副标题 + 评分。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ItemRow(
    item: ItemBrief,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
        CoverImage(
            url = item.coverImageUrl,
            modifier = Modifier.width(60.dp).height(84.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.bestTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = Format.subtitle(item, LocalAppStrings.current.uiLanguage)
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val cat = Category.fromApi(item.category ?: item.type)?.let { LocalAppStrings.current.categoryLabel(it) }.orEmpty()
                if (cat.isNotBlank()) {
                    Text(
                        text = cat,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                }
                RatingStars(rating = item.rating)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (item.rating == null || item.rating <= 0.0) LocalAppStrings.current.noRating else Format.ratingText(item.rating),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                trailing()
            }
        }
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    }
}
