package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.GameService;
import id.ac.rentgame.core.service.UnitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** A4 Katalog Game — daftar, form, dan validasi. */
class GameControllerTest {

    private GameService game;
    private UnitService unit;
    private MockMvc mvc;

    private static InternalResourceViewResolver pemandangan() {
        InternalResourceViewResolver r = new InternalResourceViewResolver();
        r.setPrefix("/WEB-INF/views/");
        r.setSuffix(".html");
        return r;
    }

    @BeforeEach
    void siapkan() {
        game = mock(GameService.class);
        unit = mock(UnitService.class);
        when(game.semua()).thenReturn(List.of());
        when(unit.semua()).thenReturn(List.of());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mvc = MockMvcBuilders.standaloneSetup(new GameController(game, unit))
                .setViewResolvers(pemandangan())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("GET /games menampilkan daftar game")
    void daftarGame() throws Exception {
        mvc.perform(get("/games"))
                .andExpect(status().isOk())
                .andExpect(view().name("game"))
                .andExpect(model().attribute("menuAktif", "game"));
    }

    @Test
    @DisplayName("GET /games/baru menyertakan pilihan unit")
    void formGameBaru() throws Exception {
        mvc.perform(get("/games/baru"))
                .andExpect(status().isOk())
                .andExpect(view().name("game-form"))
                .andExpect(model().attributeExists("pilihanUnit"));
    }

    @Test
    @DisplayName("POST /games kosong -> form dengan error validasi")
    void simpanGameTidakValid() throws Exception {
        mvc.perform(post("/games"))
                .andExpect(status().isOk())
                .andExpect(view().name("game-form"))
                .andExpect(model().attributeHasFieldErrors("form"));
    }
}
