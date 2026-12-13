import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import restaurant.common.Rating;

import static org.junit.jupiter.api.Assertions.*;

class GetRestaurantsByNeighborhoodAndCuisineTest {
    @Test
    void filtersByBothInputsAndSortsByName() {
        var processor = PhaseTwoTestData.processor(
                new Rating("z Cafe", "10027", "French", "4.1", "1"),
                new Rating("Bistro", "10030", "french", "4.8", "2"),
                new Rating("A Deli", "10027", "American", "4.8", "2"),
                new Rating("A Cafe", "10001", "French", "4.8", "3"));

        var results = processor.getRestaurantsByNeighborhoodAndCuisine(" central HARLEM ", " FRENCH ");

        assertEquals(List.of("Bistro", "z Cafe"), results.stream().map(r -> r.restaurant).toList());
        assertEquals("A", results.get(0).inspectionGrade);
    }

    @Test
    void returnsEmptyForAnUnmatchedCuisine() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", "4.8", "2"));

        assertTrue(processor.getRestaurantsByNeighborhoodAndCuisine("Central Harlem", "Thai").isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingCuisine(String cuisine) {
        var processor = PhaseTwoTestData.processor();

        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByNeighborhoodAndCuisine("Central Harlem", cuisine));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingNeighborhood(String neighborhood) {
        var processor = PhaseTwoTestData.processor();

        assertThrows(IllegalArgumentException.class,
                () -> processor.getRestaurantsByNeighborhoodAndCuisine(neighborhood, "French"));
    }
}
