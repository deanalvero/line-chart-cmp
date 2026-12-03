package io.github.deanalvero.chart.line.demoapp.screen

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Line Chart Compose Multiplatform")
    data object BasicChart : Screen("basic", "Basic Line Chart")
    data object MultiLine : Screen("multi", "Multi-Line Chart")
    data object StyledChart : Screen("styled_stacked_multi", "Styled Stacked Multi-Line Chart")
    data object InteractiveChart : Screen("interactive", "Interactive Markers")
    data object FinancialChart : Screen("financial", "Financial Chart")
    data object StockListChart : Screen("stock_list", "Stock List Chart")
    data object ElectricityPricing : Screen("electricity_pricing", "Electricity Pricing")
    data object RealTimeMonitoring : Screen("real_time_monitoring", "Real-Time Monitoring")
    data object ActualVsForecast : Screen("actual_vs_forecast", "Actual vs Forecast")
    data object ThresholdTarget : Screen("threshold_target", "Threshold & Target")
    data object InteractiveMultiSeries : Screen("interactive_multi_series", "Interactive Multi-Series")

    companion object {
        val entries: List<Screen> = listOf(
            BasicChart,
            MultiLine,
            StyledChart,
            InteractiveChart,
            FinancialChart,
            StockListChart,
            ElectricityPricing,
            RealTimeMonitoring,
            ActualVsForecast,
            ThresholdTarget,
            InteractiveMultiSeries
        )

    fun fromRoute(route: String?): Screen =
        entries.firstOrNull { it.route == route } ?: BasicChart
    }
}