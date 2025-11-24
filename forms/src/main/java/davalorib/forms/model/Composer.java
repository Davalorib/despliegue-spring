package davalorib.forms.model;

import java.time.LocalDate;
import java.util.List;

/**
 * represents a composer with personal details and their musical pieces
 *
 * @param stageName the stage name of the composer (used as key identifier)
 * @param realName the real/birth name of the composer
 * @param biography a brief biography of the composer
 * @param birthDate the birth date of the composer
 * @param deathDate the death date of the composer (null if still alive)
 * @param nationality the nationality of the composer
 * @param birthPlace the place of birth
 * @param deathPlace the place of death (null if still alive)
 * @param photos a list of URLs or paths to photos of the composer
 * @param pieces a list of musical pieces composed by the composer
 */
public record Composer(String stageName, String realName, String biography, LocalDate birthDate,
                LocalDate deathDate, String nationality, String birthPlace, String deathPlace,
                List<String> photos, List<MusicalPiece> pieces) {
}
