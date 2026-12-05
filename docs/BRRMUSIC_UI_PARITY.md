# brrMusic UI behavior contract — Android companion

Source: Batmancpu/brrMusic main at 20be225bed5f188312915fe7a1449d3312e8b338, GUIDELINES.md and CLAUDE.md. The owner requests A–Z UI parity in behavior, not music-specific features. All effects belong to the Android app, never the watch. Do not blindly copy GPL-3.0 integration or upgrade Compose/Kotlin merely for parity; verify licensing and API compatibility before adopting source. Use original compatible implementation where necessary.

| Reference component / rule | brrWatch mapping | Status at v0.4.6 |
|---|---|---|
| LiquidGlass, lightweightLiquidGlass, liquidGlassRim | shared glass material, optical nav, fallback | partial: optical nav only, gradient cards |
| FrostedTopBar, floating title, back pill, scroll title fade | every pushed screen | pending |
| FloatingTabBar, GlassSelectionPill, RubberStretch | Watch/Health/Customize/Settings | partial spring selection; drag and precise jelly parity pending |
| GlassJelly | interactive controls | partial press/release |
| IosSwitch, IosSlider, LiquidGlassThumb | appearance and phone-local crop controls | pending full thumb behavior |
| IosMenu / action menus / dialogs | applicable phone-only menus | pending where applicable |
| SettingsGroup, SettingsRow, SettingsSubRow, RowDivider, ChoiceGroup | grouped settings and nested pages | partial |
| SettingsPageTitle, SearchField | compact settings headers and search | partial |
| GlassSegmentedControl, PillSegmentedControl, LiquidThemeSelector | appearance and any existing local modes | pending |
| SfIcons, thumbnailBorder | original vector iconography, wallpaper previews | partial |
| BottomFadeScrim, TopFadeBlur | scroll edges | pending |
| Shared BAR_GUTTER/PAGE_GUTTER, theme typography, squircle shapes | shared design tokens | partial |
| reduceDynamicBlur, reduceAnimation, liquidGlass, frostedGlass, highPerformanceMode, lowRam | local preference and adaptive fallback | partial (live blur and reduced motion implemented) |
| strings.xml (English and Indonesian), searchable preferences, saved state | resources and preference registry | partial; migration pending |
| performance: state read in draw/layer, no per-frame allocations, lightweight fallback | frame timing and lower-spec testing | partial; hardware validation pending |

Acceptance: source-driven screen/interaction inventory, accessible touch targets, dark/light/large text, scroll state, no device side effects from appearance or navigation, no new permissions, no phantom health data. Music player, library, media streaming and unrelated brrMusic features are out of scope. Exact matching requires actual Android screenshots and device-side visual validation; no claim of completed parity before that.

## Source inventory and status update
Reference generic presentation families inventoried from brrMusic main: ContinuousCornerShape/SquirclePillShape; FrostedTopBar/PageChromeTint/TopFadeBlur/BottomFadeScrim; FloatingBottomBar/GlassNavBar/FloatingTabBar/GlassSelectionPill/RubberStretch; LiquidGlass/LiquidGlassThumb/BlurredBackdrop/OptimizedHaze; IosSwitch/IosSlider/GlassSegmentedControl/PillSegmentedControl/LiquidThemeSelector; GlassSearchBar/SearchField/SearchBottomField; IosMenu/IosMenuTouch/HeldContextMenu/MenuAnchor/LongPressOrigin/ContextClick; GlassJelly/DampedDragAnimation/JellyPopIn/InstantPress/TouchGlow/GlobeTouch/MacOSWindowMorph; theme, StatusBarIcons, Haptics, Common, Skeletons and CoverPlaceholder. Apply those with a counterpart in brrWatch; music-specific playback/library/casting/account/AI/remote-artwork behaviors do not create watch features. This batch implements a lightweight fixed glass header with partial scroll fade and separate subpage state, icon settings rows, search icon, segmented theme selector, glass-styled Material switches and crop readouts. Full native drag/stretched thumbs, menus, fade edges, resource migration, haptics and exact source parity remain pending, not claimed complete.
