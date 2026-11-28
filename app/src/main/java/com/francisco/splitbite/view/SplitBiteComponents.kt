package com.francisco.splitbite.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.LocalPizza
import androidx.compose.material.icons.outlined.RamenDining
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.RiceBowl
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.ui.theme.AvatarColorPair
import com.francisco.splitbite.ui.theme.AvatarPalette
import com.francisco.splitbite.ui.theme.CardBorder
import com.francisco.splitbite.ui.theme.CardSurface
import com.francisco.splitbite.ui.theme.DarkHeroChip
import com.francisco.splitbite.ui.theme.NeutralPillBg
import com.francisco.splitbite.ui.theme.SageGreen
import com.francisco.splitbite.ui.theme.SageSoftBg
import com.francisco.splitbite.ui.theme.SoftContainerBg
import com.francisco.splitbite.ui.theme.TerracottaPrimary
import com.francisco.splitbite.ui.theme.TerracottaSoftBg
import com.francisco.splitbite.ui.theme.TerracottaText
import com.francisco.splitbite.ui.theme.TextPrimary
import com.francisco.splitbite.ui.theme.TextSecondary

enum class PillStyle {
    TERRACOTTA,
    SAGE,
    NEUTRAL,
    DARK_CHIP
}

fun avatarColorsForIndex(index: Int): AvatarColorPair =
    AvatarPalette[Math.floorMod(index, AvatarPalette.size)]

@Composable
fun SplitBiteCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun ParticipantAvatar(
    initial: String,
    colorIndex: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isSelected: Boolean = false
) {
    val pair = avatarColorsForIndex(colorIndex)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(pair.background)
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, TerracottaPrimary, CircleShape)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = pair.content,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp
        )
    }
}

@Composable
fun StatusPillBadge(
    text: String,
    style: PillStyle,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val (bg, fg) = when (style) {
        PillStyle.TERRACOTTA -> TerracottaSoftBg to TerracottaText
        PillStyle.SAGE -> SageSoftBg to SageGreen
        PillStyle.NEUTRAL -> NeutralPillBg to TextSecondary
        PillStyle.DARK_CHIP -> DarkHeroChip to Color(0xFFD5D1C8)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = fg,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DishCategoryIcon(
    category: DishCategory,
    modifier: Modifier = Modifier
) {
    val icon = when (category) {
        DishCategory.BREAD -> Icons.Outlined.BakeryDining
        DishCategory.SALAD -> Icons.Outlined.RiceBowl
        DishCategory.PASTA -> Icons.Outlined.RamenDining
        DishCategory.PIZZA -> Icons.Outlined.LocalPizza
        DishCategory.DRINK -> Icons.Outlined.LocalDrink
        DishCategory.WINE -> Icons.Outlined.LocalBar
        DishCategory.DESSERT -> Icons.Outlined.Cake
        DishCategory.OTHER -> Icons.Outlined.Restaurant
    }

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SoftContainerBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun PrimaryTerracottaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = TerracottaPrimary,
            contentColor = Color.White,
            disabledContainerColor = NeutralPillBg,
            disabledContentColor = TextSecondary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )
    }
}

@Composable
fun SecondaryOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CardSurface,
            contentColor = TextPrimary
        )
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )
    }
}
