# Monora

A local-first Android music player with a Nothing OS inspired design language.

## Identity

- Black canvas, white typography, single red accent
- Dot matrix display font (Doto) with Inter for body text
- Dot matrix "M" mark with a red center dot as the launcher glyph

## Native Core

Most of the engine lives in C++ (`app/src/main/cpp`):

- `engine/PlayerEngine` - playback orchestration, gapless track transitions
- `engine/AudioDecoder` - NdkMediaExtractor + NdkMediaCodec pipeline producing float PCM
- `engine/OutputStage` - AAudio low latency float output stream
- `engine/RingBuffer` - lock-free single producer single consumer queue
- `engine/Equalizer` - 5 band biquad DSP (60, 230, 910, 3.6K, 14K Hz)
- `queue/PlaybackQueue` - order, shuffle, repeat
- `tags/TagReader` - TagLib metadata and embedded artwork
- `lyrics/LrcParser` - synced lyrics parsing
- `library/Scanner` - folder browsing
- `bridge/` - JNI surface for Kotlin

Kotlin provides the Jetpack Compose UI, MediaStore indexing, the foreground
playback service with a media session, LRCLIB lyrics fetching, the Glance
home screen widget and settings persistence.

## Build

Requires JDK 17+, Android SDK 35, NDK 27.2.12479018 and CMake 3.31.

```
./gradlew assembleRelease
```

The signed APK lands in `app/build/outputs/apk/release/`.

## Stack

- Kotlin 2.0, Jetpack Compose, Material 3, Glance, Coil, DataStore
- C++17, AAudio, MediaCodec, TagLib 2.1
- minSdk 26, targetSdk 35
