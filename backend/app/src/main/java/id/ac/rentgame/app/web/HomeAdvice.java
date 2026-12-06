package id.ac.rentgame.app.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Nilai global untuk seluruh template (tahun footer, dsb.). */
@ControllerAdvice
public class HomeAdvice {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    @ModelAttribute("tahun")
    public int tahun() {
        return LocalDate.now().getYear();
    }

    @ModelAttribute("hariIni")
    public String hariIni() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", ID));
    }
}
