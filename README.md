# Sysd – networkLib

A small Android networking library built to learn system design:
request queue, priorities, per-host limits, cancellation, retry with backoff, interceptors.

## Install

`settings.gradle.kts`
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

`build.gradle.kts`
```kotlin
implementation("com.github.APushpendra08.sysd:networkLib:0.1.2")
```

## Usage

```kotlin
val handle = APIHandle(
    request = Request(url = "https://example.com", tag = "MyScreen"),
    onSuccess = { response -> /* main thread */ },
    onFailure = { response -> /* main thread */ },
)
RequestQueue.getInstance().enqueue(handle)

// in onDestroy
RequestQueue.getInstance().cancelRequestByTag("MyScreen")
```