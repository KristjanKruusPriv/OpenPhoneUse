# Website source

```bash
node docs/site-src/build.mjs
python3 -m http.server 4178 --directory docs   # http://localhost:4178/ and /ko/
```

The build writes `docs/index.html`, `docs/ko/`, `docs/ja/`, `docs/zh/` and `docs/sitemap.xml`. Strings are `t(한국어, English, 日本語, 简体中文)`; languages are `LANGS` in `common.mjs`. Edit the files here, not the generated pages. Styles and scripts are `docs/site/site.css` and `site.js`.

- **Colours:** the variables at the top of `site.css`.
- **App captures:** `docs/site/app/<id>-{ko,en}-{light,dark}.webp`, 720 × 1600, listed in `shots` in `home.mjs`. The app speaks Korean and English, so the Japanese and Chinese pages use the English captures: keep Korean out of every `en` image. To replace one: `cwebp -q 82 -resize 720 1600 places.png -o docs/site/app/places-en-light.webp`. Keep the OpenStreetMap credit visible on maps.
- **Hero recording:** `docs/site/app/demo-{ko,en}.mp4` and matching WebP posters, 720 × 1440, exported from 1080 × 2160 Android emulator recordings made on 2026-12-22 with 1.0.0 Beta 1 and GPT-6.3 Astra. Korean: the real Baemin app, not signed in, nothing ordered. English: alarm, Do Not Disturb and dark mode. Only waiting is cut; the speed is unchanged, and the caption gives the real time.
- **Character:** `buddy()` in `common.mjs` follows `drawBuddy` in the app's `ui/theme/Buddy.kt`.
- **Icon:** the build writes `icon.svg` here; open it at 512 × 512 and capture it as `docs/media/icon.png`.
- **Version:** `RELEASED`, `BETA`, `BETA_APK` and `BETA_MB` in `common.mjs`. The site leads with the beta; when 1.0.0 is out, point the buttons back to `APK` and reword the hero flag, the Skydive label and the install line in `home.mjs`.
- **Share images:** `og.html`.
