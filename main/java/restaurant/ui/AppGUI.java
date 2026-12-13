package restaurant.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import restaurant.common.RestaurantSummary;
import restaurant.data.InspectionReader;
import restaurant.data.RatingReader;
import restaurant.data.ZipCodeReader;
import restaurant.processor.RestaurantProcessor;

public class AppGUI {
    private static final String INSPECTION = "Restaurant inspection";
    private static final String INFO = "Restaurant info";
    private static final String NEIGHBORHOOD = "Restaurants in neighborhood";
    private static final String NEIGHBORHOOD_AND_CUISINE = "Search by neighborhood and cuisine";
    private static final String BEST_BY_CUISINE = "Best restaurants by cuisine";
    private static final String BY_PRICE = "Restaurants by price level";
    private static final String BY_CUISINE = "Restaurants by cuisine";

    public static void main(String[] args) {
        try {
            RestaurantProcessor processor = new RestaurantProcessor(new RatingReader("ratings.csv"),
                    new InspectionReader("inspections.csv"), new ZipCodeReader("nyc-zip-codes.csv"));
            SwingUtilities.invokeLater(() -> show(processor));
        } catch (IllegalArgumentException | IllegalStateException e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Could not load restaurant data", JOptionPane.ERROR_MESSAGE));
        }
    }

    private static void show(RestaurantProcessor processor) {
        JFrame frame = new JFrame("NYC Restaurant Explorer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JComboBox<String> feature = new JComboBox<>(new String[]{
                INSPECTION, INFO, NEIGHBORHOOD, NEIGHBORHOOD_AND_CUISINE,
                BEST_BY_CUISINE, BY_PRICE, BY_CUISINE
        });
        JLabel queryLabel = new JLabel("Restaurant name");
        JTextField query = new JTextField(18);
        queryLabel.setLabelFor(query);
        JLabel cuisineLabel = new JLabel("Cuisine type");
        JTextField cuisine = new JTextField(18);
        cuisineLabel.setLabelFor(cuisine);
        JLabel priceLabel = new JLabel("Max price (1–4)");
        JTextField price = new JTextField(3);
        priceLabel.setLabelFor(price);
        JButton search = new JButton("Search");

        JPanel featureRow = new JPanel(new FlowLayout(FlowLayout.LEADING));
        JLabel featureLabel = new JLabel("Search by");
        featureLabel.setLabelFor(feature);
        featureRow.add(featureLabel);
        featureRow.add(feature);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEADING));
        searchRow.add(queryLabel);
        searchRow.add(query);
        searchRow.add(cuisineLabel);
        searchRow.add(cuisine);
        searchRow.add(priceLabel);
        searchRow.add(price);
        searchRow.add(search);

        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.add(featureRow);
        controls.add(searchRow);

        JTextArea results = new JTextArea(20, 72);
        results.setEditable(false);
        results.setLineWrap(true);
        results.setWrapStyleWord(true);
        results.getAccessibleContext().setAccessibleName("Search results");

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(controls, BorderLayout.NORTH);
        content.add(new JScrollPane(results), BorderLayout.CENTER);
        frame.setContentPane(content);

        Runnable updateFields = () -> {
            String selection = (String) feature.getSelectedItem();
            queryLabel.setText(switch (selection) {
                case INSPECTION, INFO -> "Restaurant name";
                case BY_CUISINE -> "Cuisine type";
                default -> "Neighborhood name";
            });
            boolean asksForCuisine = NEIGHBORHOOD_AND_CUISINE.equals(selection);
            cuisineLabel.setVisible(asksForCuisine);
            cuisine.setVisible(asksForCuisine);
            boolean asksForPrice = BY_PRICE.equals(selection);
            priceLabel.setVisible(asksForPrice);
            price.setVisible(asksForPrice);
            results.setText("");
        };
        feature.addItemListener(event -> {
            if (event.getStateChange() == ItemEvent.SELECTED) {
                updateFields.run();
            }
        });
        updateFields.run();

        search.addActionListener(event -> {
            String selection = (String) feature.getSelectedItem();
            try {
                int maxPrice = BY_PRICE.equals(selection) ? priceLevel(price.getText()) : 0;
                results.setText(search(processor, selection, query.getText().strip(),
                        cuisine.getText().strip(), maxPrice));
            } catch (IllegalArgumentException e) {
                results.setText(e.getMessage());
                price.requestFocusInWindow();
                price.selectAll();
            } catch (IllegalStateException e) {
                results.setText(e.getMessage());
            }
            results.setCaretPosition(0);
        });

        frame.getRootPane().setDefaultButton(search);
        frame.pack();
        frame.setMinimumSize(new Dimension(830, 340));
        frame.setSize(Math.max(850, frame.getWidth()), frame.getHeight());
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static int priceLevel(String input) {
        try {
            int price = Integer.parseInt(input.strip());
            if (price >= 1 && price <= 4) {
                return price;
            }
        } catch (NumberFormatException e) {
            // The same message applies to invalid text and out-of-range values.
        }
        throw new IllegalArgumentException("Invalid selection");
    }

    private static String search(RestaurantProcessor processor, String feature, String query,
                                 String cuisine, int price) {
        if (query.isBlank()) {
            return switch (feature) {
                case INSPECTION, INFO, NEIGHBORHOOD -> "No data found";
                default -> "No restaurants found";
            };
        }

        return switch (feature) {
            case INSPECTION -> processor.getInspectionForRestaurant(query)
                    .map(Object::toString).orElse("No data found");
            case INFO -> processor.getRestaurantInfo(query)
                    .map(RestaurantSummary::toString).orElse("No data found");
            case NEIGHBORHOOD -> format(processor.getRestaurantsInNeighborhood(query), "No data found");
            case NEIGHBORHOOD_AND_CUISINE -> cuisine.isBlank() ? "No restaurants found"
                    : format(processor.getRestaurantsByNeighborhoodAndCuisine(query, cuisine), "No restaurants found");
            case BEST_BY_CUISINE -> format(processor.getBestRestaurantsByCuisine(query), "No restaurants found");
            case BY_PRICE -> format(processor.getRestaurantsByPriceLevel(query, price), "No restaurants found");
            case BY_CUISINE -> {
                var neighborhoods = processor.getRestaurantsByCuisine(query);
                yield neighborhoods.isEmpty() ? "No restaurants found" : neighborhoods.entrySet().stream()
                        .map(entry -> entry.getKey() + "\n" + format(entry.getValue(), ""))
                        .collect(Collectors.joining("\n\n"));
            }
            default -> throw new IllegalArgumentException("Invalid selection");
        };
    }

    private static String format(List<RestaurantSummary> restaurants, String emptyMessage) {
        return restaurants.isEmpty() ? emptyMessage
                : restaurants.stream().map(RestaurantSummary::toString).collect(Collectors.joining("\n"));
    }
}
