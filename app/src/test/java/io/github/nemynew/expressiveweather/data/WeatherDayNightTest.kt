package io.github.nemynew.expressiveweather.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class WeatherDayNightTest {

    private fun weather(
        isDay: Boolean,
        sunrise: String = "06:00",
        sunset: String = "18:00",
        offsetSeconds: Int? = 0
    ): WeatherData = WeatherData(
        city = City(
            id = "test",
            name = "Test",
            nameEn = "Test",
            country = "Test",
            latitude = 35.0,
            longitude = 139.0
        ),
        currentTempC = 20,
        feelsLikeC = 19,
        minTempC = 15,
        maxTempC = 24,
        condition = WeatherCondition.CLEAR,
        conditionSummary = "Clear",
        humidity = 50,
        uvIndex = 4,
        uvLabel = "Moderate",
        windSpeedKmH = 10.0,
        windDirection = "North",
        windDegree = 0f,
        pressureHpa = 1013,
        visibilityKm = 20.0,
        airQuality = AirQuality(
            aqi = 30,
            levelLabel = "Good",
            pm25 = 5.0,
            pm10 = 10.0,
            advice = "Good"
        ),
        sunSchedule = SunSchedule(
            sunrise = sunrise,
            sunset = sunset,
            dayProgress = 0.5f,
            daylightHours = "12h 00m"
        ),
        hourlyForecast = emptyList(),
        dailyForecast = emptyList(),
        lastUpdatedTime = "12:00",
        isDay = isDay,
        utcOffsetSeconds = offsetSeconds
    )

    private fun utcMillis(hour: Int, minute: Int): Long {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.clear()
        calendar.set(2026, Calendar.JANUARY, 15, hour, minute, 0)
        return calendar.timeInMillis
    }

    @Test
    fun afterSunset_overridesStaleDayFlag() {
        val weather = weather(isDay = true)

        assertTrue(weather.resolveLiveIsDay(utcMillis(17, 59)))
        assertFalse(weather.resolveLiveIsDay(utcMillis(18, 0)))
        assertFalse(weather.resolveLiveIsDay(utcMillis(20, 0)))
    }

    @Test
    fun beforeSunrise_overridesStaleDayFlag() {
        val weather = weather(isDay = true)

        assertFalse(weather.resolveLiveIsDay(utcMillis(5, 59)))
        assertTrue(weather.resolveLiveIsDay(utcMillis(6, 0)))
    }

    @Test
    fun duringDay_overridesStaleNightFlag() {
        val weather = weather(isDay = false)

        assertTrue(weather.resolveLiveIsDay(utcMillis(12, 0)))
    }

    @Test
    fun cityTimezone_isUsedInsteadOfDeviceTimezone() {
        val japanTime = weather(isDay = true, offsetSeconds = 9 * 3600)

        // 09:00 UTC = 18:00 à Tokyo.
        assertFalse(japanTime.resolveLiveIsDay(utcMillis(9, 0)))
        assertTrue(japanTime.resolveLiveIsDay(utcMillis(8, 59)))
    }

    @Test
    fun invalidScheduleOrMissingOffset_keepsCachedValue() {
        assertTrue(weather(isDay = true, sunrise = "invalid").resolveLiveIsDay(utcMillis(20, 0)))
        assertFalse(weather(isDay = false, sunset = "invalid").resolveLiveIsDay(utcMillis(12, 0)))
        assertTrue(weather(isDay = true, offsetSeconds = null).resolveLiveIsDay(utcMillis(20, 0)))
    }

    @Test
    fun overnightSchedule_wrapsAroundMidnight() {
        val weather = weather(isDay = false, sunrise = "22:00", sunset = "06:00")

        assertTrue(weather.resolveLiveIsDay(utcMillis(23, 0)))
        assertTrue(weather.resolveLiveIsDay(utcMillis(5, 0)))
        assertFalse(weather.resolveLiveIsDay(utcMillis(12, 0)))
        assertFalse(weather.resolveLiveIsDay(utcMillis(6, 0)))
    }
}
