package id.ac.rentgame.app.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Halaman entry "Pilih Peran" — gerbang pertama seluruh aplikasi. */
class MasukControllerTest {

    private MockMvc mvc;

    /** View resolver eksplisit: tanpa ini view name seperti "revenue"
        dianggap URL dan memicu Circular view path pada standaloneSetup. */
    private static InternalResourceViewResolver pemandangan() {
        InternalResourceViewResolver r = new InternalResourceViewResolver();
        r.setPrefix("/WEB-INF/views/");
        r.setSuffix(".html");
        return r;
    }

    @BeforeEach
    void siapkan() {
        mvc = MockMvcBuilders.standaloneSetup(new MasukController())
                .setViewResolvers(pemandangan())
                .build();
    }

    @Test
    @DisplayName("GET /masuk merender kartu Pilih Peran dengan FormMasuk kosong")
    void halamanMasuk() throws Exception {
        mvc.perform(get("/masuk"))
                .andExpect(status().isOk())
                .andExpect(view().name("masuk"))
                .andExpect(model().attributeExists("form"));
    }
}
