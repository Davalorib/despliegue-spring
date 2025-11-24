package davalorib.forms.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import jakarta.validation.constraints.*;

/**
 * Form data transfer object for musical piece data Handles the conversion between form fields and
 * MusicalPiece record
 */
public class MusicalPieceForm {

    private String originalTitle; // para identificar la pieza original en ediciones

    @NotEmpty(message = "el título no puede estar vacío")
    @Size(min = 1, max = 200, message = "el título debe tener entre 1 y 200 caracteres")
    private String title;

    private String composerName;

    @NotNull(message = "el año es obligatorio")
    @Min(value = 1000, message = "el año debe ser posterior al año 1000")
    @Max(value = 2030, message = "el año no puede ser posterior a 2030")
    private Integer year;

    @NotEmpty(message = "el género no puede estar vacío")
    @Size(min = 2, max = 50, message = "el género debe tener entre 2 y 50 caracteres")
    private String genre;

    @NotNull(message = "debe seleccionar una instrumentación")
    private Instrumentation instrumentation;

    private String alternativeNamesString;

    private String link;

    // campos para manejar compositores nuevos
    private boolean createNewComposer = false;
    private String newComposerName;

    public MusicalPieceForm() {}

    public MusicalPieceForm(MusicalPiece piece) {
        this.originalTitle = piece.title();
        this.title = piece.title();
        this.composerName = piece.composerName();
        this.year = piece.year();
        this.genre = piece.genre();
        this.instrumentation = piece.instrumentation();
        this.alternativeNamesString =
                piece.alternativeNames() != null ? String.join("|", piece.alternativeNames()) : "";
        this.link = piece.link();
    }

    /**
     * Converts this form object to a MusicalPiece record
     *
     * @return MusicalPiece record
     */
    public MusicalPiece toMusicalPiece() {
        List<String> alternativeNamesList = new ArrayList<>();
        if (alternativeNamesString != null && !alternativeNamesString.trim().isEmpty()) {
            alternativeNamesList = Arrays.asList(alternativeNamesString.split("\\|"));
        }

        String effectiveComposerName = getEffectiveComposerName();
        return new MusicalPiece(title, effectiveComposerName, year, genre, instrumentation,
                alternativeNamesList, link);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getComposerName() {
        return composerName;
    }

    public void setComposerName(String composerName) {
        this.composerName = composerName;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Instrumentation getInstrumentation() {
        return instrumentation;
    }

    public void setInstrumentation(Instrumentation instrumentation) {
        this.instrumentation = instrumentation;
    }

    public String getAlternativeNamesString() {
        return alternativeNamesString;
    }

    public void setAlternativeNamesString(String alternativeNamesString) {
        this.alternativeNamesString = alternativeNamesString;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public void setOriginalTitle(String originalTitle) {
        this.originalTitle = originalTitle;
    }

    public boolean isCreateNewComposer() {
        return createNewComposer;
    }

    public void setCreateNewComposer(boolean createNewComposer) {
        this.createNewComposer = createNewComposer;
    }

    public String getNewComposerName() {
        return newComposerName;
    }

    public void setNewComposerName(String newComposerName) {
        this.newComposerName = newComposerName;
    }

    /**
     * valida que se haya proporcionado o un compositor existente o un nombre para compositor nuevo
     *
     * @return true si la validación es correcta
     */
    public boolean isComposerSelectionValid() {
        if (createNewComposer) {
            return newComposerName != null && !newComposerName.trim().isEmpty();
        } else {
            return composerName != null && !composerName.trim().isEmpty();
        }
    }

    /**
     * obtiene el nombre del compositor para usar en la pieza musical
     *
     * @return el nombre del compositor (existente o nuevo)
     */
    public String getEffectiveComposerName() {
        return createNewComposer ? newComposerName : composerName;
    }
}
