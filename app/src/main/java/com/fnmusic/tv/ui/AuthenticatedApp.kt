package com.fnmusic.tv.ui

import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.palette.graphics.Palette
import androidx.tv.material3.Button as TvMaterialButton
import androidx.tv.material3.Icon
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Border
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fnmusic.tv.AuthenticatedAppDependencies
import com.fnmusic.tv.BuildConfig
import com.fnmusic.tv.NowPlayingPresentation
import com.fnmusic.tv.NowPlayingResourceState
import com.fnmusic.tv.R
import com.fnmusic.tv.decodeArtwork
import com.fnmusic.tv.core.data.repository.CurrentLyrics
import com.fnmusic.tv.core.data.repository.LoginHistoryEntry
import com.fnmusic.tv.core.data.repository.SessionState
import com.fnmusic.tv.core.model.Genre
import com.fnmusic.tv.core.model.Album
import com.fnmusic.tv.core.model.AppError
import com.fnmusic.tv.core.model.AppException
import com.fnmusic.tv.core.model.Artist
import com.fnmusic.tv.core.model.CoverVariant
import com.fnmusic.tv.core.model.Page
import com.fnmusic.tv.core.model.PlayerStyle
import com.fnmusic.tv.core.model.Playlist
import com.fnmusic.tv.core.model.Track
import com.fnmusic.tv.core.model.TrackGuid
import com.fnmusic.tv.core.model.playback.QueueSource
import com.fnmusic.tv.core.model.playback.QueueKind
import com.fnmusic.tv.core.model.playback.PlayMode
import com.fnmusic.tv.core.model.playback.PlaybackQueueItem
import com.fnmusic.tv.core.model.playback.NowPlayingIdentity
import com.fnmusic.tv.core.model.playback.MAX_ACTIVE_QUEUE_ITEMS
import com.fnmusic.tv.core.model.playback.QueuePageItem
import com.fnmusic.tv.core.model.playback.QueuePageSegment
import com.fnmusic.tv.core.model.playback.boundedQueueWindow
import com.fnmusic.tv.core.playback.PlaybackUiState
import com.fnmusic.tv.core.playback.PlaybackProgressState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import kotlinx.coroutines.withContext
import kotlin.math.pow
import kotlin.math.sqrt

private val LocalAuthenticatedDependencies = staticCompositionLocalOf<AuthenticatedAppDependencies> {
    error("Missing authenticated app dependencies")
}

internal val LocalLibraryRetainedState = staticCompositionLocalOf<LibraryRetainedStateStore> {
    error("Missing library retained state")
}

private const val FULL_CATALOG_PAGE_SIZE = 12
private const val SEARCH_TRACK_PAGE_SIZE = 30

@Composable
internal fun AuthenticatedApp(
    container: AuthenticatedAppDependencies,
    session: SessionState.SignedIn,
    playback: PlaybackUiState,
    onExitApplication: () -> Unit,
) {
    // 栈不按会话 guid 重置：切换/添加音乐源后会话对象更换，若按 guid 重置
    // 会把用户甩回首页（"从哪里切换的就回不去了"）。改为保留栈，会话更换时
    // 只保留页级路由（详情路由指向旧源内容，全部作废），焦点由各页
    // focusedKey 恢复到入口锚点（切换音乐源/管理音乐源/添加音乐源按钮）。
    val sessionKey = "${session.server.guid.value}:${session.user.guid.value}"
    var stack by remember { mutableStateOf(listOf<LibraryRoute>(LibraryRoute.Home)) }
    LaunchedEffect(sessionKey) {
        stack = stack.filter {
            it == LibraryRoute.Home || it == LibraryRoute.My || it == LibraryRoute.Settings
        }.ifEmpty { listOf(LibraryRoute.Home) }
    }
    var lastHomeBackAt by remember(sessionKey) { mutableStateOf(0L) }
    // 最近播放的内容随每次播放变化，进入页面时递增触发整表刷新。
    var recentContentTick by remember(sessionKey) { mutableStateOf(0L) }
    val route = stack.last()
    val context = LocalContext.current
    val stateHolder = rememberSaveableStateHolder()
    val retainedScope = rememberCoroutineScope()
    val retainedState = remember(sessionKey, retainedScope) {
        LibraryRetainedStateStore(retainedScope)
    }
    val routeStateLifecycle = remember(sessionKey) { LibraryRouteStateLifecycle() }
    val playerVisualContinuity = remember(sessionKey) { PlayerVisualContinuity() }
    val open: (LibraryRoute) -> Unit = { stack = stack + it }
    val root: (LibraryRoute) -> Unit = { stack = listOf(it) }
    val back: () -> Unit = { if (stack.size > 1) stack = stack.dropLast(1) }
    // 切歌即失效最近播放快照——但只在"不在最近播放页"时递增：
    // TrackCollection 对 revision 变化是整表重置（滚动/焦点/已加载分页都丢），
    // 浏览列表时跟随刷新会每 3-4 分钟被重置一次；此时列表保持稳定，
    // 下次进入（首页卡片/从播放页返回，mediaId 在播放页变化时已递增）即拿到最新。
    LaunchedEffect(playback.mediaId, route) {
        if (playback.mediaId.isNotBlank() && route !is LibraryRoute.Recent) recentContentTick++
    }
    LaunchedEffect(route) {
        container.updateController.setAutomaticPromptAllowed(route !is LibraryRoute.Player)
    }
    DisposableEffect(container.updateController) {
        onDispose { container.updateController.setAutomaticPromptAllowed(true) }
    }
    LaunchedEffect(route.storageKey()) { lastHomeBackAt = 0L }
    LaunchedEffect(stack) {
        routeStateLifecycle.update(stack).forEach { removedRoute ->
            stateHolder.removeState(removedRoute.storageKey())
            retainedState.remove(removedRoute.retainedStateKeys())
        }
    }
    BackHandler {
        when {
            stack.size > 1 -> stack = stack.dropLast(1)
            route == LibraryRoute.My -> root(LibraryRoute.Home)
            route == LibraryRoute.Home -> {
                val now = SystemClock.elapsedRealtime()
                if (isHomeBackConfirmed(lastHomeBackAt, now)) {
                    lastHomeBackAt = 0L
                    onExitApplication()
                } else {
                    lastHomeBackAt = now
                    Toast.makeText(context, "再按一次退出", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    LaunchedEffect(playback.error) {
        if (playback.error?.requiresSessionVerification == true) {
            container.authenticatedActions.verifyCurrentSession()
        }
    }

    stateHolder.SaveableStateProvider(route.storageKey()) {
        CompositionLocalProvider(
            LocalAuthenticatedDependencies provides container,
            LocalLibraryRetainedState provides retainedState,
        ) {
            when (route) {
        LibraryRoute.Home -> BrowseHome(
            container,
            playback,
            onMy = { root(LibraryRoute.My) },
            onPlaylist = { open(LibraryRoute.PlaylistDetail(it)) },
            onFavorites = { open(LibraryRoute.Favorites) },
            onRecent = {
                recentContentTick++
                open(LibraryRoute.Recent)
            },
            onAll = { open(LibraryRoute.AllPlaylists) },
            onAlbum = { open(LibraryRoute.AlbumDetail(it)) },
            onPlayer = { open(LibraryRoute.Player(null)) },
        )
        LibraryRoute.My -> BrowseMy(
            container,
            session,
            playback,
            onHome = { root(LibraryRoute.Home) },
            onSearch = { open(LibraryRoute.Search) },
            onGenres = { open(LibraryRoute.Genres) },
            onGenre = { open(LibraryRoute.GenreDetail(it)) },
            onArtists = { open(LibraryRoute.Artists) },
            onAlbums = { open(LibraryRoute.Albums) },
            onAllTracks = { open(LibraryRoute.AllTracks) },
            onArtist = { open(LibraryRoute.ArtistDetail(it)) },
            onAlbum = { open(LibraryRoute.AlbumDetail(it)) },
            onSettings = { open(LibraryRoute.Settings) },
            onSwitchAccount = { open(LibraryRoute.SwitchAccount) },
            onPlayer = { open(LibraryRoute.Player(null)) },
        )
        LibraryRoute.AllPlaylists -> AllPlaylists(container, onBack = back, onOpen = { open(LibraryRoute.PlaylistDetail(it)) })
        LibraryRoute.Genres -> Genres(container, onBack = back, onGenre = { open(LibraryRoute.GenreDetail(it)) })
        is LibraryRoute.GenreDetail -> TrackCollection(
            container = container,
            stateKey = "genre:" + route.genre.guid.value + ":tracks",
            title = route.genre.name,
            subtitle = "风格",
            // 风格条目有自带封面时显示真图；没有则用"均衡器"静态图兜底（见 Genre 兜底分支）。
            coverId = route.genre.coverId,
            loader = { container.musicRepository.genreTracks(route.genre.guid.value, it) },
            queueSource = { sort -> QueueSource.Genre(route.genre.guid.value, sort) },
            onPlayer = { open(LibraryRoute.Player(it)) },
            detailHeader = TrackDetailHeader(
                kind = "风格",
                declaredTrackCount = route.genre.trackCount,
                artworkFallback = CollectionArtworkFallback.Genre,
                onBack = back,
            ),
            emptyMessage = "该风格暂无歌曲",
        )
        LibraryRoute.Search -> SearchRoute(
            container = container,
            historyNamespace = "${session.server.guid.value}:${session.user.guid.value}",
            onBack = back,
            onArtist = { open(LibraryRoute.ArtistDetail(it)) },
            onAlbum = { open(LibraryRoute.AlbumDetail(it)) },
            onPlayer = { open(LibraryRoute.Player(it)) },
        )
        is LibraryRoute.PlaylistDetail -> {
            // 封面与首页歌单卡片同源：会话级拼排缓存（3 首随机歌曲封面）。
            val playlistCovers by container.musicRepository.playlistCovers.collectAsStateWithLifecycle()
            LaunchedEffect(route.playlist.guid.value) {
                container.musicRepository.playlistCoverCandidates(route.playlist.guid.value)
            }
            TrackCollection(
                container = container,
                stateKey = "playlist:${route.playlist.guid.value}:tracks",
                title = route.playlist.name,
                coverId = route.playlist.coverId,
                loader = { container.musicRepository.playlistTracks(route.playlist.guid.value, it) },
                queueSource = { sort -> QueueSource.Playlist(route.playlist.guid.value, sort) },
                onPlayer = { open(LibraryRoute.Player(it)) },
                detailHeader = TrackDetailHeader(
                    kind = "歌单",
                    declaredTrackCount = route.playlist.trackCount,
                    artworkFallback = CollectionArtworkFallback.PlaylistGrid,
                    deckCovers = playlistCovers[route.playlist.guid.value].orEmpty(),
                    onBack = back,
                ),
                contentRevision = 0L,
                removeTrack = { track ->
                    runCatching {
                        container.musicRepository.removeFromPlaylist(route.playlist.guid.value, track)
                    }.isSuccess
                },
                allowDeletePlaylist = true,
                deletePlaylist = {
                    val ok = runCatching {
                        container.musicRepository.deletePlaylist(route.playlist.guid.value)
                    }.isSuccess
                    if (ok) {
                        // 从会话级歌单列表里移除,首页歌单行/全部歌单页/添加到歌单弹窗同步消失
                        val playlistsState = retainedState.list<Playlist>("playlists")
                        playlistsState.snapshot = playlistsState.snapshot.copy(
                            entries = playlistsState.snapshot.entries.filterNot {
                                it.guid.value == route.playlist.guid.value
                            },
                        )
                    }
                    ok
                },
                onPlaylistDeleted = back,
            )
        }
        LibraryRoute.Artists -> ArtistGrid(
            container,
            onBack = back,
            onOpen = { open(LibraryRoute.ArtistDetail(it)) },
        )
        LibraryRoute.Albums -> AlbumGrid(
            container,
            onBack = back,
            onOpen = { open(LibraryRoute.AlbumDetail(it)) },
        )
        LibraryRoute.AllTracks -> TrackCollection(
            container = container,
            stateKey = "all-tracks",
            title = "全部歌曲",
            coverId = null,
            loader = container.musicRepository::allTracks,
            queueSource = QueueSource::LibraryAllTracks,
            onPlayer = { open(LibraryRoute.Player(it)) },
            detailHeader = TrackDetailHeader(
                kind = "音乐库",
                artworkFallback = CollectionArtworkFallback.Collection,
                onBack = back,
            ),
            primaryAction = TrackCollectionPrimaryAction.StartRoam {
                open(LibraryRoute.Player(null))
            },
        )
        LibraryRoute.Favorites -> {
            val favoriteState by container.musicRepository.favoriteState.collectAsStateWithLifecycle()
            // 封面与首页“收藏”卡片同源：会话级封面组（covers:favorites）。
            val favoritesDeck = LocalLibraryRetainedState.current
                .list<FeatureArtworkItem>("covers:favorites")
                .snapshot.entries
                .mapNotNull { it.coverId }
            TrackCollection(
                container = container,
                stateKey = "favorites:tracks",
                title = "收藏",
                loader = container.musicRepository::favoriteTracks,
                queueSource = QueueSource::Favorites,
                onPlayer = { open(LibraryRoute.Player(it)) },
                detailHeader = TrackDetailHeader(
                    kind = "收藏",
                    artworkFallback = CollectionArtworkFallback.Favorites,
                    deckCovers = favoritesDeck,
                    onBack = back,
                ),
                contentRevision = favoriteState.revision,
                emptyMessage = "还没有收藏歌曲",
                removeTrack = { track ->
                    container.musicRepository
                        .toggleFavorite(track.guid.value, fallbackFavorite = true)
                        .isSuccess
                },
                removeKindLabel = "取消收藏",
                allowClearFavorites = true,
            )
        }
        LibraryRoute.Recent -> {
            // 封面与首页“最近播放”卡片同源：会话级封面组（covers:recent）。
            val recentDeck = LocalLibraryRetainedState.current
                .list<FeatureArtworkItem>("covers:recent")
                .snapshot.entries
                .mapNotNull { it.coverId }
            TrackCollection(
                container = container,
                stateKey = "recent:tracks",
                title = "最近播放",
                loader = container.musicRepository::recentTracks,
                queueSource = QueueSource::Recent,
                onPlayer = { open(LibraryRoute.Player(it)) },
                detailHeader = TrackDetailHeader(
                    kind = "最近播放",
                    artworkFallback = CollectionArtworkFallback.Recent,
                    deckCovers = recentDeck,
                    onBack = back,
                ),
                contentRevision = recentContentTick,
                emptyMessage = "还没有播放记录",
                // 最近播放只取最近 50 首（一页即全量），历史全量在服务端，不需要向下翻。
                maxPages = 1,
            )
        }
        is LibraryRoute.ArtistDetail -> ArtistDetail(
            container = container,
            artist = route.artist,
            onBack = back,
            onAlbum = { open(LibraryRoute.AlbumDetail(it)) },
            onPlayer = { open(LibraryRoute.Player(it)) },
        )
        is LibraryRoute.AlbumDetail -> TrackCollection(
            container = container,
            stateKey = "album:${route.album.guid.value}:tracks",
            title = route.album.name,
            subtitle = route.album.artistName.orEmpty(),
            coverId = route.album.coverId,
            loader = { container.musicRepository.albumTracks(route.album.guid.value, it) },
            queueSource = { sort -> QueueSource.Album(route.album.guid.value, sort) },
            onPlayer = { open(LibraryRoute.Player(it)) },
            detailHeader = TrackDetailHeader(
                kind = "专辑",
                extraMetadata = route.album.releaseDate,
                declaredTrackCount = route.album.trackCount,
                onBack = back,
            ),
        )
        is LibraryRoute.Player -> ImmersivePlayer(
            container = container,
            playback = playback,
            visualContinuity = playerVisualContinuity,
            onExitRoam = {
                retainedScope.launch {
                    stack = if (container.playbackController.exitRoamDurably()) {
                        stack.dropLast(1) + LibraryRoute.Player(null)
                    } else {
                        listOf(LibraryRoute.Home)
                    }
                }
            },
            onBack = back,
        )
        LibraryRoute.Settings -> SettingsScreen(
            container,
            onBack = back,
            onAddSource = { open(LibraryRoute.SwitchAccount) },
        )
        LibraryRoute.SwitchAccount -> SwitchAccountRoute(container, onBack = back)
            }
        }
    }
}

@Composable
private fun SwitchAccountRoute(container: AuthenticatedAppDependencies, onBack: () -> Unit) {
    val context = LocalContext.current
    var history by remember { mutableStateOf<List<LoginHistoryEntry>>(emptyList()) }
    LaunchedEffect(Unit) {
        history = runCatching { container.authenticatedActions.savedLoginEntries() }
            .getOrDefault(emptyList())
    }
    // 不清除当前会话：登录成功后才由协调器完成切换；失败或按返回都停留在原账号。
    LoginScreen(
        savedServer = "",
        recentServers = emptyList(),
        initialError = null,
        loginHistory = history,
        // 表单里的「已有音乐源」弹窗要能把某条源带入表单：这里把"档案草稿"接进去。
        historyDraft = container.authenticatedActions::sourceDraft,
        onBack = onBack,
        onLogin = { server, https, user, password, remember, accessCode, kind ->
            try {
                val connected = container.authenticatedActions.switchAccountTo(
                    server,
                    https,
                    user,
                    password,
                    remember,
                    accessCode,
                    kind,
                )
                // 成功后这一页会离开（会话换人 = 路由栈重置）：只有 Toast 能让用户看到结果。
                Toast.makeText(
                    context,
                    if (connected.isBlank()) "已连接新的音乐源" else "已连接：$connected",
                    Toast.LENGTH_SHORT,
                ).show()
                // 重新连接同一个账号时用户 id 不变、路由栈不会自动重置：显式回退这一页。
                onBack()
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                // 失败**留在这一页**：页内状态行已经写明原因，用户还要在这里改地址/密码再试。
                Toast.makeText(
                    context,
                    "连接失败：${errorMessage((failure as? AppException)?.error ?: AppError.Unknown())}",
                    Toast.LENGTH_SHORT,
                ).show()
                throw failure
            }
        },
        onHistoryLogin = { profileId, accessCode, remember ->
            container.authenticatedActions.switchAccountWithHistory(profileId, accessCode, remember)
        },
        onHistoryDelete = { profileId -> container.authenticatedActions.deleteSavedLoginEntry(profileId) },
        onHistoryClear = { container.authenticatedActions.clearSavedLoginEntries() },
        onTestSource = { profileId -> container.authenticatedActions.testSource(profileId) },
        onProbe = container.authenticatedActions::probeServer,
    )
}

@Composable
private fun LibraryTopBar(
    playback: PlaybackUiState,
    selectedHome: Boolean,
    onHome: () -> Unit,
    onMy: () -> Unit,
    onPlayer: () -> Unit,
    modifier: Modifier = Modifier,
    nowPlayingFocus: FocusRequester,
    homeTabFocus: FocusRequester,
    myTabFocus: FocusRequester,
    contentDownFocus: FocusRequester,
) {
    Row(
        Modifier.fillMaxWidth().height(70.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (playback.hasMedia) {
            NowPlayingPill(
                playback = playback,
                onClick = onPlayer,
                modifier = modifier
                    .focusProperties {
                        right = homeTabFocus
                        down = contentDownFocus
                    }
                    .focusRequester(nowPlayingFocus),
            )
        } else {
            Spacer(Modifier)
        }
        SegmentedLibraryTabs(
            selectedHome = selectedHome,
            playbackAvailable = playback.hasMedia,
            homeFocus = homeTabFocus,
            myFocus = myTabFocus,
            nowPlayingFocus = nowPlayingFocus,
            contentDownFocus = contentDownFocus,
            onHome = onHome,
            onMy = onMy,
        )
    }
}

@Composable
private fun SegmentedLibraryTabs(
    selectedHome: Boolean,
    playbackAvailable: Boolean,
    homeFocus: FocusRequester,
    myFocus: FocusRequester,
    nowPlayingFocus: FocusRequester,
    contentDownFocus: FocusRequester,
    onHome: () -> Unit,
    onMy: () -> Unit,
) {
    val containerShape = CircleShape
    Row(
        modifier = Modifier
            .size(width = 170.dp, height = 54.dp)
            .background(FnColors.Container, containerShape)
            .border(0.5.dp, FnColors.FrameBorder, containerShape)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LibraryTab(
            label = "首页",
            selected = selectedHome,
            modifier = Modifier
                .focusProperties {
                    left = if (playbackAvailable) nowPlayingFocus else FocusRequester.Cancel
                    right = myFocus
                    down = contentDownFocus
                }
                .focusRequester(homeFocus),
            onClick = { if (!selectedHome) onHome() },
        )
        LibraryTab(
            label = "我的",
            selected = !selectedHome,
            modifier = Modifier
                .focusProperties {
                    left = homeFocus
                    right = FocusRequester.Cancel
                    down = contentDownFocus
                }
                .focusRequester(myFocus),
            onClick = { if (selectedHome) onMy() },
        )
    }
}

@Composable
private fun LibraryTab(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    Button(
        onClick = onClick,
        modifier = modifier
            .size(width = 82.dp, height = 48.dp)
            .semantics { this.selected = selected },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = if (selected) FnColors.Coral else Color.Transparent,
            contentColor = if (selected) FnColors.Background else FnColors.Muted,
            focusedContainerColor = if (selected) FnColors.AccentBright else FnColors.FocusFill,
            focusedContentColor = if (selected) FnColors.Background else FnColors.Text,
            pressedContainerColor = FnColors.Coral,
            pressedContentColor = FnColors.Background,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.dp, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 21.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

@Composable
internal fun NowPlayingPill(
    playback: PlaybackUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onTitleTextLayout: (TextLayoutResult) -> Unit = {},
) {
    val shape = CircleShape
    val coverId = playback.coverId
    val fontScale = LocalDensity.current.fontScale
    // 高度与右侧「首页/我的」胶囊容器（固定 54dp）在默认字号下对齐；大字号时本胶囊按公式额外增高。
    // 宽度放大 30%（186→242）给歌名留更多空间。
    val pillHeight = (54f + (fontScale - 1f).coerceAtLeast(0f) * 28f).dp
    Button(
        onClick = onClick,
        modifier = modifier
            // MainActivity 锁定横屏（manifest），242+170 的顶栏组合无竖屏溢出风险
            .size(width = 242.dp, height = pillHeight)
            .semantics { contentDescription = "当前播放：${playback.title}" },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.04f),
        colors = ButtonDefaults.colors(
            // 主色柔和底 + 主色文字：一眼看出是“主题主色系”的当前播放条，
            // 又不会和右侧已选中的「首页/我的」实心主色胶囊抢同一档视觉重量。
            containerColor = FnColors.AccentSoft,
            contentColor = FnColors.Coral,
            focusedContainerColor = FnColors.AccentSoftFocused,
            focusedContentColor = FnColors.Coral,
            pressedContainerColor = FnColors.AccentSoftFocused,
            pressedContentColor = FnColors.Coral,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, FnColors.PillBorder), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(start = 5.dp, top = 4.5.dp, end = 9.dp, bottom = 4.5.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            if (coverId != null) {
                RemoteArtwork(
                    container = LocalAuthenticatedDependencies.current,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = { NowPlayingArtworkFallback(playback.title) },
                )
            } else {
                NowPlayingArtworkFallback(playback.title)
            }
            Spacer(Modifier.width(7.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(3.5.dp).background(if (playback.isPlaying) FnColors.Coral else FnColors.Muted, CircleShape))
                    Spacer(Modifier.width(3.5.dp))
                    Text(
                        if (playback.isPlaying) "正在播放" else "已暂停",
                        color = FnColors.Coral,
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        maxLines = 1,
                    )
                }
                Spacer(Modifier.height(1.5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        playback.title.ifBlank { "正在播放" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                        ),
                        maxLines = 1,
                        // 跑马灯按无限宽测量完整文本，Clip 才不会在滚动内容尾部出现省略号
                        overflow = TextOverflow.Clip,
                        onTextLayout = onTitleTextLayout,
                        // 超宽时静止 3 秒后不间断循环滚动；不超宽则完全静止（内建行为）
                        modifier = Modifier
                            .weight(1f)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                repeatDelayMillis = 0,
                                initialDelayMillis = 3000,
                            ),
                    )
                    if (playback.artist.isNotBlank()) {
                        Spacer(Modifier.width(4.5.dp))
                        Text(
                            playback.artist,
                            color = FnColors.Coral.copy(alpha = 0.72f),
                            fontSize = 10.sp,
                            lineHeight = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            modifier = Modifier
                                .weight(0.62f, fill = false)
                                .basicMarquee(
                                    iterations = Int.MAX_VALUE,
                                    repeatDelayMillis = 0,
                                    initialDelayMillis = 3000,
                                ),
                        )
                    }
                }
            }
            Spacer(Modifier.width(5.dp))
            Text("›", color = FnColors.Coral, fontSize = 18.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun NowPlayingArtworkFallback(title: String) {
    Box(
        Modifier.size(27.dp).background(FnColors.CardCollectionEnd, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            title.trim().take(1).ifBlank { "音" }.uppercase(),
            color = FnColors.Coral,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun BrowseHome(
    container: AuthenticatedAppDependencies,
    playback: PlaybackUiState,
    onMy: () -> Unit,
    onPlaylist: (Playlist) -> Unit,
    onFavorites: () -> Unit,
    onRecent: () -> Unit,
    onAll: () -> Unit,
    onAlbum: (Album) -> Unit,
    onPlayer: () -> Unit,
) {
    val retainedStore = LocalLibraryRetainedState.current
    val playlistState = retainedStore.list<Playlist>("playlists")
    val albumState = retainedStore.paged<Album>("grid:albums")
    val favoritePreviewState = retainedStore.paged<Track>("home:favorites-preview")
    val recentPreviewState = retainedStore.paged<Track>("home:recent-preview")
    val favoriteLibraryState by container.musicRepository.favoriteState.collectAsStateWithLifecycle()
    val playlistSnapshot = playlistState.snapshot
    val playlists = playlistSnapshot.entries
    val playlistsLoaded = playlistSnapshot.initialLoadCompleted
    val albums = albumState.snapshot.entries
    val favoriteTracks = favoritePreviewState.snapshot.entries
    // 三张功能卡（随机漫游/收藏/最近播放）的封面固定使用各自的特性插画兜底
    // （收藏=心形、最近播放=时钟、随机漫游=黑胶），不再向服务器请求动态封面，
    // 也不再有"首帧上一组→数据到位换组"的闪换。
    val favoriteArtwork: List<FeatureArtworkItem> = emptyList()
    val recentArtwork: List<FeatureArtworkItem> = emptyList()
    val recentTracksPreview = recentPreviewState.snapshot.entries
    // “全部歌单”卡片：与其它歌单卡片同一套拼排逻辑——启动时从曲库随机取
    // 3 首歌曲的封面，运行期间保持不变，下次启动重新生成。
    val allPlaylistsDeckState = retainedStore.list<FeatureArtworkItem>("covers:all-playlists")
    val allPlaylistsDeck = allPlaylistsDeckState.snapshot.entries
    LaunchedEffect(Unit) {
        if (!allPlaylistsDeckState.snapshot.initialLoadCompleted) {
            val persisted = container.appPreferences.homeDeck(ALL_PLAYLISTS_DECK_KEY)
            if (persisted.isNotEmpty()) {
                allPlaylistsDeckState.snapshot = retainLoadedList(
                    allPlaylistsDeckState.snapshot,
                    persisted.map { FeatureArtworkItem("", it) },
                )
            }
            retainedStore.scope.launch {
                val deck = randomTrackDeck { container.musicRepository.randomTrackSample(24) }
                if (deck.isNotEmpty()) {
                    container.appPreferences.saveHomeDeck(ALL_PLAYLISTS_DECK_KEY, deck.mapNotNull { it.coverId })
                    // 同「随机漫游」：新采样到的那组立刻上屏，否则每次启动都是上一组封面。
                    allPlaylistsDeckState.snapshot = retainLoadedList(allPlaylistsDeckState.snapshot, deck)
                }
            }
        }
    }
    val allPlaylistsDeckCovers = allPlaylistsDeck.mapNotNull { it.coverId }
    // 随机专辑/歌曲存会话级缓存：页面切换、返回不重拉；
    // 仅启动时缓存为空才拉一次，手动“刷新”按钮才重新采样。
    val randomAlbumState = retainedStore.list<Album>("random-albums")
    val randomAlbums = randomAlbumState.snapshot.entries
    var randomAlbumsLoading by remember { mutableStateOf(false) }
    fun refreshRandomAlbums() {
        if (randomAlbumsLoading) return
        randomAlbumsLoading = true
        retainedStore.scope.launch {
            runCatching { container.musicRepository.randomAlbumSample(24) }
                .onSuccess { randomAlbumState.snapshot = retainLoadedList(randomAlbumState.snapshot, it) }
            randomAlbumsLoading = false
        }
    }
    val randomSongState = retainedStore.list<Track>("random-songs")
    val randomSongs = randomSongState.snapshot.entries
    var randomSongsLoading by remember { mutableStateOf(false) }
    val randomSongScope = rememberCoroutineScope()
    fun refreshRandomSongs() {
        if (randomSongsLoading) return
        randomSongsLoading = true
        randomSongScope.launch {
            runCatching { container.musicRepository.randomTrackSample(24) }
                .onSuccess { randomSongState.snapshot = retainLoadedList(randomSongState.snapshot, it) }
            randomSongsLoading = false
        }
    }
    fun openSampledTrack(source: List<Track>, track: Track) {
        randomSongScope.launch {
            val prepared = runCatching { container.musicRepository.prepareQueue(source) }
                .getOrDefault(emptyList())
            val startIndex = prepared.indexOfFirst { it.track.guid == track.guid }
            if (startIndex < 0) return@launch
            runCatching {
                container.playbackController.playQueue(
                    tracks = prepared,
                    startIndex = startIndex,
                    source = null,
                )
            }.onSuccess { onPlayer() }
        }
    }

    fun openRandomSong(track: Track) {
        openSampledTrack(randomSongs, track)
    }
    // 首页歌曲行的上下文菜单：play = 点位既有的「现在播放」逻辑；restore = 弹窗关闭后的焦点还原。
    var homeTrackMenu by remember { mutableStateOf<TrackMenuRequest?>(null) }
    var homePlaylistTrack by remember { mutableStateOf<Track?>(null) }
    // 菜单→"加入歌单"链式打开时暂存菜单的恢复回调：加歌单弹窗关闭时还焦点。
    var homePendingRestore by remember { mutableStateOf<(() -> Unit)?>(null) }
    LaunchedEffect(Unit) {
        retainedStore.scope.launch {
            runCatching { container.musicRepository.recentTracks(1) }.onSuccess { page ->
                recentPreviewState.snapshot = retainLoadedPage(recentPreviewState.snapshot, page) { it.guid.value }
            }
        }
        if (randomAlbums.isEmpty()) refreshRandomAlbums()
        if (randomSongs.isEmpty()) refreshRandomSongs()
    }
    val recentlyAddedState = retainedStore.list<Track>("recently-added")
    val recentlyAdded = recentlyAddedState.snapshot.entries
    LaunchedEffect(Unit) {
        if (recentlyAdded.isEmpty()) {
            retainedStore.scope.launch {
                runCatching { container.musicRepository.recentlyAddedTracks(16) }
                    .onSuccess { recentlyAddedState.snapshot = retainLoadedList(recentlyAddedState.snapshot, it.items) }
            }
        }
    }
    val playlistCovers by container.musicRepository.playlistCovers.collectAsStateWithLifecycle()
    LaunchedEffect(playlists) {
        // playlist/list 不带 trackCount（永远 null），不能拿它当过滤条件，
        // 否则拼排封面永远不会被拉取。空歌单自然返回空列表并回落默认样式。
        playlists.take(12).forEach { playlist ->
            retainedStore.scope.launch {
                container.musicRepository.playlistCoverCandidates(playlist.guid.value)
            }
        }
    }
    // 启动预热：歌单行 + 缩略图行的封面先预热（功能卡已固定插画、无需预热），
    // 避免近百张预热请求挤占缩略图 6 路 FIFO 并发队列。
    // 以数据状态为 key：数据晚到时本效果重跑，已进内存的 prefetch 返回 null，不会重复下载。
    LaunchedEffect(
        allPlaylistsDeckCovers,
        playlists,
        playlistCovers,
        randomAlbums,
        randomSongs,
        recentlyAdded,
    ) {
        val gridCovers = buildList {
            addAll(allPlaylistsDeckCovers)
            playlists.take(12).forEach { playlist ->
                playlist.coverId?.let(::add)
                // 歌单拼排封面（3 张组合）也一并预热。
                addAll(playlistCovers[playlist.guid.value].orEmpty())
            }
        }
        val thumbCovers = buildList {
            randomAlbums.take(12).forEach { album -> album.coverId?.let(::add) }
            randomSongs.take(12).forEach { track -> track.coverId?.let(::add) }
            recentlyAdded.take(12).forEach { track -> track.coverId?.let(::add) }
        }
        gridCovers.filter(String::isNotBlank).distinct().take(HOME_PREFETCH_LIMIT).forEach { coverId ->
            container.artworkBitmapCache.prefetch(coverId, CoverVariant.Grid)
        }
        thumbCovers.filter(String::isNotBlank).distinct().take(HOME_PREFETCH_LIMIT).forEach { coverId ->
            container.artworkBitmapCache.prefetch(coverId, CoverVariant.Compact)
        }
    }
    var actionError by remember { mutableStateOf<AppError?>(null) }
    var roamActionRunning by remember { mutableStateOf(false) }
    var focusedKey by rememberSaveable { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember { mutableStateOf(false) }
    val contentFocus = remember { FocusRequester() }
    val nowPlayingFocus = remember { FocusRequester() }
    val homeTabFocus = remember { FocusRequester() }
    val myTabFocus = remember { FocusRequester() }
    val roamFocus = remember { FocusRequester() }
    val favoritesFocus = remember { FocusRequester() }
    val recentFocus = remember { FocusRequester() }
    val playlistRowFocus = remember { FocusRequester() }
    val refreshAlbumsFocus = remember { FocusRequester() }
    val randomAlbumsRowFocus = remember { FocusRequester() }
    val refreshSongsFocus = remember { FocusRequester() }
    val randomSongsRowFocus = remember { FocusRequester() }
    val recentlyAddedRowFocus = remember { FocusRequester() }
    val playlistRowScroll = rememberScrollState()
    val albumRowScroll = rememberScrollState()
    val songRowScroll = rememberScrollState()
    val recentRowScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        retainedStore.loadListOnce(playlistState, container.musicRepository::playlists)
        retainedStore.loadFirstPageOnce(
            albumState,
            { page -> container.musicRepository.albums(page, FULL_CATALOG_PAGE_SIZE) },
        ) { it.guid.value }
    }
    LaunchedEffect(favoriteLibraryState.revision) {
        retainedStore.loadFirstPageForRevision(
            state = favoritePreviewState,
            revision = favoriteLibraryState.revision,
            loader = container.musicRepository::favoriteTracks,
            key = { it.guid.value },
        )
    }
    LaunchedEffect(playlistsLoaded, playback.hasMedia, focusedKey) {
        if (initialFocusRequested) return@LaunchedEffect
        val availableKeys = buildList {
            add("roam")
            add("favorites")
            add("recent")
            if (playlistsLoaded) {
                addAll(playlists.take(12).map { "playlist:${it.guid.value}" })
                add("all-playlists")
            }
            addAll(randomAlbums.map { "random-album:${it.guid.value}" })
            addAll(randomSongs.map { "random-song:${it.guid.value}" })
            addAll(recentlyAdded.map { "recent-added:${it.guid.value}" })
            if (playback.hasMedia) add("now-playing")
        }
        focusedKey = focusedKey?.takeIf(availableKeys::contains) ?: availableKeys.firstOrNull()
        if (focusedKey == null) return@LaunchedEffect
        // 恢复失败不置门闩，每帧重试直到成功（返回转场动画期间 requestFocus 会失败，
        // 固定 3 帧全部落在动画窗口内——上限 1 秒，覆盖转场 + 数据就绪）。
        var restored = false
        var firstFrame = 0L
        while (!restored) {
            val now = withFrameNanos { it }
            if (firstFrame == 0L) firstFrame = now
            if (now - firstFrame > 1_000_000_000L) break
            restored = runCatching { contentFocus.requestFocus() }.isSuccess
        }
        if (restored) initialFocusRequested = true
    }
    val window = LocalAdaptiveWindow.current
    Column(
        Modifier
            .fillMaxSize()
            .padding(
                horizontal = window.horizontalMargin,
                vertical = if (window.shortHeight) 12.dp else 24.dp,
            ),
    ) {
        // The tab bar stays pinned outside the scroll container: short car
        // viewports scroll the content beneath it, never the tabs themselves.
        LibraryTopBar(
            playback = playback,
            selectedHome = true,
            onHome = {},
            onMy = onMy,
            onPlayer = {
                focusedKey = "now-playing"
                onPlayer()
            },
            modifier = Modifier
                .then(if (focusedKey == "now-playing") Modifier.focusRequester(contentFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) focusedKey = "now-playing" },
            nowPlayingFocus = nowPlayingFocus,
            homeTabFocus = homeTabFocus,
            myTabFocus = myTabFocus,
            contentDownFocus = roamFocus,
        )
        Box(Modifier.fillMaxSize().weight(1f)) {
        Column(
            Modifier
                .fillMaxSize()
                // Short car viewports scroll the fixed home stack; TV content fits
                // and never scrolls.
                .verticalScroll(rememberScrollState())
        ) {
        Spacer(Modifier.height(8.dp))
        Text("听点什么", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            HomeFeatureCard(
                title = "随机漫游",
                kind = HomeArtworkKind.Roam,
                artwork = emptyList(),
                modifier = Modifier
                    .weight(1f)
                    .focusProperties {
                        up = if (playback.hasMedia) nowPlayingFocus else homeTabFocus
                        left = FocusRequester.Cancel
                        right = favoritesFocus
                        down = playlistRowFocus
                    }
                    .focusRequester(roamFocus)
                    .then(if (focusedKey == "roam") Modifier.focusRequester(contentFocus) else Modifier)
                    .onFocusChanged { if (it.isFocused) focusedKey = "roam" },
                onClick = {
                focusedKey = "roam"
                if (playback.queueKind == QueueKind.Roam) {
                    onPlayer()
                    return@HomeFeatureCard
                }
                if (roamActionRunning || playback.roamBusy) return@HomeFeatureCard
                roamActionRunning = true
                scope.launch {
                    try {
                        if (container.playbackController.startRoam()) {
                            actionError = null
                            onPlayer()
                        } else {
                            actionError = container.playbackController.state.value.roamError ?: AppError.Unknown()
                        }
                    } finally {
                        roamActionRunning = false
                    }
                }
                },
            )
            HomeFeatureCard(
                title = "收藏",
                kind = HomeArtworkKind.Favorites,
                artwork = emptyList(),
                modifier = Modifier
                    .weight(1f)
                    .focusProperties {
                        up = if (playback.hasMedia) nowPlayingFocus else homeTabFocus
                        left = roamFocus
                        right = recentFocus
                        down = playlistRowFocus
                    }
                    .focusRequester(favoritesFocus)
                    .then(if (focusedKey == "favorites") Modifier.focusRequester(contentFocus) else Modifier)
                    .onFocusChanged { if (it.isFocused) focusedKey = "favorites" },
                onClick = {
                    focusedKey = "favorites"
                    onFavorites()
                },
            )
            HomeFeatureCard(
                title = "最近播放",
                kind = HomeArtworkKind.Recent,
                artwork = emptyList(),
                modifier = Modifier
                    .weight(1f)
                    .focusProperties {
                        up = if (playback.hasMedia) nowPlayingFocus else homeTabFocus
                        left = favoritesFocus
                        right = FocusRequester.Cancel
                        down = playlistRowFocus
                    }
                    .focusRequester(recentFocus)
                    .then(if (focusedKey == "recent") Modifier.focusRequester(contentFocus) else Modifier)
                    .onFocusChanged { if (it.isFocused) focusedKey = "recent" },
                onClick = {
                    focusedKey = "recent"
                    onRecent()
                },
            )
        }
        Spacer(Modifier.height(10.dp))
        Text("歌单", fontSize = 25.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        // Row + horizontalScroll 取代 LazyRow：列表项常驻组合，行级 FocusRequester
        // 不会因滚动回收而失效（此前造成焦点卡死无法上下移动）。
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(playlistRowScroll)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            playlists.take(12).forEachIndexed { index, playlist ->
                val key = "playlist:${playlist.guid.value}"
                HomePlaylistLockup(
                    title = playlist.name,
                    subtitle = "歌单",
                    coverId = playlist.coverId,
                    derivedCovers = playlistCovers[playlist.guid.value].orEmpty(),
                    modifier = Modifier
                        .focusProperties {
                            up = if (index == 0) roamFocus else favoritesFocus
                            // 左右键只在本行内移动：行首按左不逃逸到播放小窗口。
                            if (index == 0) left = FocusRequester.Cancel
                        }
                        .then(if (index == 0) Modifier.focusRequester(playlistRowFocus) else Modifier)
                        .then(if (focusedKey == key) Modifier.focusRequester(contentFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) focusedKey = key },
                    onClick = {
                        focusedKey = key
                        onPlaylist(playlist)
                    },
                )
            }
            HomePlaylistLockup(
                title = "全部歌单",
                subtitle = "浏览全部",
                coverId = null,
                derivedCovers = allPlaylistsDeckCovers,
                modifier = Modifier
                    .focusProperties {
                        up = favoritesFocus
                        right = FocusRequester.Cancel
                    }
                    .then(if (playlists.isEmpty()) Modifier.focusRequester(playlistRowFocus) else Modifier)
                    .then(if (focusedKey == "all-playlists") Modifier.focusRequester(contentFocus) else Modifier)
                    .onFocusChanged { if (it.isFocused) focusedKey = "all-playlists" },
                onClick = {
                    focusedKey = "all-playlists"
                    onAll()
                },
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("随机专辑", fontSize = 25.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(14.dp))
            Button(
                onClick = { refreshRandomAlbums() },
                enabled = !randomAlbumsLoading,
                modifier = Modifier
                    .size(width = 88.dp, height = 38.dp)
                    .focusRequester(refreshAlbumsFocus)
                    .focusProperties {
                        up = playlistRowFocus
                        // 列表为空时其 FousRequester 未挂载，改指向下一个可聚焦行头。
                        down = if (randomAlbums.isNotEmpty()) randomAlbumsRowFocus else refreshSongsFocus
                        left = FocusRequester.Cancel
                        right = FocusRequester.Cancel
                    },
                contentPadding = PaddingValues(0.dp),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (randomAlbumsLoading) "刷新中…" else "刷新",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(albumRowScroll)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            randomAlbums.forEachIndexed { index, album ->
                val key = "random-album:${album.guid.value}"
                AlbumLockup(
                    title = album.name,
                    subtitle = album.artistName.orEmpty(),
                    coverId = album.coverId,
                    modifier = Modifier
                        .then(if (index == 0) Modifier.focusRequester(randomAlbumsRowFocus) else Modifier)
                        .focusProperties {
                            up = refreshAlbumsFocus
                            if (index == 0) left = FocusRequester.Cancel
                            if (index == randomAlbums.lastIndex) right = FocusRequester.Cancel
                        }
                        .then(if (focusedKey == key) Modifier.focusRequester(contentFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) focusedKey = key },
                    onClick = {
                        focusedKey = key
                        onAlbum(album)
                    },
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("随机歌曲", fontSize = 25.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(14.dp))
            Button(
                onClick = { refreshRandomSongs() },
                enabled = !randomSongsLoading,
                modifier = Modifier
                    .size(width = 88.dp, height = 38.dp)
                    .focusRequester(refreshSongsFocus)
                    .focusProperties {
                        up = if (randomAlbums.isNotEmpty()) randomAlbumsRowFocus else refreshAlbumsFocus
                        down = if (randomSongs.isNotEmpty()) randomSongsRowFocus else FocusRequester.Cancel
                        left = FocusRequester.Cancel
                        right = FocusRequester.Cancel
                    },
                contentPadding = PaddingValues(0.dp),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (randomSongsLoading) "刷新中…" else "刷新",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(songRowScroll)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            randomSongs.forEachIndexed { index, track ->
                val key = "random-song:${track.guid.value}"
                TrackLockup(
                    title = track.title,
                    subtitle = track.artistName.orEmpty(),
                    coverId = track.coverId,
                    modifier = Modifier
                        .then(if (index == 0) Modifier.focusRequester(randomSongsRowFocus) else Modifier)
                        .focusProperties {
                            up = refreshSongsFocus
                            if (index == 0) left = FocusRequester.Cancel
                            if (index == randomSongs.lastIndex) right = FocusRequester.Cancel
                        }
                        .then(if (focusedKey == key) Modifier.focusRequester(contentFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) focusedKey = key },
                    onClick = {
                        focusedKey = key
                        // 菜单关闭后的焦点恢复统一走 DialogFocusRestorer（弹窗窗口移除后
                        // 才聚焦——onDismiss 里同步聚焦会被弹窗销毁时的焦点回收覆盖）。
                        homePendingRestore = { runCatching { contentFocus.requestFocus() } }
                        homeTrackMenu = TrackMenuRequest(
                            track = track,
                            play = { openSampledTrack(randomSongs, track) },
                        )
                    },
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("最近添加", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(recentRowScroll)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            recentlyAdded.forEachIndexed { index, track ->
                val key = "recent-added:${track.guid.value}"
                TrackLockup(
                    title = track.title,
                    subtitle = track.artistName.orEmpty(),
                    coverId = track.coverId,
                    modifier = Modifier
                        .then(if (index == 0) Modifier.focusRequester(recentlyAddedRowFocus) else Modifier)
                        .focusProperties {
                            // 随机歌曲行可能为空（未加载完成或曲库过小），此时上键显式取消。
                            up = if (randomSongs.isNotEmpty()) randomSongsRowFocus else FocusRequester.Cancel
                            if (index == 0) left = FocusRequester.Cancel
                            if (index == recentlyAdded.lastIndex) right = FocusRequester.Cancel
                        }
                        .then(if (focusedKey == key) Modifier.focusRequester(contentFocus) else Modifier)
                        .onFocusChanged { if (it.isFocused) focusedKey = key },
                    onClick = {
                        focusedKey = key
                        // 同随机歌曲卡：恢复统一走 DialogFocusRestorer（回被点卡片本身）。
                        homePendingRestore = { runCatching { contentFocus.requestFocus() } }
                        homeTrackMenu = TrackMenuRequest(
                            track = track,
                            play = { openSampledTrack(recentlyAdded, track) },
                        )
                    },
                )
            }
        }
        (actionError ?: playlistSnapshot.error)?.let { InlineError(it) }
        }
        }

        homeTrackMenu?.let { menu ->
            TrackContextMenuDialog(
                container = container,
                track = menu.track,
                // 菜单项点击内部会先调 onDismiss 再执行动作；这里只清状态，
                // 焦点恢复统一由下方 DialogFocusRestorer 在弹窗窗口移除后执行
                // （onDismiss 里同步聚焦会被弹窗销毁时的焦点回收覆盖，真机实测焦点错位）。
                onDismiss = { homeTrackMenu = null },
                onPlayNow = { menu.play() },
                onAddToPlaylist = {
                    // 菜单让位给加歌单弹窗：restore 留给加歌单关闭时的 restorer 消费。
                    homePlaylistTrack = menu.track
                    homeTrackMenu = null
                },
            )
        }
        // 菜单直接关闭（dismiss/现在播放/添加为下一首/加入收藏）→ 立即归还焦点；
        // 转加歌单路径 → 不消费，留给加歌单弹窗的 restorer。
        DialogFocusRestorer(visible = homeTrackMenu != null) {
            if (homePlaylistTrack == null) {
                val restore = homePendingRestore
                homePendingRestore = null
                restore?.invoke()
            }
        }
        DialogFocusRestorer(visible = homePlaylistTrack != null) {
            val restore = homePendingRestore
            homePendingRestore = null
            restore?.invoke()
        }
        homePlaylistTrack?.let { playlistTrack ->
            AddToPlaylistDialog(
                container = container,
                trackGuid = playlistTrack.guid.value,
                onDismiss = { homePlaylistTrack = null },
            )
        }
    }
}

internal data class FeatureArtworkItem(
    val title: String,
    val coverId: String?,
)

internal fun featureArtworkSlots(
    primary: List<FeatureArtworkItem>,
    fallback: List<FeatureArtworkItem> = emptyList(),
    limit: Int = 3,
): List<FeatureArtworkItem> {
    if (limit <= 0) return emptyList()
    return (primary + fallback)
        .asSequence()
        .mapNotNull { item ->
            item.coverId?.trim()?.takeIf(String::isNotEmpty)?.let { item.copy(coverId = it) }
        }
        .distinctBy { it.coverId }
        .take(limit)
        .toList()
}

@Composable
private fun HomeFeatureCard(
    title: String,
    kind: HomeArtworkKind,
    artwork: List<FeatureArtworkItem>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    val background = when (kind) {
        HomeArtworkKind.Roam -> Brush.horizontalGradient(listOf(FnColors.CardRoamStart, FnColors.CardRoamEnd))
        HomeArtworkKind.Favorites -> Brush.horizontalGradient(listOf(FnColors.CardFavoritesStart, FnColors.CardFavoritesEnd))
        HomeArtworkKind.Recent -> Brush.horizontalGradient(listOf(FnColors.CardRecentStart, FnColors.CardRecentEnd))
        HomeArtworkKind.Collection,
        HomeArtworkKind.PlaylistGrid,
        -> Brush.horizontalGradient(listOf(FnColors.CardCollectionStart, FnColors.CardCollectionEnd))
    }
    Button(
        onClick = onClick,
        modifier = modifier.height(138.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.018f),
        colors = ButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = FnColors.Text,
            focusedContainerColor = Color.Transparent,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = Color.Transparent,
            pressedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, FnColors.CardBorder), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(Modifier.fillMaxSize().background(background)) {
            FeatureCoverDeck(kind, artwork, Modifier.fillMaxSize())
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = 0.27f),
                            0.38f to Color.Black.copy(alpha = 0.06f),
                            1f to Color.Black.copy(alpha = 0.13f),
                        ),
                    ),
            )
            FeatureGlyph(
                kind = kind,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 16.dp).size(40.dp),
            )
            Text(
                title,
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 16.dp),
                fontSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun FeatureCoverDeck(
    kind: HomeArtworkKind,
    artwork: List<FeatureArtworkItem>,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    // 没有可摊的封面时也摊一张"特性插画"：卡片空着只剩一层渐变底，太难看了。
    val placements = deckPlacements(kind, artwork.size.coerceAtLeast(1))
    Box(modifier.clipToBounds()) {
        placements.forEach { placement ->
            val item = artwork.getOrNull(placement.itemIndex)
            val artworkShape = RoundedCornerShape(7.dp)
            // 固定单插画时（三张功能卡）：插画铺满整卡、上下裁切（Crop 语义）——
            // 画面利用率最高，窄屏卡片不再留大块渐变底；
            // 动态拼排（全部歌单卡）保持原 112dp 贴片布局。
            val featureMode = item == null
            Box(
                Modifier
                    .align(Alignment.Center)
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = with(density) {
                            if (featureMode) 0f else placement.translationXDp.dp.toPx()
                        }
                        translationY = with(density) {
                            if (featureMode) 0f else placement.translationYDp.dp.toPx()
                        }
                        rotationZ = if (featureMode) 0f else placement.rotation
                        shadowElevation = with(density) { if (featureMode) 0.dp.toPx() else 7.dp.toPx() }
                        shape = artworkShape
                        clip = true
                    }
                    .then(if (featureMode) Modifier else Modifier.border(0.5.dp, FnColors.FrameBorder, artworkShape)),
            ) {
                when {
                    // 兜底插画与卡片主题一致：收藏是心形、最近播放是时钟、随机漫游是黑胶。
                    item == null -> HomeFeatureArtwork(kind, Modifier.fillMaxSize())
                    item.coverId != null -> RemoteArtwork(
                        container = LocalAuthenticatedDependencies.current,
                        coverId = item.coverId,
                        variant = CoverVariant.Grid,
                        fallbackVariant = CoverVariant.Compact,
                        modifier = Modifier.fillMaxSize(),
                        shape = artworkShape,
                        contentScale = ContentScale.Crop,
                        placeholderContent = {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(FnColors.ArtworkPlaceholder, artworkShape),
                            )
                        },
                    )
                    else -> InitialArtworkPlaceholder(
                        text = item.title,
                        accent = if (kind == HomeArtworkKind.Roam) FnColors.Teal else FnColors.Coral,
                        modifier = Modifier.fillMaxSize(),
                        shape = artworkShape,
                    )
                }
            }
        }
    }
}

private fun deckPlacements(kind: HomeArtworkKind, artworkCount: Int): List<DeckPlacement> =
    when (kind) {
        HomeArtworkKind.Roam -> when (artworkCount.coerceAtMost(3)) {
            1 -> listOf(DeckPlacement(0, -72f, 3f, 0f))
            2 -> listOf(
                DeckPlacement(0, -118f, 7f, -8f),
                DeckPlacement(1, -24f, 5f, 8f),
            )
            3 -> listOf(
                DeckPlacement(0, -146f, 6f, -11f),
                DeckPlacement(1, -76f, 8f, 0f),
                DeckPlacement(2, -8f, 3f, 10f),
            )
            else -> emptyList()
        }
        HomeArtworkKind.Favorites -> when (artworkCount.coerceAtMost(3)) {
            1 -> listOf(DeckPlacement(0, -72f, 0f, 0f))
            2 -> listOf(
                DeckPlacement(0, -118f, 7f, -6f),
                DeckPlacement(1, -24f, 7f, 6f),
            )
            3 -> listOf(
                DeckPlacement(0, -140f, 8f, -7f),
                DeckPlacement(2, -8f, 8f, 7f),
                DeckPlacement(1, -72f, 0f, 0f),
            )
            else -> emptyList()
        }
        HomeArtworkKind.Recent -> when (artworkCount.coerceAtMost(3)) {
            1 -> listOf(DeckPlacement(0, -72f, 0f, 0f))
            2 -> listOf(
                DeckPlacement(0, -118f, 7f, -6f),
                DeckPlacement(1, -24f, 7f, 6f),
            )
            3 -> listOf(
                DeckPlacement(0, -140f, 8f, -7f),
                DeckPlacement(2, -8f, 8f, 7f),
                DeckPlacement(1, -72f, 0f, 0f),
            )
            else -> emptyList()
        }
        HomeArtworkKind.Collection,
        HomeArtworkKind.PlaylistGrid,
        -> emptyList()
    }

private data class DeckPlacement(
    val itemIndex: Int,
    val translationXDp: Float,
    val translationYDp: Float,
    val rotation: Float,
)

@Composable
private fun FeatureGlyph(kind: HomeArtworkKind, modifier: Modifier = Modifier) {
    // 三个卡片图标统一使用主题主色，保证随主题一致变化。
    val accent = FnColors.Coral
    Box(
        modifier
            .background(FnColors.ControlStrong.copy(alpha = 0.92f), CircleShape)
            .border(0.5.dp, FnColors.FrameBorder, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(25.dp)) {
            if (kind == HomeArtworkKind.Recent) {
                drawCircle(accent, radius = size.minDimension * 0.36f, style = Stroke(2.2.dp.toPx()))
                drawLine(accent, center, androidx.compose.ui.geometry.Offset(center.x, center.y - size.height * 0.22f), 2.2.dp.toPx(), StrokeCap.Round)
                drawLine(accent, center, androidx.compose.ui.geometry.Offset(center.x + size.width * 0.16f, center.y + size.height * 0.06f), 2.2.dp.toPx(), StrokeCap.Round)
            } else if (kind == HomeArtworkKind.Favorites) {
                drawPath(heartPath(size), color = accent, style = Stroke(width = 2.2.dp.toPx()))
            } else {
                val stroke = 2.1.dp.toPx()
                val startX = size.width * 0.08f
                val endX = size.width * 0.88f
                fun point(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(x, y)
                drawLine(accent, point(startX, size.height * 0.24f), point(size.width * 0.34f, size.height * 0.24f), stroke, StrokeCap.Round)
                drawLine(accent, point(size.width * 0.34f, size.height * 0.24f), point(size.width * 0.67f, size.height * 0.76f), stroke, StrokeCap.Round)
                drawLine(accent, point(size.width * 0.67f, size.height * 0.76f), point(endX, size.height * 0.76f), stroke, StrokeCap.Round)
                drawLine(accent, point(startX, size.height * 0.76f), point(size.width * 0.34f, size.height * 0.76f), stroke, StrokeCap.Round)
                drawLine(accent, point(size.width * 0.34f, size.height * 0.76f), point(size.width * 0.67f, size.height * 0.24f), stroke, StrokeCap.Round)
                drawLine(accent, point(size.width * 0.67f, size.height * 0.24f), point(endX, size.height * 0.24f), stroke, StrokeCap.Round)
                drawLine(accent, point(endX, size.height * 0.24f), point(size.width * 0.75f, size.height * 0.12f), stroke, StrokeCap.Round)
                drawLine(accent, point(endX, size.height * 0.24f), point(size.width * 0.75f, size.height * 0.36f), stroke, StrokeCap.Round)
                drawLine(accent, point(endX, size.height * 0.76f), point(size.width * 0.75f, size.height * 0.64f), stroke, StrokeCap.Round)
                drawLine(accent, point(endX, size.height * 0.76f), point(size.width * 0.75f, size.height * 0.88f), stroke, StrokeCap.Round)
            }
        }
    }
}

/**
 * 卡片封面：从曲库随机取最多 3 首歌曲的封面拼成叠层。
 * 首次请求可能撞上刚登录后的会话预热而失败，失败重试一次。
 */
private suspend fun randomTrackDeck(fetch: suspend () -> List<Track>): List<FeatureArtworkItem> {
    repeat(RANDOM_DECK_ATTEMPTS) { attempt ->
        val deck = runCatching { fetch() }.getOrNull().orEmpty().asSequence()
            .mapNotNull { track -> track.coverId?.let { FeatureArtworkItem(track.title, it) } }
            .distinctBy { it.coverId }
            .take(3)
            .toList()
        if (deck.isNotEmpty()) return deck
        if (attempt < RANDOM_DECK_ATTEMPTS - 1) delay(RANDOM_DECK_RETRY_DELAY_MS)
    }
    return emptyList()
}

private const val RANDOM_DECK_ATTEMPTS = 2
private const val RANDOM_DECK_RETRY_DELAY_MS = 700L

/** 卡片叠层封面在偏好里的键：「全部歌单」存一组，供下次启动秒出（三张功能卡已固定插画）。 */
private const val HOME_PREFETCH_LIMIT = 48
private const val ALL_PLAYLISTS_DECK_KEY = "all-playlists"

@Composable
private fun HomePlaylistLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    fallback: HomeArtworkKind? = null,
    derivedCovers: List<String> = emptyList(),
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Button(
        onClick = onClick,
        modifier = modifier.size(width = 190.dp, height = 174.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.018f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Card,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.CardFocused,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.CardFocused,
            pressedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(1.dp, FnColors.CardBorder), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(Modifier.fillMaxSize()) {
            // 封面顶到卡片上边（不缩小），文字行留 8dp 内边距。
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
            ) {
                PlaylistTileArtwork(
                    title = title,
                    coverId = coverId,
                    accent = FnColors.Coral,
                    modifier = Modifier.fillMaxSize(),
                    featureArtwork = fallback,
                    derivedCovers = derivedCovers,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                title,
                fontSize = 18.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                color = FnColors.Muted,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

internal fun isHomeBackConfirmed(
    previousBackAt: Long,
    currentBackAt: Long,
    windowMs: Long = 2_000L,
): Boolean = previousBackAt > 0L && currentBackAt >= previousBackAt &&
    currentBackAt - previousBackAt <= windowMs

@Composable
private fun BrowseMy(
    container: AuthenticatedAppDependencies,
    session: SessionState.SignedIn,
    playback: PlaybackUiState,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onGenres: () -> Unit,
    onGenre: (Genre) -> Unit,
    onArtists: () -> Unit,
    onAlbums: () -> Unit,
    onAllTracks: () -> Unit,
    onArtist: (Artist) -> Unit,
    onAlbum: (Album) -> Unit,
    onSettings: () -> Unit,
    onSwitchAccount: () -> Unit,
    onPlayer: () -> Unit,
) {
    val retainedStore = LocalLibraryRetainedState.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var sourcePickerVisible by remember { mutableStateOf(false) }
    var sources by remember { mutableStateOf<List<LoginHistoryEntry>>(emptyList()) }
    var testingSourceId by remember { mutableStateOf<String?>(null) }
    var switchingSourceId by remember { mutableStateOf<String?>(null) }
    var sourceStatuses by remember { mutableStateOf<Map<String, SourceRowStatus>>(emptyMap()) }
    LaunchedEffect(sourcePickerVisible) {
        if (sourcePickerVisible) {
            sources = runCatching { container.authenticatedActions.savedLoginEntries() }
                .getOrDefault(emptyList())
        }
    }
    val artistState = retainedStore.paged<Artist>("grid:artists")
    val albumState = retainedStore.paged<Album>("grid:albums")
    val artists = artistState.snapshot.entries
    val albums = albumState.snapshot.entries
    val artistsLoaded = artistState.snapshot.initialLoadCompleted
    val albumsLoaded = albumState.snapshot.initialLoadCompleted
    var focusedKey by rememberSaveable { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember { mutableStateOf(false) }
    val contentFocus = remember { FocusRequester() }
    val nowPlayingFocus = remember { FocusRequester() }
    val homeTabFocus = remember { FocusRequester() }
    val myTabFocus = remember { FocusRequester() }
    val settingsFocus = remember { FocusRequester() }
    val searchEntryFocus = remember { FocusRequester() }
    val switchAccountFocus = remember { FocusRequester() }
    val artistRowFocus = remember { FocusRequester() }
    val albumRowFocus = remember { FocusRequester() }
    val genreRowFocus = remember { FocusRequester() }
    val libraryRowFocus = remember { FocusRequester() }
    val genreState = retainedStore.list<Genre>("genres")
    val genres = genreState.snapshot.entries
    LaunchedEffect(Unit) {
        retainedStore.loadListOnce(genreState) { container.musicRepository.genres() }
    }
    val listState = rememberLazyListState()
    val scope = retainedStore.scope
    LaunchedEffect(Unit) {
        retainedStore.loadFirstPageOnce(
            artistState,
            { page -> container.musicRepository.artists(page, FULL_CATALOG_PAGE_SIZE) },
        ) { it.guid.value }
        retainedStore.loadFirstPageOnce(
            albumState,
            { page -> container.musicRepository.albums(page, FULL_CATALOG_PAGE_SIZE) },
        ) { it.guid.value }
    }
    LaunchedEffect(artistsLoaded, albumsLoaded, playback.hasMedia, focusedKey) {
        if (initialFocusRequested) return@LaunchedEffect
        val allContentLoaded = artistsLoaded && albumsLoaded
        val restoringChrome = focusedKey == "settings" || focusedKey == "switch-account" ||
            playback.hasMedia && focusedKey == "now-playing"
        if (!allContentLoaded && !restoringChrome) return@LaunchedEffect
        val availableKeys = buildList {
            if (allContentLoaded) {
                addAll(artists.take(8).map { "artist:${it.guid.value}" })
                add("all-artists")
                addAll(albums.take(8).map { "album:${it.guid.value}" })
                add("all-albums")
                // 风格键必须在这里：否则从“全部风格/风格详情”返回时保存的
                // focusedKey 被判为无效，焦点会回落到标签而不是原来的卡片。
                addAll(genres.take(8).map { "genre:${it.guid.value}" })
                add("all-genres")
                add("all-tracks")
            }
            if (playback.hasMedia) add("now-playing")
            add("search")
            add("settings")
            add("switch-account")
        }
        val restored = focusedKey?.takeIf(availableKeys::contains)
        if (restored == null) {
            // 首次进入：焦点落在“我的”标签——按下键到搜索栏，按左键依次到首页、播放小窗口。
            yield()
            runCatching { myTabFocus.requestFocus() }
            initialFocusRequested = true
            return@LaunchedEffect
        }
        focusedKey = restored
        yield()
        runCatching { contentFocus.requestFocus() }
        initialFocusRequested = true
    }
    val window = LocalAdaptiveWindow.current
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = window.horizontalMargin)
            .padding(top = if (window.shortHeight) 12.dp else 24.dp),
    ) {
        LibraryTopBar(
            playback = playback,
            selectedHome = false,
            onHome = onHome,
            onMy = {},
            onPlayer = {
                focusedKey = "now-playing"
                onPlayer()
            },
            modifier = Modifier
                .then(if (focusedKey == "now-playing") Modifier.focusRequester(contentFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) focusedKey = "now-playing" },
            nowPlayingFocus = nowPlayingFocus,
            homeTabFocus = homeTabFocus,
            myTabFocus = myTabFocus,
            contentDownFocus = searchEntryFocus,
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onSearch,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .focusRequester(searchEntryFocus)
                .focusProperties {
                    down = settingsFocus
                    // 左键链：搜索栏 → 首页标签 → 播放小窗口（与顶部导航顺序一致）。
                    left = homeTabFocus
                }
                .then(if (focusedKey == "search") Modifier.focusRequester(contentFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) focusedKey = "search" },
            colors = ButtonDefaults.colors(
                containerColor = FnColors.Card,
                contentColor = FnColors.Muted,
                focusedContainerColor = FnColors.CardFocused,
                focusedContentColor = FnColors.Text,
            ),
            border = ButtonDefaults.border(
                border = Border(BorderStroke(0.5.dp, FnColors.CardBorder)),
                focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral)),
                pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral)),
            ),
            contentPadding = PaddingValues(start = 20.dp),
        ) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Text("🔍", fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Text("搜索歌手、专辑、歌曲", fontSize = 17.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        ProfileStrip(
            username = session.user.username,
            serverName = session.server.name,
            focusedKey = focusedKey,
            restoredFocus = contentFocus,
            settingsFocus = settingsFocus,
            switchAccountFocus = switchAccountFocus,
            homeTabFocus = homeTabFocus,
            myTabFocus = myTabFocus,
            artistRowFocus = artistRowFocus,
            searchUpFocus = searchEntryFocus,
            onFocused = { focusedKey = it },
            onSettings = {
                focusedKey = "settings"
                onSettings()
            },
            onSwitchAccount = {
                focusedKey = "switch-account"
                sourcePickerVisible = true
            },
        )
        // 音乐源弹窗关闭（dismiss/切换成功）后焦点回到"切换音乐源"按钮；
        // onAdd 跳登录页路径也走这里，路由随后整体切换，无害。
        DialogFocusRestorer(visible = sourcePickerVisible) {
            runCatching { switchAccountFocus.requestFocus() }
        }
        if (sourcePickerVisible) {
            SourcePickerDialog(
                sources = sources,
                activeProfileId = container.authenticatedActions.activeSourceId(),
                statuses = sourceStatuses,
                testingProfileId = testingSourceId,
                onTest = { entry ->
                    if (testingSourceId == null) {
                        testingSourceId = entry.id
                        sourceStatuses = sourceStatuses + (entry.id to SourceRowStatus.testing())
                        coroutineScope.launch {
                            val result = runCatching {
                                container.authenticatedActions.testSource(entry.id)
                            }.getOrNull()
                            sourceStatuses = sourceStatuses + (entry.id to sourceTestStatus(result))
                            testingSourceId = null
                        }
                    }
                },
                onDismiss = { sourcePickerVisible = false },
                onSelect = { entry ->
                    // 「切换音乐源」列表：点一条 = 直接切换（切换失败才提示，不动当前会话）。
                    switchingSourceId = entry.id
                    sourceStatuses = sourceStatuses + (entry.id to SourceRowStatus.switching())
                    coroutineScope.launch {
                        runCatching {
                            container.authenticatedActions.switchAccountWithHistory(entry.id, null, true)
                        }.onFailure { failure ->
                            Toast.makeText(
                                context,
                                "切换失败：${errorMessage((failure as? AppException)?.error ?: AppError.Unknown())}",
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                        switchingSourceId = null
                        sourceStatuses = sourceStatuses - entry.id
                        sourcePickerVisible = false
                    }
                },
                onDelete = { entry ->
                    coroutineScope.launch {
                        runCatching { container.authenticatedActions.deleteSavedLoginEntry(entry.id) }
                        sources = runCatching { container.authenticatedActions.savedLoginEntries() }
                            .getOrDefault(emptyList())
                    }
                },
                onAdd = {
                    sourcePickerVisible = false
                    onSwitchAccount()
                },
            )
        }
        Spacer(Modifier.height(10.dp))
        // 非惰性列表：四个 band 全部常驻组合，band 级 FocusRequester 不因回收失效
        // （惰性回收会让相邻 band 的上/下键目标变成未挂载 requester，导致焦点卡死）。
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            MediaBand(
                "歌手",
                    artists.take(8).map {
                        val key = "artist:${it.guid.value}"
                        BandEntry(it.name, artistCountLabel(it.trackCount), it.coverId, BandKind.Artist, key) {
                            focusedKey = key
                            onArtist(it)
                        }
                    },
                    BandEntry("全部歌手", "浏览完整列表", null, BandKind.Artist, "all-artists") {
                        focusedKey = "all-artists"
                        onArtists()
                    },
                    focusedKey,
                    contentFocus,
                    rowFocusRequester = artistRowFocus,
                    upFocusRequester = settingsFocus,
                    downFocusRequester = albumRowFocus,
                    onFocused = { focusedKey = it },
                )
            MediaBand(
                "专辑",
                albums.take(8).map {
                    val key = "album:${it.guid.value}"
                    BandEntry(it.name, it.artistName.orEmpty(), it.coverId, BandKind.Album, key) {
                        focusedKey = key
                        onAlbum(it)
                    }
                },
                BandEntry("全部专辑", "浏览完整列表", null, BandKind.Album, "all-albums", artworkRes = R.drawable.cover_all_albums) {
                    focusedKey = "all-albums"
                    onAlbums()
                },
                focusedKey,
                contentFocus,
                rowFocusRequester = albumRowFocus,
                upFocusRequester = artistRowFocus,
                downFocusRequester = genreRowFocus,
                onFocused = { focusedKey = it },
            )
            MediaBand(
                "风格",
                genres.take(8).map { genre ->
                    val key = "genre:" + genre.guid.value
                    BandEntry(genre.name, "风格", null, BandKind.Genre, key) {
                        focusedKey = key
                        onGenre(genre)
                    }
                },
                BandEntry("全部风格", "按风格筛选歌曲", null, BandKind.Genre, "all-genres") {
                    focusedKey = "all-genres"
                    onGenres()
                },
                focusedKey,
                contentFocus,
                rowFocusRequester = genreRowFocus,
                upFocusRequester = albumRowFocus,
                downFocusRequester = libraryRowFocus,
                onFocused = { focusedKey = it },
            )
            MediaBand(
                "音乐库",
                emptyList(),
                BandEntry("全部歌曲", "完整曲库", null, BandKind.Library, "all-tracks") {
                    focusedKey = "all-tracks"
                    onAllTracks()
                },
                focusedKey,
                contentFocus,
                rowFocusRequester = libraryRowFocus,
                upFocusRequester = genreRowFocus,
                downFocusRequester = FocusRequester.Cancel,
                onFocused = { focusedKey = it },
            )
        }
    }
}

@Composable
private fun ProfileStrip(
    username: String,
    serverName: String,
    focusedKey: String?,
    restoredFocus: FocusRequester,
    settingsFocus: FocusRequester,
    switchAccountFocus: FocusRequester,
    homeTabFocus: FocusRequester,
    myTabFocus: FocusRequester,
    artistRowFocus: FocusRequester,
    searchUpFocus: FocusRequester? = null,
    onFocused: (String) -> Unit,
    onSettings: () -> Unit,
    onSwitchAccount: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(start = 4.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileAvatar(username, Modifier.size(40.dp))

        Spacer(Modifier.width(12.dp))
        // 账户信息列紧贴头像（不占满），「切换音乐源」紧跟其后；「设置」由尾部弹性空隙推到最右。
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                username.ifBlank { "音乐用户" },
                fontSize = 18.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            ServerChip(serverName)
        }
        Spacer(Modifier.width(12.dp))
        ProfileActionButton(
            label = "切换音乐源",
            glyph = ProfileGlyph.SwitchAccount,
            modifier = Modifier
                .width(134.dp)
                .focusProperties {
                    left = FocusRequester.Cancel
                    right = settingsFocus
                    // 与旁边"设置"一致：UP 回搜索框（正上方横贯全宽），
                    // 之前直接跳到顶栏 tab，多跳一层。
                    up = searchUpFocus ?: myTabFocus
                    down = artistRowFocus
                }
                .focusRequester(switchAccountFocus)
                .then(if (focusedKey == "switch-account") Modifier.focusRequester(restoredFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) onFocused("switch-account") },
            onClick = onSwitchAccount,
        )
        Spacer(Modifier.weight(1f))
        ProfileActionButton(
            label = "设置",
            glyph = ProfileGlyph.Settings,
            modifier = Modifier
                .width(83.dp)
                .focusProperties {
                    left = switchAccountFocus
                    right = FocusRequester.Cancel
                    up = searchUpFocus ?: homeTabFocus
                    down = artistRowFocus
                }
                .focusRequester(settingsFocus)
                .then(if (focusedKey == "settings") Modifier.focusRequester(restoredFocus) else Modifier)
                .onFocusChanged { if (it.isFocused) onFocused("settings") },
            onClick = onSettings,
        )
    }
}

@Composable
private fun ProfileAvatar(username: String, modifier: Modifier = Modifier) {
    Box(
        modifier.background(
            brush = Brush.linearGradient(
                listOf(FnArt.AvatarStart, FnArt.AvatarMid, FnArt.AvatarEnd),
            ),
            shape = CircleShape,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            username.trim().take(1).ifBlank { "音" }.uppercase(),
            color = FnColors.Background,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ServerChip(serverName: String) {
    val shape = CircleShape
    Row(
        modifier = Modifier
            .width(132.dp)
            .height(18.dp)
            .border(0.5.dp, FnColors.FrameBorder, shape)
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProfileGlyphCanvas(ProfileGlyph.Server, Modifier.size(11.dp), FnColors.Muted)
        Spacer(Modifier.width(5.dp))
        Text(
            // 与音乐源管理窗口一致：旧条目存的简写 "fn" 显示为正式名称
            (serverName.takeIf { it.isNotBlank() && !it.equals("fn", ignoreCase = true) }
                ?: "飞牛音乐").ifBlank { "NAS" },
            color = FnColors.Muted,
            fontSize = 10.sp,
            lineHeight = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private enum class ProfileGlyph { Settings, SwitchAccount, Server }

@Composable
private fun ProfileActionButton(
    label: String,
    glyph: ProfileGlyph,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    Button(
        onClick = onClick,
        // +15%：36→41dp，图标 15→17dp、文字 13→15sp，车机触摸更好点。
        modifier = modifier.height(41.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.035f),
        colors = ButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = FnColors.Muted,
            focusedContainerColor = FnColors.Coral.copy(alpha = 0.08f),
            focusedContentColor = FnColors.Coral,
            pressedContainerColor = FnColors.Coral.copy(alpha = 0.13f),
            pressedContentColor = FnColors.Coral,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, FnColors.FrameBorder), shape = shape),
            focusedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
    ) {
        ProfileGlyphCanvas(glyph, Modifier.size(17.dp), LocalContentColor.current)
        Spacer(Modifier.width(7.dp))
        Text(label, fontSize = 15.sp, lineHeight = 17.sp, maxLines = 1)
    }
}

@Composable
private fun ProfileGlyphCanvas(
    glyph: ProfileGlyph,
    modifier: Modifier = Modifier,
    color: Color,
) {
    Canvas(modifier) {
        val stroke = 1.45.dp.toPx()
        when (glyph) {
            ProfileGlyph.Settings -> {
                drawCircle(color, size.minDimension * 0.24f, center, style = Stroke(stroke))
                drawCircle(color, size.minDimension * 0.06f, center)
                repeat(8) { index ->
                    val angle = index * Math.PI.toFloat() / 4f
                    val inner = size.minDimension * 0.34f
                    val outer = size.minDimension * 0.46f
                    drawLine(
                        color,
                        androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(angle) * inner, center.y + kotlin.math.sin(angle) * inner),
                        androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(angle) * outer, center.y + kotlin.math.sin(angle) * outer),
                        stroke,
                        StrokeCap.Round,
                    )
                }
            }
            ProfileGlyph.SwitchAccount -> {
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.33f), androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.33f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.33f), androidx.compose.ui.geometry.Offset(size.width * 0.66f, size.height * 0.17f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.33f), androidx.compose.ui.geometry.Offset(size.width * 0.66f, size.height * 0.49f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.69f), androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.69f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.69f), androidx.compose.ui.geometry.Offset(size.width * 0.34f, size.height * 0.53f), stroke, StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.69f), androidx.compose.ui.geometry.Offset(size.width * 0.34f, size.height * 0.85f), stroke, StrokeCap.Round)
            }
            ProfileGlyph.Server -> {
                val shape = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx())
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.06f, size.height * 0.08f), size = androidx.compose.ui.geometry.Size(size.width * 0.88f, size.height * 0.34f), cornerRadius = shape, style = Stroke(stroke))
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.06f, size.height * 0.58f), size = androidx.compose.ui.geometry.Size(size.width * 0.88f, size.height * 0.34f), cornerRadius = shape, style = Stroke(stroke))
            }
        }
    }
}

private enum class BandKind { Artist, Album, Genre, Library }

private data class BandEntry(
    val title: String,
    val subtitle: String,
    val coverId: String?,
    val kind: BandKind,
    val focusKey: String,
    /** 终端卡片的静态封面资源（如“全部专辑”），优先于 coverId/占位图。 */
    val artworkRes: Int? = null,
    val action: (() -> Unit)?,
)

internal fun mediaBandReturnFocusKey(
    entryKeys: List<String>,
    terminalKey: String,
    lastFocusedKey: String?,
): String = lastFocusedKey
    ?.takeIf { it == terminalKey || it in entryKeys }
    ?: entryKeys.firstOrNull()
    ?: terminalKey

@Composable
private fun MediaBand(
    title: String,
    entries: List<BandEntry>,
    terminalEntry: BandEntry,
    focusedKey: String?,
    focusRequester: FocusRequester,
    rowFocusRequester: FocusRequester,
    upFocusRequester: FocusRequester,
    downFocusRequester: FocusRequester,
    onFocused: (String) -> Unit,
) {
    var lastFocusedEntryKey by rememberSaveable(terminalEntry.focusKey) {
        mutableStateOf<String?>(null)
    }
    val entryKeys = entries.map(BandEntry::focusKey)
    val returnFocusKey = mediaBandReturnFocusKey(
        entryKeys = entryKeys,
        terminalKey = terminalEntry.focusKey,
        lastFocusedKey = lastFocusedEntryKey,
    )
    Column {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        // Row + horizontalScroll：条目常驻组合，行级 FocusRequester 不会因回收失效。
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            entries.forEachIndexed { index, entry ->
                BandLockup(
                    entry,
                    Modifier
                        .focusProperties {
                            if (index == 0) left = FocusRequester.Cancel
                            up = upFocusRequester
                            down = downFocusRequester
                        }
                        .then(if (returnFocusKey == entry.focusKey) Modifier.focusRequester(rowFocusRequester) else Modifier)
                        .then(if (focusedKey == entry.focusKey) Modifier.focusRequester(focusRequester) else Modifier)
                        .onFocusChanged {
                            if (it.isFocused) {
                                lastFocusedEntryKey = entry.focusKey
                                onFocused(entry.focusKey)
                            }
                        },
                )
            }
            BandLockup(
                terminalEntry,
                Modifier
                    .focusProperties {
                        if (entries.isEmpty()) left = FocusRequester.Cancel
                        right = FocusRequester.Cancel
                        up = upFocusRequester
                        down = downFocusRequester
                    }
                    .then(if (returnFocusKey == terminalEntry.focusKey) Modifier.focusRequester(rowFocusRequester) else Modifier)
                    .then(if (focusedKey == terminalEntry.focusKey) Modifier.focusRequester(focusRequester) else Modifier)
                    .onFocusChanged {
                        if (it.isFocused) {
                            lastFocusedEntryKey = terminalEntry.focusKey
                            onFocused(terminalEntry.focusKey)
                        }
                    },
            )
        }
    }
}

@Composable
private fun BandLockup(entry: BandEntry, modifier: Modifier = Modifier) {
    when (entry.kind) {
        BandKind.Artist -> ArtistLockup(
            entry.title,
            entry.subtitle,
            entry.coverId,
            modifier = modifier,
            enabled = entry.action != null,
        ) { entry.action?.invoke() }
        BandKind.Album -> AlbumLockup(
            entry.title,
            entry.subtitle,
            entry.coverId,
            modifier = modifier,
            enabled = entry.action != null,
            artworkRes = entry.artworkRes,
        ) { entry.action?.invoke() }
        BandKind.Genre -> GenreLockup(
            entry.title,
            entry.subtitle,
            entry.coverId,
            modifier = modifier,
            enabled = entry.action != null,
        ) { entry.action?.invoke() }
        BandKind.Library -> MyLibraryLockup(
            entry.title,
            entry.subtitle,
            modifier = modifier,
            enabled = entry.action != null,
        ) { entry.action?.invoke() }
    }
}

@Composable
private fun MyLibraryLockup(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    val artworkShape = RoundedCornerShape(4.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier.size(width = 170.dp, height = 95.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(7.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            CollectionArtworkFallbackContent(
                title = title,
                fallback = CollectionArtworkFallback.Collection,
                modifier = Modifier.size(73.dp),
                shape = artworkShape,
            )
            Spacer(Modifier.width(9.dp))
            LockupLabels(title, subtitle, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AllPlaylists(container: AuthenticatedAppDependencies, onBack: () -> Unit, onOpen: (Playlist) -> Unit) {
    val retainedStore = LocalLibraryRetainedState.current
    val playlistState = retainedStore.list<Playlist>("playlists")
    val playlists = playlistState.snapshot.entries
    val playlistCovers by container.musicRepository.playlistCovers.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        retainedStore.loadListOnce(playlistState, container.musicRepository::playlists)
    }
    LaunchedEffect(playlists) {
        // playlist/list 不带 trackCount（永远 null），不能拿它当过滤条件，
        // 否则拼排封面永远不会被拉取。空歌单自然返回空列表并回落默认样式。
        playlists.forEach { playlist ->
            retainedStore.scope.launch {
                container.musicRepository.playlistCoverCandidates(playlist.guid.value)
            }
        }
    }
    GridPage(
        "全部歌单",
        playlists,
        { it.guid.value },
        onBack = onBack,
        onOpen = onOpen,
    ) { playlist, modifier, onClick ->
        PlaylistTile(
            playlist.name,
            "歌单",
            playlist.coverId,
            FnColors.Coral,
            derivedCovers = playlistCovers[playlist.guid.value].orEmpty(),
            modifier = modifier,
            onClick = onClick,
        )
    }
}

@Composable
private fun ArtistGrid(
    container: AuthenticatedAppDependencies,
    onBack: () -> Unit,
    onOpen: (Artist) -> Unit,
) {
    PagedCatalogPage(
        stateKey = "artists",
        title = "全部歌手",
        totalLabel = { "$it 位歌手" },
        loader = { page -> container.musicRepository.artists(page, FULL_CATALOG_PAGE_SIZE) },
        key = { it.guid.value },
        onBack = onBack,
        onOpen = onOpen,
    ) { artist, modifier, onClick ->
        ArtistLockup(artist.name, artistCountLabel(artist.trackCount), artist.coverId, modifier = modifier, onClick = onClick)
    }
}

@Composable
private fun AlbumGrid(
    container: AuthenticatedAppDependencies,
    onBack: () -> Unit,
    onOpen: (Album) -> Unit,
) {
    PagedCatalogPage(
        stateKey = "albums",
        title = "全部专辑",
        totalLabel = { "$it 张专辑" },
        loader = { page -> container.musicRepository.albums(page, FULL_CATALOG_PAGE_SIZE) },
        key = { it.guid.value },
        onBack = onBack,
        onOpen = onOpen,
    ) { album, modifier, onClick ->
        AlbumLockup(album.name, album.artistName.orEmpty(), album.coverId, modifier = modifier, onClick = onClick)
    }
}

@Composable
private fun <T> PagedCatalogPage(
    stateKey: String,
    title: String,
    totalLabel: (Int) -> String,
    loader: suspend (Int) -> Page<T>,
    key: (T) -> String,
    onBack: (() -> Unit)? = null,
    onOpen: (T) -> Unit,
    item: @Composable (T, Modifier, () -> Unit) -> Unit,
) {
    val retainedStore = LocalLibraryRetainedState.current
    val retained = retainedStore.paged<T>("grid:$stateKey")
    val snapshot = retained.snapshot
    val entries = snapshot.entries
    var currentPage by rememberSaveable(stateKey) { mutableStateOf(1) }
    var focusedKey by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var lastFocusedIndex by rememberSaveable(stateKey) { mutableStateOf(0) }
    var pendingPage by remember(stateKey) { mutableStateOf<Int?>(null) }
    var pagerFocusedTarget by remember(stateKey) { mutableStateOf<CatalogPagerTarget?>(null) }
    var initialFocusRequested by remember(stateKey) { mutableStateOf(false) }
    val previousPageFocus = remember(stateKey) { FocusRequester() }
    val nextPageFocus = remember(stateKey) { FocusRequester() }
    val backFocus = remember(stateKey) { FocusRequester() }

    fun load(target: Int) {
        if (retained.loading || target > 1 && !retained.snapshot.hasNext) return
        retained.loading = true
        retainedStore.scope.launch {
            runCatching { loader(target) }
                .onSuccess { retained.snapshot = retainLoadedPage(retained.snapshot, it, key) }
                .onFailure {
                    retained.snapshot = retained.snapshot.copy(
                        error = (it as? AppException)?.error ?: AppError.Unknown(),
                        initialLoadCompleted = retained.snapshot.initialLoadCompleted || target == 1,
                    )
                }
            retained.loading = false
        }
    }
    LaunchedEffect(stateKey) {
        if (shouldLoadInitialPage(retained.snapshot)) {
            load(1)
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val window = LocalAdaptiveWindow.current
        val pageSize = FULL_CATALOG_PAGE_SIZE
        val horizontalPadding = window.horizontalMargin
        val verticalPadding = if (window.shortHeight) 16.dp else 44.dp
        // Four fixed columns stay the tuned TV layout; narrower car screens
        // shrink the column count so all 12 page items remain reachable.
        val columns = fittedGridColumns(
            availableWidth = maxWidth - horizontalPadding * 2,
            maxColumns = 4,
        )
        val totalPages = catalogPageCount(snapshot.total, entries.size, pageSize)
        val visibleEntries = catalogPageEntries(entries, currentPage, pageSize)
        val itemFocuses = remember(stateKey, pageSize) { List(pageSize) { FocusRequester() } }
        val retryFocus = remember(stateKey) { FocusRequester() }
        val canPrevious = currentPage > 1
        val canNext = currentPage < totalPages
        val returnItemFocus = itemFocuses[
            lastFocusedIndex.coerceIn(0, visibleEntries.lastIndex.coerceAtLeast(0)),
        ]

        fun showPage(target: Int) {
            if (target !in 1..totalPages) return
            val start = catalogPageStartIndex(target, pageSize)
            if (start < entries.size) {
                currentPage = target
                pendingPage = null
            } else {
                pendingPage = target
                if (!retained.loading) load(target)
            }
        }

        // currentPage 必须在 keys 里：被点条目在第 2 页以后时，恢复要先翻页
        // （此前翻完页直接 return，currentPage 不在 keys 导致 effect 不再重跑，
        // 页面对了但焦点没人管）。翻页完成后走同一套帧循环重试聚焦。
        LaunchedEffect(snapshot.initialLoadCompleted, entries, pageSize, focusedKey, currentPage) {
            if (!snapshot.initialLoadCompleted || entries.isEmpty() || initialFocusRequested) return@LaunchedEffect
            val retainedIndex = focusedKey?.let { retainedKey -> entries.indexOfFirst { key(it) == retainedKey } } ?: -1
            val targetPage = if (retainedIndex >= 0) retainedIndex / pageSize + 1 else currentPage.coerceIn(1, totalPages)
            if (currentPage != targetPage) {
                currentPage = targetPage
                return@LaunchedEffect
            }
            val targetIndex = if (retainedIndex >= 0) retainedIndex % pageSize else 0
            focusedKey = key(visibleEntries.getOrElse(targetIndex) { visibleEntries.first() })
            lastFocusedIndex = targetIndex.coerceAtMost(visibleEntries.lastIndex)
            var restored = false
            var firstFrame = 0L
            while (!restored) {
                val now = withFrameNanos { it }
                if (firstFrame == 0L) firstFrame = now
                if (now - firstFrame > 1_000_000_000L) break
                restored = runCatching { itemFocuses[lastFocusedIndex].requestFocus() }.getOrDefault(false)
            }
            if (restored) initialFocusRequested = true
        }

        LaunchedEffect(snapshot.initialLoadCompleted, entries, snapshot.error) {
            if (
                !snapshot.initialLoadCompleted ||
                entries.isNotEmpty() ||
                snapshot.error == null ||
                initialFocusRequested
            ) return@LaunchedEffect
            yield()
            runCatching { retryFocus.requestFocus() }
            initialFocusRequested = true
        }

        LaunchedEffect(snapshot.initialLoadCompleted, totalPages, pageSize) {
            if (snapshot.initialLoadCompleted && currentPage > totalPages) currentPage = totalPages
        }

        LaunchedEffect(currentPage, pageSize, entries.size, snapshot.page, snapshot.hasNext) {
            if (
                snapshot.initialLoadCompleted &&
                !retained.loading &&
                shouldPrefetchCatalogContinuation(currentPage, pageSize, entries.size, snapshot.hasNext)
            ) {
                load(snapshot.page + 1)
            }
        }

        LaunchedEffect(pendingPage, entries.size, snapshot.hasNext, retained.loading, snapshot.error) {
            val target = pendingPage ?: return@LaunchedEffect
            if (catalogPageStartIndex(target, pageSize) < entries.size) {
                currentPage = target.coerceAtMost(totalPages)
                pendingPage = null
            } else if (!retained.loading && snapshot.hasNext && snapshot.error == null) {
                load(target)
            } else if (!retained.loading) {
                pendingPage = null
            }
        }

        LaunchedEffect(canPrevious, canNext, pagerFocusedTarget) {
            when {
                pagerFocusedTarget == CatalogPagerTarget.Previous && !canPrevious && canNext -> {
                    yield()
                    runCatching { nextPageFocus.requestFocus() }
                }

                pagerFocusedTarget == CatalogPagerTarget.Next && !canNext && canPrevious -> {
                    yield()
                    runCatching { previousPageFocus.requestFocus() }
                }
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                onBack?.let { onBack ->
                    DetailBackButton(
                        modifier = Modifier
                            .focusRequester(backFocus)
                            .focusProperties {
                                // 左右与上均不移动；下键进入网格首行。
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                                up = FocusRequester.Cancel
                                down = itemFocuses.getOrNull(0) ?: FocusRequester.Cancel
                            },
                        onClick = onBack,
                    )
                    Spacer(Modifier.width(16.dp))
                }
                Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                snapshot.total?.let { total ->
                    Spacer(Modifier.width(14.dp))
                    Text(totalLabel(total), color = FnColors.Muted, fontSize = 12.sp)
                }
                snapshot.error?.let { error ->
                    Spacer(Modifier.width(18.dp))
                    Text(appErrorMessage(error), color = FnColors.Coral, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            // 网格占满页头与翻页器之间的剩余空间：大屏（电视）网格区域吃掉全部富余、
            // 翻页器钉底；矮屏（车机）网格收缩、一页 12 项放不下时在网格内滚动。
            // 此前非滚动分支的固定 heightIn(min) 会在车机上把翻页器整行顶出屏幕外。
            // 非惰性网格：每页固定 12 项，全部常驻组合。惰性网格在窄屏滚动时会
            // 回收条目，itemFocuses 随之失效，上下左右焦点目标变成未挂载的
            // FocusRequester，表现为“焦点卡死无法移动”（与首页各行同类问题）。
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                visibleEntries.chunked(columns).forEachIndexed { rowIndex, rowEntries ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowEntries.forEachIndexed { column, entry ->
                            val index = rowIndex * columns + column
                            val entryKey = key(entry)
                            val nextRowIndex = index + columns
                            val pagerTarget = catalogPagerTarget(column, columns, canPrevious, canNext)
                            // 点击（触摸与 D-pad OK 皆经此）记录 focusedKey：返回时恢复到被点条目。
                            val itemOnClick = {
                                focusedKey = entryKey
                                lastFocusedIndex = index
                                onOpen(entry)
                            }
                            item(
                                entry,
                                Modifier
                                    .focusProperties {
                                        left = itemFocuses.getOrNull(index - 1)
                                            ?.takeIf { column > 0 }
                                            ?: FocusRequester.Cancel
                                        right = itemFocuses.getOrNull(index + 1)
                                            ?.takeIf { column < columns - 1 && index + 1 < visibleEntries.size }
                                            ?: FocusRequester.Cancel
                                        // 首行向上到返回按钮（此前为 Cancel，导致返回按钮遥控器够不到）。
                                        up = itemFocuses.getOrNull(index - columns)
                                            ?: if (onBack != null) backFocus else FocusRequester.Cancel
                                        down = if (nextRowIndex < visibleEntries.size) {
                                            itemFocuses[nextRowIndex]
                                        } else {
                                            when (pagerTarget) {
                                                CatalogPagerTarget.Previous -> previousPageFocus
                                                CatalogPagerTarget.Next -> nextPageFocus
                                                null -> FocusRequester.Cancel
                                            }
                                        }
                                    }
                                    .focusRequester(itemFocuses[index])
                                    .onFocusChanged {
                                        if (it.isFocused) {
                                            focusedKey = entryKey
                                            lastFocusedIndex = index
                                        }
                                    },
                                itemOnClick,
                            )
                        }
                    }
                }
            }
            if (visibleEntries.isEmpty() && snapshot.error != null) {
                CatalogRetryButton(
                    loading = retained.loading,
                    modifier = Modifier.focusRequester(retryFocus),
                ) { load(1) }
            }
            // 翻页器与网格的保底间距：网格区域可收缩后这里也不会贴上卡片行，
            // 翻页器始终钉在可视区底部（车机矮屏实测此前整行被顶出屏幕）。
            Spacer(Modifier.height(12.dp))
            CatalogPager(
                currentPage = currentPage,
                totalPages = totalPages,
                canPrevious = canPrevious,
                canNext = canNext,
                hasGridItems = visibleEntries.isNotEmpty(),
                previousFocus = previousPageFocus,
                nextFocus = nextPageFocus,
                upFocus = returnItemFocus,
                onPagerFocused = { pagerFocusedTarget = it },
                onPrevious = { showPage(currentPage - 1) },
                onNext = { showPage(currentPage + 1) },
            )
        }
    }
}

@Composable
private fun <T> GridPage(
    title: String,
    entries: List<T>,
    key: (T) -> String,
    onBack: (() -> Unit)? = null,
    onOpen: (T) -> Unit,
    item: @Composable (T, Modifier, () -> Unit) -> Unit,
) {
    var focusedKey by rememberSaveable(title) { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember(title) { mutableStateOf(false) }
    val contentFocus = remember(title) { FocusRequester() }
    val backFocus = remember(title) { FocusRequester() }
    val firstItemFocus = remember(title) { FocusRequester() }
    val gridState = rememberLazyGridState()
    LaunchedEffect(entries, focusedKey) {
        if (entries.isEmpty() || initialFocusRequested) return@LaunchedEffect
        val keys = entries.map(key)
        focusedKey = focusedKey?.takeIf(keys::contains) ?: keys.first()
        // 恢复到被点条目：先滚到它（可能远在网格下方，LazyColumn 未组合时
        // requestFocus 必失败），再帧循环重试聚焦（1 秒上限）——返回转场动画
        // 期间单次尝试必然失败，随即上闩会永久放弃（焦点/描边全丢）。
        val index = entries.indexOfFirst { key(it) == focusedKey }
        if (index >= 0) runCatching { gridState.scrollToItem(index) }
        var restored = false
        var firstFrame = 0L
        while (!restored) {
            val now = withFrameNanos { it }
            if (firstFrame == 0L) firstFrame = now
            if (now - firstFrame > 1_000_000_000L) break
            restored = runCatching { contentFocus.requestFocus() }.isSuccess
        }
        if (restored) initialFocusRequested = true
    }
    val window = LocalAdaptiveWindow.current
    Column(
        Modifier.fillMaxSize().padding(
            horizontal = window.horizontalMargin,
            vertical = if (window.shortHeight) 16.dp else 44.dp,
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                DetailBackButton(
                    modifier = Modifier
                        .focusRequester(backFocus)
                        .focusProperties {
                            left = FocusRequester.Cancel
                            right = FocusRequester.Cancel
                            up = FocusRequester.Cancel
                            down = firstItemFocus
                        },
                    onClick = onBack,
                )
                Spacer(Modifier.width(16.dp))
            }
            Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // 与 Adaptive(193dp) 相同的列数推导，用于左右键行首/行尾钳制：
            // 左右键只在本行内移动，不跨行（也不逃逸到顶部返回按钮）。
            val columns = fittedGridColumns(
                availableWidth = maxWidth,
                maxColumns = 12,
                minTileWidth = 193.dp,
                spacing = 14.dp,
            )
            LazyVerticalGrid(
                state = gridState,
                // Playlist tiles are 193dp wide; adaptive cells keep exactly four
                // columns on TV and reflow on narrower car screens.
                columns = GridCells.Adaptive(minSize = 193.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(entries, key = { _, entry -> key(entry) }) { index, entry ->
                    val entryKey = key(entry)
                    val column = index % columns
                    // 点击（触摸与 D-pad OK 皆经此）先记录 focusedKey：返回时恢复到被点条目。
                    val itemOnClick = {
                        focusedKey = entryKey
                        onOpen(entry)
                    }
                    item(
                        entry,
                        Modifier
                            .then(if (index == 0) Modifier.focusRequester(firstItemFocus) else Modifier)
                            .focusProperties {
                                if (column == 0) left = FocusRequester.Cancel
                                if (column == columns - 1 || index == entries.lastIndex) {
                                    right = FocusRequester.Cancel
                                }
                                // 首行向上到返回按钮（此前无接线，返回按钮遥控器够不到）。
                                if (index < columns && onBack != null) up = backFocus
                            }
                            .then(if (focusedKey == entryKey) Modifier.focusRequester(contentFocus) else Modifier)
                            .onFocusChanged { if (it.isFocused) focusedKey = entryKey },
                        itemOnClick,
                    )
                }
            }
        }
    }
}

private enum class ArtistDetailSection { Songs, Albums }

private data class TrackDetailTab(
    val key: String,
    val label: String,
    val selected: Boolean,
    val onFocus: () -> Unit,
    val onSelect: () -> Unit,
)

private data class TrackDetailHeader(
    val kind: String,
    val declaredTrackCount: Int? = null,
    val extraMetadata: String? = null,
    val artworkFallback: CollectionArtworkFallback = CollectionArtworkFallback.Initial,
    val tabs: List<TrackDetailTab> = emptyList(),
    /** 与首页对应卡片同一来源的封面拼排；非空时优先于单张封面。 */
    val deckCovers: List<String> = emptyList(),
    val onBack: () -> Unit,
)

private enum class CollectionArtworkFallback { Initial, Artist, Favorites, Recent, Collection, PlaylistGrid, Genre }

private sealed interface TrackCollectionPrimaryAction {
    data object PlayAll : TrackCollectionPrimaryAction
    data class StartRoam(val onStarted: () -> Unit) : TrackCollectionPrimaryAction
}

@Composable
private fun ArtistDetail(
    container: AuthenticatedAppDependencies,
    artist: Artist,
    onBack: () -> Unit,
    onAlbum: (Album) -> Unit,
    onPlayer: (Track) -> Unit,
) {
    val stateKey = "artist:${artist.guid.value}"
    val retainedStore = LocalLibraryRetainedState.current
    val albumState = retainedStore.paged<Album>("$stateKey:albums")
    val albumSnapshot = albumState.snapshot
    val albums = albumSnapshot.entries
    var selectedSection by rememberSaveable(stateKey) { mutableStateOf(ArtistDetailSection.Songs) }
    var focusedArea by rememberSaveable(stateKey) { mutableStateOf("songs") }
    fun loadAlbums(target: Int) {
        if (albumState.loading || target > 1 && !albumState.snapshot.hasNext) return
        albumState.loading = true
        retainedStore.scope.launch {
            runCatching { container.musicRepository.artistAlbums(artist.guid.value, target) }
                .onSuccess {
                    albumState.snapshot = retainLoadedPage(albumState.snapshot, it) { album -> album.guid.value }
                }
                .onFailure {
                    albumState.snapshot = albumState.snapshot.copy(
                        error = (it as? AppException)?.error ?: AppError.Unknown(),
                        initialLoadCompleted = albumState.snapshot.initialLoadCompleted || target == 1,
                    )
                }
            albumState.loading = false
        }
    }
    LaunchedEffect(stateKey) {
        if (shouldLoadInitialPage(albumState.snapshot)) loadAlbums(1)
    }
    val tabs = ArtistDetailSection.entries.map { section ->
        TrackDetailTab(
            key = "artist-tab:${section.name}",
            label = if (section == ArtistDetailSection.Songs) "歌曲" else "专辑",
            selected = selectedSection == section,
            onFocus = { focusedArea = "tabs" },
            onSelect = {
                selectedSection = section
                focusedArea = "tabs"
            },
        )
    }
    TrackCollection(
        container = container,
        stateKey = "$stateKey:tracks",
        title = artist.name,
        coverId = artist.coverId,
        loader = { container.musicRepository.artistTracks(artist.guid.value, it) },
        queueSource = { sort -> QueueSource.Artist(artist.guid.value, sort) },
        onPlayer = onPlayer,
        initialFocusEnabled = selectedSection == ArtistDetailSection.Songs && focusedArea == "songs",
        onFocusOwnerChanged = { focusedArea = "songs" },
        detailHeader = TrackDetailHeader(
            kind = "歌手",
            declaredTrackCount = artist.trackCount,
            extraMetadata = artist.albumCount?.let { "$it 张专辑" },
            artworkFallback = CollectionArtworkFallback.Artist,
            tabs = tabs,
            onBack = onBack,
        ),
        showTrackList = selectedSection == ArtistDetailSection.Songs,
        alternateContent = {
            ArtistAlbumGrid(
                stateKey = "$stateKey:album-grid",
                snapshot = albumSnapshot,
                loading = albumState.loading,
                initialFocusEnabled = selectedSection == ArtistDetailSection.Albums && focusedArea == "albums",
                onLoad = ::loadAlbums,
                onFocused = { focusedArea = "albums" },
                onAlbum = onAlbum,
            )
        },
    )
}

@Composable
private fun ArtistAlbumGrid(
    stateKey: String,
    snapshot: RetainedPageSnapshot<Album>,
    loading: Boolean,
    initialFocusEnabled: Boolean,
    onLoad: (Int) -> Unit,
    onFocused: () -> Unit,
    onAlbum: (Album) -> Unit,
) {
    val albums = snapshot.entries
    var focusedKey by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember(stateKey) { mutableStateOf(false) }
    val restoredFocus = remember(stateKey) { FocusRequester() }
    val gridState = rememberLazyGridState()
    LaunchedEffect(snapshot.initialLoadCompleted, albums, initialFocusEnabled, focusedKey) {
        if (!initialFocusEnabled || !snapshot.initialLoadCompleted || albums.isEmpty() || initialFocusRequested) return@LaunchedEffect
        val availableKeys = albums.map { it.guid.value }
        val targetKey = focusedKey?.takeIf(availableKeys::contains) ?: availableKeys.first()
        if (focusedKey != targetKey) {
            focusedKey = targetKey
            return@LaunchedEffect
        }
        repeat(3) {
            withFrameNanos { }
            if (runCatching { restoredFocus.requestFocus() }.getOrDefault(false)) {
                initialFocusRequested = true
                return@LaunchedEffect
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            // Three album columns stay on TV; narrow car screens drop to what fits.
            columns = GridCells.Fixed(
                fittedGridColumns(
                    availableWidth = maxWidth,
                    maxColumns = 3,
                    minTileWidth = 165.dp,
                    spacing = 12.dp,
                ),
            ),
            state = gridState,
            modifier = Modifier.fillMaxSize().padding(top = 12.dp),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (albums.isEmpty() && loading) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text("正在加载专辑", color = FnColors.Muted, fontSize = 16.sp, modifier = Modifier.padding(vertical = 20.dp))
            }
        }
        val gridColumns = fittedGridColumns(
            availableWidth = maxWidth,
            maxColumns = 3,
            minTileWidth = 165.dp,
            spacing = 12.dp,
        )
        itemsIndexed(albums, key = { _, album -> album.guid.value }) { index, album ->
            val column = index % gridColumns
            DetailAlbumCard(
                album = album,
                modifier = Modifier
                    // 左右键只在本行内移动：行首/行尾钳制，不跨行也不逃逸到返回按钮。
                    .focusProperties {
                        if (column == 0) left = FocusRequester.Cancel
                        if (column == gridColumns - 1 || index == albums.lastIndex) {
                            right = FocusRequester.Cancel
                        }
                    }
                    .then(if (focusedKey == album.guid.value) Modifier.focusRequester(restoredFocus) else Modifier)
                    .onFocusChanged {
                        if (it.isFocused) {
                            focusedKey = album.guid.value
                            onFocused()
                            if (snapshot.hasNext && index >= albums.size - 6) onLoad(snapshot.page + 1)
                        }
                    },
                onClick = {
                    focusedKey = album.guid.value
                    onAlbum(album)
                },
            )
        }
        if (albums.isEmpty() && !loading && snapshot.error != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Button(onClick = { onLoad(1) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("专辑加载失败，重试")
                }
            }
        }
        if (snapshot.hasNext) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Button(
                    enabled = !loading,
                    onClick = { onLoad(snapshot.page + 1) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Text(if (loading) "正在加载" else "加载更多专辑")
                }
            }
        }
        }
    }
}

@Composable
private fun DetailAlbumCard(album: Album, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val container = LocalAuthenticatedDependencies.current
    val albumCoverId = album.coverId
    val shape = RoundedCornerShape(6.dp)
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(106.dp)
            .onFocusChanged { state ->
                if (state.isFocused && albumCoverId != null) {
                    // 与 DetailAlbumCard 渲染的 Compact 一致（见上）
                    container.artworkBitmapCache.prefetch(albumCoverId, CoverVariant.Compact)
                }
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Surface,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        contentPadding = PaddingValues(9.dp),
    ) {
        val contentColor = LocalContentColor.current
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            val artworkShape = RoundedCornerShape(4.dp)
            if (albumCoverId != null) {
                RemoteArtwork(
                    container = container,
                    coverId = albumCoverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(88.dp),
                    shape = artworkShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = {
                        InitialArtworkPlaceholder(album.name, FnColors.Coral, Modifier.fillMaxSize(), artworkShape)
                    },
                )
            } else {
                InitialArtworkPlaceholder(album.name, FnColors.Coral, Modifier.size(88.dp), artworkShape)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(
                    album.name,
                    color = contentColor,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val metadata = listOfNotNull(
                    album.releaseDate?.takeIf(String::isNotBlank),
                    album.trackCount?.let { "$it 首" },
                ).joinToString(" · ")
                if (metadata.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        metadata,
                        color = contentColor.copy(alpha = 0.68f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackCollection(
    container: AuthenticatedAppDependencies,
    stateKey: String,
    title: String,
    subtitle: String = "",
    coverId: String? = null,
    loader: suspend (Int) -> Page<Track>,
    queueSource: (String) -> QueueSource,
    onPlayer: (Track) -> Unit,
    initialFocusEnabled: Boolean = true,
    onFocusOwnerChanged: () -> Unit = {},
    detailHeader: TrackDetailHeader,
    primaryAction: TrackCollectionPrimaryAction = TrackCollectionPrimaryAction.PlayAll,
    showTrackList: Boolean = true,
    alternateContent: @Composable () -> Unit = {},
    contentRevision: Long = 0L,
    emptyMessage: String = "暂无歌曲",
    removeTrack: (suspend (Track) -> Boolean)? = null,
    /** 行内删除按钮的含义（弹窗文案）：歌单是"从歌单删除"，收藏是"取消收藏"。 */
    removeKindLabel: String = "从歌单删除",
    /** 收藏页专用：允许"清空全部收藏"（没有批量接口，逐条取消并显示进度）。 */
    allowClearFavorites: Boolean = false,
    /** 歌单详情页专用：允许"删除歌单"（含二次确认）。 */
    allowDeletePlaylist: Boolean = false,
    /** 删除歌单动作（数据层+retained 列表清理），返回是否成功。 */
    deletePlaylist: (suspend () -> Boolean)? = null,
    /** 歌单删除成功后的收尾（通常是返回上一页）。 */
    onPlaylistDeleted: () -> Unit = {},
    /** 最多加载的页数：最近播放只取最近 50 首（一页即全量），不再显示"加载更多"。 */
    maxPages: Int = Int.MAX_VALUE,
) {
    val retainedStore = LocalLibraryRetainedState.current
    val retained = retainedStore.tracks(stateKey)
    val snapshot = retained.snapshot
    val tracks = snapshot.tracks
    val loadedPages = snapshot.loadedPages
    val page = snapshot.page
    val hasNext = snapshot.hasNext
    val loading = retained.loading
    val error = snapshot.error
    val expectedTotal = snapshot.expectedTotal
    val expectedSort = snapshot.expectedSort
    var focusedKey by rememberSaveable(stateKey) { mutableStateOf<String?>(null) }
    var initialFocusRequested by remember(stateKey) { mutableStateOf(false) }
    val restoredFocus = remember(stateKey) { FocusRequester() }
    val listState = rememberLazyListState()
    val actionScope = rememberCoroutineScope()
    val context = LocalContext.current
    var primaryActionRunning by remember(stateKey) { mutableStateOf(false) }
    var loadedContentRevision by rememberSaveable(stateKey) { mutableStateOf<Long?>(null) }
    var pendingRemoveTrack by remember(stateKey) { mutableStateOf<Track?>(null) }
    var removingTrack by remember(stateKey) { mutableStateOf(false) }
    var removeMessage by remember(stateKey) { mutableStateOf<String?>(null) }
    // 本页自己删掉的歌：收藏态 revision 变化时用来区分"自己删的"和"别处改的"。
    val locallyRemovedGuids = remember(stateKey) { mutableStateListOf<String>() }
    var clearConfirmVisible by remember(stateKey) { mutableStateOf(false) }
    var clearing by remember(stateKey) { mutableStateOf(false) }
    var clearRemoved by remember(stateKey) { mutableStateOf(0) }
    var clearTotal by remember(stateKey) { mutableStateOf(0) }
    var clearMessage by remember(stateKey) { mutableStateOf<String?>(null) }
    var clearJob by remember(stateKey) { mutableStateOf<Job?>(null) }
    // 删除歌单：确认弹窗状态与执行信息
    var deleteConfirmVisible by remember(stateKey) { mutableStateOf(false) }
    var deletingPlaylist by remember(stateKey) { mutableStateOf(false) }
    var deletePlaylistMessage by remember(stateKey) { mutableStateOf<String?>(null) }

    fun requestRemove(track: Track) {
        if (removingTrack || removeTrack == null) return
        removeMessage = null
        pendingRemoveTrack = track
    }

    fun confirmRemove(track: Track) {
        val remove = removeTrack ?: return
        if (removingTrack) return
        removingTrack = true
        removeMessage = null
        actionScope.launch {
            val succeeded = runCatching { remove(track) }.getOrDefault(false)
            removingTrack = false
            if (!succeeded) {
                // 删除失败：对话框保持打开并给出提示，列表保持原状。
                removeMessage = "删除失败，请检查网络后重试"
                return@launch
            }
            // 就地移除，不回源、不重置页码，焦点落到相邻歌曲上。
            pendingRemoveTrack = null
            locallyRemovedGuids += track.guid.value
            val before = retained.snapshot
            val removedIndex = before.tracks.indexOfFirst { it.guid == track.guid }
            retained.snapshot = removeTrackFromCollection(before, track.guid)
            val neighbor = before.tracks.getOrNull(removedIndex + 1)
                ?: before.tracks.getOrNull(removedIndex - 1)
            if (neighbor != null) {
                focusedKey = neighbor.guid.value
                yield()
                runCatching { restoredFocus.requestFocus() }
            }
        }
    }
    fun startClearFavorites() {
        if (clearing) return
        clearing = true
        clearRemoved = 0
        clearMessage = null
        clearJob = actionScope.launch {
            val progress: suspend (Int, Int) -> Unit = { removed, total ->
                clearRemoved = removed
                clearTotal = total
            }
            try {
                val outcome = container.musicRepository.clearAllFavorites(progress)
                clearMessage = if (outcome.failed > 0) {
                    "已清空 ${outcome.removed} 首，${outcome.failed} 首失败，可再试一次"
                } else {
                    null
                }
                if (outcome.failed == 0) {
                    clearConfirmVisible = false
                    // 列表已清空：重置初始焦点门闩，让恢复 effect 把焦点落到
                    // 播放全部/空态——否则全屏无焦点，遥控器失灵。
                    initialFocusRequested = false
                }
            } catch (cause: CancellationException) {
                clearMessage = "已取消，已清空 $clearRemoved 首"
                throw cause
            } catch (_: Exception) {
                clearMessage = "清空失败，已清空 $clearRemoved 首，可重试"
            } finally {
                clearing = false
                clearJob = null
            }
        }
    }

    fun setError(value: AppError?) {
        retained.snapshot = retained.snapshot.copy(error = value)
    }
    fun load(target: Int) {
        if (retained.loading) return
        retained.loading = true
        retainedStore.scope.launch {
            runCatching { loader(target) }
                .onSuccess {
                    retained.snapshot = retainTrackCollectionPage(retained.snapshot, it, target)
                }
                .onFailure {
                    retained.snapshot = retained.snapshot.copy(
                        error = (it as? AppException)?.error ?: AppError.Unknown(),
                        initialLoadCompleted = retained.snapshot.initialLoadCompleted || target == 1,
                    )
                }
            retained.loading = false
        }
    }
    fun reportPlayFailure(error: AppError, reason: String) {
        Log.w("PlayAll", "play rejected ($stateKey): $reason, error=$error")
        setError(error)
        Toast.makeText(context, appErrorMessage(error), Toast.LENGTH_SHORT).show()
    }
    fun play(index: Int) {
        val target = tracks.getOrNull(index)?.takeIf(::isTrackPlayable) ?: run {
            Log.w("PlayAll", "no playable target ($stateKey): index=$index size=${tracks.size}")
            return
        }
        val window = exactTrackQueueWindow(loadedPages, index) ?: run {
            reportPlayFailure(AppError.CollectionChanged, "exactTrackQueueWindow returned null")
            return
        }
        val queue = container.musicRepository.prepareQueue(window.items)
        val queueIds = queue.map { it.track.guid.value }
        val segmentIds = window.segments.flatMap(QueuePageSegment::mediaIds)
        val queueIndex = queue.indexOfFirst { it.track.guid == target.guid }
        if (queueIds != segmentIds || queueIndex < 0) {
            reportPlayFailure(
                AppError.TranscodeUnavailable,
                "queue/segment mismatch: queueSize=${queueIds.size} segmentSize=${segmentIds.size} queueIndex=$queueIndex",
            )
            return
        }
        if (queue.isEmpty()) {
            reportPlayFailure(AppError.TranscodeUnavailable, "prepared queue is empty")
            return
        }
        val sort = expectedSort ?: run {
            reportPlayFailure(AppError.CollectionChanged, "expectedSort is null")
            return
        }
        actionScope.launch {
            val transition = runCatching {
                container.playbackController.playQueue(
                    tracks = queue,
                    startIndex = queueIndex,
                    source = queueSource(sort),
                    windowStart = window.segments.first().sourceStartIndex,
                    firstPage = window.segments.first().page,
                    lastPage = window.segments.last().page,
                    knownTotal = expectedTotal,
                    segments = window.segments,
                )
            }.getOrElse {
                reportPlayFailure(AppError.Unknown(it.message), "playQueue threw: ${it.message}")
                return@launch
            }
            if (transition == null) {
                reportPlayFailure(AppError.TranscodeUnavailable, "playQueue returned null transition")
                return@launch
            }
            runCatching { transition.awaitCommitted() }
                .onSuccess {
                    setError(null)
                    onPlayer(target)
                }
                .onFailure {
                    reportPlayFailure(AppError.Unknown(it.message), "awaitCommitted failed: ${it.message}")
                }
        }
    }
    fun runPrimaryAction() {
        when (val action = primaryAction) {
            TrackCollectionPrimaryAction.PlayAll -> play(tracks.indexOfFirst(::isTrackPlayable))
            is TrackCollectionPrimaryAction.StartRoam -> {
                if (primaryActionRunning) return
                if (container.playbackController.state.value.queueKind == QueueKind.Roam) {
                    action.onStarted()
                    return
                }
                primaryActionRunning = true
                actionScope.launch {
                    if (container.playbackController.startRoam()) {
                        setError(null)
                        action.onStarted()
                    } else {
                        setError(container.playbackController.state.value.roamError ?: AppError.Unknown())
                    }
                    primaryActionRunning = false
                }
            }
        }
    }
    LaunchedEffect(stateKey, contentRevision) {
        if (loadedContentRevision != null && loadedContentRevision != contentRevision) {
            if (locallyRemovedGuids.isEmpty()) {
                // 别处改的收藏：整表重置重拉，保证不留下已取消收藏的行。
                retained.snapshot = RetainedTrackCollectionSnapshot()
                initialFocusRequested = false
            } else {
                // 本页自己删的：就地剔除已经移除的那几条，保留滚动位置与焦点。
                var current = retained.snapshot
                locallyRemovedGuids.forEach { guid ->
                    current = removeTrackFromCollection(current, TrackGuid(guid))
                }
                retained.snapshot = current
                locallyRemovedGuids.clear()
            }
        }
        loadedContentRevision = contentRevision
        if (!retained.snapshot.initialLoadCompleted) {
            load(1)
        }
    }
    // remember(tracks)：此前每次焦点移动（body 读 focusedKey）都对全表 filter+分配
    val playableTracks = remember(tracks) { tracks.filter(::isTrackPlayable) }
    val primaryActionEnabled = when (primaryAction) {
        TrackCollectionPrimaryAction.PlayAll -> playableTracks.isNotEmpty()
        is TrackCollectionPrimaryAction.StartRoam -> true
    }
    val primaryActionLabel = when (primaryAction) {
        TrackCollectionPrimaryAction.PlayAll -> "播放全部"
        is TrackCollectionPrimaryAction.StartRoam -> "随机漫游"
    }
    LaunchedEffect(snapshot.initialLoadCompleted, tracks, focusedKey, initialFocusEnabled, showTrackList, primaryActionEnabled) {
        if (!initialFocusEnabled || !snapshot.initialLoadCompleted || initialFocusRequested) return@LaunchedEffect
        val availableKeys = buildList {
            if (primaryActionEnabled) add("primary-action")
            if (allowClearFavorites && tracks.isNotEmpty()) add("clear-action")
            if (allowDeletePlaylist) add("delete-playlist")
            detailHeader.tabs.filter { it.selected }.forEach { add(it.key) }
            if (showTrackList) addAll(playableTracks.map { it.guid.value })
            add("detail-back")
        }
        val targetKey = focusedKey?.takeIf(availableKeys::contains) ?: availableKeys.firstOrNull()
        if (focusedKey != targetKey) {
            focusedKey = targetKey
            return@LaunchedEffect
        }
        if (targetKey != null) {
            // 目标是曲目行时先滚到它：行未组合时 requestFocus 也会失败。
            // 前置 item（错误/加载/空态）计入偏移。
            val trackIndex = tracks.indexOfFirst { it.guid.value == targetKey }
            if (trackIndex >= 0) {
                val frontItems = (if (error != null) 1 else 0) +
                    (if (tracks.isEmpty() && loading) 1 else 0) +
                    (if (tracks.isEmpty() && !loading && error == null) 1 else 0)
                runCatching { listState.scrollToItem(index = frontItems + trackIndex) }
            }
            // 每帧重试直到成功（1 秒上限）：返回转场动画期间 requestFocus 会失败，
            // 固定次数的重试会全部落在动画窗口内、之后 effect 不再重跑——遥控器死。
            var restored = false
            var firstFrame = 0L
            while (!restored) {
                val now = withFrameNanos { it }
                if (firstFrame == 0L) firstFrame = now
                if (now - firstFrame > 1_000_000_000L) break
                restored = runCatching { restoredFocus.requestFocus() }.getOrDefault(false)
            }
            if (restored) initialFocusRequested = true
        }
    }
    DetailTrackCollection(
        container = container,
        header = detailHeader,
        title = title,
        subtitle = subtitle,
        coverId = coverId,
        trackCount = detailHeader.declaredTrackCount ?: expectedTotal?.takeIf { it > 0 },
        tracks = tracks,
        loading = loading,
        error = error,
        hasNext = hasNext,
        showLoadMore = hasNext && page < maxPages,
        listState = listState,
        focusedKey = focusedKey,
        restoredFocus = restoredFocus,
        primaryActionLabel = primaryActionLabel,
        primaryActionEnabled = primaryActionEnabled,
        showTrackList = showTrackList,
        onFocusKey = {
            focusedKey = it
            onFocusOwnerChanged()
        },
        onPrimaryAction = ::runPrimaryAction,
        onTrackFocused = { index, key ->
            focusedKey = key
            onFocusOwnerChanged()
            if (hasNext && page < maxPages && index >= tracks.size - 15) load(page + 1)
        },
        onTrack = ::play,
        onPlayer = onPlayer,
        menuScope = actionScope,
        onLoadMore = { load(page + 1) },
        alternateContent = alternateContent,
        emptyMessage = emptyMessage,
        canRemoveTrack = removeTrack != null,
        onRequestRemove = ::requestRemove,
        clearActionEnabled = allowClearFavorites && tracks.isNotEmpty(),
        clearing = clearing,
        clearProgress = if (clearing) "$clearRemoved / $clearTotal" else null,
        onClearAction = { clearConfirmVisible = true },
        deletePlaylistEnabled = allowDeletePlaylist,
        deletingPlaylist = deletingPlaylist,
        onDeletePlaylistAction = { deleteConfirmVisible = true },
    )

    // 确认弹窗关闭（取消/BACK）后焦点归还打开它的按钮（restoredFocus 挂载点随 focusedKey 走）。
    DialogFocusRestorer(visible = clearConfirmVisible) { runCatching { restoredFocus.requestFocus() } }
    if (clearConfirmVisible && allowClearFavorites) {
        val clearShape = RoundedCornerShape(24.dp)
        val clearScale = ButtonDefaults.scale(focusedScale = 1.05f)
        val clearCancelFocus = remember(stateKey) { FocusRequester() }
        LaunchedEffect(clearConfirmVisible) {
            yield()
            runCatching { clearCancelFocus.requestFocus() }
        }
        Dialog(onDismissRequest = { if (!clearing) clearConfirmVisible = false }) {
            Column(
                Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(0.9f)
                    .background(FnColors.Surface, RoundedCornerShape(8.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(if (clearing) "正在清空收藏" else "清空收藏", fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        clearing -> "已清空 $clearRemoved / $clearTotal 首…"
                        clearMessage != null -> clearMessage.orEmpty()
                        else -> "将清空全部 ${expectedTotal ?: tracks.size} 首收藏歌曲，此操作不可撤销。"
                    },
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Button(
                        onClick = {
                            if (clearing) {
                                clearJob?.cancel()
                            } else {
                                clearConfirmVisible = false
                            }
                        },
                        modifier = Modifier
                            .size(width = 132.dp, height = 46.dp)
                            .focusRequester(clearCancelFocus),
                        shape = ButtonDefaults.shape(clearShape, clearShape, clearShape, clearShape, clearShape),
                        scale = clearScale,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(if (clearing) "停止" else "取消", fontSize = 14.sp)
                        }
                    }
                    if (!clearing) {
                        Button(
                            onClick = ::startClearFavorites,
                            modifier = Modifier.size(width = 132.dp, height = 46.dp),
                            shape = ButtonDefaults.shape(clearShape, clearShape, clearShape, clearShape, clearShape),
                            scale = clearScale,
                            colors = ButtonDefaults.colors(
                                containerColor = FnColors.Coral,
                                contentColor = FnColors.Background,
                            ),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("清空", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    // 删除歌单二次确认：与清空收藏同一套风格（取消键初始聚焦、确认键 Coral）。
    DialogFocusRestorer(visible = deleteConfirmVisible) { runCatching { restoredFocus.requestFocus() } }
    if (deleteConfirmVisible && allowDeletePlaylist) {
        val deleteShape = RoundedCornerShape(24.dp)
        val deleteScale = ButtonDefaults.scale(focusedScale = 1.05f)
        val deleteCancelFocus = remember(stateKey) { FocusRequester() }
        LaunchedEffect(deleteConfirmVisible) {
            yield()
            runCatching { deleteCancelFocus.requestFocus() }
        }
        Dialog(onDismissRequest = { if (!deletingPlaylist) deleteConfirmVisible = false }) {
            Column(
                Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(0.9f)
                    .background(FnColors.Surface, RoundedCornerShape(8.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(if (deletingPlaylist) "正在删除歌单" else "删除歌单", fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    when {
                        deletingPlaylist -> "正在删除…"
                        deletePlaylistMessage != null -> deletePlaylistMessage.orEmpty()
                        else -> "将删除歌单「$title」及其全部歌曲，此操作不可撤销。"
                    },
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Button(
                        onClick = { if (!deletingPlaylist) deleteConfirmVisible = false },
                        modifier = Modifier
                            .size(width = 132.dp, height = 46.dp)
                            .focusRequester(deleteCancelFocus),
                        shape = ButtonDefaults.shape(deleteShape, deleteShape, deleteShape, deleteShape, deleteShape),
                        scale = deleteScale,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("取消", fontSize = 14.sp)
                        }
                    }
                    if (!deletingPlaylist) {
                        Button(
                            onClick = {
                                deletingPlaylist = true
                                deletePlaylistMessage = null
                                actionScope.launch {
                                    val ok = deletePlaylist?.invoke() == true
                                    deletingPlaylist = false
                                    if (ok) {
                                        deleteConfirmVisible = false
                                        onPlaylistDeleted()
                                    } else {
                                        deletePlaylistMessage = "删除失败，当前音乐源可能不支持删除歌单"
                                    }
                                }
                            },
                            modifier = Modifier.size(width = 132.dp, height = 46.dp),
                            shape = ButtonDefaults.shape(deleteShape, deleteShape, deleteShape, deleteShape, deleteShape),
                            scale = deleteScale,
                            colors = ButtonDefaults.colors(
                                containerColor = FnColors.Coral,
                                contentColor = FnColors.Background,
                            ),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("删除", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    // 取消删除时焦点归还被点删除钮的行；成功路径由 confirmRemove 的邻行恢复接管。
    DialogFocusRestorer(visible = pendingRemoveTrack != null) { runCatching { restoredFocus.requestFocus() } }
    pendingRemoveTrack?.let { track ->
        val cancelFocus = remember(track) { FocusRequester() }
        LaunchedEffect(track) {
            yield()
            runCatching { cancelFocus.requestFocus() }
        }
        Dialog(onDismissRequest = { if (!removingTrack) pendingRemoveTrack = null }) {
            Column(
                Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(0.9f)
                    .background(FnColors.Surface, RoundedCornerShape(8.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(removeKindLabel, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (removeKindLabel == "取消收藏") {
                        "将「" + track.title + "」从收藏中移除？"
                    } else {
                        "将「" + track.title + "」从当前歌单中删除？"
                    },
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                )
                // 忙时状态行与按钮都保留：按钮被整体移除会让弹窗短暂没有可聚焦项，
                // 遥控器全死（慢网络下数秒）；焦点也不该因重组而丢。
                // 状态行固定占一行（没有消息时透明占位），出现/消失高度不变、按钮不跳。
                @Composable fun RemoveStatusLine() {
                    // 忙时/无消息时不渲染文本但保留行高，按钮位置稳定。
                    val message = if (removingTrack) "正在删除…" else removeMessage
                    if (message != null) {
                        Text(
                            message,
                            color = if (removingTrack) FnColors.Muted else FnColors.Warning,
                            fontSize = 14.sp,
                            modifier = Modifier.height(19.dp),
                        )
                    } else {
                        Spacer(Modifier.height(19.dp))
                    }
                }
                RemoveStatusLine()
                val dialogShape = RoundedCornerShape(24.dp)
                val dialogScale = ButtonDefaults.scale(focusedScale = 1.05f)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Button(
                        onClick = { if (!removingTrack) pendingRemoveTrack = null },
                        modifier = Modifier
                            .size(width = 132.dp, height = 46.dp)
                            .focusRequester(cancelFocus),
                        shape = ButtonDefaults.shape(dialogShape, dialogShape, dialogShape, dialogShape, dialogShape),
                        scale = dialogScale,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("取消", fontSize = 14.sp)
                        }
                    }
                    Button(
                        onClick = { if (!removingTrack) confirmRemove(track) },
                        modifier = Modifier.size(width = 132.dp, height = 46.dp),
                        shape = ButtonDefaults.shape(dialogShape, dialogShape, dialogShape, dialogShape, dialogShape),
                        scale = dialogScale,
                        colors = ButtonDefaults.colors(
                            containerColor = FnColors.Coral,
                            contentColor = FnColors.OnAccent,
                            focusedContainerColor = FnColors.Coral,
                            focusedContentColor = FnColors.OnAccent,
                        ),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("删除", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

    }
}

@Composable
private fun DetailTrackCollection(
    container: AuthenticatedAppDependencies,
    header: TrackDetailHeader,
    title: String,
    subtitle: String,
    coverId: String?,
    trackCount: Int?,
    tracks: List<Track>,
    loading: Boolean,
    error: AppError?,
    hasNext: Boolean,
    /** 是否显示"加载更多"：最近播放限 50 首（maxPages=1）时为 false，列表只有一页。 */
    showLoadMore: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState,
    focusedKey: String?,
    restoredFocus: FocusRequester,
    primaryActionLabel: String,
    primaryActionEnabled: Boolean,
    showTrackList: Boolean,
    onFocusKey: (String) -> Unit,
    onPrimaryAction: () -> Unit,
    onTrackFocused: (Int, String) -> Unit,
    onTrack: (Int) -> Unit,
    /** 菜单「现在播放」成功后的跳转（与行点击播放共用）。 */
    onPlayer: (Track) -> Unit = {},
    /** 单曲播放用的协程 scope（调用方持有）。必传：漏传会让菜单「现在播放」静默失效。 */
    menuScope: kotlinx.coroutines.CoroutineScope,
    onLoadMore: () -> Unit,
    canRemoveTrack: Boolean = false,
    onRequestRemove: (Track) -> Unit = {},
    clearActionEnabled: Boolean = false,
    clearing: Boolean = false,
    clearProgress: String? = null,
    onClearAction: () -> Unit = {},
    deletePlaylistEnabled: Boolean = false,
    deletingPlaylist: Boolean = false,
    onDeletePlaylistAction: () -> Unit = {},
    alternateContent: @Composable () -> Unit = {},
    emptyMessage: String,
) {
    // 曲目行的上下文菜单：单击弹菜单（信息/现在播放/添加为下一首/加入收藏/加入歌单）。
    var menuTrackIndex by remember { mutableStateOf<Int?>(null) }
    var playlistTrackGuid by remember { mutableStateOf<String?>(null) }
    val window = LocalAdaptiveWindow.current
    Column(
        Modifier.fillMaxSize().padding(
            horizontal = minOf(window.horizontalMargin, 42.dp),
            vertical = if (window.shortHeight) 12.dp else 24.dp,
        ),
    ) {
        Row(Modifier.fillMaxWidth().height(184.dp), verticalAlignment = Alignment.Top) {
            DetailBackButton(
                modifier = Modifier
                    .then(if (focusedKey == "detail-back") Modifier.focusRequester(restoredFocus) else Modifier)
                    .onFocusChanged { if (it.isFocused) onFocusKey("detail-back") },
                onClick = header.onBack,
            )
            Spacer(Modifier.width(18.dp))
            val artworkShape = RoundedCornerShape(6.dp)
            CollectionArtwork(
                container = container,
                title = title,
                coverId = coverId,
                fallback = header.artworkFallback,
                modifier = Modifier.size(184.dp),
                shape = artworkShape,
                deckCovers = header.deckCovers,
            )
            Spacer(Modifier.width(24.dp))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                if (header.kind.isNotBlank() && header.kind != title) {
                    Text(header.kind, color = FnColors.Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(7.dp))
                }
                Text(
                    title,
                    fontSize = 25.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val metadata = buildList {
                    if (subtitle.isNotBlank()) add(subtitle)
                    trackCount?.let { add("$it 首歌曲") }
                    header.extraMetadata?.takeIf(String::isNotBlank)?.let(::add)
                }.joinToString("  ·  ")
                if (metadata.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(metadata, color = FnColors.Muted, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    header.tabs.forEach { tab ->
                        DetailTabButton(
                            label = tab.label,
                            selected = tab.selected,
                            modifier = Modifier
                                .then(if (focusedKey == tab.key) Modifier.focusRequester(restoredFocus) else Modifier)
                                .onFocusChanged {
                                    if (it.isFocused) {
                                        onFocusKey(tab.key)
                                        tab.onFocus()
                                    }
                                },
                            onClick = tab.onSelect,
                        )
                    }
                    val primaryShape = RoundedCornerShape(6.dp)
                    // 异步加载使 enabled 从 false 切到 true 时重建 Button 节点，
                    // 与“清空/删除歌单/返回”保持相同的首帧启用挂载行为，规避触屏失效。
                    key(primaryActionEnabled) {
                        Button(
                            enabled = primaryActionEnabled,
                            onClick = onPrimaryAction,
                            modifier = Modifier
                                .then(if (focusedKey == "primary-action") Modifier.focusRequester(restoredFocus) else Modifier)
                                .onFocusChanged { if (it.isFocused) onFocusKey("primary-action") }
                                .height(44.dp),
                            shape = ButtonDefaults.shape(
                                primaryShape,
                                primaryShape,
                                primaryShape,
                                primaryShape,
                                primaryShape,
                            ),
                            scale = ButtonDefaults.scale(focusedScale = 1.035f),
                            colors = ButtonDefaults.colors(
                                containerColor = FnColors.Surface,
                                contentColor = FnColors.Text,
                                focusedContainerColor = FnColors.FocusFill,
                                focusedContentColor = FnColors.Text,
                                pressedContainerColor = FnColors.FocusFill,
                                pressedContentColor = FnColors.Text,
                            ),
                            border = ButtonDefaults.border(
                                border = Border(BorderStroke(1.dp, FnColors.Coral.copy(alpha = 0.76f)), shape = primaryShape),
                                focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = primaryShape),
                                pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = primaryShape),
                            ),
                            contentPadding = PaddingValues(horizontal = 19.dp, vertical = 0.dp),
                        ) {
                            Text("▶  $primaryActionLabel", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (clearActionEnabled || clearing) {
                        // 放在"播放全部"右侧：左/下走几何（播放全部、第一行），右边界取消避免逃逸。
                        Button(
                            enabled = !clearing,
                            onClick = onClearAction,
                            modifier = Modifier
                                .then(if (focusedKey == "clear-action") Modifier.focusRequester(restoredFocus) else Modifier)
                                .focusProperties { right = FocusRequester.Cancel }
                                .onFocusChanged { if (it.isFocused) onFocusKey("clear-action") }
                                .height(44.dp),
                            shape = ButtonDefaults.shape(
                                primaryShape,
                                primaryShape,
                                primaryShape,
                                primaryShape,
                                primaryShape,
                            ),
                            scale = ButtonDefaults.scale(focusedScale = 1.035f),
                            colors = ButtonDefaults.colors(
                                containerColor = FnColors.Surface,
                                contentColor = FnColors.Text,
                                focusedContainerColor = FnColors.FocusFill,
                                focusedContentColor = FnColors.Text,
                                pressedContainerColor = FnColors.FocusFill,
                                pressedContentColor = FnColors.Text,
                                disabledContainerColor = FnColors.Disabled,
                                disabledContentColor = FnColors.Muted,
                            ),
                            border = ButtonDefaults.border(
                                border = Border(BorderStroke(1.dp, FnColors.Hairline), shape = primaryShape),
                                focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = primaryShape),
                                pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = primaryShape),
                            ),
                            contentPadding = PaddingValues(horizontal = 19.dp, vertical = 0.dp),
                        ) {
                            Text(
                                if (clearing) "清空中… ${clearProgress.orEmpty()}" else "清空",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    if (deletePlaylistEnabled) {
                        // 放在"清空"右侧(歌单页无清空,即紧跟"播放全部"):右边界取消避免逃逸。
                        Button(
                            enabled = !deletingPlaylist,
                            onClick = onDeletePlaylistAction,
                            modifier = Modifier
                                .then(if (focusedKey == "delete-playlist") Modifier.focusRequester(restoredFocus) else Modifier)
                                .focusProperties { right = FocusRequester.Cancel }
                                .onFocusChanged { if (it.isFocused) onFocusKey("delete-playlist") }
                                .height(44.dp),
                            shape = ButtonDefaults.shape(
                                primaryShape,
                                primaryShape,
                                primaryShape,
                                primaryShape,
                                primaryShape,
                            ),
                            scale = ButtonDefaults.scale(focusedScale = 1.035f),
                            colors = ButtonDefaults.colors(
                                containerColor = FnColors.Surface,
                                contentColor = FnColors.Text,
                                focusedContainerColor = FnColors.FocusFill,
                                focusedContentColor = FnColors.Text,
                                pressedContainerColor = FnColors.FocusFill,
                                pressedContentColor = FnColors.Text,
                                disabledContainerColor = FnColors.Disabled,
                                disabledContentColor = FnColors.Muted,
                            ),
                            border = ButtonDefaults.border(
                                border = Border(BorderStroke(1.dp, FnColors.Hairline), shape = primaryShape),
                                focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = primaryShape),
                                pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = primaryShape),
                            ),
                            contentPadding = PaddingValues(horizontal = 19.dp, vertical = 0.dp),
                        ) {
                            Text(
                                if (deletingPlaylist) "删除中…" else "删除歌单",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(FnColors.Divider))
        if (showTrackList) {
            DetailTrackColumnHeader(withRemoveColumn = canRemoveTrack)
            Box(Modifier.fillMaxWidth().height(1.dp).background(FnColors.Divider.copy(alpha = 0.7f)))
            LazyColumn(Modifier.weight(1f), state = listState) {
                if (error != null) {
                    item { InlineError(error) }
                }
                if (tracks.isEmpty() && loading) {
                    item {
                        Text("正在加载歌曲", color = FnColors.Muted, fontSize = 16.sp, modifier = Modifier.padding(vertical = 20.dp))
                    }
                }
                if (tracks.isEmpty() && !loading && error == null) {
                    item {
                        Text(
                            emptyMessage,
                            color = FnColors.Muted,
                            fontSize = 17.sp,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                }
                itemsIndexed(tracks, key = { _, track -> track.guid.value }) { index, track ->
                    DetailTrackRow(
                        index = index,
                        track = track,
                        enabled = isTrackPlayable(track),
                        canRemove = canRemoveTrack,
                        onRemove = { onRequestRemove(track) },
                        modifier = Modifier
                            .then(if (focusedKey == track.guid.value) Modifier.focusRequester(restoredFocus) else Modifier)
                            // 左右键只在本行内移动：行首按左不逃逸到返回/播放全部按钮。
                            .focusProperties { left = FocusRequester.Cancel }
                            .onFocusChanged { if (it.isFocused) onTrackFocused(index, track.guid.value) },
                        onClick = { menuTrackIndex = index },
                    )
                }
                if (showLoadMore) {
                    item {
                        Button(
                            enabled = !loading,
                            onClick = onLoadMore,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .padding(top = 5.dp)
                                .focusProperties {
                                    left = FocusRequester.Cancel
                                    right = FocusRequester.Cancel
                                },
                        ) {
                            Text(if (loading) "正在加载" else "加载更多")
                        }
                    }
                }
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth()) { alternateContent() }
        }
    }

    menuTrackIndex?.let { index ->
        tracks.getOrNull(index)?.let { menuTrack ->
            TrackContextMenuDialog(
                container = container,
                track = menuTrack,
                // 只清状态；焦点恢复由下方 DialogFocusRestorer 在弹窗窗口移除后执行。
                onDismiss = { menuTrackIndex = null },
                // 单曲语义：只把这一首加入队列（滑窗 play(index) 会带入整段上下文）
                onPlayNow = {
                    menuScope.launch {
                        val prepared = runCatching {
                            container.musicRepository.prepareQueue(listOf(menuTrack))
                        }.getOrDefault(emptyList())
                        if (prepared.isEmpty()) return@launch
                        runCatching {
                            container.playbackController.playQueue(
                                tracks = prepared,
                                startIndex = 0,
                                source = null,
                            )
                        }.onSuccess { onPlayer(menuTrack) }
                    }
                },
                onAddToPlaylist = {
                    playlistTrackGuid = menuTrack.guid.value
                    menuTrackIndex = null
                },
            )
        }
    }
    // 菜单窗口移除后焦点归还被点过的曲目行（focusedKey 已记录，restoredFocus 挂在该行）；
    // 现在播放/添加为下一首/加入收藏路径同样经过这里，弹窗移除后一帧聚焦不被回收覆盖。
    DialogFocusRestorer(visible = menuTrackIndex != null) {
        runCatching { restoredFocus.requestFocus() }
    }
    // 加歌单弹窗关闭（dismiss/创建成功自动关）后焦点归还被点过的曲目行。
    DialogFocusRestorer(visible = playlistTrackGuid != null) {
        runCatching { restoredFocus.requestFocus() }
    }
    playlistTrackGuid?.let { trackGuid ->
        AddToPlaylistDialog(
            container = container,
            trackGuid = trackGuid,
            onDismiss = { playlistTrackGuid = null },
        )
    }
}

@Composable
private fun CollectionArtwork(
    container: AuthenticatedAppDependencies,
    title: String,
    coverId: String?,
    fallback: CollectionArtworkFallback,
    modifier: Modifier,
    shape: Shape,
    deckCovers: List<String> = emptyList(),
) {
    val resolvedShape = if (fallback == CollectionArtworkFallback.Artist) CircleShape else shape
    // 与首页卡片一致：有封面拼排时优先展示（歌单/收藏/最近播放详情页）。
    if (deckCovers.isNotEmpty()) {
        PlaylistCoverDeck(
            covers = deckCovers.take(3),
            title = title,
            accent = FnColors.Coral,
            modifier = modifier,
        )
    } else if (coverId != null) {
        RemoteArtwork(
            container = container,
            coverId = coverId,
            variant = CoverVariant.Grid,
            modifier = modifier,
            shape = resolvedShape,
            contentScale = ContentScale.Crop,
            placeholderContent = {
                CollectionArtworkFallbackContent(title, fallback, Modifier.fillMaxSize(), resolvedShape)
            },
        )
    } else {
        CollectionArtworkFallbackContent(title, fallback, modifier, resolvedShape)
    }
}

@Composable
private fun CollectionArtworkFallbackContent(
    title: String,
    fallback: CollectionArtworkFallback,
    modifier: Modifier,
    shape: Shape,
) {
    when (fallback) {
        CollectionArtworkFallback.Artist -> ArtistAvatarPlaceholder(modifier = modifier)
        CollectionArtworkFallback.Genre -> Box(modifier.clip(shape)) {
            Image(
                painter = painterResource(R.drawable.bg_genre_equalizer),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        CollectionArtworkFallback.Favorites -> Box(modifier.clip(shape)) {
            HomeFeatureArtwork(HomeArtworkKind.Favorites, Modifier.fillMaxSize())
        }
        CollectionArtworkFallback.Recent -> Box(modifier.clip(shape)) {
            HomeFeatureArtwork(HomeArtworkKind.Recent, Modifier.fillMaxSize())
        }
        CollectionArtworkFallback.PlaylistGrid -> Box(modifier.clip(shape)) {
            HomeFeatureArtwork(HomeArtworkKind.PlaylistGrid, Modifier.fillMaxSize())
        }
        CollectionArtworkFallback.Collection -> Box(modifier.clip(shape)) {
            HomeFeatureArtwork(HomeArtworkKind.Collection, Modifier.fillMaxSize())
        }
        CollectionArtworkFallback.Initial -> InitialArtworkPlaceholder(
            text = title,
            accent = FnColors.Coral,
            modifier = modifier,
            shape = shape,
        )
    }
}

@Composable
internal fun DetailBackButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = CircleShape
    Button(
        onClick = onClick,
        // 10 英尺 UI 下略放大：48dp → 53dp，字形 36sp → 40sp（约 +10%）。
        modifier = modifier.size(53.dp).semantics { contentDescription = "返回" },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.08f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Surface,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        // "‹" 字形在字体 em 框内天然偏下：整体上移 2dp 使视觉对齐圆心。
        Text(
            "‹",
            fontSize = 40.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.offset(y = (-2).dp),
        )
    }
}

@Composable
private fun DetailTabButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(5.dp)
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp).semantics { this.selected = selected },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.04f),
        colors = ButtonDefaults.colors(
            containerColor = if (selected) FnColors.Coral.copy(alpha = 0.2f) else Color.Transparent,
            contentColor = if (selected) FnColors.Coral else FnColors.Muted,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        contentPadding = PaddingValues(horizontal = 17.dp, vertical = 0.dp),
    ) {
        Text(label, fontSize = 15.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun DetailTrackColumnHeader(withRemoveColumn: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("#", color = FnColors.Muted, fontSize = 12.sp, modifier = Modifier.width(54.dp))
        Text("歌曲", color = FnColors.Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text("歌手", color = FnColors.Muted, fontSize = 12.sp, modifier = Modifier.width(220.dp))
        Text("时长", color = FnColors.Muted, fontSize = 12.sp, textAlign = TextAlign.End, modifier = Modifier.width(70.dp))
        // 与数据行的删除按钮占同宽，保证“时长”列与时间数值纵向对齐。
        if (withRemoveColumn) {
            Spacer(Modifier.width(12.dp + 44.dp))
        }
    }
}

@Composable
private fun DetailTrackRow(
    index: Int,
    track: Track,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    canRemove: Boolean = false,
    onRemove: () -> Unit = {},
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(5.dp)
    // 删除按钮必须是行按钮的兄弟节点：tv Button 会吞掉其内部子节点的点击，
    // 嵌套时点删除会触发行播放。兄弟节点同时保证不可播放的行也能删除。
    // 注意：modifier（restoredFocus/焦点回调）必须挂在播放按钮上，
    // FocusRequester 只有和焦点目标同链才能恢复焦点。
    Row(Modifier.fillMaxWidth().height(64.dp), verticalAlignment = Alignment.CenterVertically) {
        Button(
            enabled = enabled,
            onClick = onClick,
            modifier = modifier
                .weight(1f)
                .fillMaxHeight()
                .semantics {
                    contentDescription = "${index + 1}. ${track.title} ${track.artistName.orEmpty()}"
                },
            shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
            scale = ButtonDefaults.scale(focusedScale = 1f),
            colors = ButtonDefaults.colors(
                containerColor = Color.Transparent,
                contentColor = FnColors.Text,
                focusedContainerColor = FnColors.FocusFill,
                focusedContentColor = FnColors.Text,
                pressedContainerColor = FnColors.FocusFill,
                pressedContentColor = FnColors.Text,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = FnColors.Muted.copy(alpha = 0.5f),
            ),
            contentPadding = PaddingValues(horizontal = 15.dp, vertical = 0.dp),
        ) {
            val contentColor = LocalContentColor.current
            // 必须撑满行高：否则内容按顶部对齐，行内文字会比右侧居中的删除按钮
            // 高出约 11dp，看起来“删除按钮和本行没对齐”（实测行中心 988px、
            // 文字中心约 940px）。
            Row(
                Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    (index + 1).toString().padStart(2, '0'),
                    color = contentColor.copy(alpha = 0.66f),
                    fontSize = 13.sp,
                    modifier = Modifier.width(54.dp),
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text(track.title, color = contentColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    track.albumName?.takeIf(String::isNotBlank)?.let {
                        Text(it, color = contentColor.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Text(
                    track.artistName.orEmpty(),
                    color = contentColor.copy(alpha = 0.72f),
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(220.dp),
                )
                Text(
                    when {
                        track.isCue -> "需兼容"
                        track.unplayableReason != null -> "不支持"
                        else -> formatDuration(track.durationMs ?: 0)
                    },
                    color = contentColor.copy(alpha = 0.72f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(70.dp),
                )
            }
        }
            if (canRemove) {
                Spacer(Modifier.width(12.dp))
                val removeShape = CircleShape
                Button(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(44.dp)
                        .focusProperties { right = FocusRequester.Cancel }
                        .semantics { contentDescription = "删除" + track.title },
                shape = ButtonDefaults.shape(removeShape, removeShape, removeShape, removeShape, removeShape),
                scale = ButtonDefaults.scale(focusedScale = 1.1f),
                colors = ButtonDefaults.colors(
                    containerColor = Color.Transparent,
                    contentColor = FnColors.Text.copy(alpha = 0.66f),
                    focusedContainerColor = FnColors.Coral,
                    focusedContentColor = FnColors.OnAccent,
                    pressedContainerColor = FnColors.Coral,
                    pressedContentColor = FnColors.OnAccent,
                ),
                border = ButtonDefaults.border(
                    border = Border(
                        BorderStroke(1.dp, FnColors.Hairline),
                        shape = removeShape,
                    ),
                    focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = removeShape),
                    pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = removeShape),
                ),
                contentPadding = PaddingValues(0.dp),
            ) {
                Text("✕", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

internal data class ExactTrackQueueWindow(
    val items: List<Track>,
    val segments: List<QueuePageSegment>,
)

internal fun exactTrackQueueWindow(
    pages: List<Page<Track>>,
    selectedIndex: Int,
    maxSize: Int = MAX_ACTIVE_QUEUE_ITEMS,
): ExactTrackQueueWindow? {
    val first = pages.firstOrNull() ?: return null
    if (first.pageSize <= 0 || maxSize < first.pageSize) return null
    val rawWindowSize = maxSize / first.pageSize * first.pageSize
    if (pages.withIndex().any { (index, page) ->
            page.page != first.page + index ||
                page.pageSize != first.pageSize ||
                page.total != first.total ||
                page.sort != first.sort ||
                page.items.size > page.pageSize
        }
    ) return null

    val allItems = pages.flatMap(Page<Track>::items)
    val selected = allItems.getOrNull(selectedIndex)?.takeIf(::isTrackPlayable) ?: return null
    val bounded = boundedQueueWindow(
        items = allItems,
        selectedIndex = selectedIndex,
        maxSize = rawWindowSize,
        pageSize = first.pageSize,
    )
    val windowStart = bounded.startIndex
    val windowEnd = windowStart + bounded.items.size
    var loadedOffset = 0
    val retainedPages = buildList {
        pages.forEach { page ->
            val pageStart = loadedOffset
            val pageEnd = pageStart + page.items.size
            loadedOffset = pageEnd
            if (pageEnd <= windowStart || pageStart >= windowEnd) return@forEach
            if (pageStart < windowStart || pageEnd > windowEnd) return null
            add(page)
        }
    }
    if (retainedPages.flatMap(Page<Track>::items) != bounded.items) return null
    val playableIds = bounded.items.filter(::isTrackPlayable).map { it.guid.value }
    if (playableIds.distinct().size != playableIds.size) return null

    val segments = retainedPages.map { page ->
        val sourceStartIndex = (page.page - 1) * page.pageSize
        QueuePageSegment(
            page = page.page,
            rawRowCount = page.items.size,
            playableItems = page.items.mapIndexedNotNull { index, track ->
                track.takeIf(::isTrackPlayable)?.let {
                    QueuePageItem(it.guid.value, sourceStartIndex + index)
                }
            },
            sort = page.sort,
            knownTotal = page.total,
            pageSize = page.pageSize,
            sourceStartIndex = sourceStartIndex,
        )
    }
    if (segments.flatMap(QueuePageSegment::mediaIds) != playableIds) return null
    if (selected.guid.value !in playableIds) return null
    return ExactTrackQueueWindow(items = bounded.items, segments = segments)
}

private fun isTrackPlayable(track: Track): Boolean =
    !track.isCue && (track.accessStatus == null || track.accessStatus == 0) &&
        // 飞牛源对本机解不了的格式（DSD 等）打的原因标：null = 可播
        track.unplayableReason == null

@Composable
private fun PlaylistTile(
    title: String,
    subtitle: String,
    coverId: String?,
    accent: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    featureArtwork: HomeArtworkKind? = null,
    derivedCovers: List<String> = emptyList(),
    onClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(8.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier.size(width = 193.dp, height = 142.dp),
        shape = ButtonDefaults.shape(
            shape = cardShape,
            focusedShape = cardShape,
            pressedShape = cardShape,
            disabledShape = cardShape,
            focusedDisabledShape = cardShape,
        ),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Card,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.CardFocused,
            focusedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, FnColors.CardBorder), shape = cardShape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = cardShape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = cardShape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(Modifier.fillMaxSize()) {
            PlaylistTileArtwork(
                title = title,
                coverId = coverId,
                accent = accent,
                modifier = Modifier.fillMaxWidth().height(108.dp),
                featureArtwork = featureArtwork,
                derivedCovers = derivedCovers,
            )
            Row(
                Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 9.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    title,
                    fontSize = 13.sp,
                    lineHeight = 15.sp,
                    maxLines = if (subtitle.isBlank()) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = FnColors.Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun PlaylistTileArtwork(
    title: String,
    coverId: String?,
    accent: Color,
    modifier: Modifier = Modifier,
    featureArtwork: HomeArtworkKind? = null,
    derivedCovers: List<String> = emptyList(),
) {
    val container = LocalAuthenticatedDependencies.current
    val shape = RectangleShape
    if (featureArtwork != null) {
        HomeFeatureArtwork(featureArtwork, modifier)
    } else if (derivedCovers.isNotEmpty()) {
        PlaylistCoverDeck(derivedCovers, title, accent, modifier)
    } else if (coverId != null) {
        RemoteArtwork(
            container = container,
            coverId = coverId,
            variant = CoverVariant.Grid,
            modifier = modifier,
            shape = shape,
            contentScale = ContentScale.Crop,
            placeholderContent = {
                InitialArtworkPlaceholder(title, accent, Modifier.fillMaxSize(), shape)
            },
        )
    } else {
        // 没有封面、也拼不出首几首的封面组（空歌单/曲目都没图）：用「歌单」拼贴插画兜底。
        Box(modifier.background(FnColors.ArtworkPlaceholder)) {
            HomeFeatureArtwork(HomeArtworkKind.PlaylistGrid, Modifier.fillMaxSize())
        }
    }
}

/** Horizontal 1-3 cover deck for coverless playlists, mirroring the Favorites deck. */
@Composable
private fun PlaylistCoverDeck(
    covers: List<String>,
    title: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val container = LocalAuthenticatedDependencies.current
    val deckShape = RoundedCornerShape(6.dp)
    val count = covers.size.coerceIn(1, 3)
    val coverSize = when (count) {
        1 -> 84.dp
        2 -> 78.dp
        else -> 64.dp
    }
    val spacing = when (count) {
        1 -> 0.dp
        2 -> (-12).dp
        else -> (-14).dp
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
            covers.take(count).forEachIndexed { index, coverId ->
                Box(
                    Modifier
                        .zIndex((count - index).toFloat())
                        .graphicsLayer {
                            rotationZ = when {
                                count < 3 -> 0f
                                index == 0 -> -5f
                                index == 1 -> 0f
                                else -> 5f
                            }
                        }
                        .border(0.5.dp, FnColors.FrameBorder, deckShape),
                ) {
                    RemoteArtwork(
                        container = container,
                        coverId = coverId,
                        variant = CoverVariant.Grid,
                        fallbackVariant = CoverVariant.Compact,
                        modifier = Modifier.size(coverSize),
                        shape = deckShape,
                        contentScale = ContentScale.Crop,
                        placeholderContent = {
                            Box(Modifier.size(coverSize).background(FnColors.ArtworkPlaceholder, deckShape))
                        },
                    )
                }
            }
        }
    }
}

private enum class HomeArtworkKind { Roam, Favorites, Recent, Collection, PlaylistGrid }

/**
 * 卡片兜底用的静态图（用户提供的插画，统一放 `drawable-nodpi`）。
 * 现在五类卡片全部走静态图；下面的 Canvas 画法保留给将来新增的类别使用。
 *
 * 「歌单」兜底刻意与「全部专辑」用同一张图（用户要求两者保持一致）：既保证风格统一，
 * 以后换图也只需要换一个文件。若哪天想给歌单单独出图，把这里改成独立资源即可。
 */
private fun featureArtworkRes(kind: HomeArtworkKind): Int? = when (kind) {
    HomeArtworkKind.Roam -> R.drawable.cover_fallback_roam
    HomeArtworkKind.Favorites -> R.drawable.cover_fallback_favorites
    HomeArtworkKind.Recent -> R.drawable.cover_fallback_recent
    HomeArtworkKind.PlaylistGrid -> R.drawable.cover_all_albums
    HomeArtworkKind.Collection -> R.drawable.cover_fallback_library
}

@Composable
private fun HomeFeatureArtwork(kind: HomeArtworkKind, modifier: Modifier) {
    val artworkRes = featureArtworkRes(kind)
    if (artworkRes != null) {
        // 方形图直接裁切填充：歌单瓦片那类 16:9 槽位取中间一条，主体本来就是居中的。
        Image(
            painter = painterResource(artworkRes),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
        return
    }
    Canvas(modifier) {
        val shortEdge = minOf(size.width, size.height)
        fun point(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(size.width * x, size.height * y)
        fun drawVinyl(center: androidx.compose.ui.geometry.Offset, radius: Float, label: Color) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        FnArt.VinylRing,
                        FnArt.VinylBody,
                        FnArt.VinylGroove,
                        FnArt.VinylEdge,
                    ),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
            listOf(0.58f, 0.72f, 0.86f).forEach { scale ->
                drawCircle(
                    Color.White.copy(alpha = 0.08f),
                    radius * scale,
                    center,
                    style = Stroke(shortEdge * 0.006f),
                )
            }
            drawCircle(label, radius * 0.24f, center)
            drawCircle(FnArt.VinylLabelInk, radius * 0.055f, center)
        }

        when (kind) {
            HomeArtworkKind.Recent -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(FnArt.ClockFaceStart, FnArt.ClockFaceEnd),
                        start = point(0.08f, 0f),
                        end = point(0.94f, 1f),
                    ),
                )
                // Large clock face: rim, hands, center pin.
                val clockCenter = point(0.66f, 0.5f)
                val clockRadius = shortEdge * 0.34f
                drawCircle(FnArt.ClockHand.copy(alpha = 0.9f), clockRadius, clockCenter)
                drawCircle(
                    Color.White.copy(alpha = 0.16f),
                    clockRadius,
                    clockCenter,
                    style = Stroke(shortEdge * 0.012f),
                )
                val handStroke = shortEdge * 0.022f
                drawLine(
                    FnColors.Warning,
                    clockCenter,
                    clockCenter + androidx.compose.ui.geometry.Offset(0f, -clockRadius * 0.62f),
                    handStroke,
                    StrokeCap.Round,
                )
                drawLine(
                    FnColors.Warning,
                    clockCenter,
                    clockCenter + androidx.compose.ui.geometry.Offset(clockRadius * 0.42f, clockRadius * 0.12f),
                    handStroke,
                    StrokeCap.Round,
                )
                drawCircle(FnColors.Warning, clockRadius * 0.07f, clockCenter)
                // Trailing tick marks on the right edge.
                listOf(0.16f, 0.32f, 0.48f).forEach { y ->
                    drawLine(
                        Color.White.copy(alpha = 0.10f),
                        point(0.92f, y),
                        point(0.98f, y),
                        shortEdge * 0.008f,
                    )
                }
            }
            HomeArtworkKind.Roam -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(FnArt.HeadphoneStart, FnArt.HeadphoneEnd),
                        start = point(0.08f, 0f),
                        end = point(0.94f, 1f),
                    ),
                )
                drawVinyl(point(0.69f, 0.51f), shortEdge * 0.43f, FnColors.Warning)

                val sleeveEdge = size.height * 0.84f
                val sleeveTopLeft = point(0.12f, 0.08f)
                val sleeveSize = androidx.compose.ui.geometry.Size(sleeveEdge, sleeveEdge)
                val sleeveCorner = androidx.compose.ui.geometry.CornerRadius(shortEdge * 0.065f)
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.20f),
                    topLeft = sleeveTopLeft + androidx.compose.ui.geometry.Offset(shortEdge * 0.035f, shortEdge * 0.045f),
                    size = sleeveSize,
                    cornerRadius = sleeveCorner,
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            FnArt.WavePrimary,
                            FnColors.Coral,
                            FnArt.WaveSecondary,
                            FnArt.WaveTertiary,
                        ),
                        start = sleeveTopLeft,
                        end = sleeveTopLeft + androidx.compose.ui.geometry.Offset(sleeveEdge, sleeveEdge),
                    ),
                    topLeft = sleeveTopLeft,
                    size = sleeveSize,
                    cornerRadius = sleeveCorner,
                )
                val orangeWave = Path().apply {
                    moveTo(sleeveTopLeft.x, sleeveTopLeft.y + sleeveEdge * 0.68f)
                    cubicTo(
                        sleeveTopLeft.x + sleeveEdge * 0.18f, sleeveTopLeft.y + sleeveEdge * 0.48f,
                        sleeveTopLeft.x + sleeveEdge * 0.32f, sleeveTopLeft.y + sleeveEdge * 0.56f,
                        sleeveTopLeft.x + sleeveEdge * 0.48f, sleeveTopLeft.y + sleeveEdge * 0.42f,
                    )
                    cubicTo(
                        sleeveTopLeft.x + sleeveEdge * 0.66f, sleeveTopLeft.y + sleeveEdge * 0.24f,
                        sleeveTopLeft.x + sleeveEdge * 0.78f, sleeveTopLeft.y + sleeveEdge * 0.24f,
                        sleeveTopLeft.x + sleeveEdge, sleeveTopLeft.y + sleeveEdge * 0.05f,
                    )
                    lineTo(sleeveTopLeft.x + sleeveEdge, sleeveTopLeft.y + sleeveEdge)
                    lineTo(sleeveTopLeft.x, sleeveTopLeft.y + sleeveEdge)
                    close()
                }
                drawPath(orangeWave, FnArt.WaveGlow.copy(alpha = 0.84f))
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                        start = sleeveTopLeft,
                        end = sleeveTopLeft + androidx.compose.ui.geometry.Offset(sleeveEdge * 0.72f, sleeveEdge),
                    ),
                    topLeft = sleeveTopLeft,
                    size = sleeveSize,
                    cornerRadius = sleeveCorner,
                )
            }

            HomeArtworkKind.Favorites -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            FnArt.HeartStart,
                            FnArt.HeartMidStart,
                            FnArt.HeartMidEnd,
                            FnArt.HeartEnd,
                        ),
                        start = point(0.08f, 0.06f),
                        end = point(0.94f, 0.92f),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FnArt.HeartShadow.copy(alpha = 0.72f), Color.Transparent),
                        center = point(0.20f, 0.20f),
                        radius = shortEdge * 0.78f,
                    ),
                    radius = shortEdge * 0.78f,
                    center = point(0.20f, 0.20f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FnArt.HeartGlow.copy(alpha = 0.65f), Color.Transparent),
                        center = point(0.89f, 0.89f),
                        radius = shortEdge * 0.62f,
                    ),
                    radius = shortEdge * 0.62f,
                    center = point(0.89f, 0.89f),
                )
                val heartSize = androidx.compose.ui.geometry.Size(shortEdge * 0.56f, shortEdge * 0.56f)
                val heartOrigin = androidx.compose.ui.geometry.Offset(
                    (size.width - heartSize.width) / 2f,
                    (size.height - heartSize.height) / 2f - shortEdge * 0.015f,
                )
                withTransform({ translate(heartOrigin.x + shortEdge * 0.035f, heartOrigin.y + shortEdge * 0.055f) }) {
                    drawPath(heartPath(heartSize), FnArt.HeartVein.copy(alpha = 0.18f))
                }
                withTransform({ translate(heartOrigin.x, heartOrigin.y) }) {
                    drawPath(heartPath(heartSize), FnColors.Text.copy(alpha = 0.78f))
                }
            }

            HomeArtworkKind.Collection -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(FnArt.CelebrateStart, FnArt.CelebrateMid, FnColors.Teal),
                        start = point(0f, 0.10f),
                        end = point(1f, 0.90f),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FnColors.Teal.copy(alpha = 0.30f), Color.Transparent),
                        center = point(0.88f, 0.12f),
                        radius = shortEdge * 0.72f,
                    ),
                    radius = shortEdge * 0.72f,
                    center = point(0.88f, 0.12f),
                )
                val discCenter = point(0.70f, 0.50f)
                drawCircle(Color.Black.copy(alpha = 0.18f), shortEdge * 0.36f, discCenter + point(0.015f, 0.035f))
                drawVinyl(discCenter, shortEdge * 0.35f, FnColors.Coral)

                val coverEdge = size.height * 0.70f
                val corner = androidx.compose.ui.geometry.CornerRadius(shortEdge * 0.045f)
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.18f),
                    topLeft = point(0.16f, 0.20f),
                    size = androidx.compose.ui.geometry.Size(coverEdge, coverEdge),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = FnArt.Star,
                    topLeft = point(0.12f, 0.13f),
                    size = androidx.compose.ui.geometry.Size(coverEdge, coverEdge),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(FnColors.Text, FnColors.Text),
                        start = point(0.19f, 0.17f),
                        end = point(0.53f, 0.84f),
                    ),
                    topLeft = point(0.19f, 0.17f),
                    size = androidx.compose.ui.geometry.Size(coverEdge, coverEdge),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = FnColors.Coral,
                    topLeft = point(0.24f, 0.24f),
                    size = androidx.compose.ui.geometry.Size(coverEdge * 0.23f, coverEdge * 0.62f),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = FnArt.PlayBadge,
                    topLeft = point(0.35f, 0.24f),
                    size = androidx.compose.ui.geometry.Size(coverEdge * 0.14f, coverEdge * 0.62f),
                    cornerRadius = corner,
                )
                drawRoundRect(
                    color = FnColors.Teal,
                    topLeft = point(0.43f, 0.24f),
                    size = androidx.compose.ui.geometry.Size(coverEdge * 0.09f, coverEdge * 0.62f),
                    cornerRadius = corner,
                )
            }

            HomeArtworkKind.PlaylistGrid -> {
                // 彩色拼贴：四段渐变底 + 三张错位彩色封面片 + 白色音符
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            FnArt.GridTileStart,
                            FnArt.GridTileSecond,
                            FnArt.GridTileThird,
                            FnArt.GridTileEnd,
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height),
                    ),
                )
                val tileColors = listOf(
                    FnArt.EqualizerStart,
                    FnArt.EqualizerMid,
                    FnArt.EqualizerEnd,
                )
                val tileEdge = size.height * 0.52f
                tileColors.forEachIndexed { index, color ->
                    val topLeft = Offset(size.width * (0.20f + index * 0.17f), size.height * (0.30f + (index % 2) * 0.10f))
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(color.copy(alpha = 0.95f), color.copy(alpha = 0.55f)),
                            start = topLeft,
                            end = topLeft + Offset(tileEdge, tileEdge),
                        ),
                        topLeft = topLeft,
                        size = Size(tileEdge, tileEdge),
                        cornerRadius = CornerRadius(shortEdge * 0.05f),
                    )
                }
                val noteStroke = shortEdge * 0.016f
                val noteColor = Color.White.copy(alpha = 0.92f)
                drawCircle(noteColor, radius = shortEdge * 0.030f, center = Offset(size.width * 0.575f, size.height * 0.615f))
                drawLine(noteColor, Offset(size.width * 0.598f, size.height * 0.595f), Offset(size.width * 0.598f, size.height * 0.315f), noteStroke, StrokeCap.Round)
                drawLine(noteColor, Offset(size.width * 0.40f, size.height * 0.345f), Offset(size.width * 0.598f, size.height * 0.315f), noteStroke, StrokeCap.Round)
                drawCircle(noteColor, radius = shortEdge * 0.030f, center = Offset(size.width * 0.378f, size.height * 0.385f))
                drawLine(noteColor, Offset(size.width * 0.400f, size.height * 0.365f), Offset(size.width * 0.400f, size.height * 0.665f), noteStroke, StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun ArtistLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val container = LocalAuthenticatedDependencies.current
    // 聚焦描边沿 Button 边界向外画 1.5dp：shape 与内容整体内缩，让描边落在
    // 卡片背景之内（否则描边越出卡片上/左缘，真机上呈"描边溢出"）。
    val shape = RoundedCornerShape(6.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier
            .size(width = 170.dp, height = 95.dp)
            .padding(1.5.dp)
            .onFocusChanged { state ->
                if (state.isFocused && coverId != null) {
                    // 预取变体必须与下方 RemoteArtwork 的渲染变体一致（缓存键含 variant，
                    // 预取 Grid 而渲染 Compact = 预取全部落空）
                    container.artworkBitmapCache.prefetch(coverId, CoverVariant.Compact)
                }
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(7.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            if (coverId != null) {
                RemoteArtwork(
                    container = container,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(61.dp),
                    shape = CircleShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = { ArtistAvatarPlaceholder(Modifier.size(61.dp)) },
                )
            } else {
                ArtistAvatarPlaceholder(Modifier.size(61.dp))
            }
            Spacer(Modifier.width(10.dp))
            LockupLabels(title, subtitle, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ArtistAvatarPlaceholder(
    modifier: Modifier = Modifier,
) {
    // 兜底头像：灰圆底 + 实心人形剪影（矢量按圆形容器等比缩放，61dp 卡片与 184dp 详情页头共用）。
    Box(
        modifier.background(FnColors.Hairline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_avatar_person),
            contentDescription = null,
            tint = FnColors.Teal,
            modifier = Modifier.fillMaxWidth(0.62f),
        )
    }
}

@Composable
private fun TrackLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) = AlbumLockup(
    title = title,
    subtitle = subtitle,
    coverId = coverId,
    modifier = modifier,
    onClick = onClick,
)

@Composable
private fun AlbumLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    artworkRes: Int? = null,
    onClick: () -> Unit,
) {
    val container = LocalAuthenticatedDependencies.current
    // 同 ArtistLockup：整体内缩 1.5dp，聚焦描边画在卡片背景之内。
    val shape = RoundedCornerShape(6.dp)
    val artworkShape = RoundedCornerShape(4.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier
            .size(width = 165.dp, height = 95.dp)
            .padding(1.5.dp)
            .onFocusChanged { state ->
                if (state.isFocused && coverId != null) {
                    // 预取变体必须与下方 RemoteArtwork 的渲染变体一致（缓存键含 variant，
                    // 预取 Grid 而渲染 Compact = 预取全部落空）
                    container.artworkBitmapCache.prefetch(coverId, CoverVariant.Compact)
                }
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(7.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            when {
                artworkRes != null -> Image(
                    painter = painterResource(artworkRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(73.dp)
                        .clip(artworkShape),
                )
                coverId != null -> RemoteArtwork(
                    container = container,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(73.dp),
                    shape = artworkShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = {
                        InitialArtworkPlaceholder(title, FnColors.Coral, Modifier.fillMaxSize(), artworkShape)
                    },
                )
                else -> InitialArtworkPlaceholder(title, FnColors.Coral, Modifier.size(73.dp), artworkShape)
            }
            Spacer(Modifier.width(9.dp))
            LockupLabels(title, subtitle, Modifier.weight(1f))
        }
    }
}

@Composable
private fun LockupLabels(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.Center) {
        Text(title, fontSize = 12.sp, lineHeight = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = FnColors.Muted, fontSize = 9.sp, maxLines = 1)
        }
    }
}

/**
 * 风格卡片：与专辑/歌手卡片同一种展示格式——左侧封面缩略图（无封面时用均衡器插画占位），
 * 右侧标题与副标题，卡片底色/描边/聚焦态与其它目录卡片一致。
 */
@Composable
private fun GenreLockup(
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val container = LocalAuthenticatedDependencies.current
    val shape = RoundedCornerShape(8.dp)
    val artworkShape = RoundedCornerShape(4.dp)
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier.size(width = 165.dp, height = 95.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(7.dp),
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(73.dp)) {
                Image(
                    painter = painterResource(R.drawable.bg_genre_equalizer),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize().clip(artworkShape),
                )
                if (coverId != null) {
                    RemoteArtwork(
                        container = container,
                        coverId = coverId,
                        variant = CoverVariant.Compact,
                        // 不要 fallback=Grid：那是"先显示更大的前导图再上小图"，方向反了，
                        // 会让 73dp 瓦片先等 400px 下载完才首绘
                        modifier = Modifier.matchParentSize(),
                        shape = artworkShape,
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            Spacer(Modifier.width(9.dp))
            LockupLabels(title, subtitle, Modifier.weight(1f))
        }
    }
}
@Composable
private fun GenreLockup(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(width = 165.dp, height = 95.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Container,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.Container,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.Container,
            pressedContentColor = FnColors.Text,
            disabledContainerColor = FnColors.Container,
        ),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(R.drawable.bg_genre_equalizer),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.80f)),
                        ),
                    ),
            )
            Column(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 9.dp, vertical = 8.dp),
            ) {
                Text(
                    title,
                    fontSize = 13.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle,
                        color = FnColors.Text.copy(alpha = 0.78f),
                        fontSize = 9.sp,
                        lineHeight = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun lockupButtonColors() = ButtonDefaults.colors(
    // 卡片底色：与首页三张功能卡、列表行同一套 token，聚焦时再提亮一档。
    containerColor = FnColors.Card,
    contentColor = FnColors.Text,
    focusedContainerColor = FnColors.CardFocused,
    focusedContentColor = FnColors.Text,
    pressedContainerColor = FnColors.CardFocused,
    pressedContentColor = FnColors.Text,
    disabledContainerColor = FnColors.Card,
)

@Composable
private fun lockupButtonBorder(shape: Shape) = ButtonDefaults.border(
    border = Border(BorderStroke(1.dp, FnColors.CardBorder), shape = shape),
    focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
    pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
)

@Composable
private fun CatalogPager(
    currentPage: Int,
    totalPages: Int,
    canPrevious: Boolean,
    canNext: Boolean,
    hasGridItems: Boolean = true,
    previousFocus: FocusRequester,
    nextFocus: FocusRequester,
    upFocus: FocusRequester,
    onPagerFocused: (CatalogPagerTarget?) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        // 翻页器整体下移 2dp：与卡片行拉开后更贴近屏幕底缘（真机观感校准）。
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = 2.dp)
            .height(48.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CatalogPageArrowButton(
            direction = CatalogPagerTarget.Previous,
            enabled = canPrevious,
            modifier = Modifier
                .focusProperties {
                    left = FocusRequester.Cancel
                    right = if (canNext) nextFocus else FocusRequester.Cancel
                    // 空页时网格项未挂载，上键显式取消，避免指向未挂载的焦点目标。
                    up = if (hasGridItems) upFocus else FocusRequester.Cancel
                }
                .focusRequester(previousFocus)
                .onFocusChanged { if (it.isFocused) onPagerFocused(CatalogPagerTarget.Previous) },
            onClick = onPrevious,
        )
        Row(
            modifier = Modifier.width(82.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                currentPage.toString(),
                color = FnColors.Muted,
                fontSize = 14.sp,
                lineHeight = 14.sp,
            )
            Spacer(Modifier.width(6.dp))
            Text("/", color = FnColors.Muted, fontSize = 14.sp, lineHeight = 14.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                totalPages.toString(),
                color = FnColors.Muted,
                fontSize = 14.sp,
                lineHeight = 14.sp,
            )
        }
        CatalogPageArrowButton(
            direction = CatalogPagerTarget.Next,
            enabled = canNext,
            modifier = Modifier
                .focusProperties {
                    left = if (canPrevious) previousFocus else FocusRequester.Cancel
                    right = FocusRequester.Cancel
                    up = if (hasGridItems) upFocus else FocusRequester.Cancel
                }
                .focusRequester(nextFocus)
                .onFocusChanged { if (it.isFocused) onPagerFocused(CatalogPagerTarget.Next) },
            onClick = onNext,
        )
    }
}

@Composable
private fun CatalogPageArrowButton(
    direction: CatalogPagerTarget,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = CircleShape
    Button(
        enabled = enabled,
        onClick = onClick,
        modifier = modifier
            .size(48.dp)
            .semantics {
                contentDescription = if (direction == CatalogPagerTarget.Previous) "上一页" else "下一页"
            },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.05f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Container,
            contentColor = FnColors.Muted,
            focusedContainerColor = FnColors.Coral.copy(alpha = 0.09f),
            focusedContentColor = FnColors.Coral,
            pressedContainerColor = FnColors.Coral.copy(alpha = 0.14f),
            pressedContentColor = FnColors.Coral,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = FnColors.Muted,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(1.5.dp, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        val contentColor = LocalContentColor.current
        // Canvas 填满按钮（fillMaxSize）：此前 15dp 小画布在钮内默认顶部对齐，
        // 折线整体偏上——与居中的页码数字错位。
        // 箭头缩小：11dp 画布（钮内居中）+ 1.5dp 线宽，视觉约缩小 25%。
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(11.dp)) {
                val left = if (direction == CatalogPagerTarget.Previous) size.width * 0.66f else size.width * 0.34f
                val right = if (direction == CatalogPagerTarget.Previous) size.width * 0.34f else size.width * 0.66f
                drawLine(
                    color = contentColor,
                    start = androidx.compose.ui.geometry.Offset(left, size.height * 0.18f),
                    end = androidx.compose.ui.geometry.Offset(right, size.height * 0.50f),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = contentColor,
                    start = androidx.compose.ui.geometry.Offset(right, size.height * 0.50f),
                    end = androidx.compose.ui.geometry.Offset(left, size.height * 0.82f),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
private fun CatalogRetryButton(
    loading: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Button(
        enabled = !loading,
        onClick = onClick,
        modifier = modifier.size(width = 170.dp, height = 95.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = lockupButtonColors(),
        border = lockupButtonBorder(shape),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Text(if (loading) "正在加载" else "重试", fontSize = 12.sp)
            Text("重新加载列表", color = FnColors.Muted, fontSize = 9.sp)
        }
    }
}

/** 放大显示时用小图变体渲染会发虚，逐级升到更大的变体（Poster 为原始大图，保持不变）。 */
private fun CoverVariant.largerOrSame(): CoverVariant = when (this) {
    CoverVariant.Compact -> CoverVariant.Grid
    else -> this
}

@Composable
private fun RemoteArtwork(
    container: AuthenticatedAppDependencies,
    coverId: String,
    variant: CoverVariant,
    modifier: Modifier = Modifier,
    fallbackVariant: CoverVariant? = null,
    shape: Shape = RoundedCornerShape(8.dp),
    contentScale: ContentScale = ContentScale.Fit,
    placeholderContent: (@Composable () -> Unit)? = null,
) {
    // 放大显示时（车机 1.5 倍）请求更大的位图，避免封面被拉伸发虚。
    val upscale = LocalAdaptiveWindow.current.uiScale >= 1.4f
    val effectiveVariant = if (upscale) variant.largerOrSame() else variant
    val effectiveFallback = if (upscale) fallbackVariant?.largerOrSame() else fallbackVariant
    val bitmap = rememberRemoteArtworkBitmap(container, coverId, effectiveVariant, effectiveFallback)
    if (bitmap != null) {
        Image(bitmap.asImageBitmap(), null, modifier.clip(shape), contentScale = contentScale)
    } else {
        Box(modifier.background(FnColors.Surface, shape), contentAlignment = Alignment.Center) {
            if (placeholderContent != null) {
                placeholderContent()
            } else {
                InitialArtworkPlaceholder(
                    text = "",
                    accent = FnColors.Teal,
                    modifier = Modifier.fillMaxSize(),
                    shape = shape,
                )
            }
        }
    }
}

@Composable
private fun rememberRemoteArtworkBitmap(
    container: AuthenticatedAppDependencies,
    coverId: String?,
    variant: CoverVariant,
    fallbackVariant: CoverVariant? = null,
): Bitmap? {
    val initialBitmap = remember(container, coverId, variant, fallbackVariant) {
        coverId?.let { id ->
            container.artworkBitmapCache.peek(id, variant)
                ?: fallbackVariant?.let { container.artworkBitmapCache.peek(id, it) }
        }
    }
    val bitmap by produceState(initialBitmap, container, coverId, variant, fallbackVariant) {
        value = coverId?.let { id ->
            container.artworkBitmapCache.getProgressively(
                coverId = id,
                variant = variant,
                fallbackVariant = fallbackVariant,
                onIntermediate = { value = it },
            )
        }
    }
    return if (coverId == null) null else bitmap
}

@Composable
private fun InlineError(error: AppError) {
    Text(appErrorMessage(error), color = FnColors.Coral, fontSize = 18.sp, modifier = Modifier.padding(top = 12.dp))
}

internal fun appErrorMessage(error: AppError): String = when (error) {
    AppError.NetworkUnavailable -> "服务器暂时不可用"
    AppError.Empty -> "暂无内容"
    AppError.UnavailableTrack -> "歌曲不可访问"
    AppError.TranscodeUnavailable -> "兼容播放参数尚未确认"
    AppError.CollectionChanged -> "列表已更新，请返回后重新载入"
    else -> "加载失败，请重试"
}

internal fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1_000).coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}


@Composable
private fun Genres(container: AuthenticatedAppDependencies, onBack: () -> Unit, onGenre: (Genre) -> Unit) {
    val retainedStore = LocalLibraryRetainedState.current
    val genreState = retainedStore.list<Genre>("genres")
    val genres = genreState.snapshot.entries
    LaunchedEffect(Unit) {
        retainedStore.loadListOnce(genreState) { container.musicRepository.genres() }
    }
    GridPage(
        "全部风格",
        genres,
        { it.guid.value },
        onBack = onBack,
        onOpen = onGenre,
    ) { genre, modifier, onClick ->
        GenreLockup(
            title = genre.name,
            subtitle = genre.trackCount?.let { "$it 首歌曲" }.orEmpty(),
            coverId = genre.coverId,
            modifier = modifier,
            onClick = onClick,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchRoute(
    container: AuthenticatedAppDependencies,
    historyNamespace: String,
    onBack: () -> Unit,
    onArtist: (Artist) -> Unit,
    onAlbum: (Album) -> Unit,
    onPlayer: (Track) -> Unit,
) {
    val scope = rememberCoroutineScope()
    // TextFieldValue：焦点回到搜索框时要把光标拨到文本末尾（遥控器删字重搜的必要前提）。
    // rememberSaveable 必须配 TextFieldValue.Saver，否则进程重建时类型不匹配会崩。
    var query by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }
    var loading by remember { mutableStateOf(false) }
    var searched by rememberSaveable { mutableStateOf("") }
    // 历史胶囊：直接搜索的请求（立即执行，不等防抖、不写回输入框）。
    var searchRequest by remember { mutableStateOf<String?>(null) }
    // 结果存 retainedStore（会话级保留）：从结果进详情/播放后返回，结果还在。
    // 此前三列表用普通 remember，路由离开即销毁——"搜完点一首再返回结果全丢"。
    // 键带 historyNamespace（按账号隔离）；切源/登出时缓存命名空间失效一并清掉。
    val retainedStore = LocalLibraryRetainedState.current
    val searchTrackState = retainedStore.list<Track>("search:tracks:$historyNamespace")
    val searchArtistState = retainedStore.list<Artist>("search:artists:$historyNamespace")
    val searchAlbumState = retainedStore.list<Album>("search:albums:$historyNamespace")
    val tracks = searchTrackState.snapshot.entries
    val artists = searchArtistState.snapshot.entries
    val albums = searchAlbumState.snapshot.entries
    val hasResults = tracks.isNotEmpty() || artists.isNotEmpty() || albums.isNotEmpty()
    val fieldFocus = remember { FocusRequester() }
    val resultsFocus = remember { FocusRequester() }
    val backFocus = remember { FocusRequester() }
    // 搜索结果歌曲行的上下文菜单。
    var searchTrackMenu by remember { mutableStateOf<TrackMenuRequest?>(null) }
    var searchPlaylistTrack by remember { mutableStateOf<Track?>(null) }
    // 菜单→"加入歌单"链式打开时暂存菜单的恢复回调：加歌单弹窗关闭时还焦点。
    var searchPendingRestore by remember { mutableStateOf<(() -> Unit)?>(null) }

    suspend fun performSearch(term: String) {
        if (term.isEmpty()) {
            searched = ""
            searchTrackState.snapshot = RetainedListSnapshot()
            searchArtistState.snapshot = RetainedListSnapshot()
            searchAlbumState.snapshot = RetainedListSnapshot()
            loading = false
            return
        }
        searched = term
        loading = true
        try {
            coroutineScope {
                val t = async { runCatching { container.musicRepository.searchTracks(term, size = SEARCH_TRACK_PAGE_SIZE) }.getOrNull() }
                val a = async { runCatching { container.musicRepository.searchArtists(term) }.getOrNull() }
                val al = async { runCatching { container.musicRepository.searchAlbums(term) }.getOrNull() }
                searchTrackState.snapshot = RetainedListSnapshot(entries = t.await()?.items ?: emptyList())
                searchArtistState.snapshot = RetainedListSnapshot(entries = a.await()?.items ?: emptyList())
                searchAlbumState.snapshot = RetainedListSnapshot(entries = al.await()?.items ?: emptyList())
            }
        } catch (cause: CancellationException) {
            throw cause
        } catch (_: Exception) {
        } finally {
            loading = false
        }
    }
    val clearHistoryFocus = remember { FocusRequester() }
    val historyChipFocuses = remember { List(6) { FocusRequester() } }
    // 最近搜索：设备级持久化、按账号隔离；点击搜索结果时记录（避免存入半截关键词）。
    var history by remember(historyNamespace) {
        mutableStateOf(container.appPreferences.searchHistory(historyNamespace))
    }
    fun refreshHistory() {
        history = container.appPreferences.searchHistory(historyNamespace)
    }
    fun recordSearch(value: String) {
        container.appPreferences.recordSearch(historyNamespace, value)
        refreshHistory()
    }

    // 有结果时聚焦结果区首项（继续浏览），无结果聚焦输入框（准备输入）。
    // 有结果分支用帧循环重试（1 秒上限）：返回转场动画期间单次 requestFocus 必失败。
    LaunchedEffect(Unit) {
        yield()
        if (hasResults) {
            var restored = false
            var firstFrame = 0L
            while (!restored) {
                val now = withFrameNanos { it }
                if (firstFrame == 0L) firstFrame = now
                if (now - firstFrame > 1_000_000_000L) break
                restored = runCatching { resultsFocus.requestFocus() }.isSuccess
            }
            if (!restored) runCatching { fieldFocus.requestFocus() }
        } else {
            runCatching { fieldFocus.requestFocus() }
        }
    }
    // 输入防抖：只在有关键词时搜索；清空输入框不抹掉已有结果
    // （历史胶囊直搜时输入框保持为空，若因此触发空搜索会立刻清掉结果）。
    // 首次组合：结果与关键词已从状态恢复且一致，跳过——否则恢复的关键词
    // 会立刻触发一次重复搜索（覆盖 retained 结果 + loading 闪烁）。
    LaunchedEffect(query.text) {
        if (query.text.isBlank()) return@LaunchedEffect
        if (query.text.trim() == searched && hasResults) return@LaunchedEffect
        kotlinx.coroutines.delay(500)
        performSearch(query.text.trim())
    }
    // 历史胶囊：立即搜索（独立 effect，避免把自己的 key 重置成 null 而自我取消）。
    LaunchedEffect(searchRequest) {
        searchRequest?.let { performSearch(it.trim()) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(FnColors.Background)
            .padding(horizontal = 42.dp, vertical = 24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DetailBackButton(
                modifier = Modifier
                    .focusRequester(backFocus)
                    .focusProperties {
                        left = FocusRequester.Cancel
                        right = FocusRequester.Cancel
                        up = FocusRequester.Cancel
                        down = fieldFocus
                    },
                onClick = onBack,
            )
            Spacer(Modifier.width(16.dp))
            Text("搜索", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        val fieldShape = RoundedCornerShape(27.dp)
        var fieldFocused by remember { mutableStateOf(false) }
        // 历史条目最多 6 条 + “清空”胶囊，FlowRow 动态宽度（单行 ellipsis 防极端长词）；
        // “清空”不另起一行，作为最后一颗胶囊跟随排列（描边/文字用 Coral 区分）。
        val historySlots = remember(history) { history.take(6) }
        val hasHistory = historySlots.isNotEmpty()
        BasicTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            textStyle = TextStyle(color = FnColors.Text, fontSize = 22.sp),
            cursorBrush = SolidColor(FnColors.Coral),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .focusRequester(fieldFocus)
                .focusProperties {
                    // 下键：先进入最近搜索首项，其次结果区（都没有则取消）。
                    down = if (hasHistory) {
                        historyChipFocuses.first()
                    } else if (hasResults) {
                        resultsFocus
                    } else {
                        FocusRequester.Cancel
                    }
                }
                // 单行输入框会吞掉上下方向键（Compose 文本字段内部处理），
                // 这里显式接管：下→历史/结果，上→返回按钮，避免焦点被输入框困住。
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionDown -> {
                            val target = if (hasHistory) historyChipFocuses.first() else resultsFocus
                            runCatching { target.requestFocus() }
                            true
                        }
                        Key.DirectionUp -> {
                            runCatching { backFocus.requestFocus() }
                            true
                        }
                        else -> false
                    }
                }
                .onFocusChanged { state ->
                    fieldFocused = state.isFocused
                    // 焦点回到搜索框（进页/返回钮/历史胶囊上键/清空后共用此钩子）：
                    // 光标拨到文本末尾，遥控器才能直接删字重搜。
                    if (state.isFocused && query.text.isNotEmpty()) {
                        query = query.copy(selection = TextRange(query.text.length))
                    }
                }
                .background(FnColors.Card, fieldShape)
                .border(
                    if (fieldFocused) 1.5.dp else 0.5.dp,
                    if (fieldFocused) FnColors.Coral else FnColors.Hairline,
                    fieldShape,
                )
                .padding(horizontal = 20.dp),
            decorationBox = { inner ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🔍", fontSize = 18.sp)
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.text.isEmpty()) {
                            Text("搜索歌手、专辑、歌曲", color = FnColors.Muted, fontSize = 20.sp)
                        }
                        inner()
                    }
                }
            },
        )
        if (hasHistory) {
            Spacer(Modifier.height(14.dp))
            Text("最近搜索", color = FnColors.Muted, fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            // FlowRow 动态宽度：胶囊换行位置由文字决定，焦点链照设置页 FlowRow 既有模式
            // ——左右键按线性序移动（首尾 Cancel），上键回搜索框，下键接结果区。
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                historySlots.forEachIndexed { index, item ->
                    SearchHistoryChip(
                        label = item,
                        modifier = Modifier
                            .focusRequester(historyChipFocuses[index])
                            .focusProperties {
                                if (index == 0) left = FocusRequester.Cancel
                                if (index == historySlots.lastIndex) right = clearHistoryFocus
                                up = fieldFocus
                                down = if (hasResults) resultsFocus else FocusRequester.Cancel
                            },
                        onClick = {
                            // 直接按历史项搜索：不填入输入框、不把焦点移回输入框
                            // （否则会弹出输入法），焦点保持在当前胶囊上。
                            searchRequest = item
                            recordSearch(item)
                        },
                    )
                }
                SearchHistoryClearButton(
                    modifier = Modifier
                        .focusRequester(clearHistoryFocus)
                        .focusProperties {
                            right = FocusRequester.Cancel
                            up = fieldFocus
                            down = if (hasResults) resultsFocus else FocusRequester.Cancel
                        },
                    onClick = {
                        container.appPreferences.clearSearchHistory(historyNamespace)
                        refreshHistory()
                        runCatching { fieldFocus.requestFocus() }
                    },
                )
            }
            Spacer(Modifier.height(10.dp))
        } else {
            Spacer(Modifier.height(18.dp))
        }
        // 懒加载：搜索结果（歌手 + 专辑 + 歌曲最多约 60 行）只在可见时组合与解码，
        // 老电视（Android 6、堆 96–192MB）不会再因为一次性铺开大量封面而 OOM。
        LazyColumn(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            when {
                loading -> item(key = "loading") {
                    Text("正在搜索…", color = FnColors.Muted, fontSize = 16.sp)
                }
                // 用实际搜索词判断，而不是输入框文本：历史胶囊直搜时输入框保持为空。
                searched.isBlank() -> item(key = "hint") {
                    Text(
                        "按确认键呼出键盘输入，将同时匹配歌手、专辑和歌曲",
                        color = FnColors.Muted,
                        fontSize = 16.sp,
                    )
                }
                tracks.isEmpty() && artists.isEmpty() && albums.isEmpty() -> item(key = "empty") {
                    Text(
                        "没有找到与「" + searched + "」匹配的内容",
                        color = FnColors.Muted,
                        fontSize = 16.sp,
                    )
                }
                else -> {
                    val firstSection = when {
                        artists.isNotEmpty() -> "artist"
                        albums.isNotEmpty() -> "album"
                        else -> "track"
                    }
                    // 初始焦点只挂在第一个非空分区的首项上；三处同时挂载会导致
                    // 后挂载者生效，遥控器按下后跳过歌手列。
                    if (artists.isNotEmpty()) {
                        item(key = "artists-title") {
                            Text("歌手", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        item(key = "artists-row") {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            artists.forEachIndexed { index, artist ->
                                AlbumLockup(
                                    title = artist.name,
                                    subtitle = artistCountLabel(artist.trackCount),
                                    coverId = artist.coverId,
                                    modifier = Modifier
                                        .then(
                                            if (firstSection == "artist" && index == 0) {
                                                Modifier.focusRequester(resultsFocus)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .focusProperties {
                                            // 左右键只在本行内移动。
                                            if (index == 0) left = FocusRequester.Cancel
                                            if (index == artists.lastIndex) right = FocusRequester.Cancel
                                        },
                                    onClick = {
                                        scope.launch {
                                            // "整表入队"：分页取完全部歌曲（只取第 1 页会截断大歌手）
                                            val page = runCatching {
                                                container.musicRepository.artistTracksAll(artist.guid.value)
                                            }.getOrNull() ?: return@launch
                                            val prepared = container.musicRepository.prepareQueue(page)
                                            if (prepared.isEmpty()) return@launch
                                            runCatching {
                                                container.playbackController.playQueue(
                                                    tracks = prepared,
                                                    startIndex = 0,
                                                    source = null,
                                                )
                                            }.onSuccess {
                                                recordSearch(searched)
                                                onPlayer(prepared[0].track)
                                            }
                                        }
                                    },
                                )
                            }
                        }
                        }
                    }
                    if (albums.isNotEmpty()) {
                        item(key = "albums-title") {
                            Text("专辑", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        item(key = "albums-row") {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            albums.forEachIndexed { index, album ->
                                AlbumLockup(
                                    title = album.name,
                                    subtitle = album.artistName.orEmpty(),
                                    coverId = album.coverId,
                                    modifier = Modifier
                                        .then(
                                            if (firstSection == "album" && index == 0) {
                                                Modifier.focusRequester(resultsFocus)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .focusProperties {
                                            if (index == 0) left = FocusRequester.Cancel
                                            if (index == albums.lastIndex) right = FocusRequester.Cancel
                                        },
                                    onClick = {
                                        scope.launch {
                                            // "整表入队"：分页取完全部歌曲（只取第 1 页会截断大专辑）
                                            val page = runCatching {
                                                container.musicRepository.albumTracksAll(album.guid.value)
                                            }.getOrNull() ?: return@launch
                                            val prepared = container.musicRepository.prepareQueue(page)
                                            if (prepared.isEmpty()) return@launch
                                            runCatching {
                                                container.playbackController.playQueue(
                                                    tracks = prepared,
                                                    startIndex = 0,
                                                    source = null,
                                                )
                                            }.onSuccess {
                                                recordSearch(searched)
                                                onPlayer(prepared[0].track)
                                            }
                                        }
                                    },
                                )
                            }
                        }
                        }
                    }
                    if (tracks.isNotEmpty()) {
                        item(key = "tracks-title") {
                            Text("歌曲", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        itemsIndexed(tracks, key = { _, track -> "track:" + track.guid.value }) { index, track ->
                            TrackResultRow(
                                index = index + 1,
                                title = track.title,
                                subtitle = listOfNotNull(
                                    track.artistName?.takeIf(String::isNotBlank),
                                    track.unplayableReason,
                                ).joinToString(" · "),
                                coverId = track.coverId,
                                modifier = if (firstSection == "track" && index == 0) {
                                    Modifier.focusRequester(resultsFocus)
                                } else {
                                    Modifier
                                },
                                onClick = {
                                    // 菜单关闭后的焦点恢复统一走 DialogFocusRestorer。
                                    searchPendingRestore = { runCatching { resultsFocus.requestFocus() } }
                                    searchTrackMenu = TrackMenuRequest(
                                        track = track,
                                        play = {
                                            scope.launch {
                                                // 只把被点中的这首加入队列
                                                val prepared = runCatching { container.musicRepository.prepareQueue(listOf(track)) }
                                                    .getOrDefault(emptyList())
                                                if (prepared.isNotEmpty()) {
                                                    runCatching {
                                                        container.playbackController.playQueue(
                                                            tracks = prepared,
                                                            startIndex = 0,
                                                            source = null,
                                                        )
                                                    }.onSuccess {
                                                        recordSearch(searched)
                                                        onPlayer(track)
                                                    }
                                                }
                                            }
                                        },
                                    )
                                },
                            )
                        }
                        if (tracks.size >= SEARCH_TRACK_PAGE_SIZE) {
                            item(key = "tracks-hint") {
                                Text(
                                    "歌曲较多，仅显示前 ${tracks.size} 首，可换更精确的关键词",
                                    color = FnColors.Muted,
                                    fontSize = 14.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    searchTrackMenu?.let { menu ->
        TrackContextMenuDialog(
            container = container,
            track = menu.track,
            // 只清状态；焦点恢复由下方 DialogFocusRestorer 在弹窗窗口移除后执行。
            onDismiss = { searchTrackMenu = null },
            onPlayNow = { menu.play() },
            onAddToPlaylist = {
                // 菜单让位给加歌单弹窗：restore 留给加歌单关闭时的 restorer 消费。
                searchPlaylistTrack = menu.track
                searchTrackMenu = null
            },
        )
    }
    // 菜单直接关闭（dismiss/现在播放/添加为下一首/加入收藏）→ 立即归还焦点；
    // 转加歌单路径 → 不消费，留给加歌单弹窗的 restorer。
    DialogFocusRestorer(visible = searchTrackMenu != null) {
        if (searchPlaylistTrack == null) {
            val restore = searchPendingRestore
            searchPendingRestore = null
            restore?.invoke()
        }
    }
    DialogFocusRestorer(visible = searchPlaylistTrack != null) {
        val restore = searchPendingRestore
        searchPendingRestore = null
        restore?.invoke() ?: runCatching { resultsFocus.requestFocus() }
    }
    searchPlaylistTrack?.let { playlistTrack ->
        AddToPlaylistDialog(
            container = container,
            trackGuid = playlistTrack.guid.value,
            onDismiss = { searchPlaylistTrack = null },
        )
    }
}

@Composable
private fun SearchHistoryChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    // 遥控器聚焦时必须有可见反馈：与其它控件一致的强调色描边 + 聚焦底色。
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier
            .height(44.dp)
            .onFocusChanged { focused = it.isFocused }
            .background(if (focused) FnColors.CardFocused else FnColors.Card, RoundedCornerShape(22.dp))
            .border(
                if (focused) 1.5.dp else 0.5.dp,
                if (focused) FnColors.Coral else FnColors.Hairline,
                RoundedCornerShape(22.dp),
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = "搜索历史 $label" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = FnColors.Text,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
    }
}

/**
 * 歌曲上下文菜单（首页随机歌曲/最近添加行、搜索结果行、详情页曲目行共用）。
 * 「现在播放」由调用点注入（复用点位既有播放逻辑）；「加入歌单」通过回调由调用点打开歌单选择弹窗。
 */
@Composable
private fun TrackContextMenuDialog(
    container: AuthenticatedAppDependencies,
    track: Track,
    onDismiss: () -> Unit,
    onPlayNow: () -> Unit,
    onAddToPlaylist: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val favoriteState by container.musicRepository.favoriteState.collectAsStateWithLifecycle()
    val favorited = favoriteState.statuses[track.guid.value] ?: track.isFavorite
    var infoVisible by remember { mutableStateOf(false) }
    val firstItemFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        // 帧循环重试（1 秒上限）：打开转场期间 requestFocus 会失败，
        // 焦点留在背景页上会让方向键/OK 误触背景元素。
        var firstFrame = 0L
        while (true) {
            val now = withFrameNanos { it }
            if (firstFrame == 0L) firstFrame = now
            if (now - firstFrame > 1_000_000_000L) break
            if (runCatching { firstItemFocus.requestFocus() }.isSuccess) break
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            // 标题行(歌名+关闭)加入后宽度略放宽,仍以放下菜单项文字为准。
            val dialogWidth = minOf(maxWidth * 0.62f, 320.dp)
            Column(
                Modifier
                    .width(dialogWidth)
                    .background(FnColors.Surface, RoundedCornerShape(12.dp))
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        track.title,
                        // 标题用主题珊瑚色与下方菜单项（正文色）区分
                        color = FnColors.Coral,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        // 超长歌名与首页小窗一致:静止 3 秒后循环滚动
                        overflow = TextOverflow.Clip,
                        modifier = Modifier
                            .weight(1f)
                            .basicMarquee(
                                iterations = Int.MAX_VALUE,
                                repeatDelayMillis = 0,
                                initialDelayMillis = 3000,
                            ),
                    )
                    Spacer(Modifier.width(8.dp))
                    // ✕ 关闭:仅指针/焦点关闭入口,D-pad 焦点仍默认落在"歌曲信息"
                    val closeShape = CircleShape
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.size(44.dp),
                        shape = ButtonDefaults.shape(closeShape, closeShape, closeShape, closeShape, closeShape),
                        scale = ButtonDefaults.scale(focusedScale = 1.05f),
                        colors = ButtonDefaults.colors(
                            containerColor = Color.Transparent,
                            contentColor = FnColors.Muted,
                            focusedContainerColor = FnColors.Coral,
                            focusedContentColor = FnColors.Background,
                        ),
                        border = ButtonDefaults.border(
                            border = Border(BorderStroke(0.dp, Color.Transparent), shape = closeShape),
                            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = closeShape),
                        ),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("✕", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                TrackMenuItem(label = "歌曲信息", focusRequester = firstItemFocus) { infoVisible = true }
                TrackMenuItem(label = "现在播放") {
                    onDismiss()
                    onPlayNow()
                }
                TrackMenuItem(label = "添加为下一首") {
                    scope.launch {
                        val prepared = runCatching { container.musicRepository.prepareQueue(listOf(track)) }
                            .getOrDefault(emptyList())
                        val transition = prepared.firstOrNull()?.let {
                            container.playbackController.insertNext(listOf(it))
                        }
                        val message = when {
                            prepared.isEmpty() -> "该曲目不支持播放"
                            transition == null -> "当前队列不支持插入"
                            else -> "已添加为下一首"
                        }
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        if (transition != null) onDismiss()
                    }
                }
                TrackMenuItem(label = if (favorited) "已收藏" else "加入收藏", enabled = !favorited) {
                    scope.launch {
                        container.musicRepository.setFavorite(track.guid.value, true)
                            .onSuccess {
                                Toast.makeText(context, "已加入收藏", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                            .onFailure {
                                Toast.makeText(context, "收藏失败，请重试", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
                TrackMenuItem(label = "加入歌单") {
                    onDismiss()
                    onAddToPlaylist()
                }
            }
        }
        if (infoVisible) {
            TrackInfoDialog(track = track, onDismiss = { infoVisible = false })
        }
    }
}

/** 歌曲信息：全部来自本地 Track 模型，无网络请求。 */
@Composable
private fun TrackInfoDialog(track: Track, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val closeFocus = remember { FocusRequester() }
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val dialogWidth = minOf(maxWidth * 0.9f, 460.dp)
            Column(
                Modifier
                    .width(dialogWidth)
                    .background(FnColors.Surface, RoundedCornerShape(12.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "歌曲信息",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    // 右上角 ✕ 关闭：唯一的关闭入口（底部"关闭"按钮已移除），D-pad 初始焦点也在这
                    val closeShape = CircleShape
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .focusRequester(closeFocus)
                            .focusProperties {
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                                up = FocusRequester.Cancel
                                down = FocusRequester.Cancel
                            },
                        shape = ButtonDefaults.shape(closeShape, closeShape, closeShape, closeShape, closeShape),
                        scale = ButtonDefaults.scale(focusedScale = 1.06f),
                        colors = ButtonDefaults.colors(
                            containerColor = FnColors.Control,
                            contentColor = FnColors.Muted,
                            focusedContainerColor = FnColors.Coral,
                            focusedContentColor = FnColors.Background,
                        ),
                        border = ButtonDefaults.border(
                            border = Border(BorderStroke(0.5.dp, FnColors.Hairline), shape = closeShape),
                            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = closeShape),
                        ),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("✕", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Column(
                    Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOfNotNull(
                        InfoLine("标题", track.title),
                        InfoLine("歌手", track.artistName),
                        InfoLine("专辑", track.albumName),
                        InfoLine("时长", formatDuration(track.durationMs ?: 0L)),
                        InfoLine("格式", track.audioFormat),
                        InfoLine("状态", track.unplayableReason),
                        if (track.isCue) InfoLine("状态", "需兼容播放") else null,
                        if (track.isFavorite) InfoLine("收藏", "已收藏") else null,
                    ).forEach { row -> row() }
                }
            }
        }
        LaunchedEffect(Unit) {
            yield()
            runCatching { closeFocus.requestFocus() }
        }
    }
}

private fun InfoLine(label: String, value: String?): (@Composable () -> Unit)? {
    if (value.isNullOrBlank()) return null
    return {
        Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = FnColors.Muted, fontSize = 12.sp, modifier = Modifier.width(64.dp))
        Text(
            value,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
    }
}

/** 菜单项行：全宽、聚焦底色，无独立描边（弹窗自身已是焦点窗口）。 */
@Composable
private fun TrackMenuItem(
    label: String,
    focusRequester: FocusRequester? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .focusProperties {
                left = FocusRequester.Cancel
                right = FocusRequester.Cancel
            }
            .onFocusChanged { focused = it.isFocused }
            .background(if (focused) FnColors.CardFocused else FnColors.Surface)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            label,
            color = if (enabled) FnColors.Text else FnColors.Muted,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 首页/搜索行触发的歌曲菜单请求：play = 点位既有的「现在播放」逻辑，restore = 关闭后的焦点还原。 */
private class TrackMenuRequest(
    val track: Track,
    val play: () -> Unit,
)

@Composable
private fun SearchHistoryClearButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier
            .height(44.dp)
            .onFocusChanged { focused = it.isFocused }
            // 与历史胶囊明确区分：透明底 + Coral 描边/文字（1.9.3 声称了但没实现，补上）
            .background(if (focused) FnColors.Coral else Color.Transparent, shape)
            .border(
                if (focused) 1.5.dp else 1.dp,
                FnColors.Coral,
                shape,
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = "清空搜索历史" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "清空",
            color = if (focused) FnColors.Background else FnColors.Coral,
            fontSize = 14.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}

@Composable
private fun TrackResultRow(
    index: Int,
    title: String,
    subtitle: String,
    coverId: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val container = LocalAuthenticatedDependencies.current
    val artworkShape = RoundedCornerShape(6.dp)
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(74.dp),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Card,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.CardFocused,
            focusedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, FnColors.CardBorder)),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral)),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral)),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(index.toString(), color = FnColors.Muted, fontSize = 15.sp, modifier = Modifier.width(30.dp))
            if (coverId != null) {
                RemoteArtwork(
                    container = container,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(52.dp),
                    shape = artworkShape,
                    contentScale = ContentScale.Crop,
                    placeholderContent = {
                        InitialArtworkPlaceholder(title, FnColors.Coral, Modifier.size(52.dp), artworkShape)
                    },
                )
            } else {
                InitialArtworkPlaceholder(title, FnColors.Coral, Modifier.size(52.dp), artworkShape)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle.ifBlank { "未知演唱者" },
                    color = FnColors.Muted,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * 歌手条目的副标题：曲目数可能不存在——Jellyfin 的 `/Artists/AlbumArtists` 不返回计数，
 * 这时宁可什么都不显示，也不要写"0 首歌曲"骗人。
 */
private fun artistCountLabel(trackCount: Int?): String =
    trackCount?.let { "$it 首歌曲" }.orEmpty()
