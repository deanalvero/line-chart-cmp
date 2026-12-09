# Line Chart: Kotlin Multiplatform (KMP) + Compose Multiplatform (CMP)

## Overview
A Kotlin Multiplatform + Compose Multiplatform library for rendering a customizable line chart. With this library, line charts from across iOS, Android, Desktop, and Web builds of your app will be the same.

Try out the WASM build of the sample app at https://deanalvero.github.io/line-chart-cmp/.

## Dependency
Add the dependency to your build.gradle. Replace version with what is available [here](https://central.sonatype.com/artifact/io.github.deanalvero/line-chart-cmp/versions).
```
// In your shared module's build.gradle.kts
commonMain.dependencies {
    implementation("io.github.deanalvero:line-chart-cmp:<version>")
}
```

## Usage
### Basic
```
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.deanalvero.chart.line.LineChart
import io.github.deanalvero.chart.line.data.LineData
import io.github.deanalvero.chart.line.marker.Marker
import io.github.deanalvero.chart.line.point.Point

@Composable
fun SimpleLineChart() {
    val dataPoints = listOf(
        Point(x = 0f, y = 10f),
        Point(x = 1f, y = 25f),
        Point(x = 2f, y = 15f),
        Point(x = 3f, y = 30f),
        Point(x = 4f, y = 22f)
    )

    LineChart(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        data = listOf(
            LineData(points = dataPoints, label = "Line 1")
        ),
        marker = Marker(
            content = { markerData ->
                Text(text = "${markerData.point.x}, ${markerData.point.y}")
            }
        ),
        isSelectionEnabled = true
    )
}
```

### Data and axis requirements

- Chart coordinates must be finite (`NaN` and infinite values are rejected).
- When stacking series, every series must contain the same number of points and matching X coordinates.
- Fixed axis minimums must be less than the corresponding maximums.
- Give `LineChart` bounded width and height constraints so it can calculate its drawing viewport.

### Advanced
Try out the sample app.

## Sample App
### Build and Run Android Application
- macOS/Linux
  ```shell
  ./gradlew :sample:androidApp:assembleDebug
  ```
- Windows
  ```shell
  .\gradlew.bat :sample:androidApp:assembleDebug
  ```

### Build and Run Desktop (JVM) Application
- macOS/Linux
  ```shell
  ./gradlew :sample:desktopApp:run
  ```
- Windows
  ```shell
  .\gradlew.bat :sample:desktopApp:run
  ```

### Build and Run Web Application
- Wasm target (faster, modern browsers):
  - macOS/Linux
    ```shell
    ./gradlew :sample:webApp:wasmJsBrowserDevelopmentRun
    ```
  - Windows
    ```shell
    .\gradlew.bat :sample:webApp:wasmJsBrowserDevelopmentRun
    ```
- JS target (slower, supports older browsers):
  - macOS/Linux
    ```shell
    ./gradlew :sample:webApp:jsBrowserDevelopmentRun
    ```
  - Windows
    ```shell
    .\gradlew.bat :sample:webApp:jsBrowserDevelopmentRun
    ```

### Build and Run iOS Application
Open the [/iosApp](./iosApp) directory in Xcode and run it from there.
