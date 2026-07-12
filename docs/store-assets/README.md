# Play Store assets — KrishiFarms Field

Generated / prepared for Google Play Console listing.

| File | Spec | Use |
|------|------|-----|
| `play-icon-512.png` | 512×512 PNG | Play Console hi-res icon |
| `feature-graphic-1024x500.png` | 1024×500 PNG | Feature graphic |
| `screenshots/phone-01-home.png` | 1080×1920 | Phone screenshot (Home) |
| `screenshots/phone-02-more.png` | 1080×1920 | Phone screenshot (More) |
| `privacy-policy.html` | HTML | Host publicly; paste URL into Play Console |

## Host the privacy policy

Any public HTTPS URL works. Quick options:

### Option A — GitHub Pages (free)

1. Push this repo (or only `docs/store-assets/privacy-policy.html`) to GitHub.
2. Settings → Pages → deploy from `/docs` (or a `gh-pages` branch).
3. Use URL like: `https://<user>.github.io/<repo>/store-assets/privacy-policy.html`

### Option B — Paste into your website

Upload `privacy-policy.html` to `https://krishifarms.com/privacy` (or similar) and set that URL in Play Console → App content → Privacy policy.

### Option C — Temporary Notion / Google Sites page

Create a public page, paste the policy text from the HTML, and use that URL for the first submission (replace later with a branded domain).

## Screenshots note

The phone PNGs are **marketing mocks** so you can submit Internal testing quickly. Before Production, prefer real device screenshots from a release build (`./gradlew installRelease` or Play Internal track).

## Adaptive launcher icon

In-app adaptive icon still uses `app/src/main/res/drawable/ic_launcher_foreground.xml`. Replace that vector with brand artwork when ready; Play listing icon is independent (`play-icon-512.png`).
