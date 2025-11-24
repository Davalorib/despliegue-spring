package davalorib.forms.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

/**
 * form data transfer object for composer data Handles the conversion between form fields and
 * Composer record
 */
public class ComposerForm {

    private String originalStageName; // para identificar el composer original en ediciones

    @NotEmpty(message = "el nombre artístico no puede estar vacío")
    @Size(min = 2, max = 100, message = "el nombre artístico debe tener entre 2 y 100 caracteres")
    private String stageName;

    @Size(max = 100, message = "el nombre real no puede superar los 100 caracteres")
    private String realName;

    @Size(max = 1000, message = "la biografía no puede superar los 1000 caracteres")
    private String biography;

    @NotNull(message = "la fecha de nacimiento es obligatoria")
    @Past(message = "la fecha de nacimiento debe ser anterior a hoy")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate deathDate;

    @NotEmpty(message = "la nacionalidad no puede estar vacía")
    @Size(min = 2, max = 50, message = "la nacionalidad debe tener entre 2 y 50 caracteres")
    private String nationality;

    @Size(max = 100, message = "el lugar de nacimiento no puede superar los 100 caracteres")
    private String birthPlace;

    @Size(max = 100, message = "el lugar de muerte no puede superar los 100 caracteres")
    private String deathPlace;

    private String photosString;

    public ComposerForm() {}

    public ComposerForm(Composer composer) {
        this.originalStageName = composer.stageName();
        this.stageName = composer.stageName();
        this.realName = composer.realName();
        this.biography = composer.biography();
        this.birthDate = composer.birthDate();
        this.deathDate = composer.deathDate();
        this.nationality = composer.nationality();
        this.birthPlace = composer.birthPlace();
        this.deathPlace = composer.deathPlace();
        this.photosString = composer.photos() != null ? String.join("|", composer.photos()) : "";
    }

    /**
     * converts this form object to a Composer implements the logic that if no real name is
     * provided, uses stage name and if no stage name is provided, uses real name (copying the
     * value)
     *
     * @return Composer record
     */
    public Composer toComposer() {
        List<String> photosList = new ArrayList<>();
        if (photosString != null && !photosString.trim().isEmpty()) {
            photosList = Arrays.asList(photosString.split("\\|"));
        }

        // si no se especifica nombre real, usar el nombre artístico
        String finalRealName =
                (realName == null || realName.trim().isEmpty()) ? stageName : realName;

        // si no se especifica nombre artístico, usar el nombre real
        String finalStageName =
                (stageName == null || stageName.trim().isEmpty()) ? finalRealName : stageName;

        return new Composer(finalStageName, finalRealName, biography, birthDate, deathDate,
                nationality, birthPlace, deathPlace, photosList, new ArrayList<>());
    }

    public String getStageName() {
        return stageName;
    }

    public void setStageName(String stageName) {
        this.stageName = stageName;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public LocalDate getDeathDate() {
        return deathDate;
    }

    public void setDeathDate(LocalDate deathDate) {
        this.deathDate = deathDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getBirthPlace() {
        return birthPlace;
    }

    public void setBirthPlace(String birthPlace) {
        this.birthPlace = birthPlace;
    }

    public String getDeathPlace() {
        return deathPlace;
    }

    public void setDeathPlace(String deathPlace) {
        this.deathPlace = deathPlace;
    }

    public String getPhotosString() {
        return photosString;
    }

    public void setPhotosString(String photosString) {
        this.photosString = photosString;
    }

    public String getOriginalStageName() {
        return originalStageName;
    }

    public void setOriginalStageName(String originalStageName) {
        this.originalStageName = originalStageName;
    }

    /**
     * valida que la fecha de muerte sea posterior a la fecha de nacimiento
     *
     * @return true si es válida o false si no
     */
    public boolean isDeathDateValid() {
        if (deathDate == null || birthDate == null) {
            return true;
        }
        return deathDate.isAfter(birthDate);
    }
}
