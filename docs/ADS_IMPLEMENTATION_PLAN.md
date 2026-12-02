# SpaceTidy Ads Implementation Plan

**Maqsad:** Ads ko SpaceTidy: Phone Cleaner mein phased, measurable aur user-safe tareeqe se introduce karna. Yeh document implementation sequence, major screen decisions, release gates, acceptance criteria, aur live task progress record karta hai.

## Progress summary

**Updated:** 2026-12-01  
**Tracked checklist:** **62 total — 41 done, 3 ongoing, 18 pending.** Counts include Phase 0–7 implementation actions, the 11 release acceptance checks, and the added ads-policy, source-guard, rewarded-callback, published privacy-link, and launcher-icon tasks. A phase can be in progress while its remaining tasks are pending.

| Phase | Total | Done | Ongoing | Pending |
| --- | ---: | ---: | ---: | ---: |
| 0. Product decisions | 5 | 4 | 0 | 1 |
| 1. Policy, privacy, AdMob setup | 9 | 6 | 1 | 2 |
| 2. Flavor-safe architecture | 5 | 5 | 0 | 0 |
| 3. Shared ad components | 5 | 5 | 0 | 0 |
| 4. Intro-to-Dashboard slice | 5 | 3 | 2 | 0 |
| 5. Remaining screens | 9 | 9 | 0 | 0 |
| 6. Rewarded pilot | 5 | 5 | 0 | 0 |
| 7. QA, rollout, monitoring | 8 | 4 | 0 | 4 |
| Release acceptance checklist | 11 | 0 | 0 | 11 |

**Current stage:** Phase 5 source screen audit and regression coverage are complete: six passing JVM tests lock the approved call sites and FOSS/Pro/consent/frequency policy. The SpaceTidy GitHub Pages privacy policy is live and all in-app privacy entry points now use it. Detailed placement wording is prepared in the website repo but is not yet published. Phase 7 has three rewarded-callback unit tests, and GPlay debug is configured with Google demo ad IDs and assembled/installed on an API 35 test AVD. The app process stayed alive, but the emulator's System UI became unresponsive before visual checks; consent, ad rendering, no-fill and broader device checks remain pending. The SDK `adb` is available, but this session could not start AVD `srx35`: the emulator reported insufficient host disk space (about 1.5 GB free). The connected physical phone was left untouched, so the latest APK could not be visually checked on-device. The supplied launcher artwork is now fitted to Android's adaptive safe area, legacy launcher assets are aligned, and Android themed monochrome uses a cleaning glyph. Native ads are connected to Dashboard, and anchored banners are connected to Reports and Space History. Supplied production AdMob IDs are configured for GPlay release; debug and beta use Google's demo IDs. Phase 6 is implemented and compiles in GPlay/FOSS: the explicit Squeezer rewarded action compresses one selected item only after the earned callback, with one rewarded impression per process. FOSS isolation build/dependency checks are complete. UMP Console settings, Crowdin translation, and Play Console Data Safety remain pending.

**Build status:** AGP is aligned to 9.2.0 in root and buildSrc for Android Studio compatibility. After the launcher asset changes, `:app:assembleFossDebug` and `:app:assembleGplayDebug` both pass. Under 9.2.0, `:app:compileFossDebugKotlin`, all 9 ads policy/callback unit tests, and the FOSS runtime dependency scan also pass. The obsolete `applicationVariants`/`libraryVariants`/`testVariants`/`unitTestVariants` warnings no longer appear, and `android.newDsl=false` is removed. Remaining notices: screenshot-test opt-in is experimental; Gradle reports a project-dependency-notation deprecation during AGP variant dependency setup; GPlay Kotlin still emits deprecation/nullability warnings including the current anchored-banner sizing API. GPlay debug uses Google's demo banner/native/rewarded IDs. `fossDebugRuntimeClasspath` contains no Google Mobile Ads, UMP, or Advertising ID artifacts. A release package is not built or verified.

## 1. Repo ki maujooda surat-e-haal

- App mein FOSS aur GPlay flavors hain. GPlay flavor mein Google Play Billing/Pro ka code pehle se maujood hai.
- Google Mobile Ads SDK and UMP dependencies are GPlay-only. UMP runs at the first eligible Dashboard slot or after an explicit tap on the Squeezer rewarded offer; FOSS runtime stays free of these dependencies.
- Current placements are one Dashboard native, one Reports banner, one Space History banner, and one opt-in rewarded offer for exactly one selected Squeezer item after an earned callback. Each placement allows at most one impression per app process. Interstitial, app-open and rewarded-interstitial formats remain disabled.
- README and `PRIVACY_POLICY.md` now disclose limited GPlay free ads and SDK data handling. Play Console Data Safety and store listing verification remain pending.
- Working model: **GPlay free/non-Pro users may see limited ads; FOSS and Pro remain ad-free.** Ads do not gate scan, cleaning, deletion, backup, or core navigation.

## 2. Ad formats ka faisla

| Format | Faisla | SD Maid SE mein proposed use |
| --- | --- | --- |
| Anchored adaptive banner | Limited use | Dashboard ke ilawa sirf static/read-only Space History aur Reports landing screen. Ek screen par ek slot; action buttons se alag. |
| Native ad | Pehla pilot | Dashboard par ek clearly `Ad` label wala card, tool/status cards se visually alag. Banner ke saath ek hi screen par nahin. |
| Rewarded ad | Approved pilot | Squeezer compression confirmation mein user-tapped offer; successful earned callback compresses exactly one selected image/video. At most one rewarded impression per app process. |
| Interstitial | Pehle release mein nahin | Utility task flows mein safe natural break kam hain. Launch, scan, result kholne, delete, back/exit ya next screen par interstitial na dikhaya jaye. Baad mein sirf user research aur policy review ke baad dobara assess karein. |
| App Open | Nahin | App launch par user ko aam tor par seedha dashboard ya pending task chahiye. Cold start/splash ko ad se block na karein. |
| Rewarded Interstitial | Nahin | Is app ke workflow mein auto-transition ad fit nahin. Rewarded offer sirf explicit opt-in button se ho. |
| Offerwall / expandable / overlay | Nahin | Cleaner, file list aur system controls ke saath confusion aur accidental taps ka risk hai. |

Har screen ko review kiya jayega, magar har screen par ad dikhana target nahin. Screen matrix mein `No ad` ek jaan-boojh kar tay kiya gaya placement hai.

## 3. Screen-by-screen placement: intro se app ke end tak

| Tarteeb | Screen / flow | Ad decision |
| ---: | --- | --- |
| 1 | Android splash, app launch/loading | **No ad.** App-open format bhi disabled. |
| 2 | `OnboardingWelcome` intro | **No ad.** Pehli mulaqat mein onboarding par ad ya ad click ki shart na ho. |
| 3 | `VersusSetup` / SD Maid vs SD Maid SE | **No ad.** |
| 4 | `OnboardingPrivacy` | **No ad.** Ads aur SDK data-use ka mukhtasar disclosure + updated privacy policy ka link dikhaya ja sakta hai. Consent form alag UMP flow se aaye. |
| 5 | `OnboardingSetup` aur `Setup` ke permission steps: storage/SAF, installed-app list, usage access, accessibility, root, ADB/Porter/Shizuku, notifications | **No ad.** Permission button, OS Settings link ya ADB instructions ke qareeb ad na ho. Ads ki consent na dene par setup/core app block na ho. |
| 6 | Pehli martaba Dashboard kholna | Pehle consent status refresh/form; `canRequestAds()` false ho to ad request nahin. Consent UI ko intro/permission task ke beech mein na dikhayein. |
| 7 | `Dashboard` / tool overview | **Native ad card pilot:** dashboard summary ke baad, tools/actions se alag, `Ad` label ke saath. Is screen par banner saath na dikhayein. |
| 8 | Dashboard cards configuration | **No ad.** |
| 9 | Full scan, individual tool scan, task progress, active foreground notification | **No ad.** Scan start hone se result tak ad flow interrupt na kare. |
| 10 | Scan summary / results handoff | **No ad.** Result button se pehle interstitial nahin. |
| 11 | AppCleaner: list, app junk details, file/category details, settings | **No ad.** File rows, selection, exclusion, clear-cache aur delete controls ke paas ad slot na ho. |
| 12 | CorpseFinder: list, corpse details, settings | **No ad.** Orphan data review/deletion sensitive flow hai. |
| 13 | SystemCleaner: results list, filter details, custom-filter list/editor, settings | **No ad.** Filter controls aur delete selection ke paas ad nahin. |
| 14 | Deduplicator: duplicate list, cluster/details, image preview, Arbiter config, settings | **No ad.** Duplicate keeper selection aur delete confirmation ke paas ad nahin. |
| 15 | StorageAnalyzer: device storage, storage content, apps, app details, content, settings | **No ad.** Storage/path/app data ke beech native ad ko data row samajhne ka risk hai. |
| 16 | AppControl: app list, app action/confirmation, settings | **No ad.** Disable, force-stop, archive, restore aur uninstall actions ke paas ad na ho. |
| 17 | Scheduler: manager, schedule create/edit, settings | **No ad.** Save/enable controls aur schedule form ke andar nahin. |
| 18 | Squeezer: setup, compression list/selection, compression progress/result, settings | **No ad** during selection, compression ya result. Phase 6 mein optional rewarded one-time trial alag CTA se assess ho sakta hai. |
| 19 | Swiper: sessions, status, live swipe, settings | **No ad.** Gesture/swipe area mein ad bilkul nahin; accidental tap/delete risk. |
| 20 | Stats: Reports landing, Space History | **Anchored adaptive banner** sirf tab jab content ke baad fixed, non-overlapping area ho. `AffectedFiles` / `AffectedPkgs` screens par ad nahin. |
| 21 | Exclusions: exclusion list aur path/package/segment editors | **No ad.** |
| 22 | Data Areas, General Settings, Setup settings, tool settings, Dashboard card settings | **No ad.** Configuration controls ke paas ad clutter na ho. |
| 23 | Upgrade/Pro purchase, purchase restore/manage screen | **No ad.** Billing offer ko ad ke saath mix na karein. Active/unknown Pro entitlement par ad request roki rahe jab tak entitlement clear na ho. |
| 24 | Backup/Restore, Support, Contact form, Debug Log Sessions/recorder/viewer, Acknowledgements | **No ad.** Backup aur debug logs sensitive ho sakte hain; support/attribution screens ko ad-free rakhein. |
| 25 | Dialogs, destructive confirmations, file picker/SAF, Android system settings, notifications, widgets, shortcuts | **No ad.** In-app ad slot ya overlay se Android system UI/controls ko cover na karein. |

## 4. Phase-wise implementation order

### Phase 0 — Product aur monetization decisions

**Kaam**

1. [x] ~~GPlay-only ads, FOSS ad-free aur Pro ad-free ko working implementation default ke taur par record kiya.~~
2. [x] ~~Rewarded Squeezer trial ko optional future pilot rakha; pehli release mein reward entitlement ship nahin hota.~~
3. [x] ~~Per-screen inventory, one-slot-per-screen rule, account eligibility aur interstitial/App Open off define kiye.~~
4. [x] ~~Consent/network/no-fill/unknown-Pro fallback define kiya: ad nahin, app functionality jari.~~
5. [ ] Store par ads launch karne se pehle product/privacy wording ka final release sign-off.

**Exit gate:** Implementation ke liye working model tay. Store release se pehle README/privacy wording ka final sign-off abhi pending hai.

### Phase 1 — Policy, privacy aur AdMob setup

1. [x] ~~Repo audit: FOSS/GPlay/Pro arrangement, current “no ads” statement aur privacy-policy scope identify ki.~~
2. [x] ~~Google Play ads policy, UMP consent flow aur Google Mobile Ads SDK disclosure documentation review ki.~~
3. [x] ~~Privacy requirement documented: installed-app inventory, file paths, scan results, cleaning history aur debug logs ko ad targeting/request data ke taur par na bhejna.~~
4. [x] ~~Data Safety/privacy update ka scope identify kiya; exact wording SDK version aur final configuration ke baad tay hogi.~~
5. [x] ~~AdMob app ID and production ad unit IDs receive karke GPlay release Gradle properties mein configure kiye.~~
6. [ ] Google UMP consent messages, privacy options requirement aur ad personalization settings configure karein. **Pending:** AdMob Console configuration.
7. [~] Privacy policy, Play Console Data safety answers aur store listing disclosure ko SDK ke actual data behavior ke mutabiq update karein. **In progress:** `PRIVACY_POLICY.md`, README aur English Play listing metadata updated hain; app ke privacy links SpaceTidy GitHub Pages URL par hain. Detailed ad placements ka website source update local repo mein staged hai, magar live publish nahi hua. Play Console Data safety/live listing verification aur updated policy page publish/verify karna baqi hai.
8. [ ] FOSS channel, GPlay billing, audience/content rating aur ad inventory controls AdMob/Play Console mein verify karein. **Pending:** Console access.
9. [x] ~~SpaceTidy-specific GitHub Pages privacy policy is live, uses the correct package/developer/contact and includes ads/data disclosures; the app entry points and README now link to it. Detailed placement wording is prepared in the website repo and awaits publishing.~~

**Data disclosure note:** Google Mobile Ads SDK ke official Android disclosure ke mutabiq SDK apne aap IP address, app/user interactions, diagnostics aur device/account identifiers collect/share kar sakta hai. Exact disclosure selected SDK version aur configuration ke saath dobara verify hoga; app ke apne scan/file data ko alag boundary mein rakha jayega. [SDK data disclosure](https://developers.google.com/admob/android/privacy/play-data-disclosure)

**Exit gate:** In progress. Supplied AdMob IDs are configured. UMP Console consent settings, Play Console Data Safety/store listing, and FOSS/channel controls remain to verify. Live ads release se pehle yeh production items complete hone chahiye.

### Phase 2 — Flavor-safe architecture

- [x] ~~Ads boundary ke liye dedicated module/interface banayein (misal: `app-common-ads`) aur GPlay implementation ko flavor-specific rakhein. SDK-free module interface aur FOSS/GPlay source-set consent bindings add ki.~~
- [x] ~~`AdsEligibility` centrally decide kare: build flavor, consent, privacy request status, Pro entitlement, screen allowlist aur frequency cap. Repository settled `UpgradeRepo` Pro state, UMP `canRequestAds`, approved placements, aur per-placement impression cap ko check karti hai; Dashboard slot consent refresh ko pehle ad request se pehle invoke karta hai.~~
- [x] ~~FOSS mein no-op implementation use karein aur dependency graph se Google Mobile Ads/UMP/Advertising ID dependencies bahar rakhein. FOSS consent provider hamesha false deta hai; `fossDebugRuntimeClasspath` mein ads SDK, UMP, ya Ads Identifier dependency nahin mili.~~
- [x] ~~Production ad IDs Gradle flavor/configuration se dein; source code mein real IDs/secrets hardcode na karein. Debug/CI builds sirf Google test ads use karein. Debug/beta Google demo IDs use karte hain; GPlay release IDs user-supplied Gradle properties se aati hain aur required properties baghair GPlay package task fail hota hai.~~
- [x] ~~Ad SDK initialize ek martaba ho; requests UMP status update aur `canRequestAds()` ke baad hi hon. Duplicate consent callbacks se repeated refresh/SDK initialization na ho. GPlay consent refresh per process guarded hai; ad loader request se pehle eligibility reserve karta hai aur singleton SDK initializer SDK ko ek martaba initialize karta hai.~~

**Exit gate:** FOSS aur GPlay dono variants compile hon; FOSS graph mein ads SDK na ho; Pro entitlement ads ko rokta ho.

### Phase 3 — Shared ad components aur lifecycle

- [x] ~~Compose interop ke liye reusable native-ad aur anchored adaptive-banner slots banayein; SDK-free `AdsUi` boundary se screen modules ko jorein.~~
- [x] ~~Loading/no-fill/offline state mein reserved khaali area na chhorein; slot collapse/hide ho aur layout jump limited rahe. Native/banner views sirf loaded state mein render hote hain.~~
- [x] ~~Native ads par clear `Ad` label, standard visual boundary aur SDK attribution/call-to-action assets rakhein. Ad ko tool row ya system dialog jaisa na banayein.~~
- [x] ~~Rotation, navigation, background/foreground, process recreation aur screen disposal par ad view lifecycle/memory cleanup handle karein. Banner pause/resume/destroy aur native ad destroy disposal par hota hai.~~
- [x] ~~Safe source/layout spacing verified: Dashboard native ad spans the grid after tool cards with 16dp vertical spacing; Reports banner follows report rows with 16dp padding; Space History banner is in a 16dp-spaced scroll column after stats and before Upgrade. Scan/delete controls and bottom dock remain separate. Real-device visual smoke test stays in Phase 7.~~

**Exit gate:** Slot source/layout and lifecycle handling are implemented; real-device visual and UI/no-fill checks are tracked in Phase 7 QA.

### Phase 4 — Intro se Dashboard tak pehla end-to-end slice

- [x] ~~Splash aur tamam onboarding screens ko ad-free rakha/verify kiya; ad slot filhal sirf Dashboard par hai.~~
- [~] `OnboardingPrivacy` aur in-app Privacy Options path mein ad-data explanation add/update karein; UI text module ke `strings.xml` mein rahe. **In progress:** GPlay onboarding disclosure aur Settings Privacy Options entry point add hain; Crowdin translations ko nayi copy ke saath sync karna baqi hai.
- [x] ~~UMP consent info update and required form run before the first requested ad; the Dashboard slot or an explicit Squeezer rewarded-action tap can trigger the flow. Ads load only after `canRequestAds()` becomes true.~~
- [x] ~~Dashboard native card ko GPlay free/non-Pro state mein add karein; Pro, FOSS, no-consent aur no-fill states mein absent ho.~~
- [~] Current README/Privacy Policy wording aur Play Data safety declaration ko update karein. **In progress:** README, privacy policy and English store listing copy updated; live SpaceTidy GitHub Pages policy linked; Play Data safety declaration ko Play Console mein match karna baqi hai.

**Exit gate:** Fresh install → onboarding → consent → dashboard ka flow ad ke baghair bhi complete ho; consent decline/revoke karne se scan/cleaning lock na ho.

### Phase 5 — Baqi screens ko documented order mein cover karna

Neeche diye screen matrix ko ek ek module PR/commit mein apply karein; har screen par ad allowlist check central policy se ho. “No ad” screens par SDK request bhi na bheji jaye.

- [x] ~~Dashboard ke baad read-only `Reports` aur `Space History` par anchored banner slots add kiye.~~
- [x] ~~AppCleaner and CorpseFinder list/detail/settings contain no ad-call API; source guard locks these modules out of the approved call-site list.~~
- [x] ~~SystemCleaner and Deduplicator filter/selection/preview/confirmation contain no ad-call API; source guard locks these modules out of the approved call-site list.~~
- [x] ~~Analyzer and AppControl storage/app/action screens contain no ad-call API; source guard locks these modules out of the approved call-site list.~~
- [x] ~~Scheduler and Swiper contain no ad-call API. Squeezer has no banner/native slot; its sole rewarded action is explicit, single-item, and callback-gated. The source guard locks its call site to the compression confirmation screen.~~
- [x] ~~Stats subpages, Exclusions, Data Areas, General/Tool Settings, Backup/Restore, Support, Debug Logs aur Upgrade routes par final source allowlist audit ki; banner/native slots sirf Dashboard, Reports aur Space History par hain, with Squeezer's separate explicit rewarded action.~~
- [x] ~~Dialogs, file pickers, OS permission pages, widgets, shortcuts aur notifications mein ad request/view source search se nahin mili.~~
- [x] ~~Central ad-policy JVM coverage added: approved placement allowlist, FOSS/Pro/unsettled gates, pre-consent prompt gating, and per-placement request/impression caps; all 6 tests pass.~~
- [x] ~~Production-source regression test locks `AdSlot` and `RewardedAdAction` call sites to the SDK boundary plus Dashboard, Reports, Space History, and Squeezer.~~

**Exit gate:** Every destination has a documented source-level ad decision and call-site guard. Device visual screenshots, destructive-action checks, and permission-return smoke tests remain in Phase 7 QA.

### Phase 6 — Rewarded pilot

- [x] ~~User-approved separate Squeezer rewarded action evaluated and added to the single-item compression confirmation.~~
- [x] ~~Reward contract defined: one selected image/video per earned ad, at most one rewarded impression per app process; the reward starts immediately, so no pending reward expiry or restore ledger is needed.~~
- [x] ~~State the exact one-item reward and allow cancellation before the ad; grant only from the SDK earned callback. GPlay Kotlin compilation passes.~~
- [x] ~~Keep state unchanged when consent denies requests, the ad has no fill, showing fails, or the user closes the ad. GPlay Kotlin compilation passes.~~
- [x] ~~Keep the offer distinct from Pro: one media item per earned ad; FOSS and Pro users never receive the rewarded CTA. Central eligibility and the no-op FOSS boundary compile in GPlay and FOSS.~~

**Exit gate:** Source behavior is defined. Phase 7 unit coverage now verifies callback idempotency; SDK no-fill/cancel and device-flow checks remain before release.

### Phase 7 — QA, gradual rollout aur monitoring

- [x] ~~GPlay debug `BuildConfig` banner/native/rewarded units Google demo IDs par hain; debug APK API 35 test AVD par install hua. Production ad units test ya click nahin kiye.~~
- [ ] GPlay debug/beta/release mein consent geographies, NPA/personalized state, privacy options, Pro purchase/restore, no-fill, offline aur app background cases test karein.
- [x] ~~FOSS debug assemble, runtime dependency report, merged manifest, and source audit confirm no Google Mobile Ads/UMP SDK, Ads ID permission, or ad request implementation.~~
- [x] ~~Rewarded SDK callbacks use an atomic gate; JVM tests confirm repeated impression/reward callbacks count one impression, grant one reward, and never grant before an earned callback.~~
- [x] ~~Fit the supplied full launcher artwork inside Android's 66dp adaptive-icon safe area at every density, align legacy square/round assets, and replace the unrelated Android-robot monochrome glyph with a cleaning mark.~~
- [ ] Existing API 28/36 emulator matrix ke ilawa Android 13/14/15/16 aur representative OEM devices par manual smoke test karein, khas tor par SAF, Android/data, accessibility, scheduler aur return-from-Settings flows. **Pending:** AVD `srx35` will not start with only about 1.5 GB host disk free; the connected physical phone was not modified.
- [ ] One placement se staged rollout karein. Ad revenue ke saath crash/ANR, scan-to-result completion, deletion completion, Pro conversion aur uninstall/retention signals dekhein. Guardrail regress ho to feature flag se slot band karein.
- [ ] Release notes aur privacy disclosures ko release package ke saath verify karein.

**Final release gate:** GPlay Play policy + privacy review pass; FOSS ad-free; Pro ad-free; ad slots allowlist ke mutabiq; app ki core safai/restore/support functionality ads ya network par depend na kare.

## 5. QA acceptance checklist

- [ ] Splash, onboarding, setup/permission aur system screens par ad request/view nahin.
- [ ] FOSS build mein ads SDK/dependency/manifest entry/ad request nahin.
- [ ] Pro user ko ad load/request nahin hota; entitlement unknown ho to ads hold rehte hain.
- [ ] UMP update har launch par hota hai; `canRequestAds()` false par ad request nahin.
- [ ] Privacy Options entry user ko settings se dobara milti hai jab UMP require kare.
- [ ] Scan, deletion, uninstall, backup/restore, live swipe aur permission flows interrupt nahin hote.
- [ ] Har ad clearly labelled; fake close button, misleading placement, overlay, accidental-click zone nahin.
- [ ] No-fill/offline/SDK failure app crash, blank space ya blocked action nahin banata.
- [ ] Rewarded user action aur earned callback ke baad hi grant hota hai; ad ko skip karna mumkin hai.
- [ ] Data safety/privacy disclosures actual integrated SDK behavior se match karte hain.
- [ ] Google test ads only in debug/CI; release builds production IDs use karte hain.

## 6. Official references

- [Google Play Ads policy](https://support.google.com/googleplay/android-developer/answer/9857753)
- [Google Play disruptive ads / Developer Program policy](https://support.google.com/googleplay/android-developer/answer/18265346)
- [Google Mobile Ads Android formats and setup](https://developers.google.com/admob/android/quick-start)
- [Google Mobile Ads SDK Android data disclosure](https://developers.google.com/admob/android/privacy/play-data-disclosure)
- [AdMob Android banner ads](https://developers.google.com/admob/android/banner)
- [AdMob Android interstitial ads](https://developers.google.com/admob/android/interstitial)
- [AdMob Android UMP privacy and consent](https://developers.google.com/admob/android/privacy)
- [Google Play SDK requirements and disclosure responsibility](https://support.google.com/googleplay/android-developer/answer/13323374)
- [Google Play Data safety disclosure](https://support.google.com/googleplay/android-developer/answer/10787469)

## 7. Repo files jin par actual implementation ke waqt kaam aayega

- `README.md` — GPlay free-ad and FOSS/Pro ad-free disclosure.
- `PRIVACY_POLICY.md` — installed-app data local processing, MOTD/update-check disclosures.
- `app/build.gradle.kts` — GPlay/FOSS flavors aur flavor-specific dependencies.
- `app-common-ads/src/main/java/com/kmtech/spacetidy/common/ads/AdsUi.kt` and `AdsEligibilityPolicy.kt` — SDK-free UI boundary and central eligibility.
- `app/src/gplay/java/com/kmtech/spacetidy/common/ads/GoogleAdsUi.kt` — GPlay native/banner/rewarded SDK loading.
- `app-tool-squeezer/src/main/java/com/kmtech/spacetidy/squeezer/ui/list/SqueezerListScreen.kt` — explicit one-item rewarded offer.
- `app/src/main/AndroidManifest.xml` — app manifest / permissions.
- `app/src/main/java/com/kmtech/spacetidy/main/ui/navigation/AppRoutes.kt` — onboarding, settings, support routes.
- `app-common-ui/src/main/java/com/kmtech/spacetidy/common/navigation/routes/CommonRoutes.kt` — dashboard, upgrade, analyzer/app-control routes.
- `app-tool-*/src/main/java/com/kmtech/spacetidy/**/ui/*Routes.kt` — feature destinations covered by screen matrix.
- `.github/workflows/code-checks.yml` aur `.github/workflows/emulator.yml` — existing build, test aur emulator CI.
