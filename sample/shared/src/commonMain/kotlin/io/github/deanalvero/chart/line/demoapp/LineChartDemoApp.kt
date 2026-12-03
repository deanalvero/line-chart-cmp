package io.github.deanalvero.chart.line.demoapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.rememberPaneExpansionState
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.deanalvero.chart.line.demoapp.screen.ActualVsForecastChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.BasicChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.ElectricityPricingChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.FinancialChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.HomeScreen
import io.github.deanalvero.chart.line.demoapp.screen.InteractiveChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.InteractiveMultiSeriesChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.MultiLineChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.RealTimeMonitoringChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.Screen
import io.github.deanalvero.chart.line.demoapp.screen.StockListChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.StyledMultiLineChartScreen
import io.github.deanalvero.chart.line.demoapp.screen.ThresholdTargetChartScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun LineChartDemoApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navigator = rememberListDetailPaneScaffoldNavigator<String>()
    val paneExpansionState = rememberPaneExpansionState()
    val coroutineScope = rememberCoroutineScope()

    val selectedScreen = Screen.fromRoute(navigator.currentDestination?.contentKey)
    val isDetailVisible = navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded
    val isListVisible = navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Expanded
    val showBackButton = navigator.canNavigateBack() && !isListVisible

    val topBarTitle = if (isDetailVisible && !isListVisible) {
        selectedScreen.title
    } else {
        Screen.Home.title
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(topBarTitle) },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    navigator.navigateBack()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark theme"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        ListDetailPaneScaffold(
            directive = navigator.scaffoldDirective,
            value = navigator.scaffoldValue,
            listPane = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HomeScreen(
                        selectedScreen = if (isDetailVisible) selectedScreen else null,
                        onNavigate = { screen ->
                            coroutineScope.launch {
                                navigator.navigateTo(
                                    pane = ListDetailPaneScaffoldRole.Detail,
                                    contentKey = screen.route
                                )
                            }
                        }
                    )
                }
            },
            detailPane = {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (selectedScreen) {
                        Screen.StockListChart -> StockListChartScreen()
                        else -> Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 16.dp)
                        ) {
                            when (selectedScreen) {
                                Screen.BasicChart -> BasicChartScreen()
                                Screen.MultiLine -> MultiLineChartScreen()
                                Screen.StyledChart -> StyledMultiLineChartScreen()
                                Screen.InteractiveChart -> InteractiveChartScreen()
                                Screen.FinancialChart -> FinancialChartScreen()
                                Screen.ElectricityPricing -> ElectricityPricingChartScreen()
                                Screen.RealTimeMonitoring -> RealTimeMonitoringChartScreen()
                                Screen.ActualVsForecast -> ActualVsForecastChartScreen()
                                Screen.ThresholdTarget -> ThresholdTargetChartScreen()
                                Screen.InteractiveMultiSeries -> InteractiveMultiSeriesChartScreen()
                                else -> Unit
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            paneExpansionState = paneExpansionState
        )
    }
}
