import java.util.List;

import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

final class PhaseTwoTestData {
    static RestaurantProcessor processor(Rating... ratings) {
        RatingReader ratingReader = new RatingReader("unused.csv") {
            @Override
            public List<Rating> readRatings() {
                return List.of(ratings);
            }
        };
        InspectionReader inspectionReader = new InspectionReader("unused.csv") {
            @Override
            public List<Inspection> readInspections() {
                return List.of(new Inspection("Bistro", "Manhattan", "Broadway", "10027",
                        "", "", "9", "A", ""));
            }
        };
        ZipCodeReader zipCodeReader = new ZipCodeReader("unused.csv") {
            @Override
            public List<ZipCode> readZipCodes() {
                return List.of(new ZipCode("Manhattan", "Central Harlem", "10027"),
                        new ZipCode("Manhattan", "Central Harlem", "10030"),
                        new ZipCode("Manhattan", "Chelsea", "10001"));
            }
        };
        return new RestaurantProcessor(ratingReader, inspectionReader, zipCodeReader);
    }
}
