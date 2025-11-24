package davalorib.forms.model;

import java.util.List;

/**
 * represents a musical piece with its details
 *
 * @param title the title of the piece
 * @param composerName the stage name of the composer
 * @param year the year of composition
 * @param genre the genre of the piece
 * @param instrumentation the type of instrumentation
 * @param alternativeNames list of alternative names for the piece
 * @param link a link to listen or view more about the piece
 */
public record MusicalPiece(String title, String composerName, int year, String genre,
        Instrumentation instrumentation, List<String> alternativeNames, String link) {
}
