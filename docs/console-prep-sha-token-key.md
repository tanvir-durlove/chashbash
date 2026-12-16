# Console prep — SHA-1, Facebook token, API-key restriction

Prepared 2026-12-15 so Tanvir's console session is one pass, in order.
No secret values belong in this repo or chat. Package: `com.tanvir.chashbash`.
Firebase project: Chashbash (`chashbash-cfa25`). Meta app: Chashbash,
App ID `1502889991764946` (public app configuration).

## 1. Get the fingerprints (debug now, release/Play later)
- Debug keystore (on the machine that builds debug APKs):
  `keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android`
  Copy SHA-1 and SHA-256.
- Release/upload keystore: same command with that keystore/alias when created.
- Play App Signing key: Play Console > Test and release > Setup > App signing
  > App signing key certificate — copy SHA-1 + SHA-256. This differs from the
  upload key; register debug + upload + Play signing, or Google/Facebook login
  fails on exactly one build type.
- Facebook key hash is NOT the hex SHA-1: it is Base64 of the raw SHA-1 digest.
  Meta console shows/converts it; do not paste hex there.

## 2. Firebase console (project Chashbash)
1. Authentication > Sign-in method: enable Google (support email) and Facebook.
   Facebook needs Meta App ID + App Secret typed only into Firebase console.
   Copy Firebase's OAuth redirect URI into Meta > Facebook Login > Settings >
   Valid OAuth Redirect URIs.
2. Project settings > Android app `com.tanvir.chashbash` > Add fingerprint:
   add each SHA-1 and SHA-256 from step 1.
3. Re-download `google-services.json`; it must now contain `oauth_client`
   (web client, generates `default_web_client_id`). Replace
   `app/google-services.json` and push. Until then Google login correctly
   shows setup-pending.

## 3. Meta console (app Chashbash, unpublished)
1. App settings > Advanced > Client token: copy into
   `app/src/main/res/values/facebook.xml` replacing
   `REPLACE_WITH_FACEBOOK_CLIENT_TOKEN` (embedded in APK by design; the app
   SECRET never goes in app/repo).
2. Facebook Login > Settings: add Android key hashes (debug + release/Play),
   package `com.tanvir.chashbash`, MainActivity class.
3. Before App Review: 1024px icon, privacy policy URL, user data deletion
   instructions/URL, category. Draft policy: `docs/privacy-policy-draft.md`
   (needs contact email + a public URL).

## 4. Restrict the Firebase API key (GitHub secret-scanning alert)
The key in `google-services.json` is client configuration, not a server
secret — do not rotate it blindly (breaks the committed config). Instead:
1. Google Cloud console > project `chashbash-cfa25` > APIs & Services >
   Credentials > the Android/Firebase API key > Application restrictions >
   Android apps > Add: package `com.tanvir.chashbash` + each SHA-1 above.
2. API restrictions: restrict to only the APIs the app uses (Firebase/Auth
   related); never leave "Don't restrict key" in production.
3. Then dismiss the GitHub alert as a restricted client key, noting the above.
Verify after: install a fresh debug APK, Google + Facebook login succeed,
signed-out use still works.

## Status 2026-12-16
Debug SHA-1/SHA-256 added in Firebase. Remaining: re-download
`google-services.json` (must contain `oauth_client`) and replace
`app/google-services.json`; add GitHub Secret `DEBUG_KEYSTORE_BASE64`
+ workflow decode step so CI debug APKs carry the registered SHA
(details in `docs/auth-setup.md`). Facebook key hash + API-key
restriction still pending.
