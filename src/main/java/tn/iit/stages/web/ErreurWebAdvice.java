package tn.iit.stages.web;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import tn.iit.stages.exception.AccesInterditException;

@ControllerAdvice(basePackages = "tn.iit.stages.web")
public class ErreurWebAdvice {

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String integrite(Model model) {
        model.addAttribute("message", "Opération impossible : email déjà utilisé ou élément encore lié à d'autres données.");
        return "erreur";
    }

    @ExceptionHandler(AccesInterditException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesInterdit(AccesInterditException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "erreur";
    }

    @ExceptionHandler({EntityNotFoundException.class, IllegalArgumentException.class, IllegalStateException.class})
    public String metier(RuntimeException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "erreur";
    }
}
