# Trap Launcher

A minimal, ad-free Android TV home screen (`net.rmlabs.tvlauncher`), built from
scratch for a TCL Google TV (Android 12). Java, no Gradle, no AndroidX.

## Repo layout

```
src/        Activities + wallpaper engine
res/        Layouts, drawables, styles
assets/     Bundled clock fonts
build.sh    Self-contained APK build (aapt2 + javac + d8 + apksigner)
```

The device de-bloat / restore tooling that originally lived alongside this
launcher stays in the separate `tvhack` repo.

## Launcher features

- Single horizontal, scrolling row of all launchable apps — no feeds, no ads.
- **Reorder & hide:** long-press OK on a tile → move mode (shows all apps,
  hidden ones dimmed with an eye-off badge). ◀▶ moves the held tile, ▲ hides/shows
  it, OK drops it to free-navigate (▲ toggles the highlighted one), BACK commits.
  Order and hidden set persist; hidden apps collapse out of the row.
- **Cycling wallpapers:** built-in gradients, or photos from an HTTP(S) directory
  listing **or an SMB2/3 share** (via smbj, NTLM auth). Disk-cached, downsampled,
  with crossfade / slide / dissolve / cut transitions and a configurable interval.
- Live clock/date, top & bottom scrims for legibility over any photo.
- **Two round icon buttons** (top-right): refresh (short press cycles the
  wallpaper, long-press opens wallpaper settings) and gear (launcher settings).
- **Launcher settings panel:** icon size, bar vertical position (scrim follows),
  and color for the time, tiles, focus highlight, and scrim. Each color opens a
  **pop-up picker** with hue/saturation/lightness/transparency gradient sliders
  (all D-pad driven, no hex typing), a checkerboard preview, and a row of global
  favourite swatches (long-press to save).
- **Clock options:** a font picker (built-in families) applied to the clock on
  both the main and ambient screens.
- **Ambient mode:** after a configurable idle timeout (0 = off) everything hides
  except the clock; any key wakes it. The clock placement is selectable — centre,
  any corner, random-corner hop (~90s, anti burn-in), or a slow "DVD bounce". The
  panel is held awake while ambient is active so it doesn't blank mid-drift.
- **System controls:** toggle the OEM Google ("Backdrop") screensaver and set the
  display-off timeout from the panel. These live in `Settings.Secure`, so the
  controls are inert until the app is granted `WRITE_SECURE_SETTINGS` once over
  adb (the panel shows the exact command); after that they work on-device.

## Build & install

Requires a JDK (17+) and the Android command-line tools SDK with
`build-tools;34.0.0`, `build-tools;35.0.0`, and `platforms;android-34`.
Override `JAVA_HOME` / `ANDROID_SDK_ROOT` if your paths differ from the Homebrew
defaults in `build.sh`.

```sh
./fetch-deps.sh                   # downloads smbj + deps into libs/ (first time)
bash build.sh                     # -> .build/out/TrapLauncher.apk
adb connect <tv-ip>:5555
adb -s <tv-ip>:5555 install -r -g .build/out/TrapLauncher.apk
```

> The APK is signed with `.build/debug.keystore` (auto-generated on
> first build). Keep that keystore to allow in-place `install -r` updates; a
> different key forces an uninstall/reinstall. `build.sh` also honors
> `TRAP_KEYSTORE` / `TRAP_STORE_PASS` / `TRAP_KEY_PASS` for a stable
> signing key.

## CI/CD

GitHub Actions (`.github/workflows/build.yml`) builds the APK on every push
to `main` and on pull requests, uploading it as a workflow artifact.
Pushing a `v*` tag also creates a GitHub Release with the APK attached and
stamps `versionName` from the tag (bump `versionCode` in
`AndroidManifest.xml` in the commit you tag).

### Make it the default home (OEM build ignores ROLE_HOME for 3rd-party apps)

```sh
adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx
adb shell pm disable-user --user 0 com.google.android.tungsten.setupwraith
adb shell cmd role add-role-holder --user 0 android.app.role.HOME net.rmlabs.tvlauncher
```

Re-enable `launcherx` (and `setupwraith` before any factory reset) to revert.

### Optional: let the panel control the screensaver / sleep timeout

The **System** settings (Google screensaver on/off, screen-off timeout) write to
`Settings.Secure`, which needs a one-time grant (persists until uninstall):

```sh
adb shell pm grant net.rmlabs.tvlauncher android.permission.WRITE_SECURE_SETTINGS
```

Until granted, those two controls show disabled with this command on screen.

## Configure wallpapers

On the TV: long-press the **Wallpaper** pill to open the settings form.

Over adb (only the extras you pass are changed):

```sh
adb shell am broadcast -n net.rmlabs.tvlauncher/.ConfigReceiver \
  -a net.rmlabs.tvlauncher.SET_CONFIG \
  --ez enabled true --es source url --es url "http://HOST:PORT/" \
  --ei interval 30 --es transition crossfade --ez shuffle true
```

For an SMB share:

```sh
adb shell am broadcast -n net.rmlabs.tvlauncher/.ConfigReceiver \
  -a net.rmlabs.tvlauncher.SET_CONFIG \
  --ez enabled true --es source smb \
  --es smb_host 10.0.0.20 --es smb_share Photos --es smb_path "wallpapers" \
  --es smb_user myuser --es smb_pass mypass \
  --ei interval 30 --es transition dissolve
```

Transitions: `crossfade` · `slide` · `dissolve` · `cut`. (Leave `smb_user`
empty for guest access. When setting an empty path over adb, prefer the
on-screen form or pass `--es smb_path "/"` — an empty `""` can be mis-parsed by
the shell.)

### JSON image manifests

The `url` source auto-detects its response. A JSON body is treated as an image
manifest instead of an HTML directory listing — no config change needed, just
point the URL at a JSON catalog:

```json
{
  "name": "test",
  "title": "Test gallery",
  "count": 2,
  "images": [
    { "name": "a.jpg", "url": "https://HOST/galleries/test/index/a.jpg",
      "path": "a.jpg", "width": 1920, "height": 1080 },
    { "name": "b.jpg", "url": "https://HOST/galleries/test/index/b.jpg",
      "path": "b.jpg", "width": 1920, "height": 1080 }
  ]
}
```

Each entry needs a `url` (absolute) or a `path` (relative to the manifest URL;
both may appear, `url` wins). A bare top-level array of the same entries also
works. Entries are taken as-is — no extension filtering — so manifests are
authoritative. Anything that isn't JSON keeps the old HTML href-parsing
behavior.
