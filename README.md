# Assignment02 - Obstacle Race (HW2)

An obstacle-race game for Android (Kotlin, XML Views). HW2 continues the three-lane game of HW1.

## Video

[Gameplay video](Assignment02_video.mp4) - recorded on the Android emulator, the tilt is simulated.

## Gameplay

- Five-lane, longer road (9 rows + the car row)
- Obstacles (rocks) to avoid and coins to collect
- Odometer: the distance grows with every step of the road
- Score = distance + 50 for every coin
- 3 lives. A crash shows a Toast, vibrates and plays a crash sound
- After the third crash the score is saved and the high scores screen opens

## Screens

- **Menu** - player name, three game modes and the high scores button:
  - Buttons - slow
  - Buttons - fast
  - Sensors - tilt right / left to move the car.
    Bonus: tilt forward to drive faster, tilt back to drive slower
- **Game** - the road, the odometer, the coins, the speed and the lives
- **High scores** - two fragments:
  - A table with the 10 best scores since the game was installed
  - A map with a marker where each score was made. A click on a score moves the map to its marker

## How it works

- **No Canvas, no x/y movement.** The road is a fixed grid of `AppCompatImageView` cells.
  Moving means changing the image and the visibility of the cells.
- **Code layering:**
  - `logic/GameManager` - the game state and rules, with no Android view code
  - `MenuActivity`, `MainActivity` (the game), `HighScoresActivity` - the screens
  - `ui/` - `ScoreListFragment`, `ScoreAdapter`, `MapFragment`
  - `interfaces/` - callbacks. The list and the map don't know each other, `HighScoresActivity` connects them
  - `model/` - `Score`, `Cell`, `Speed`, `GameMode`
  - `utilities/` - `SignalManager` (toast, vibration, sound), `TiltDetector` (accelerometer),
    `LocationProvider`, `ScoreRepository` (JSON in SharedPreferences), `Constants`
- **Game loop:** `Handler` + `Runnable`, started in `onStart` and stopped in `onStop`, like the sensor.
- **Location:** sampled once, when the game ends. The game also works without the permission -
  the score is then saved without a location.
- **Resources:** English and Hebrew strings, day and night colors.

## Google Maps key

The key is not in Git. To see the map, create `secrets.properties` in the project folder:

```
MAPS_API_KEY=your key
```

Without it the project builds and runs, but the map stays empty.

## Libraries

The default Android Studio libraries, `play-services-maps`, `play-services-location`
and the Secrets Gradle Plugin.
