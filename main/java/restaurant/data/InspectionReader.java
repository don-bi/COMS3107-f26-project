package restaurant.data;

import restaurant.common.Inspection;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InspectionReader {
    protected String filename;

    public InspectionReader(String filename){
        this.filename = filename;
    }

    public List<Inspection> readInspections(){
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("File name is not valid.");

        List<Inspection> inspections = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(filename))) {

            String header = scanner.nextLine();
            String[] tok = splitCsvLine(header, -1);

            int restaurantIndex = -1;
            int boroughIndex = -1;
            int streetIndex = -1;
            int zipIndex = -1;
            int violationIndex = -1;
            int flagIndex = -1;
            int scoreIndex = -1;
            int gradeIndex = -1;
            int gradeDateIndex = -1;

            for (int i = 0; i < tok.length; i++) {
                if (tok[i].equals("DBA")) {
                    restaurantIndex = i;
                } else if (tok[i].equals("BORO")) {
                    boroughIndex = i;
                } else if (tok[i].equals("STREET")) {
                    streetIndex = i;
                } else if (tok[i].equals("ZIPCODE")) {
                    zipIndex = i;
                } else if (tok[i].equals("VIOLATION DESCRIPTION")) {
                    violationIndex = i;
                } else if (tok[i].equals("CRITICAL FLAG")) {
                    flagIndex = i;
                } else if (tok[i].equals("SCORE")) {
                    scoreIndex = i;
                } else if (tok[i].equals("GRADE")) {
                    gradeIndex = i;
                } else if (tok[i].equals("GRADE DATE")) {
                    gradeDateIndex = i;
                }
            }

            if (restaurantIndex < 0 || boroughIndex < 0 || streetIndex < 0 || zipIndex < 0 ||
                    violationIndex < 0 || flagIndex < 0 || scoreIndex < 0 || gradeIndex < 0 || gradeDateIndex < 0) {
                throw new IllegalStateException("CSV header is missing required columns.");
            }

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                tok = splitCsvLine(line, -1);

                if (tok.length <= restaurantIndex || tok.length <= boroughIndex || tok.length <= streetIndex || tok.length <= zipIndex ||
                        tok.length <= violationIndex || tok.length <= flagIndex || tok.length <= scoreIndex ||
                        tok.length <= gradeIndex || tok.length <= gradeDateIndex) {
                    continue;
                }

                Inspection inspection = new Inspection(
                        tok[restaurantIndex],
                        tok[boroughIndex],
                        tok[streetIndex],
                        tok[zipIndex],
                        tok[violationIndex],
                        tok[flagIndex],
                        tok[scoreIndex],
                        tok[gradeIndex],
                        tok[gradeDateIndex]
                );

                inspections.add(inspection);
            }

        } catch (FileNotFoundException e){
            throw new IllegalStateException("File not found: " + filename);
        }

        return inspections;
    }

    // Splits on commas that are not inside double quotes (violation descriptions often contain commas).
    // Use -1 to keep trailing empty fields, or 0 to drop them.
    // Each field is trimmed and has its surrounding quotes removed.
    static String[] splitCsvLine(String line, int limit) {
        String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", limit);
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i].trim();
            if (p.length() >= 2 && p.startsWith("\"") && p.endsWith("\"")) {
                p = p.substring(1, p.length() - 1).replace("\"\"", "\"").trim();
            }
            parts[i] = p;
        }
        return parts;
    }
}
