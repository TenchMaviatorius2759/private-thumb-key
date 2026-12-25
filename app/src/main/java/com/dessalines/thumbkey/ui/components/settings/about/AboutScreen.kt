package com.dessalines.thumbkey.ui.components.settings.about

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.HelpCenter
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.dessalines.thumbkey.R
import com.dessalines.thumbkey.ui.components.settings.M3eNavigationRow
import com.dessalines.thumbkey.ui.components.settings.SegmentPosition
import com.dessalines.thumbkey.ui.components.settings.SettingsHeroHeader
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eScaffold
import com.dessalines.thumbkey.ui.components.settings.SettingsM3eSection
import com.dessalines.thumbkey.utils.SketchRecognizer
import com.dessalines.thumbkey.utils.openLink

const val FORK_GITHUB_URL = "https://github.com/TenchMaviatorius2759/private-thumb-key"
const val GITHUB_URL = "https://github.com/dessalines/thumb-key"
const val USER_GUIDE_URL = "$FORK_GITHUB_URL/blob/main/FAQ.md"
const val MATRIX_CHAT_URL = "https://matrix.to/#/#thumbkey-dev:matrix.org"
const val DONATE_URL = "https://liberapay.com/dessalines"
const val LEMMY_URL = "https://lemmy.ml/c/thumbkey"
const val MASTODON_URL = "https://mastodon.social/@dessalines"

@Composable
fun AboutScreen(navController: NavController) {
    val ctx = LocalContext.current
    val version =
        runCatching {
            ctx.packageManager
                .getPackageInfo(ctx.packageName, 0)
                .versionName
                .orEmpty()
        }.getOrDefault("")

    val handwritingAttribution by produceState<List<String>?>(null) {
        value = runCatching { SketchRecognizer.get(ctx).charset.attribution }.getOrNull()
    }

    SettingsM3eScaffold(
        title = stringResource(R.string.about),
        navController = navController,
    ) {
        SettingsHeroHeader(
            title = stringResource(R.string.app_name),
            version = version,
        )

        SettingsM3eSection(
            title = stringResource(R.string.releases),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.user_guide),
                subtitle = stringResource(R.string.settings_guide_subtitle),
                icon = Icons.AutoMirrored.Outlined.HelpCenter,
                badgeText = "FAQ",
                position = SegmentPosition.TOP,
                onClick = { openLink(USER_GUIDE_URL, ctx) },
            )
            M3eNavigationRow(
                title = stringResource(R.string.whats_new),
                subtitle = stringResource(R.string.version, version),
                icon = Icons.Outlined.NewReleases,
                badgeText = version.substringBefore('-'),
                position = SegmentPosition.BOTTOM,
                onClick = { openLink("$FORK_GITHUB_URL/releases", ctx) },
            )
        }

        SettingsM3eSection(
            title = stringResource(R.string.support),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.issue_tracker),
                icon = Icons.Outlined.BugReport,
                position = SegmentPosition.TOP,
                onClick = { openLink("$FORK_GITHUB_URL/issues", ctx) },
            )
            M3eNavigationRow(
                title = stringResource(R.string.developer_matrix_chatroom),
                icon = Icons.AutoMirrored.Outlined.Chat,
                position = SegmentPosition.MIDDLE,
                onClick = { openLink(MATRIX_CHAT_URL, ctx) },
            )
            M3eNavigationRow(
                title = stringResource(R.string.donate_to_thumbkey),
                icon = Icons.Outlined.AttachMoney,
                position = SegmentPosition.BOTTOM,
                onClick = { openLink(DONATE_URL, ctx) },
            )
        }

        SettingsM3eSection(
            title = stringResource(R.string.social),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.join_c_thumbkey),
                icon = Icons.Outlined.Forum,
                position = SegmentPosition.TOP,
                onClick = { openLink(LEMMY_URL, ctx) },
            )
            M3eNavigationRow(
                title = stringResource(R.string.follow_me_mastodon),
                icon = Icons.Outlined.TravelExplore,
                position = SegmentPosition.BOTTOM,
                onClick = { openLink(MASTODON_URL, ctx) },
            )
        }

        SettingsM3eSection(
            title = stringResource(R.string.open_source),
        ) {
            M3eNavigationRow(
                title = stringResource(R.string.source_code),
                subtitle = stringResource(R.string.source_code_subtitle),
                icon = Icons.Outlined.Code,
                badgeText = "GitHub",
                position = SegmentPosition.TOP,
                onClick = { openLink(FORK_GITHUB_URL, ctx) },
            )
            M3eNavigationRow(
                title = stringResource(R.string.handwriting_recognition),
                subtitle =
                    (
                        listOf(stringResource(R.string.handwriting_recognition_summary)) +
                            handwritingAttribution.orEmpty()
                    ).joinToString("\n\n"),
                icon = Icons.Outlined.Draw,
                position = SegmentPosition.BOTTOM,
                showChevron = false,
                onClick = { openLink(GITHUB_URL, ctx) },
            )
        }
    }
}
