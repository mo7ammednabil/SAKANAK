# SAKANAK — Design System Tokens & Usage

## 1. Color Tokens
| Token | HEX | Usage |
| :--- | :--- | :--- |
| `Primary` | `#173B57` | Primary CTAs, active nav items, selected chips, brand logo |
| `PrimaryDark` | `#102B40` | Pressed state for primary buttons `[Estimate]` |
| `PrimaryLight` | `#EAF0F4` | Icon containers, selected role cards, info banners |
| `Secondary` | `#2D8C83` | Mode-switch highlights, verified accents |
| `SecondaryLight` | `#E8F4F2` | Verified/Available badge backgrounds |
| `BackgroundMain` | `#F7F8FA` | Root scaffold background |
| `Surface` | `#FFFFFF` | Cards, inputs, top/bottom bars, sheets |
| `SurfaceSecondary` | `#F0F2F5` | Search bar fill, disabled bed rows, unselected chips |
| `TextPrimary` | `#18232D` | Headings, card titles, primary body, prices |
| `TextSecondary` | `#697784` | Locations, metadata, inactive nav labels |
| `TextMuted` | `#98A2AC` | Placeholders, timestamps, disabled text |
| `Border` | `#E5E9ED` | Card & input outlines (`1dp`) |
| `Divider` | `#EDF0F2` | List item dividers (`1dp`) |
| `Success` / `SuccessLight` | `#24865B` / `#E8F5EE` | Available, Approved, Verified states |
| `Warning` / `WarningLight` | `#D99532` / `#FDF3E3` | Pending, Under Review, Action states |
| `Error` / `ErrorLight` | `#D94C4C` / `#FDECEC` | Rejected, Reject action, Log Out, form errors |
| `Info` / `InfoLight` | `#397BB5` / `#EBF3FA` | Informational banners, unread indicators |

## 2. Typography Scale
- **English:** `Inter` | **Arabic:** `IBM Plex Sans Arabic`
- `ScreenTitle` (`headlineMedium`): 24sp SemiBold
- `ImportantPrice` (`importantPriceStyle`): 22sp Bold
- `SectionTitle` (`titleLarge`): 18sp SemiBold
- `CardTitle` (`titleMedium`): 16sp Medium
- `Body` (`bodyMedium`): 14sp Regular
- `ButtonText` (`labelLarge`): 14sp Medium
- `SecondaryText` (`bodySmall`): 12sp Regular
- `CaptionBadge` (`labelSmall`): 11sp Medium `[Estimate]`

## 3. Shapes & Spacing
- **Shapes:** Badges `8dp`, Buttons/Inputs/SearchBar `12dp`, Cards `16dp`, Dialogs/BottomSheets `20dp`, Chips/Avatars `CircleShape`.
- **Spacing (8dp grid):** `4dp`, `8dp`, `12dp`, `16dp`, `24dp`, `32dp`, `40dp`. Screen horizontal padding: `20dp`.
- **Dimensions:** Button height `52dp`, Input height `54dp`, Min touch target `48dp`, Card elevation `0dp` with `1dp` border.

## 4. RTL & Localization
Pass `isArabic = true` to `SakanakTheme(isArabic = true)` to automatically switch `LocalLayoutDirection` to `LayoutDirection.Rtl` and swap `InterFontFamily` for `ArabicFontFamily`.
