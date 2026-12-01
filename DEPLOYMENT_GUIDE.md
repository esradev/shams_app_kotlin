# Android deployment guide

This guide covers preparing a release for Cafe Bazaar from Windows. Run the commands from the repository root.

## 1. Prepare a release version

Before each store release, edit `versionCode` and `versionName` in `app/build.gradle.kts`:

- Increase `versionCode` for every upload. It must be greater than the code of the previously published build.
- Update `versionName` to the human-readable release version.

Current release values: `versionCode = 8`, `versionName = "1.0.2"`. For the next patch release, for example, use code `9` and name `1.0.3`.

## 2. Build the Android App Bundle

Use Android Studio's configured Gradle JDK, or set `JAVA_HOME` to Android Studio's bundled runtime in PowerShell. Adjust the path if Android Studio is installed elsewhere:

```powershell
$env:JAVA_HOME = "$env:LOCALAPPDATA\Programs\Android Studio\jbr"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat clean :app:bundleRelease
```

The generated bundle is:

```text
app\build\outputs\bundle\release\app-release.aab
```

Check that Gradle finishes with `BUILD SUCCESSFUL` before continuing. Optionally run the unit tests first:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## 3. Generate the Cafe Bazaar package

Keep the Cafe Bazaar signer JAR and release keystore on your machine; neither belongs in source control. The expected local paths are:

```text
bundlesigner-0.1.13.jar
credentials\android\keystore.jks
```

From the repository root, run the signer with the built AAB:

```powershell
java -jar ".\bundlesigner-0.1.13.jar" genbin `
    -v `
    --bundle ".\app\build\outputs\bundle\release\app-release.aab" `
    --bin "." `
    --v2-signing-enabled true `
    --v3-signing-enabled false `
    --ks ".\credentials\android\keystore.jks"
```

Follow any local prompts from the signer, then check its output for the generated `.bin` file and upload the file Cafe Bazaar expects. Do not put keystore passwords in this guide, Gradle files, or shell history.

The signer JAR and keystore are not included in this repository. Obtain the signer from Cafe Bazaar's official distribution and configure the keystore path locally before running this step. The release keystore and its credentials must be backed up securely; losing the signing key may prevent future updates.

## 4. Release checklist

- Confirm the application ID remains `ir.wpstorm.shams`.
- Confirm `versionCode` is higher than the last published release.
- Build the release AAB and check for `BUILD SUCCESSFUL`.
- Generate the Cafe Bazaar package with the intended release keystore.
- Keep the AAB, generated package, and signing key private until they are ready for release.
