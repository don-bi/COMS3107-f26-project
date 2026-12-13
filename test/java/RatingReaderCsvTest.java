import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import restaurant.common.Rating;
import restaurant.data.RatingReader;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RatingReaderCsvTest {
    @TempDir
    Path tempDir;

    @Test
    void readsCommasAndEscapedQuotesInsideQuotedFields() throws Exception {
        Path csv = tempDir.resolve("ratings.csv");
        Files.writeString(csv, "DBA,ZIPCODE,CUISINE DESCRIPTION,RATING,PRICE LEVEL\n"
                + "\"CAFE, \"\"THE ANNEX\"\"\",10027,\"Juice, Smoothies, Fruit Salads\",4.3,1\n");

        Rating rating = new RatingReader(csv.toString()).readRatings().get(0);

        assertEquals("CAFE, \"THE ANNEX\"", rating.restaurant);
        assertEquals("10027", rating.zip);
        assertEquals("Juice, Smoothies, Fruit Salads", rating.cuisine);
        assertEquals("4.3", rating.rating);
        assertEquals("1", rating.priceLevel);
    }
}
