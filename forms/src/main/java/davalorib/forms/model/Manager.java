package davalorib.forms.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Manager {

    // THE INSTANCE OF THE CLASS. NOTICE THE STATIC, very important
    private static Manager instance = null;

    // THE DATA WE NEED TO SHARE
    private List<Composer> composers = new ArrayList<>();
    private List<MusicalPiece> pieces = new ArrayList<>();

    // THE GETTER OF THE INSTANCE. NOTICE THE STATIC, very important
    public static synchronized Manager getInstance() {
        if (instance == null) {
            instance = new Manager();
        }
        return instance;
    }

    // THE PRIVATE CONSTRUCTOR
    private Manager() {
        initialize();
    }

    // AN AUXILIAR METHOD WE WILL USE TO THE INITIALIZATION OF THE DATA.
    /*
     * IN THE ASSESMENT, FIRST YOU WILL HARD CODE HERE THE COMPOSERS AND LATER YOU WILL REPLACE THAT
     * CODE FOR A MORE ELEGANT WAY TO INITIALIZE THE DATA THROUGH FILES AND PARSING
     */
    private void initialize() {

        List<String[]> composerData = CSVUtil.readCSV("src/main/resources/data/csv/composers.csv");
        List<String[]> piecesData = CSVUtil.readCSV("src/main/resources/data/csv/pieces.csv");

        // utilizo streams para crear las piezas musicales
        pieces = piecesData.stream().filter(p -> p.length >= 7 && !p[0].trim().isEmpty()) // filtro
                                                                                          // líneas
                                                                                          // válidas
                .map(p -> {
                    List<String> alternativeNames =
                            p[5].isEmpty() ? new ArrayList<>() : List.of(p[5].split("\\|"));

                    return new MusicalPiece(p[0], // title
                            p[1], // composerName
                            Integer.parseInt(p[2]), // year
                            p[3], // genre
                            Instrumentation.valueOf(p[4]), // instrumentation
                            alternativeNames, // alternativeNames
                            p[6] // link
                    );
                }).collect(Collectors.toList());

        // ordeno las piezas por nombre usando Collections.sort
        Collections.sort(pieces,
                Comparator.comparing(MusicalPiece::title, String.CASE_INSENSITIVE_ORDER));

        // utilizo streams para crear los compositores
        composers = composerData.stream().filter(composer -> composer.length >= 9) // filtro líneas
                                                                                   // con datos
                                                                                   // completos
                .map(composer -> {
                    // filtro las piezas de cada compositor usando streams
                    List<MusicalPiece> composerPieces = pieces.stream()
                            .filter(piece -> piece.composerName().equals(composer[0]))
                            .collect(Collectors.toList());

                    List<String> photos = composer[8].isEmpty() ? new ArrayList<>()
                            : List.of(composer[8].split("\\|"));

                    return new Composer(composer[0], composer[1], composer[2],
                            LocalDate.parse(composer[3]),
                            composer[4].isEmpty() ? null : LocalDate.parse(composer[4]),
                            composer[5], composer[6], composer[7].isEmpty() ? null : composer[7],
                            photos, composerPieces);
                }).collect(Collectors.toList());

        // ordeno los compositores por nombre usando Collections.sort
        Collections.sort(composers,
                Comparator.comparing(Composer::stageName, String.CASE_INSENSITIVE_ORDER));
    }

    // GETTER OF THE DATA WE NEED TO SHARE AMONG THE CLASSES
    public List<Composer> getComposers() {
        return composers;
    }

    public List<MusicalPiece> getPieces() {
        return pieces;
    }

    public Composer findComposer(String name) {
        return composers.stream().filter(c -> c.stageName().equalsIgnoreCase(name)).findFirst()
                .orElse(null);
    }

    /**
     * adds a new composer to the collection and saves all composers to the CSV file
     *
     * @param composer the composer to add
     * @return true if the composer was added successfully, false if a composer with the same stage
     *         name already exists
     */
    public boolean addComposer(Composer composer) {
        if (findComposer(composer.stageName()) != null)
            return false;

        composers.add(composer);
        saveComposersToCSV();
        reloadData();

        return true;
    }

    /**
     * removes a composer by stage name
     *
     * @param stageName the stage name of the composer to remove
     * @return true if the composer was removed, false if not found
     */
    public boolean removeComposer(String stageName) {
        boolean removed = composers.removeIf(c -> c.stageName().equals(stageName));
        if (removed) {
            saveComposersToCSV();
            reloadData();
        }
        return removed;
    }

    /**
     * saves all composers to the CSV file
     */
    private void saveComposersToCSV() {
        CSVUtil.writeComposers("src/main/resources/data/csv/composers.csv", composers);
    }

    /**
     * Reloads all data from CSV files
     */
    public void reloadData() {
        composers.clear();
        pieces.clear();
        initialize();
    }

    /**
     * Adds a new musical piece to the collection and saves all pieces to the CSV file
     *
     * @param piece the musical piece to add
     * @return true if the piece was added successfully
     */
    public boolean addMusicalPiece(MusicalPiece piece) {
        pieces.add(piece);
        savePiecesToCSV();

        // Reload data to ensure consistency and make the new piece immediately available
        reloadData();

        return true;
    }

    /**
     * removes a musical piece by title
     *
     * @param title the title of the musical piece to remove
     * @return true if the piece was removed, false if not found
     */
    public boolean removeMusicalPiece(String title) {
        boolean removed = pieces.removeIf(p -> p.title().equals(title));
        if (removed) {
            savePiecesToCSV();
            reloadData();
        }
        return removed;
    }

    /**
     * finds a musical piece by title
     *
     * @param title the title of the musical piece to find
     * @return the musical piece if found, null otherwise
     */
    public MusicalPiece findMusicalPiece(String title) {
        return pieces.stream().filter(p -> p.title().equals(title)).findFirst().orElse(null);
    }

    /**
     * Saves all musical pieces to the CSV file
     */
    private void savePiecesToCSV() {
        CSVUtil.writePieces("src/main/resources/data/csv/pieces.csv", pieces);
    }

    /**
     * obtiene todos los compositores ordenados por nombre usando functional programming
     *
     * @return lista de compositores ordenada por nombre
     */
    public List<Composer> getComposersSortedByName() {
        return composers.stream()
                .sorted(Comparator.comparing(Composer::stageName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * obtiene todos los compositores de una nacionalidad específica usando functional programming
     *
     * @param nationality la nacionalidad a filtrar
     * @return lista de compositores filtrada y ordenada
     */
    public List<Composer> getComposersByNationality(String nationality) {
        return composers.stream().filter(c -> c.nationality().equalsIgnoreCase(nationality))
                .sorted(Comparator.comparing(Composer::birthDate)).collect(Collectors.toList());
    }

    /**
     * obtiene todas las piezas musicales usando flatMap para extraerlas de los compositores
     *
     * @return lista de todas las piezas musicales
     */
    public List<MusicalPiece> getAllMusicalPiecesFromComposers() {
        return composers.stream().flatMap(composer -> composer.pieces().stream())
                .sorted(Comparator.comparing(MusicalPiece::title, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * obtiene las piezas de un compositor específico usando functional programming
     *
     * @param composerName el nombre del compositor
     * @return lista de piezas del compositor
     */
    public List<MusicalPiece> getPiecesByComposer(String composerName) {
        return pieces.stream().filter(piece -> piece.composerName().equalsIgnoreCase(composerName))
                .sorted(Comparator.comparing(MusicalPiece::title, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * cuenta el número de compositores por nacionalidad usando functional programming
     *
     * @return mapa con las nacionalidades y el número de compositores
     */
    public java.util.Map<String, Long> getComposerCountByNationality() {
        return composers.stream()
                .collect(Collectors.groupingBy(Composer::nationality, Collectors.counting()));
    }

    /**
     * busca compositores por nombre parcial usando expresiones regulares case-insensitive utiliza
     * pattern.quote para escapar caracteres especiales de regex permite búsquedas parciales como
     * "bach" para encontrar "johann sebastian bach" o "han" para encontrar tanto "hans zimmer" como
     * "johann sebastian bach"
     *
     * @param buscar el término de búsqueda parcial (puede contener mayúsculas o minúsculas)
     * @return lista de compositores que coinciden con el patrón, ordenada alfabéticamente
     */
    public List<Composer> searchComposersByName(String buscar) {
        if (buscar == null || buscar.trim().isEmpty()) {
            return new ArrayList<>();
        }

        // creo el patrón regex case-insensitive que busca el término en cualquier parte del nombre
        // pattern.quote escapa caracteres especiales para evitar interpretación como regex
        String regexPattern = ".*" + Pattern.quote(buscar.trim()) + ".*";
        Pattern pattern = Pattern.compile(regexPattern, Pattern.CASE_INSENSITIVE);

        return composers.stream()
                .filter(composer -> pattern.matcher(composer.stageName()).matches())
                .sorted(Comparator.comparing(Composer::stageName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * busca piezas musicales por título parcial usando expresiones regulares case-insensitive
     * utiliza pattern.quote para escapar caracteres especiales de regex permite búsquedas parciales
     * como "sonata" para encontrar "piano sonata no. 14" también busca en los títulos alternativos
     * de las piezas
     *
     * @param searchTerm el término de búsqueda parcial (puede contener mayúsculas o minúsculas)
     * @return lista de piezas musicales que coinciden con el patrón, ordenada alfabéticamente
     */
    public List<MusicalPiece> searchMusicalPiecesByName(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return new ArrayList<>();
        }

        // creo el patrón regex case-insensitive que busca el término en cualquier parte del título
        String regexPattern = ".*" + Pattern.quote(searchTerm.trim()) + ".*";
        Pattern pattern = Pattern.compile(regexPattern, Pattern.CASE_INSENSITIVE);

        return pieces.stream().filter(piece -> {
            // busco en el título principal
            boolean matchesTitle = pattern.matcher(piece.title()).matches();

            // busco en los títulos alternativos
            boolean matchesAlternativeNames = piece.alternativeNames().stream()
                    .anyMatch(altName -> pattern.matcher(altName).matches());

            return matchesTitle || matchesAlternativeNames;
        }).sorted(Comparator.comparing(MusicalPiece::title, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

}
