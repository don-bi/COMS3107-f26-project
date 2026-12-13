import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;

import static org.junit.jupiter.api.Assertions.*;

class GetBestRestaurantsByCuisineTest {
    @Test
    void keepsEveryTopRatingForEachCuisineInTheNeighborhood() {
        var processor = PhaseTwoTestData.processor(
                new Rating("A Cafe", "10027", "French", "4.1", "1"),
                new Rating("Bistro", "10027", "french", "4.80", "2"),
                new Rating("Cafe Rue", "10030", " FRENCH ", "4.8", "3"),
                new Rating("Deli", "10027", "French", "4.7", "1"),
                new Rating("Tacos", "10030", "Mexican", "3.9", "2"),
                new Rating("Chelsea Cafe", "10001", "French", "5.0", "1"));

        List<RestaurantSummary> results = processor.getBestRestaurantsByCuisine("  CENTRAL HARLEM ");

        assertEquals(3, results.size());
        assertEquals(Set.of("Bistro", "Cafe Rue", "Tacos"),
                results.stream().map(r -> r.restaurant).collect(Collectors.toSet()));
        assertTrue(results.stream().anyMatch(r -> r.restaurant.equals("Bistro")
                && r.street.equals("Broadway") && r.inspectionGrade.equals("A")));
    }

    @Test
    void returnsEmptyForAnUnknownNeighborhood() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", "4.8", "2"));

        assertTrue(processor.getBestRestaurantsByCuisine("Unknown").isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingNeighborhood(String neighborhood) {
        var processor = PhaseTwoTestData.processor();

        assertThrows(IllegalArgumentException.class, () -> processor.getBestRestaurantsByCuisine(neighborhood));
    }

    @Test
    void rejectsMissingCuisine() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "", "4.8", "2"));

        assertThrows(IllegalStateException.class, () -> processor.getBestRestaurantsByCuisine("Central Harlem"));
    }

    @Test
    void rejectsNullRating() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", null, "2"));

        assertThrows(IllegalStateException.class, () -> processor.getBestRestaurantsByCuisine("Central Harlem"));
    }

    @Test
    void rejectsMalformedRating() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", "NaN", "2"));

        assertThrows(IllegalStateException.class, () -> processor.getBestRestaurantsByCuisine("Central Harlem"));
    }
}
