package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.liquidCardBorder
import com.example.ui.components.liquidPanelBrush
import com.example.ui.components.liquidSurfaceColor
import com.example.ui.components.pressBounceClickable
import com.example.ui.components.pressIconFeedback
import com.example.ui.theme.LocalDesignSpec

private enum class AboutLegalSheet {
    LICENSES,
    ACKNOWLEDGEMENTS,
}

@Composable
fun AboutScreen(
    bottomPadding: PaddingValues,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val spec = LocalDesignSpec.current
    var activeSheet by remember { mutableStateOf<AboutLegalSheet?>(null) }

    val versionLabel = remember {
        "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (spec.isLiquid) Modifier
                else Modifier.background(MaterialTheme.colorScheme.background)
            )
            .testTag("about_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 10.dp,
            bottom = bottomPadding.calculateBottomPadding() + 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top navigation bar matching existing detail screens
        item(key = "about_top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (spec.isLiquid) liquidSurfaceColor(highContrast = true) else Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    border = if (spec.isLiquid) liquidCardBorder(0.95f) else null,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .pressIconFeedback()
                            .testTag("about_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.about_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // Official Identity Hero Card
        item(key = "about_hero") {
            AboutCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val iconShape = RoundedCornerShape(20.dp)
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(iconShape)
                            .background(colorResource(R.color.ic_launcher_background_color_compat))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                shape = iconShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_harmony_icon_1798226310681),
                            contentDescription = stringResource(R.string.about_launcher_icon_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.about_display_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.about_developer_attribution),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = CircleShape,
                        color = if (spec.isLiquid) {
                            MaterialTheme.colorScheme.primary.copy(alpha = if (spec.isLight) 0.16f else 0.22f)
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        border = if (spec.isLiquid) liquidCardBorder(0.9f) else null,
                    ) {
                        Text(
                            text = versionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (spec.isLiquid) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("about_version_label"),
                        )
                    }
                }
            }
        }

        // Official Description & Product Details
        item(key = "about_description") {
            AboutCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.about_description),
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(modifier = Modifier.height(10.dp))

                AboutMetaLine(
                    label = stringResource(R.string.about_app_name_label),
                    value = stringResource(R.string.about_app_name_value),
                )
                AboutMetaLine(
                    label = stringResource(R.string.about_publisher_label),
                    value = stringResource(R.string.about_developer_publisher),
                )
                AboutMetaLine(
                    label = stringResource(R.string.about_playback_label),
                    value = stringResource(R.string.about_playback_value),
                )
            }
        }

        // Legal & Credits (Only verified, real items — no invented URLs/emails/legal docs)
        item(key = "about_legal_credits") {
            AboutCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.about_legal_credits_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))

                AboutActionRow(
                    icon = Icons.Rounded.Description,
                    title = stringResource(R.string.about_open_source_licenses),
                    subtitle = stringResource(R.string.about_open_source_licenses_subtitle),
                    onClick = { activeSheet = AboutLegalSheet.LICENSES },
                    testTag = "about_open_source_licenses_button",
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f),
                )

                AboutActionRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = stringResource(R.string.about_acknowledgements),
                    subtitle = stringResource(R.string.about_acknowledgements_subtitle),
                    onClick = { activeSheet = AboutLegalSheet.ACKNOWLEDGEMENTS },
                    testTag = "about_acknowledgements_button",
                )
            }
        }

        // Official Copyright Notice
        item(key = "about_copyright") {
            Text(
                text = stringResource(R.string.about_copyright),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp)
                    .testTag("about_copyright_text"),
            )
        }
    }

    when (activeSheet) {
        AboutLegalSheet.LICENSES -> OpenSourceLicensesSheet(
            onDismiss = { activeSheet = null },
        )

        AboutLegalSheet.ACKNOWLEDGEMENTS -> ThirdPartyAcknowledgementsSheet(
            onDismiss = { activeSheet = null },
        )

        null -> Unit
    }
}

@Composable
private fun AboutCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val shape = RoundedCornerShape(spec.cardCornerRadius)
    Surface(
        modifier = modifier,
        shape = shape,
        color = if (spec.isLiquid) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 1.25f else 1f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (spec.isLiquid) Modifier.background(liquidPanelBrush()) else Modifier)
                .padding(18.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun AboutMetaLine(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun AboutActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val spec = LocalDesignSpec.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(spec.rowCornerRadius))
            .pressBounceClickable(pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = if (spec.isLight) 0.14f else 0.18f)
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OpenSourceLicensesSheet(
    onDismiss: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var viewingLicense by remember { mutableStateOf<LicenseId?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (spec.isLiquid) {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.97f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .padding(horizontal = 20.dp)
                .testTag("open_source_licenses_sheet"),
        ) {
            SheetHeader(
                title = viewingLicense?.displayTitle ?: stringResource(R.string.about_open_source_licenses),
                subtitle = if (viewingLicense != null) {
                    "Complete license notice"
                } else {
                    "${bundledOpenSourceLibraries.size} bundled third-party libraries"
                },
                showBack = viewingLicense != null,
                onBack = { viewingLicense = null },
                onClose = onDismiss,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            AnimatedContent(
                targetState = viewingLicense,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "license_sheet_content",
            ) { selectedLicense ->
                if (selectedLicense != null) {
                    FullLicenseNoticeView(licenseId = selectedLicense)
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = bundledOpenSourceLibraries,
                            key = { it.name },
                        ) { lib ->
                            LicenseItemCard(
                                title = lib.name,
                                badge = lib.licenseName,
                                primaryDetail = "${lib.author} · v${lib.version}",
                                secondaryDetail = lib.coordinate,
                                description = lib.purpose,
                                onViewLicense = { viewingLicense = lib.licenseId },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThirdPartyAcknowledgementsSheet(
    onDismiss: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var viewingLicense by remember { mutableStateOf<LicenseId?>(null) }

    val grouped = remember {
        thirdPartyAcknowledgements.groupBy { it.category }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (spec.isLiquid) {
            MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.97f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.84f)
                .padding(horizontal = 20.dp)
                .testTag("acknowledgements_sheet"),
        ) {
            SheetHeader(
                title = viewingLicense?.displayTitle ?: stringResource(R.string.about_acknowledgements),
                subtitle = if (viewingLicense != null) {
                    "Complete license notice"
                } else {
                    "Fonts, icons, libraries & build tooling"
                },
                showBack = viewingLicense != null,
                onBack = { viewingLicense = null },
                onClose = onDismiss,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

            AnimatedContent(
                targetState = viewingLicense,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "ack_sheet_content",
            ) { selectedLicense ->
                if (selectedLicense != null) {
                    FullLicenseNoticeView(licenseId = selectedLicense)
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        grouped.forEach { (category, entries) ->
                            item(key = "cat_$category") {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                                )
                            }
                            items(
                                items = entries,
                                key = { "${category}_${it.name}" },
                            ) { entry ->
                                LicenseItemCard(
                                    title = entry.name,
                                    badge = entry.licenseName,
                                    primaryDetail = entry.attribution,
                                    secondaryDetail = entry.versionOrAsset,
                                    description = entry.note,
                                    onViewLicense = { viewingLicense = entry.licenseId },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String,
    showBack: Boolean,
    onBack: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.about_back_to_list),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.about_close),
            )
        }
    }
}

@Composable
private fun LicenseItemCard(
    title: String,
    badge: String,
    primaryDetail: String,
    secondaryDetail: String,
    description: String,
    onViewLicense: () -> Unit,
) {
    val spec = LocalDesignSpec.current
    val shape = RoundedCornerShape(spec.rowCornerRadius + 2.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = if (spec.isLiquid) liquidSurfaceColor(highContrast = false) else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = liquidCardBorder(alphaMultiplier = if (spec.isLiquid) 0.95f else 0.7f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = primaryDetail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = secondaryDetail,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (spec.isLight) 0.14f else 0.18f),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                TextButton(
                    onClick = onViewLicense,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.about_view_full_license),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun FullLicenseNoticeView(licenseId: LicenseId) {
    val text = remember(licenseId) { fullLicenseNotice(licenseId) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 14.dp)
            .padding(bottom = 24.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
