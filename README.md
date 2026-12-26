# Assignment02 - Obstacle Race (HW2)

An obstacle-race game for Android (Kotlin, XML Views). HW2 continues the three-lane game of HW1.

## Video

[Watch the gameplay video](https://drive.google.com/file/d/1fmrx81fI3uLK0Pqs7znFrQVkWvMyBrZi/view?usp=sharing) - recorded on the Android emulator, the tilt is simulated.

The same video can also be [downloaded from the repository](https://github.com/Elilevy52/Assignment02/raw/main/Assignment02_video.mp4).

## Screenshots

| Menu | Buttons | Sensors | High scores |
|---|---|---|---|
| ![Menu](screenshots/menu.png) | ![Buttons](screenshots/game.png) | ![Sensors](screenshots/sensors.png) | ![High scores](screenshots/high_scores.png) |

## Gameplay

- Five-lane, longer road (9 rows + the car row)
- Obstacles (rocks) to avoid and coins to collect
- Odometer: the distance grows with every step of the road
- Score = distance + 50 for every coin
- 3 lives. A crash shows a Toast, vibrates and plays a crash sound
- After the third crash the score is saved and the high scores screen opens

## How to play

1. Write a name and choose a game mode.
2. Move between the lanes with the two buttons, or by tilting the phone in the sensor mode.
3. Avoid the rocks and collect the coins.
4. In the sensor mode, the way the phone is held when the game starts is the normal speed.
   Tilting forward or back from there changes the speed.

| Speed | Time between two steps of the road |
|---|---|
| Slow | 750 ms |
| Normal (the start of the sensor mode) | 550 ms |
| Fast | 325 ms |

## Requirements of HW2

| Requirement | Where in the code |
|---|---|
| App icon | `ic_launcher` |
| Tilt right / left to move | `TiltDetector`, `MainActivity` |
| Five-lane, longer road | `activity_main.xml`, `Constants.GameLogic` |
| Crash sound | `SignalManager`, `res/raw/crash.wav` |
| Coins | `GameManager`, `Cell` |
| Odometer | `GameManager.distance` |
| Menu: two button modes, one sensor mode, high scores | `MenuActivity`, `GameMode` |
| High scores: table and map in two fragments | `HighScoresActivity`, `ScoreListFragment`, `MapFragment` |
| A click on a score updates the map | `Callback_ScoreClicked` |
| Bonus: tilt back and forth to change the speed | `TiltDetector`, `Speed` |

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

## How to run

1. Clone the repository and open it in Android Studio.
2. Add a Google Maps key (see below).
3. Run the `app` configuration on a device or an emulator with Android 8.0 (API 26) or newer.

On an emulator, the location and the tilt can be changed in Extended Controls.

## Google Maps key

The key is not in Git. To see the map, create a key with **Maps SDK for Android** enabled
and write it in a new file, `secrets.properties`, in the project folder:

```
MAPS_API_KEY=your key
```

Without it the project builds and runs, but the map stays empty.

## Libraries

The default Android Studio libraries, `play-services-maps`, `play-services-location`
and the Secrets Gradle Plugin.
