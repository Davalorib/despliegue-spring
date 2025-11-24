package davalorib.forms.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * utility class for reading and writing CSV files
 */
public class CSVUtil {

    public static List<String[]> readCSV(String path) {
        List<String[]> data = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                String[] fields = line.split(",", -1);
                data.add(fields);
            }
        } catch (Exception e) {
            System.err.println("Error reading CSV: " + e.getMessage());
            e.printStackTrace();
        }

        return data;
    }

    /**
     * writes all composers to the CSV file, overwriting existing content
     *
     * @param path the path to the CSV file
     * @param composers the list of composers to write
     */
    public static void writeComposers(String path, List<Composer> composers) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, false))) {
            bw.write(
                    "stageName,realName,biography,birthDate,deathDate,nationality,birthPlace,deathPlace,photos");
            bw.newLine();

            for (Composer composer : composers) {
                StringBuilder line = new StringBuilder();

                line.append(composer.stageName()).append(",");
                line.append(composer.realName()).append(",");
                line.append(composer.biography()).append(",");
                line.append(composer.birthDate().toString()).append(",");
                line.append(composer.deathDate() != null ? composer.deathDate().toString() : "")
                        .append(",");
                line.append(composer.nationality()).append(",");
                line.append(composer.birthPlace()).append(",");
                line.append(composer.deathPlace() != null ? composer.deathPlace() : "").append(",");
                line.append(String.join("|", composer.photos()));

                bw.write(line.toString());
                bw.newLine();
            }

        } catch (IOException e) {
            System.err.println("Error writing to CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * writes all musical pieces to the CSV file, overwriting existing content
     *
     * @param path the path to the CSV file
     * @param pieces the list of musical pieces to write
     */
    public static void writePieces(String path, List<MusicalPiece> pieces) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, false))) {
            bw.write("title,composerName,year,genre,instrumentation,alternativeNames,link");
            bw.newLine();

            for (MusicalPiece piece : pieces) {
                StringBuilder line = new StringBuilder();

                line.append(piece.title()).append(",");
                line.append(piece.composerName()).append(",");
                line.append(piece.year()).append(",");
                line.append(piece.genre()).append(",");
                line.append(piece.instrumentation().name()).append(",");
                line.append(String.join("|", piece.alternativeNames())).append(",");
                line.append(piece.link());

                bw.write(line.toString());
                bw.newLine();
            }

        } catch (IOException e) {
            System.err.println("Error writing pieces to CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
