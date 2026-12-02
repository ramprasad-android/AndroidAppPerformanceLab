# Android App Performance Lab

A deliberately flawed Jetpack Compose app for learning Android Studio Profiler.

<img width="1080" height="2460" alt="image" src="https://github.com/user-attachments/assets/75df955a-82ec-43c2-a421-e67744a29c18" />


## Included problems

1. **Activity memory leak**: `ActivityLeakStore` is a process-wide singleton that strongly retains each Activity. Tap "Leak this Activity + recreate" several times. The old Activity instances remain reachable.
2. **UI jank**: Enable the jank switch and scroll the transaction list. Each row blocks the main thread for 28 ms during composition.


## Open and run

1. Open this folder in Android Studio.
2. Use JDK 17.
3. Allow Gradle sync.
4. Run the `debug` variant on a physical Android device or emulator.


## Exercise A — reproduce and find the Activity leak

1. Run the app in the `debug` variant.
2. Tap "Leak this Activity + recreate" 5–10 times.
3. Open **View > Tool Windows > Profiler** and select the app process.
4. Open the Memory timeline.
5. Force garbage collection if the profiler offers that action, then capture a heap dump.
6. Inspect `MainActivity` instances and their paths to GC roots.
7. Look for a path similar to:
   `ActivityLeakStore -> retainedActivities -> MainActivity`
8. The singleton's strong reference is why the old Activity cannot be collected.

Optional: LeakCanary is included in the debug variant. It may report retained Activity instances after its detection delay.

<img width="2820" height="1484" alt="image" src="https://github.com/user-attachments/assets/ef5552c6-a031-4b70-ac13-108c3cc26e7c" />

## Exercise B — reproduce and find UI jank

1. Turn **Deliberate UI jank** on.
2. Scroll the transaction list.
3. Open **Profiler > CPU** and record a System Trace / System Trace profile (wording varies by Android Studio version).
4. Inspect the main thread around a slow frame.
5. Look for repeated `Thread.sleep` calls while Compose is composing list rows.
6. Correlate the long main-thread work with missed frame deadlines in the frame timeline.

The deliberate delay is 28 ms, longer than a 16.7 ms frame budget at 60 Hz. High-refresh-rate devices have an even smaller frame budget.

## Important build distinction

- **Debuggable debug build**: use for heap dumps and Java/Kotlin allocation recording.
- **Profileable, non-debuggable release-like build**: use for lower-overhead performance measurements and Macrobenchmark-style testing.

The manifest includes `<profileable android:shell="true" />`. For a real release profiling setup, ensure the release variant is non-debuggable and use a profileable build installed on the device. Do not use the debug build to claim production performance numbers.

## Fix ideas (after you have found the bugs)

- Remove the static Activity reference. Never retain Activity instances in process-wide singletons.
- Move expensive work off the main thread, and never call blocking operations from a Composable.
- Keep Composables fast, deterministic, and side-effect free.
