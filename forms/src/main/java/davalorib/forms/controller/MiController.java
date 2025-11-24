package davalorib.forms.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import davalorib.forms.model.*;
import jakarta.validation.Valid;

@Controller
public class MiController {

    private static final Manager manager = Manager.getInstance();

    /**
     * shows the main view with the list of composers
     *
     * @param model the model to pass data to the view
     * @return the name of the main view
     */
    @GetMapping({"/", "/home", "/index"})
    public String mainView(Model model) {
        model.addAttribute("list", manager.getComposersSortedByName());
        return "indexView";
    }

    /**
     * shows the search view for composers
     *
     * @return the name of the search view
     */
    @GetMapping("/search")
    public String searchView() {
        return "searchComposerView";
    }

    /**
     * searches composers by partial name using regular expressions
     *
     * @param searchTerm the term to search for in composer names
     * @param model the model to pass data to the view
     * @return the search view with results
     */
    @PostMapping("/search/name")
    public String searchComposersByName(@RequestParam String searchTerm, Model model) {
        List<Composer> results = manager.searchComposersByName(searchTerm);
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("searchResults", results);
        return "searchComposerView";
    }

    /**
     * shows the comparison view for composers
     *
     * @param model the model to pass data to the view
     * @return the name of the comparison view
     */
    @GetMapping("/compare")
    public String compareView(Model model) {
        List<Composer> allComposers = manager.getComposersSortedByName();
        model.addAttribute("allComposers", allComposers);
        return "composerCompareView";
    }

    /**
     * shows the view for a specific composer
     *
     * @param name the name of the composer
     * @param model the model to pass data to the view
     * @return the name of the composer view
     */
    @GetMapping("/composer/{name}")
    public String composerView(@PathVariable String name, Model model) {
        Composer composer = manager.findComposer(name);
        if (composer == null) {
            return "composerNotFoundView";
        }
        model.addAttribute("composer", composer);
        return "composerView";
    }

    /**
     * shows the list of composers filtered by nationality and sorted by birth date
     *
     * @param nation the nationality to filter by
     * @param model the model to pass data to the view
     * @return the name of the composers list view
     */
    @GetMapping("/search/nationality/{nation}")
    public String listComposersByNationality(@PathVariable String nation, Model model) {
        List<Composer> filtered = manager.getComposersByNationality(nation);
        model.addAttribute("composers", filtered);
        return "listComposersView";
    }

    /**
     * shows who is the oldest composer between two composers
     *
     * @param composer1 the name of the first composer
     * @param composer2 the name of the second composer
     * @param model the model to pass data to the view
     * @return the name of the age comparison view
     */
    @GetMapping("/whoIsOlder/{composer1}/{composer2}")
    public String whoIsOlder(@PathVariable String composer1, @PathVariable String composer2,
            Model model) {
        Composer c1 = manager.findComposer(composer1);
        Composer c2 = manager.findComposer(composer2);
        String message;

        if (c1 == null || c2 == null) {
            message = "One or more composers do not exist";
            c1 = null;
            c2 = null;
        } else if (c1.birthDate().isBefore(c2.birthDate())) {
            message = c1.stageName() + " is older than " + c2.stageName();
        } else if (c1.birthDate().isAfter(c2.birthDate())) {
            message = c2.stageName() + " is older than " + c1.stageName();
        } else {
            message = "Both composers were born in the same year.";
        }

        model.addAttribute("message", message);
        model.addAttribute("composer1", c1);
        model.addAttribute("composer2", c2);
        return "whoIsOlderView";
    }

    /**
     * shows the form to add a new composer
     *
     * @param model the model to pass data to the view
     * @return the name of the add composer view
     */
    @GetMapping("/composer/add")
    public String addComposerForm(Model model,
            @RequestParam(required = false) String newComposerName,
            @RequestParam(required = false) boolean returnToPiece) {

        ComposerForm composerForm = new ComposerForm();

        // si viene desde el formulario de pieza, prellenar el nombre artístico
        if (newComposerName != null && !newComposerName.trim().isEmpty()) {
            composerForm.setStageName(newComposerName.trim());
            composerForm.setRealName(newComposerName.trim()); // usar el mismo nombre inicialmente
        }

        model.addAttribute("composerForm", composerForm);
        model.addAttribute("returnToPiece", returnToPiece);
        model.addAttribute("newComposerName", newComposerName);

        return "addComposerView";
    }

    /**
     * processes the form submission to add a new composer
     *
     * @param composerForm the composer data from the form
     * @param bindingResult the binding result for validation
     * @param model the model to pass data to the view
     * @return redirect to the main view or back to the form if there's an error
     */
    @PostMapping("/composer/add")
    public String addComposer(@Valid @ModelAttribute("composerForm") ComposerForm composerForm,
            BindingResult bindingResult, Model model,
            @RequestParam(required = false) boolean returnToPiece,
            @RequestParam(required = false) String newComposerName) {

        // validación personalizada para fecha de muerte
        if (!composerForm.isDeathDateValid()) {
            bindingResult.rejectValue("deathDate", "invalid.deathDate",
                    "la fecha de muerte debe ser posterior a la fecha de nacimiento");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("returnToPiece", returnToPiece);
            model.addAttribute("newComposerName", newComposerName);
            return "addComposerView";
        }

        try {
            Composer composer = composerForm.toComposer();
            boolean success = manager.addComposer(composer);

            if (success) {
                // si debe retornar al formulario de pieza, redirigir allí con el compositor
                // preseleccionado
                if (returnToPiece) {
                    return "redirect:/piece/add?preselectedComposer="
                            + java.net.URLEncoder.encode(composer.stageName(), "UTF-8");
                }
                return "redirect:/";
            } else {
                model.addAttribute("errorMessage",
                        "ya existe un compositor con el nombre artístico '" + composer.stageName()
                                + "'");
                model.addAttribute("returnToPiece", returnToPiece);
                model.addAttribute("newComposerName", newComposerName);
                return "addComposerView";
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage",
                    "ha ocurrido un error al añadir el compositor: " + e.getMessage());
            model.addAttribute("returnToPiece", returnToPiece);
            model.addAttribute("newComposerName", newComposerName);
            return "addComposerView";
        }
    }

    /**
     * shows the form to add a new musical piece
     *
     * @param model the model to pass data to the view
     * @return the name of the add musical piece view
     */
    @GetMapping("/piece/add")
    public String addPieceForm(Model model,
            @RequestParam(required = false) String preselectedComposer) {

        MusicalPieceForm pieceForm = new MusicalPieceForm();

        // si hay un compositor preseleccionado, configurarlo en el formulario
        if (preselectedComposer != null && !preselectedComposer.trim().isEmpty()) {
            pieceForm.setComposerName(preselectedComposer);
            pieceForm.setCreateNewComposer(false); // asegurarse de que no esté en modo crear nuevo
        }

        model.addAttribute("pieceForm", pieceForm);

        // Add list of composers for the dropdown
        List<Composer> composers = manager.getComposersSortedByName();
        model.addAttribute("composers", composers);

        // Add instrumentation enum values for the dropdown
        model.addAttribute("instrumentations", Instrumentation.values());

        return "addPieceView";
    }

    /**
     * processes the form submission to add a new musical piece
     *
     * @param pieceForm the musical piece data from the form
     * @param bindingResult the binding result for validation
     * @param model the model to pass data to the view
     * @return redirect to the main view or back to the form if there's an error
     */
    @PostMapping("/piece/add")
    public String addPiece(@Valid @ModelAttribute("pieceForm") MusicalPieceForm pieceForm,
            BindingResult bindingResult, Model model) {

        // validación personalizada para la selección de compositor
        if (!pieceForm.isComposerSelectionValid()) {
            if (pieceForm.isCreateNewComposer()) {
                bindingResult.rejectValue("newComposerName", "required",
                        "debe proporcionar el nombre del nuevo compositor");
            } else {
                bindingResult.rejectValue("composerName", "required",
                        "debe seleccionar un compositor existente");
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("composers", manager.getComposersSortedByName());
            model.addAttribute("instrumentations", Instrumentation.values());
            return "addPieceView";
        }

        try {
            // si se va a crear un compositor nuevo, redirigir al formulario de compositor
            if (pieceForm.isCreateNewComposer()) {
                // almacenar temporalmente los datos de la pieza en la sesión
                model.addAttribute("tempPieceForm", pieceForm);
                return "redirect:/composer/add?newComposerName="
                        + java.net.URLEncoder.encode(pieceForm.getNewComposerName(), "UTF-8")
                        + "&returnToPiece=true";
            }

            // verificar que el compositor seleccionado existe
            Composer composer = manager.findComposer(pieceForm.getComposerName());
            if (composer == null) {
                model.addAttribute("errorMessage", "el compositor seleccionado no existe");
                model.addAttribute("composers", manager.getComposersSortedByName());
                model.addAttribute("instrumentations", Instrumentation.values());
                return "addPieceView";
            }

            manager.addMusicalPiece(pieceForm.toMusicalPiece());
            return "redirect:/";

        } catch (Exception e) {
            model.addAttribute("errorMessage",
                    "ha ocurrido un error al añadir la pieza musical: " + e.getMessage());
            model.addAttribute("composers", manager.getComposersSortedByName());
            model.addAttribute("instrumentations", Instrumentation.values());
            return "addPieceView";
        }
    }

    /**
     * shows all musical pieces using flatMap instead of CSV data
     *
     * @param model the model to pass data to the view
     * @return the name of the all musical pieces view
     */
    @GetMapping("/pieces/all")
    public String allMusicalPiecesView(Model model) {
        List<MusicalPiece> allPieces = manager.getAllMusicalPiecesFromComposers();
        model.addAttribute("pieces", allPieces);
        return "allMusicalPiecesView";
    }

    /**
     * shows a list of links with all composers
     *
     * @param model the model to pass data to the view
     * @return the name of the list composers view
     */
    @GetMapping("/composers/list")
    public String listComposersView(Model model) {
        List<Composer> composers = manager.getComposersSortedByName();
        model.addAttribute("composers", composers);
        return "listComposersView";
    }

    /**
     * shows the form to edit an existing composer
     *
     * @param stageName the stage name of the composer to edit
     * @param model the model to pass data to the view
     * @return the name of the edit composer view
     */
    @GetMapping("/composer/edit/{stageName}")
    public String editComposerForm(@PathVariable String stageName, Model model) {
        Composer composer = manager.findComposer(stageName);
        if (composer == null) {
            return "composerNotFoundView";
        }

        ComposerForm composerForm = new ComposerForm(composer);
        model.addAttribute("composerForm", composerForm);
        model.addAttribute("mode", "edit");
        return "addComposerView";
    }

    /**
     * processes the form submission to edit an existing composer
     *
     * @param composerForm the composer data from the form
     * @param bindingResult the binding result for validation
     * @param model the model to pass data to the view
     * @return redirect to the main view or back to the form if there's an error
     */
    @PostMapping("/composer/edit")
    public String editComposer(@Valid @ModelAttribute("composerForm") ComposerForm composerForm,
            BindingResult bindingResult, Model model) {

        // validación personalizada para fecha de muerte
        if (!composerForm.isDeathDateValid()) {
            bindingResult.rejectValue("deathDate", "invalid.deathDate",
                    "la fecha de muerte debe ser posterior a la fecha de nacimiento");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "addComposerView";
        }

        try {
            // elimino el compositor original
            manager.removeComposer(composerForm.getOriginalStageName());

            // añado el compositor modificado
            Composer updatedComposer = composerForm.toComposer();
            boolean success = manager.addComposer(updatedComposer);

            if (success) {
                return "redirect:/";
            } else {
                model.addAttribute("errorMessage",
                        "ha ocurrido un error al actualizar el compositor");
                model.addAttribute("mode", "edit");
                return "addComposerView";
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage",
                    "ha ocurrido un error al editar el compositor: " + e.getMessage());
            model.addAttribute("mode", "edit");
            return "addComposerView";
        }
    }

    /**
     * shows the form to edit an existing musical piece
     *
     * @param title the title of the piece to edit
     * @param model the model to pass data to the view
     * @return the name of the edit piece view
     */
    @GetMapping("/piece/edit/{title}")
    public String editPieceForm(@PathVariable String title, Model model) {
        MusicalPiece piece = manager.findMusicalPiece(title);
        if (piece == null) {
            model.addAttribute("errorMessage", "la pieza musical no existe");
            return "redirect:/pieces/all";
        }

        MusicalPieceForm pieceForm = new MusicalPieceForm(piece);
        model.addAttribute("pieceForm", pieceForm);
        model.addAttribute("composers", manager.getComposersSortedByName());
        model.addAttribute("instrumentations", Instrumentation.values());
        model.addAttribute("mode", "edit");
        return "addPieceView";
    }

    /**
     * processes the form submission to edit an existing musical piece
     *
     * @param pieceForm the musical piece data from the form
     * @param bindingResult the binding result for validation
     * @param model the model to pass data to the view
     * @return redirect to the main view or back to the form if there's an error
     */
    @PostMapping("/piece/edit")
    public String editPiece(@Valid @ModelAttribute("pieceForm") MusicalPieceForm pieceForm,
            BindingResult bindingResult, Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("composers", manager.getComposersSortedByName());
            model.addAttribute("instrumentations", Instrumentation.values());
            model.addAttribute("mode", "edit");
            return "addPieceView";
        }

        try {
            Composer composer = manager.findComposer(pieceForm.getComposerName());
            if (composer == null) {
                model.addAttribute("errorMessage", "el compositor seleccionado no existe");
                model.addAttribute("composers", manager.getComposersSortedByName());
                model.addAttribute("instrumentations", Instrumentation.values());
                model.addAttribute("mode", "edit");
                return "addPieceView";
            }

            // elimino la pieza original
            manager.removeMusicalPiece(pieceForm.getOriginalTitle());

            // añado la pieza modificada
            manager.addMusicalPiece(pieceForm.toMusicalPiece());
            return "redirect:/pieces/all";

        } catch (Exception e) {
            model.addAttribute("errorMessage",
                    "ha ocurrido un error al editar la pieza musical: " + e.getMessage());
            model.addAttribute("composers", manager.getComposersSortedByName());
            model.addAttribute("instrumentations", Instrumentation.values());
            model.addAttribute("mode", "edit");
            return "addPieceView";
        }
    }

    /**
     * shows the search view for musical pieces
     *
     * @return the name of the search musical pieces view
     */
    @GetMapping("/search/pieces")
    public String searchPiecesView() {
        return "searchMusicalPieceView";
    }

    /**
     * searches musical pieces by partial name using regular expressions
     *
     * @param searchTerm the term to search for in piece names and alternative names
     * @param model the model to pass data to the view
     * @return the search view with results
     */
    @PostMapping("/search/pieces/name")
    public String searchPiecesByName(@RequestParam String searchTerm, Model model) {
        List<MusicalPiece> results = manager.searchMusicalPiecesByName(searchTerm);
        model.addAttribute("pieces", results);
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("resultCount", results.size());
        return "searchMusicalPieceView";
    }

    /**
     * deletes a musical piece by title
     *
     * @param title the title of the piece to delete
     * @return redirect to the all pieces view
     */
    @PostMapping("/piece/delete/{title}")
    public String deletePiece(@PathVariable String title) {
        manager.removeMusicalPiece(title);
        return "redirect:/pieces/all";
    }

    /**
     * deletes a composer and all their pieces
     *
     * @param stageName the stage name of the composer to delete
     * @return redirect to the main view
     */
    @PostMapping("/composer/delete/{stageName}")
    public String deleteComposer(@PathVariable String stageName) {
        // primero elimino todas las piezas del compositor
        List<MusicalPiece> composerPieces = manager.getPiecesByComposer(stageName);
        composerPieces.forEach(piece -> manager.removeMusicalPiece(piece.title()));

        // luego elimino el compositor
        manager.removeComposer(stageName);
        return "redirect:/";
    }

}
