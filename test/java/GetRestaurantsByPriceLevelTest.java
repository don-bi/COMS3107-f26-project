import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;

import static org.junit.jupiter.api.Assertions.*;

class GetRestaurantsByPriceLevelTest {
    @Test
    void includesTheMaximumAndSortsByDescendingPrice() {
        var processor = PhaseTwoTestData.processor(
                new Rating("A Cafe", "10027", "French", "4.1", "1"),
                new Rating("Bistro", "10027", "French", "4.8", "3"),
                new Rating("Cafe Rue", "10030", "French", "4.8", "$$"),
                new Rating("Deli", "10027", "French", "4.7", "$$$"),
                new Rating("Tacos", "10030", "Mexican", "3.9", "4"),
                new Rating("Chelsea Cafe", "10001", "French", "5.0", "2"));

        List<RestaurantSummary> results = processor.getRestaurantsByPriceLevel("  CENTRAL HARLEM ", 3);

        assertEquals(List.of("Bistro", "Deli", "Cafe Rue", "A Cafe"),
                results.stream().map(r -> r.restaurant).toList());
    }

    @Test
    void acceptsTheMinimumPrice() {
        var processor = PhaseTwoTestData.processor(
                new Rating("A Cafe", "10027", "French", "4.1", "$"),
                new Rating("Bistro", "10027", "French", "4.8", "2"));

        List<RestaurantSummary> results = processor.getRestaurantsByPriceLevel("Central Harlem", 1);

        assertEquals(List.of("A Cafe"), results.stream().map(r -> r.restaurant).toList());
    }

    @Test
    void acceptsTheHighestPrice() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", "4.8", "$$$$"));

        List<RestaurantSummary> results = processor.getRestaurantsByPriceLevel("Central Harlem", 4);

        assertEquals(List.of("Bistro"), results.stream().map(r -> r.restaurant).toList());
    }

    @Test
    void returnsEmptyWhenAllRestaurantsAreOverTheMaximum() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", "4.8", "2"));

        assertTrue(processor.getRestaurantsByPriceLevel("Central Harlem", 1).isEmpty());
    }

    @Test
    void returnsEmptyForAnUnknownNeighborhood() {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", "4.8", "2"));

        assertTrue(processor.getRestaurantsByPriceLevel("Unknown", 2).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    void rejectsOutOfRangePrices(int price) {
        var processor = PhaseTwoTestData.processor();

        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByPriceLevel("Central Harlem", price));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingNeighborhood(String neighborhood) {
        var processor = PhaseTwoTestData.processor();

        assertThrows(IllegalArgumentException.class, () -> processor.getRestaurantsByPriceLevel(neighborhood, 2));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"5", "unknown"})
    void rejectsInvalidStoredPrices(String price) {
        var processor = PhaseTwoTestData.processor(new Rating("Bistro", "10027", "French", "4.8", price));

        assertThrows(IllegalStateException.class, () -> processor.getRestaurantsByPriceLevel("Central Harlem", 4));
    }
}
