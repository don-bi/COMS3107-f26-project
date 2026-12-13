package restaurant.processor;

import restaurant.common.Inspection;
import restaurant.common.Rating;
import restaurant.common.RestaurantSummary;
import restaurant.common.ZipCode;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;

import java.math.BigDecimal;
import java.util.*;


public class RestaurantProcessor {

    protected final List<Rating> ratings;
    protected final List<Inspection> inspections;
    protected final List<ZipCode> zipCodes;

    public RestaurantProcessor(RatingReader ratingReader,
                               InspectionReader inspectionReader,
                               ZipCodeReader zipCodeReader) {
        Objects.requireNonNull(ratingReader, "ratingReader must not be null");
        Objects.requireNonNull(inspectionReader, "inspectionReader must not be null");
        Objects.requireNonNull(zipCodeReader, "zipCodeReader must not be null");

        // Load each file once; unmodifiable so callers can't change our data.
        this.ratings = Collections.unmodifiableList(ratingReader.readRatings());
        this.inspections = Collections.unmodifiableList(inspectionReader.readInspections());
        this.zipCodes = Collections.unmodifiableList(zipCodeReader.readZipCodes());
    }



    public List<RestaurantSummary> getBestRestaurantsByCuisine(String neighborhood) {
        Map<String, List<RestaurantSummary>> bestByCuisine = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (RestaurantSummary restaurant : getRestaurantsInNeighborhood(neighborhood)) {
            if (restaurant.cuisine == null || restaurant.cuisine.isBlank() || restaurant.rating == null) {
                throw new IllegalStateException("Missing cuisine or rating for " + restaurant.restaurant);
            }

            BigDecimal rating;
            try {
                rating = new BigDecimal(restaurant.rating.strip());
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Invalid rating for " + restaurant.restaurant, e);
            }

            List<RestaurantSummary> best = bestByCuisine.computeIfAbsent(restaurant.cuisine.strip(), key -> new ArrayList<>());
            int comparison = best.isEmpty() ? 1 : rating.compareTo(new BigDecimal(best.get(0).rating.strip()));
            if (comparison > 0) {
                best.clear();
            }
            if (comparison >= 0) {
                best.add(restaurant);
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        bestByCuisine.values().forEach(results::addAll);
        return results;
    }

    public List<RestaurantSummary> getRestaurantsByPriceLevel(String neighborhood, int maxPriceLevel) {
        if (maxPriceLevel < 1 || maxPriceLevel > 4) {
            throw new IllegalArgumentException("Price level must be between 1 and 4.");
        }

        Map<Integer, List<RestaurantSummary>> byPrice = new TreeMap<>(Comparator.reverseOrder());
        for (RestaurantSummary restaurant : getRestaurantsInNeighborhood(neighborhood)) {
            int price = switch (restaurant.priceLevel == null ? "" : restaurant.priceLevel.strip()) {
                case "1", "$" -> 1;
                case "2", "$$" -> 2;
                case "3", "$$$" -> 3;
                case "4", "$$$$" -> 4;
                default -> throw new IllegalStateException("Invalid price level for " + restaurant.restaurant);
            };
            if (price <= maxPriceLevel) {
                byPrice.computeIfAbsent(price, key -> new ArrayList<>()).add(restaurant);
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        byPrice.values().forEach(results::addAll);
        return results;
    }

    public List<RestaurantSummary> getRestaurantsByNeighborhoodAndCuisine(String neighborhood, String cuisine) {
        requireNonBlank(cuisine, "Cuisine");
        return getRestaurantsInNeighborhood(neighborhood).stream()
                .filter(restaurant -> sameText(restaurant.cuisine, cuisine))
                .toList();
    }

    public Map<String, List<RestaurantSummary>> getRestaurantsByCuisine(String cuisine) {
        requireNonBlank(cuisine, "Cuisine");

        Map<String, String> neighborhoodByZip = new HashMap<>();
        for (ZipCode zipCode : zipCodes) {
            neighborhoodByZip.putIfAbsent(zipCode.zip.trim(), zipCode.neighborhood.trim());
        }

        Map<String, List<RestaurantSummary>> results = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Rating rating : ratings) {
            if (sameText(rating.cuisine, cuisine)) {
                String zip = rating.zip == null ? "" : rating.zip.trim();
                String neighborhood = neighborhoodByZip.getOrDefault(zip, "Unknown neighborhood");
                results.computeIfAbsent(neighborhood, key -> new ArrayList<>()).add(buildSummary(rating));
            }
        }

        for (List<RestaurantSummary> restaurants : results.values()) {
            restaurants.sort(Comparator.comparing(r -> r.restaurant, String.CASE_INSENSITIVE_ORDER));
        }
        return results;
    }

    public Optional<Inspection> getInspectionForRestaurant(String dba) {
        requireNonBlank(dba, "Restaurant name");
        String name = dba.strip();
        for (Inspection inspection : inspections) {
            if (inspection.restaurant != null && name.equalsIgnoreCase(inspection.restaurant.strip())) {
                return Optional.of(inspection);
            }
        }
        return Optional.empty();
    }

    public Optional<RestaurantSummary> getRestaurantInfo(String dba) {
        requireNonBlank(dba, "Restaurant name");
        String name = dba.strip();
        for (Rating rating : ratings) {
            if (rating.restaurant != null && name.equalsIgnoreCase(rating.restaurant.strip())) {
                return Optional.of(buildSummary(rating));
            }
        }
        return Optional.empty();
    }


    public List<RestaurantSummary> getRestaurantsInNeighborhood(String neighborhood) {
        requireNonBlank(neighborhood, "Neighborhood");

        Set<String> zipsInNeighborhood = new HashSet<>();
        for (ZipCode z : zipCodes) {
            // System.out.println(z.neighborhood);
            if (sameText(z.neighborhood, neighborhood)) {
                zipsInNeighborhood.add(z.zip.trim());
            }
        }

        List<RestaurantSummary> results = new ArrayList<>();
        for (Rating r : ratings) {
            if (r.zip != null && zipsInNeighborhood.contains(r.zip.trim())) {
                results.add(buildSummary(r));
            }
        }

        results.sort((a, b) -> a.restaurant.compareToIgnoreCase(b.restaurant));
        return results;
    }

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    /** Joins a rating with its inspection (matched by restaurant name). */
    RestaurantSummary buildSummary(Rating r) {
        Optional<Inspection> inspection = Optional.empty();//findInspection(r.restaurant);
        for (Inspection in : inspections) {
            if (sameText(in.restaurant, r.restaurant)) {
                inspection = Optional.of(in);
                break;
            }
        }

        // A restaurant in ratings.csv might still be missing from inspections.csv.
        String street = inspection.map(i -> i.street).orElse("N/A");
        String grade = inspection.map(i -> i.grade).orElse("N/A");
        String score = inspection.map(i -> i.score).orElse("N/A");

        return new RestaurantSummary(
                r.restaurant, street, r.zip, r.cuisine, r.rating, r.priceLevel, grade, score);
    }

    static boolean sameText(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim()); // remove white space and case sensitivity
    }

    private static void requireNonBlank(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be empty.");
        }
    }
}
