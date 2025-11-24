package davalorib.forms.model;

/**
 * enumeration representing different types of musical instrumentation
 */
public enum Instrumentation {
    PIANO("Piano"), SOLO("Solo instrument (other than piano)"), CHAMBER("Chamber music"), ORCHESTRA(
            "Orchestra"), VOCAL(
                    "Vocal (choral or solo voices)"), STAGE("Stage/Operatic works"), OTHER("Other");

    private final String description;

    Instrumentation(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
