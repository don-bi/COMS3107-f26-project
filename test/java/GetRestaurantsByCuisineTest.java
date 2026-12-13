import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import restaurant.common.Rating;

import static org.junit.jupiter.api.Assertions.*;

class GetRestaurantsByCuisineTest {
    @Test
    void sortsNeighborhoodsAndEachNeighborhoodsRestaurants() {
        var processor = PhaseTwoTestData.processor(
                new Rating("z Cafe", "10027", "French", "4.1", "1"),
                new Rating("Cafe Chelsea", "10001", " French ", "4.4", "2"),
                new Rating("Bistro", " 10030 ", "french", "4.8", "2"),
                new Rating("A Deli", "10027", "American", "4.8", "2"));

        var results = processor.getRestaurantsByCuisine(" FrEnCh ");

        assertEquals(List.of("Central Harlem", "Chelsea"), new ArrayList<>(results.keySet()));
        assertEquals(List.of("Bistro", "z Cafe"),
                results.get("Central Harlem").stream().map(r -> r.restaurant).toList());
        assertEquals(List.of("Cafe Chelsea"), results.get("Chelsea").stream().map(r -> r.restaurant).toList());
        assertEquals("A", results.get("Central Harlem").get(0).inspectionGrade);
    }

    @Test
    void keepsRestaurantsWhoseZipHasNoNeighborhood() {
        var processor = PhaseTwoTestData.processor(
                new Rating("Airport Cafe", "11430", "French", "4.1", "1"),
                new Rating("Cafe With No Zip", null, "French", "4.3", "1"));

        var results = processor.getRestaurantsByCuisine("French");

        assertEquals(List.of("Unknown neighborhood"), new ArrayList<>(results.keySet()));
        assertEquals(List.of("Airport Cafe", "Cafe With No Zip"),
                results.get("Unknown neighborhood").stream().map(r -> r.restaurant).toList());
    }

    @Test
    void returnsEmptyForUnmatchedCuisine() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", "4.8", "2"));

        assertTrue(processor.getRestaurantsByCuisine("Thai").isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingCuisine(String cuisine) {
        var processor = PhaseTwoTestData.processor();

        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByCuisine(cuisine));
    }
}
