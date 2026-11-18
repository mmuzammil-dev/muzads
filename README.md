# MuzAds

A reusable Android Ads module for my Android projects. MuzAds centralizes Google Mobile Ads (NextGen) initialization, ad loading, preloading, caching, and display logic so the same implementation can be integrated into multiple apps.

> This repository is intended to be added to an Android project as a local Gradle module or Git submodule. It is not published to Maven Central or JitPack.

## Features

- **App Open Ads** — preload and show ads during app launch or resume.
- **Banner Ads** — adaptive anchored banners and collapsible banners.
- **Interstitial Ads** — preload, cache, poll, and show full-screen ads.
- **Native Ads** — small, large, and full-screen layouts, with preload/show methods.
- **Rewarded Ads** — preload, check availability, show, and receive reward callbacks.
- **Ad loading dialog** — utility for displaying and dismissing the module's loading dialog.
- **Global ad controls** — skip ad requests when ads are disabled or the user has purchased the ad-free option.
- **Test ad IDs** — Google test IDs are provided in `TestAdIds`.

## Add MuzAds to another project

### Option 1: Git submodule

From the root directory of the Android project, run:

```bash
git submodule add https://github.com/mmuzammil-dev/muzads.git muzads
```

Then include the module in `settings.gradle.kts`:

```kotlin
include(":app")
include(":muzads")
```

Add it as a dependency in the app module's `build.gradle.kts`:

```kotlin
dependencies {
    implementation(project(":muzads"))
}
```

When cloning a project that contains this submodule, use:

```bash
git clone --recurse-submodules YOUR_PROJECT_GIT_URL
```

If the project has already been cloned:

```bash
git submodule update --init --recursive
```

### Option 2: Copy/import the module

1. Copy the `muzads` module directory into the root of your Android project.
2. Include it in `settings.gradle.kts`:

   ```kotlin
   include(":muzads")
   ```

3. Add the project dependency:

   ```kotlin
   dependencies {
       implementation(project(":muzads"))
   }
   ```

Sync Gradle. Keep the module's source code, resources, layouts, and generated ViewBinding setup together when copying it.

## Project setup

### Repositories

Make sure the project has the repositories required by the module and its dependencies, typically:

```kotlin
repositories {
    google()
    mavenCentral()
}
```

### Permissions

Make sure the app manifest includes internet access (and network state if your app uses it):

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### AdMob App ID

Add your app's AdMob App ID to the app's `AndroidManifest.xml`:

```xml
<application
    ...>

    <meta-data
        android:name="com.google.android.gms.ads.APPLICATION_ID"
        android:value="YOUR_ADMOB_APP_ID" />

</application>
```

Use the App ID here, not an ad unit ID.

## Initialize MuzAds

Initialize the SDK once from your `Application` class:

```kotlin
import android.app.Application
import com.muzdev.muzads.ads.AdsManager

class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()

        AdsManager.initialize(
            applicationId = "YOUR_ADMOB_APP_ID",
            context = this
        ) {
            // Mobile Ads SDK initialization completed.
        }
    }
}
```

Register your application class in the manifest:

```xml
<application
    android:name=".MyApp"
    ... />
```

`AdsManager.initialize()` takes the AdMob App ID, a `Context`, and an optional completion callback.

## Global ad controls

MuzAds checks these shared flags:

```kotlin
import com.muzdev.muzads.utill.Companions

// Allow or disallow ads globally.
Companions.adsEnabled = true

// Set this after confirming the user's ad-free purchase.
Companions.isBillingPurchased = false
```

Ads are eligible to load when `adsEnabled` is `true` and `isBillingPurchased` is `false`.

Set the billing flag from your app's actual purchase state; MuzAds does not perform the in-app purchase itself.

## Ad usage

Import the relevant manager from `com.muzdev.muzads.ads`.

### Banner Ads

Add a `FrameLayout` container to the screen layout:

```xml
<FrameLayout
    android:id="@+id/bannerContainer"
    android:layout_width="match_parent"
    android:layout_height="wrap_content" />
```

Load an adaptive banner:

```kotlin
import com.muzdev.muzads.ads.BannerAdManager

BannerAdManager.loadBanner(
    activity = this,
    container = binding.bannerContainer,
    adId = "YOUR_BANNER_AD_UNIT_ID",
    onAddLoadOrFailed = {
        // Called after the load succeeds or fails.
    }
)
```

Load a collapsible banner:

```kotlin
BannerAdManager.loadCollapsableBanner(
    activity = this,
    container = binding.bannerContainer,
    adId = "YOUR_COLLAPSIBLE_BANNER_AD_UNIT_ID",
    placement = "bottom",
    onAddLoaded = {
        // Banner loaded.
    },
    onAddFailed = {
        // Banner failed to load.
    }
)
```

The current implementation configures the collapsible extra as `bottom`.

### Interstitial Ads

Preload an interstitial before the point where you intend to show it:

```kotlin
import com.muzdev.muzads.ads.InterstitialAdManager

InterstitialAdManager.startPreloading(
    adUnitId = "YOUR_INTERSTITIAL_AD_UNIT_ID",
    context = this,
    onLoaded = {
        // An ad was successfully preloaded.
    },
    onFailed = {
        // Preloading failed.
    }
)
```

Show the preloaded ad when appropriate:

```kotlin
InterstitialAdManager.pollAndShowAd(
    activity = this,
    adUnitId = "YOUR_INTERSTITIAL_AD_UNIT_ID"
) {
    // Continue navigation or the user flow after the ad flow finishes.
}
```

`onFinished` is called when the ad is dismissed, fails to show, or no ad is available (provided the manager reaches those paths).

Optional helpers:

```kotlin
val available = InterstitialAdManager.isAdAvailable("YOUR_INTERSTITIAL_AD_UNIT_ID")

InterstitialAdManager.clear()
InterstitialAdManager.destroyPreloader("YOUR_INTERSTITIAL_AD_UNIT_ID")
```

### App Open Ads

Preload an App Open ad:

```kotlin
import com.muzdev.muzads.ads.AppOpenAdManager

AppOpenAdManager.startPreloading(
    adUnitId = "YOUR_APP_OPEN_AD_UNIT_ID",
    context = this,
    onLoaded = {
        // App Open ad preloaded.
    },
    onFailed = {
        // Preload failed.
    }
)
```

Show it from a valid foreground `Activity` when your app's app-open flow decides it is appropriate:

```kotlin
AppOpenAdManager.pollAndShowAd(
    activity = this,
    adUnitId = "YOUR_APP_OPEN_AD_UNIT_ID"
) {
    // Continue after the ad flow.
}
```

The manager prevents another App Open ad from being shown while one is already showing. Your app should still control when an App Open ad is appropriate (for example, avoid showing it over another full-screen ad or during an interrupted user flow).

### Native Ads

Native ads are inflated into `FrameLayout` containers using the layouts and ViewBinding classes included in the MuzAds module. Keep those module resources and layouts when integrating it.

#### Small native ad

Preload:

```kotlin
import com.muzdev.muzads.ads.NativeAdManager

NativeAdManager.preloadSmallNative(
    activity = this,
    adId = "YOUR_NATIVE_AD_UNIT_ID",
    onLoaded = {
        // Small native ad cached.
    },
    onFailed = {
        // Preload failed.
    }
)
```

Show the cached ad:

```kotlin
NativeAdManager.showPreloadSmallNative(
    activity = this,
    container = binding.nativeAdContainer,
    onAdShown = {
        // Ad attached to the container.
    },
    onAdFailed = {
        // No cached ad or ad display was unavailable.
    }
)
```

Alternatively, load and show a small native ad in one call:

```kotlin
NativeAdManager.loadAndShowSmallNative(
    activity = this,
    adId = "YOUR_NATIVE_AD_UNIT_ID",
    container = binding.nativeAdContainer,
    onLoaded = {
        // Ad loaded and displayed.
    },
    onFailed = {
        // Load or display failed.
    }
)
```

#### Large native ad

```kotlin
NativeAdManager.preloadLargeNative(
    activity = this,
    adId = "YOUR_LARGE_NATIVE_AD_UNIT_ID",
    onLoaded = {
        // Large native ad cached.
    },
    onFailed = {
        // Preload failed.
    }
)

NativeAdManager.showPreloadLargeNative(
    activity = this,
    container = binding.nativeAdContainer,
    onAdShown = {
        // Ad displayed.
    },
    onAdFailed = {
        // No cached ad or display unavailable.
    }
)
```

#### Full-screen native ad

```kotlin
NativeAdManager.preloadFullScreenNative(
    activity = this,
    adId = "YOUR_NATIVE_AD_UNIT_ID",
    onLoaded = {
        // Full-screen native ad cached.
    },
    onFailed = {
        // Preload failed.
    }
)

NativeAdManager.showPreloadFullScreenNative(
    activity = this,
    container = binding.fullScreenNativeContainer,
    onAdShown = {
        // Ad displayed.
    },
    onAdFailed = {
        // No cached ad or display unavailable.
    },
    btnClosedClicked = {
        // Handle the custom close button.
    }
)
```

Release cached native ads when they are no longer needed:

```kotlin
NativeAdManager.destroy()
```

Other available native-ad helpers:

```kotlin
NativeAdManager.isLoadingSmall()
NativeAdManager.isLoadingLarge()
NativeAdManager.isLoadingFullScreen()
NativeAdManager.hasAd()
```

### Rewarded Ads

Preload a rewarded ad:

```kotlin
import com.muzdev.muzads.ads.RewardedAdManager

RewardedAdManager.preload("YOUR_REWARDED_AD_UNIT_ID")
```

Check whether an ad is ready:

```kotlin
if (RewardedAdManager.isReady("YOUR_REWARDED_AD_UNIT_ID")) {
    // A rewarded ad is available.
}
```

Show it and grant the reward only from `onRewardEarned`:

```kotlin
RewardedAdManager.show(
    activity = this,
    adUnitId = "YOUR_REWARDED_AD_UNIT_ID",
    onRewardEarned = {
        // Grant the user their reward here.
    },
    onDismissed = {
        // Ad dismissed.
    },
    onFailed = {
        // Ad unavailable or failed to show.
    }
)
```

### Ad loading dialog

Use the included dialog utility when your flow needs a loading indicator:

```kotlin
import com.muzdev.muzads.ads.AdLoadingDialogUtil

AdLoadingDialogUtil.showAdLoadingDialog(this)

// Close when the ad flow completes or fails.
AdLoadingDialogUtil.closeLoadingDialog()
```

Make sure every path that finishes the loading flow closes the dialog.

## Test ad IDs

`TestAdIds` contains Google-provided test IDs:

```kotlin
import com.muzdev.muzads.ads.TestAdIds

TestAdIds.APP_ID
TestAdIds.BANNER_SPLASH
TestAdIds.BANNER_RESULT
TestAdIds.NATIVE
TestAdIds.NATIVE_LARGE
TestAdIds.INTERSTITIAL
TestAdIds.REWARDED
```

**Important:** `TestAdIds.APP_OPEN` is currently an empty string in this module. Use a valid Google test App Open ad unit ID or your own configured ad unit ID for App Open testing. Do not pass the empty value.

Use test IDs during development. Replace them with the correct IDs for your app before release, and follow Google's ad policies.

## Implementation notes

- The module's package is `com.muzdev.muzads`.
- Native ad layouts are supplied by the module and use ViewBinding.
- Banner and native ad APIs use Android `Activity` and `FrameLayout` containers.
- Interstitial, App Open, and Rewarded ads are shown from an `Activity`.
- Keep ad unit IDs in the consuming app's configuration rather than scattering production IDs throughout UI code.
- Check the callbacks and continue the app flow when an ad is unavailable; an ad should never block essential navigation.
- Set `Companions.isBillingPurchased` based on the real purchase state in the consuming app.

## Updating the submodule

To pull the latest MuzAds changes into a project that uses it as a Git submodule:

```bash
git submodule update --remote --merge muzads
```

Commit the updated submodule pointer in the consuming project.

---

Reusable Android ads module maintained for use across my Android applications.

**Developed and maintained by [Muhammad Muzammil](https://github.com/MianMuzammil67).**
