import io.github.nemynew.expressiveweather.data.PhotonGeocodingService
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotonGeocodingServiceTest {

    @Test
    fun cityFeatureFilter_keepsResidentialPlacesAndRejectsOtherFeatures() {
        assertTrue(PhotonGeocodingService.isResidentialCityFeature("place", "city"))
        assertTrue(PhotonGeocodingService.isResidentialCityFeature("place", "quarter"))
        assertTrue(PhotonGeocodingService.isResidentialCityFeature("boundary", "administrative"))

        assertFalse(PhotonGeocodingService.isResidentialCityFeature("waterway", "river"))
        assertFalse(PhotonGeocodingService.isResidentialCityFeature("railway", "station"))
        assertFalse(PhotonGeocodingService.isResidentialCityFeature("amenity", "restaurant"))
    }
}
