# Material Design 3 — Android

KrishiFarms Mobile uses **Material 3** with Canopia-inspired brand colors and **Helvetica-style** typography.

## Theme

| File | Role |
|------|------|
| `core/ui/theme/Theme.kt` | `KrishiFarmsTheme` — M3 `MaterialTheme`, light/dark schemes, optional dynamic color |
| `core/ui/theme/Color.kt` | Canopia green palette tokens |
| `core/ui/theme/Type.kt` | Helvetica stack + M3 type scale |
| `core/ui/theme/Shape.kt` | `KrishiFarmsShapes` — 4–28dp corner radii |

### KrishiFarmsTheme

```kotlin
KrishiFarmsTheme(
    darkTheme = isSystemInDarkTheme(),
    dynamicColor = false,  // true on API 31+ uses system wallpaper (optional)
) { /* content */ }
```

Default `dynamicColor = false` preserves Canopia brand greens. Enable per-screen or via settings in a future phase.

`MainActivity` wraps the nav host in `KrishiFarmsTheme` → all Compose screens inherit tokens.

## Typography — Helvetica

**No bundled `.ttf`** — Helvetica is not redistributable. We use Compose `DeviceFontFamilyName`:

1. `Helvetica`
2. `Helvetica Neue`
3. `sans-serif` (Roboto on Android)

Defined as `HelveticaFamily` in `Type.kt`. All M3 roles (`display*` through `label*`) use this family.

See also [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md) for color and component tokens.

## Components (M1)

- `CommentThread` — M3 cards, `OutlinedTextField`, icon send
- `SettingsScreen` — M3 `Card`, `ListItem`, top app bar
- `PermissionDeleteFab` — gated delete FAB (hidden without `*_DELETE` or for Manager-only roles)

## Shape tokens

| Token | Radius |
|-------|--------|
| extraSmall | 4dp |
| small | 8dp |
| medium | 16dp |
| large | 20dp |
| extraLarge | 28dp |

## Migration from Canopia fonts

M1 replaces Plus Jakarta Sans / Inter with the Helvetica stack. Legacy font files remain in `res/font/` but are unused; safe to remove in a cleanup PR.
