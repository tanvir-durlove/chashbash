# Login setup (Firebase + Google + Facebook)

Code is wired: Firebase Auth, Google via Credential Manager, Facebook via
the Facebook Login SDK. The app builds and runs signed-out even before the
console steps below are finished; the login screen then shows a
"setup pending" message instead of crashing.

## Remaining console steps (Tanvir, account owner)

1. Firebase console > project **Chashbash** > Authentication > Sign-in
   method: enable **Google** (set support email) and **Facebook**.
   - Facebook provider needs the Meta **App ID** and **App Secret**.
     Type the secret directly into the Firebase console only — never in
     chat, code, or this repo.
   - Firebase shows an OAuth redirect URI for Facebook; paste it into
     Meta console > Facebook Login > Settings > Valid OAuth Redirect URIs.
2. Firebase console > Project settings > Android app
   `com.tanvir.chashbash`: add SHA-1 (and SHA-256) fingerprints for the
   debug keystore and, later, the release/upload key. Google sign-in
   will not work without the SHA-1 of the key that signed the APK.
3. After enabling Google, re-download `google-services.json` (it gains
   the web OAuth client, which generates `default_web_client_id`) and
   replace `app/google-services.json`. It is committed on purpose: it is
   app configuration, not a secret; its API key is restricted by package
   name + signing SHA. Restrict that key further in Google Cloud console
   if desired.
4. Meta console > App settings > Advanced > **Client token**: copy it
   into `app/src/main/res/values/facebook.xml` replacing
   `REPLACE_WITH_FACEBOOK_CLIENT_TOKEN`. The client token is embedded in
   the APK by design (unlike the app secret). Also add Android key
   hashes (debug + release) under Facebook Login > Settings, and finish
   App Review items before public launch: 1024px icon, privacy policy
   URL, user data deletion, category.

## Versions (verified 2026-12-15)

Firebase BoM 35.3.0, google-services plugin 4.6.0,
androidx.credentials 1.6.0 (latest stable), googleid 1.2.1,
facebook-login 19.0.1, kotlinx-coroutines-android 1.11.0.

## Status 2026-12-16

- Debug SHA-1/SHA-256 (from `~/.android/debug.keystore` on the build
  machine) have been added to the Firebase Android app.
- Still pending: re-download `google-services.json` from Firebase
  console (Project settings > Android app `com.tanvir.chashbash`) and
  replace `app/google-services.json`. The committed copy predates the
  SHA registration and contains no `oauth_client`, so Google login
  still shows setup-pending. Verify the new file contains
  `oauth_client` before pushing.
- Debug signing: local builds already use
  `~/.android/debug.keystore` (the registered key). CI debug APKs must
  use the same key or login fails on the CI artifact. One-time setup:
  1. GitHub repo > Settings > Secrets and variables > Actions: add
     secret `DEBUG_KEYSTORE_BASE64` = base64 of the debug keystore.
     Never commit the keystore file itself (public repo).
  2. In `.github/workflows/android.yml`, before the Gradle step, decode
     it and export the path the build script reads:

     ```yaml
     - name: Restore registered debug keystore
       env:
         DEBUG_KEYSTORE_BASE64: ${{ secrets.DEBUG_KEYSTORE_BASE64 }}
       run: |
         if [ -n "$DEBUG_KEYSTORE_BASE64" ]; then
           echo "$DEBUG_KEYSTORE_BASE64" | base64 -d > "$RUNNER_TEMP/debug.keystore"
           echo "CHASHBASH_DEBUG_KEYSTORE=$RUNNER_TEMP/debug.keystore" >> "$GITHUB_ENV"
         fi
     ```

     `app/build.gradle.kts` applies that keystore to the debug build
     type only when the env var points at an existing file; otherwise
     default debug signing applies, so CI stays green before the
     secret exists.
