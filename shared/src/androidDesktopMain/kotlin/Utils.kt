import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import com.fleeksoft.io.ByteArrayInputStream
import com.sakethh.linkora.data.remote.dto.server.Correlation
import com.sakethh.linkora.domain.AppPreferences
import com.sakethh.linkora.domain.ExportFileType
import com.sakethh.linkora.domain.HostOS
import com.sakethh.linkora.domain.Preference
import com.sakethh.linkora.domain.RefreshLinkType
import com.sakethh.linkora.domain.SyncType
import com.sakethh.linkora.platform.PlatformPreference
import com.sakethh.linkora.platform.defaultExportLocation
import com.sakethh.linkora.platform.defaultSnapshotLocation
import com.sakethh.linkora.platform.hostOS
import com.sakethh.linkora.ui.config.AppIconCode
import com.sakethh.linkora.ui.theme.Font
import com.sakethh.linkora.ui.config.Layout
import com.sakethh.linkora.ui.config.SortingType
import com.sakethh.linkora.ui.screens.settings.section.data.ExportLocationType
import com.sakethh.linkora.utils.Constants
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.datastore.preferences.core.booleanPreferencesKey as dsBooleanKey
import androidx.datastore.preferences.core.floatPreferencesKey as dsFloatKey
import androidx.datastore.preferences.core.intPreferencesKey as dsIntKey
import androidx.datastore.preferences.core.longPreferencesKey as dsLongKey
import androidx.datastore.preferences.core.stringPreferencesKey as dsStringKey

fun getFileNameWithTimestamp(
    exportFileType: ExportFileType,
    exportLocationType: ExportLocationType,
): String {
    val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS", Locale.US)
    val timestamp = simpleDateFormat.format(Date())
    return when (exportLocationType) {
        ExportLocationType.EXPORT -> "LinkoraExport"
        ExportLocationType.SNAPSHOT -> "LinkoraSnapshot"
        ExportLocationType.WEB_CAPTURE -> "LinkoraHoarding"
    } + "-$timestamp.${if (exportFileType == ExportFileType.HTML) "html" else "json"}"
}

fun getCertificateInfo(
    factory: CertificateFactory,
    inputStream: ByteArrayInputStream,
): String {
    val certificate = factory.generateCertificate(inputStream) as X509Certificate
    val rawSubject = certificate.subjectX500Principal.name
    val issuedTo =
        rawSubject.split(",").firstOrNull { it.trim().startsWith("CN=") }?.substringAfter("CN=")
            ?: rawSubject

    val rawIssuer = certificate.issuerX500Principal.name
    val issuedBy =
        rawIssuer.split(",").firstOrNull { it.trim().startsWith("CN=") }?.substringAfter("CN=")
            ?: rawIssuer

    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val expiresOn = dateFormat.format(certificate.notAfter)
    return "Issued To: $issuedTo\nIssued By: $issuedBy\nExpires On: $expiresOn"
}

suspend fun readAllPreferences(
    prefs: Preferences,
    externalAction: suspend (suspend (PlatformPreference) -> Unit) -> Unit,
): AppPreferences =
    AppPreferences(
        correlation =
            prefs[dsStringKey(AppPreferences.SERVER_CORRELATION.key)].let {
                if (it != null) {
                    Json.decodeFromString<Correlation>(
                        it,
                    )
                } else {
                    val randomCorrelation =
                        Correlation
                            .generateRandomCorrelation()
                    externalAction { platformPreference ->
                        platformPreference.writePreferenceToDisk(
                            preference = AppPreferences.SERVER_CORRELATION,
                            newValue = Json.encodeToString(randomCorrelation),
                        )
                    }
                    randomCorrelation
                }
            },
        useDarkTheme =
            prefs[dsBooleanKey(AppPreferences.DARK_THEME.key)] ?: (hostOS == HostOS.Desktop),
        useSystemTheme =
            prefs[dsBooleanKey(AppPreferences.FOLLOW_SYSTEM_THEME.key)]
                ?: (hostOS == HostOS.Android),
        useAmoledTheme = prefs[dsBooleanKey(AppPreferences.AMOLED_THEME_STATE.key)] ?: false,
        useDynamicTheming = prefs[dsBooleanKey(AppPreferences.DYNAMIC_THEMING.key)] ?: false,
        isAutoDetectTitleForLinksEnabled =
            prefs[dsBooleanKey(AppPreferences.AUTO_DETECT_TITLE_FOR_LINK.key)] ?: false,
        showAssociatedImageInLinkMenu =
            prefs[dsBooleanKey(AppPreferences.ASSOCIATED_IMAGES_IN_LINK_MENU_VISIBILITY.key)]
                ?: true,
        isHomeScreenEnabled =
            prefs[dsBooleanKey(AppPreferences.HOME_SCREEN_VISIBILITY.key)] ?: true,
        useRemoteStrings =
            prefs[dsBooleanKey(AppPreferences.USE_REMOTE_LANGUAGE_STRINGS.key)] ?: false,
        selectedSortingType =
            prefs[dsStringKey(AppPreferences.SORTING_PREFERENCE.key)]
                ?: SortingType.NEW_TO_OLD.name,
        primaryJsoupUserAgent =
            prefs[dsStringKey(AppPreferences.JSOUP_USER_AGENT.key)] ?: Constants.DEFAULT_USER_AGENT,
        localizationServerURL =
            prefs[dsStringKey(AppPreferences.LOCALIZATION_SERVER_URL.key)]
                ?: Constants.LOCALIZATION_SERVER_URL,
        preferredAppLanguageName =
            prefs[dsStringKey(AppPreferences.APP_LANGUAGE_NAME.key)] ?: "English",
        preferredAppLanguageCode = prefs[dsStringKey(AppPreferences.APP_LANGUAGE_CODE.key)] ?: "en",
        selectedLinkLayout =
            prefs[dsStringKey(AppPreferences.CURRENTLY_SELECTED_LINK_VIEW.key)]
                ?: Layout.REGULAR_LIST_VIEW.name,
        showTitleInLinkGridView =
            prefs[dsBooleanKey(AppPreferences.TITLE_VISIBILITY_FOR_NON_LIST_VIEWS.key)] ?: true,
        showHostInLinkListView =
            prefs[dsBooleanKey(AppPreferences.BASE_URL_VISIBILITY_FOR_NON_LIST_VIEWS.key)] ?: true,
        enableFadedEdgeForNonListViews =
            prefs[dsBooleanKey(AppPreferences.FADED_EDGE_VISIBILITY_FOR_NON_LIST_VIEWS.key)]
                ?: true,
        forceSaveWithoutFetchingAnyMetaData =
            prefs[dsBooleanKey(AppPreferences.FORCE_SAVE_WITHOUT_FETCHING_META_DATA.key)] ?: false,
        skipSavingExistingLink =
            prefs[dsBooleanKey(AppPreferences.SKIP_SAVING_EXISTING_LINK.key)] ?: true,
        useProxy = prefs[dsBooleanKey(AppPreferences.USE_PROXY.key)] ?: false,
        proxyUrl = prefs[dsStringKey(AppPreferences.PROXY_URL.key)] ?: Constants.PROXY_SERVER_URL,
        initialRouteId =
            prefs[dsIntKey(AppPreferences.INITIAL_ROUTE_ID.key)] ?: Constants.HOME_SCREEN_ROUTE_ID,
        serverBaseUrl = prefs[dsStringKey(AppPreferences.SERVER_URL.key)] ?: "",
        serverSecurityToken = prefs[dsStringKey(AppPreferences.SERVER_AUTH_TOKEN.key)] ?: "",
        serverSyncType =
            prefs[dsStringKey(AppPreferences.SERVER_SYNC_TYPE.key)]?.let {
                runCatching {
                    SyncType.valueOf(
                        it,
                    )
                }
                    .getOrNull()
            } ?: SyncType.TwoWay,
        useLinkoraTopDecoratorOnDesktop =
            prefs[dsBooleanKey(AppPreferences.DESKTOP_TOP_DECORATOR.key)] ?: true,
        refreshLinksWorkerTag =
            prefs[dsStringKey(AppPreferences.REFRESH_ALL_LINKS_WORKER_UUID.key)]
                ?: "52ae3f4a-d37f-4fdb-a6b6-4397b99ef1bd",
        showVideoTagOnUIIfApplicable =
            prefs[dsBooleanKey(AppPreferences.SHOW_VIDEO_TAG_IF_APPLICABLE.key)] ?: false,
        forceShuffleLinks = prefs[dsBooleanKey(AppPreferences.FORCE_SHUFFLE_LINKS.key)] ?: false,
        showNoteInLinkView =
            prefs[dsBooleanKey(AppPreferences.NOTE_VISIBILITY_IN_LIST_VIEWS.key)] ?: true,
        showDateInLinkView = prefs[dsBooleanKey(AppPreferences.SHOW_DATE_IN_LINK_VIEW.key)] ?: true,
        showTagsInLinkView = prefs[dsBooleanKey(AppPreferences.SHOW_TAGS_IN_LINK_VIEW.key)] ?: true,
        areSnapshotsEnabled = prefs[dsBooleanKey(AppPreferences.USE_SNAPSHOTS.key)] ?: false,
        snapshotExportFormatID =
            prefs[dsStringKey(AppPreferences.SNAPSHOTS_EXPORT_TYPE.key)]
                ?: Constants.SNAPSHOT_JSON_FORMAT_ID.toString(),
        skipCertCheckForSync =
            prefs[dsBooleanKey(AppPreferences.SKIP_CERT_CHECK_FOR_SYNC_SERVER.key)] ?: false,
        currentExportLocation =
            (prefs[dsStringKey(AppPreferences.EXPORT_LOCATION.key)] ?: defaultExportLocation())
                ?: LocalizedStrings.Default.ExportRequiresDirectory,
        currentBackupLocation =
            (prefs[dsStringKey(AppPreferences.BACKUP_LOCATION.key)] ?: defaultSnapshotLocation())
                ?: LocalizedStrings.Default.BackupsWorkOnlyWithDirectory,
        backupAutoDeleteThreshold =
            prefs[dsIntKey(AppPreferences.BACKUP_AUTO_DELETION_THRESHOLD.key)] ?: 25,
        backupAutoDeletionEnabled =
            prefs[dsBooleanKey(AppPreferences.BACKUP_AUTO_DELETION_ENABLED.key)] ?: false,
        selectedCollectionSourceId = prefs[dsIntKey(AppPreferences.COLLECTION_SOURCE_ID.key)] ?: 0,
        selectedAppIcon =
            prefs[dsStringKey(AppPreferences.SELECTED_APP_ICON.key)] ?: AppIconCode.new_logo.name,
        showTagsInAddNewLinkDialogBox =
            prefs[dsBooleanKey(AppPreferences.SHOW_TAGS_BY_DEFAULT_IN_ADD_LINK.key)] ?: false,
        showMenuOnGridLinkClick =
            prefs[dsBooleanKey(AppPreferences.SHOW_MENU_ON_GRID_LINK_CLICK.key)] ?: true,
        autoSaveOnShareIntent =
            prefs[dsBooleanKey(AppPreferences.AUTO_SAVE_ON_SHARE_INTENT.key)] ?: false,
        forceSaveIfRetrievalFails =
            prefs[dsBooleanKey(AppPreferences.FORCE_SAVE_LINKS.key)] ?: true,
        selectedFont =
            prefs[dsStringKey(AppPreferences.FONT_TYPE.key)]?.let { Font.valueOf(it) }
                ?: Font.POPPINS,
        selectedLinkRefreshType =
            prefs[dsStringKey(AppPreferences.REFRESH_LINK_TYPE.key)]?.let {
                RefreshLinkType.valueOf(
                    it,
                )
            } ?: RefreshLinkType.Both,
        maxConcurrentRefreshCount =
            prefs[dsIntKey(AppPreferences.MAX_CONCURRENT_REFRESH_COUNT.key)] ?: 15,
        showSyncServerSurveyNotice =
            prefs[dsBooleanKey(AppPreferences.SHOW_SYNC_SERVER_SURVEY_NOTICE.key)] ?: true,
        useWebCaptures = prefs[dsBooleanKey(AppPreferences.USE_WEB_CAPTURES.key)] ?: false,
        webCapturesLocation = prefs[dsStringKey(AppPreferences.WEB_CAPTURES_LOCATION.key)] ?: "",
        webCaptureSaveImages =
            prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_SAVE_IMAGES.key)] ?: true,
        webCaptureSaveFonts =
            prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_SAVE_FONTS.key)] ?: true,
        webCaptureSaveCss = prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_SAVE_CSS.key)] ?: true,
        webCaptureExecuteJs =
            prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_EXECUTE_JS.key)] ?: false,
        webCaptureSaveAudio =
            prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_SAVE_AUDIO.key)] ?: true,
        webCaptureSaveVideo =
            prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_SAVE_VIDEO.key)] ?: true,
        webCaptureSaveMetadata =
            prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_SAVE_METADATA.key)] ?: true,
        webCaptureWhitelistDomains =
            prefs[dsStringKey(AppPreferences.WEB_CAPTURE_WHITELIST_DOMAINS.key)] ?: "",
        webCaptureBlacklistDomains =
            prefs[dsStringKey(AppPreferences.WEB_CAPTURE_BLACKLIST_DOMAINS.key)] ?: "",
        webCaptureSaveAsVersions =
            prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_SAVE_AS_VERSIONS.key)] ?: false,
        webCaptureRetainAllVersions =
            prefs[dsBooleanKey(AppPreferences.WEB_CAPTURE_RETAIN_ALL_VERSIONS.key)] ?: false,
        webCaptureMaxVersions = prefs[dsIntKey(AppPreferences.WEB_CAPTURE_MAX_VERSIONS.key)] ?: 3,
        webCaptureMaxConcurrency =
            prefs[dsIntKey(AppPreferences.WEB_CAPTURE_MAX_CONCURRENCY.key)] ?: 15,
        captureWhenRefreshAllLink =
            prefs[dsBooleanKey(AppPreferences.CAPTURE_WHEN_REFRESH_ALL_LINK.key)] ?: false,
        alwaysShowOpenWebCaptureFolderInMenu =
            prefs[dsBooleanKey(AppPreferences.ALWAYS_SHOW_OPEN_WEB_CAPTURE_FOLDER_IN_MENU.key)]
                ?: true,
        suggestLastSavedFolderWhenSavingLink =
            prefs[dsBooleanKey(AppPreferences.SUGGEST_LAST_SAVED_FOLDER_WHEN_SAVING_LINK.key)]
                ?: false,
        fontScale = prefs[dsFloatKey(AppPreferences.FONT_SCALE.key)] ?: 1f,
    )

suspend fun <T> writePreferenceToDisk(
    dataStore: DataStore<Preferences>,
    preference: Preference<T>,
    newValue: T,
) {
    dataStore.edit { preferences ->
        when (preference) {
            is Preference.BooleanKey -> {
                preferences[booleanPreferencesKey(preference.key)] = newValue as Boolean
            }

            is Preference.LongKey -> {
                preferences[longPreferencesKey(preference.key)] = newValue as Long
            }

            is Preference.StringKey -> {
                preferences[dsStringKey(preference.key)] = newValue as String
            }

            is Preference.IntKey -> {
                preferences[intPreferencesKey(preference.key)] = newValue as Int
            }

            is Preference.FloatKey -> {
                preferences[dsFloatKey(preference.key)] = newValue as Float
            }
        }
    }
}

suspend fun <T> readPreferenceFromDisk(
    dataStore: DataStore<Preferences>,
    preference: Preference<T>,
): T? {
    val preferences = dataStore.data.first()

    return when (preference) {
        is Preference.BooleanKey -> preferences[dsBooleanKey(preference.key)]
        is Preference.LongKey -> preferences[dsLongKey(preference.key)]
        is Preference.StringKey -> preferences[dsStringKey(preference.key)]
        is Preference.IntKey -> preferences[dsIntKey(preference.key)]
        is Preference.FloatKey -> preferences[dsFloatKey(preference.key)]
    }
            as T?
}
