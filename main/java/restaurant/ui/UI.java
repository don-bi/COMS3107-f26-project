package restaurant.ui;

import restaurant.common.Inspection;
import restaurant.common.RestaurantSummary;
import restaurant.processor.RestaurantProcessor;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UI {
    private RestaurantProcessor processor;

    public UI(RestaurantProcessor rp){
        this.processor = rp;
    }

    public void doInspectionForRestaurant(Scanner scanner){
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        Optional<Inspection> inspection = name.isBlank() ? Optional.empty() : processor.getInspectionForRestaurant(name);

        if (inspection.isPresent()) {
            System.out.println(inspection.get());
        } else {
            System.out.println("No data found");
        }
    }

    public void doRestaurantInfo(Scanner scanner){
        System.out.println("Enter a restaurant name: ");
        String name = scanner.nextLine().trim();
        Optional<RestaurantSummary> summary = name.isBlank() ? Optional.empty() : processor.getRestaurantInfo(name);
        System.out.println(summary.map(RestaurantSummary::toString).orElse("No data found"));
    }

    public void doRestaurantsInNeighborhood(Scanner scanner){
        System.out.println("Enter a neighborhood name: ");
        String name = scanner.nextLine().trim();
        List<RestaurantSummary> list = name.isBlank() ? List.of() : processor.getRestaurantsInNeighborhood(name);

        if (list.isEmpty()) {
            System.out.println("No data found");
        } else {
            list.forEach(r -> System.out.println(r));
        }
    }

    public void showMenu(){
        System.out.println("1: Show inspection for restaurant\n2: Show restaurant info\n3: Get restaurants in neighborhood\n0: Exit");
    }

    public void start() {

        Scanner scanner = new Scanner(System.in);
        while (true){
            showMenu();
            System.out.println("Hello! Please select an option: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> doInspectionForRestaurant(scanner);
                case "2" -> doRestaurantInfo(scanner);
                case "3" -> doRestaurantsInNeighborhood(scanner);
                case "0" -> { return; }
                default -> System.out.println("Invalid selection");
            }
        }

    }
}

