package id.ac.rentgame.app.web;

import id.ac.rentgame.core.dto.FormUnit;
import id.ac.rentgame.core.service.UnitService;
import id.ac.rentgame.core.support.AturanBisnisException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * A3 Unit Konsol — rute daftar/form, validasi bean, dan alur simpan.
 *
 * Validator dipasang eksplisit (LocalValidatorFactoryBean) supaya anotasi
 * @Valid pada FormUnit benar-benar dijalankan seperti pada aplikasi nyata.
 */
class UnitControllerTest {

    private UnitService service;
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
        service = mock(UnitService.class);
        when(service.semua()).thenReturn(List.of());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mvc = MockMvcBuilders.standaloneSetup(new UnitController(service))
                .setViewResolvers(pemandangan())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("GET /units menampilkan daftar unit")
    void daftarUnit() throws Exception {
        mvc.perform(get("/units"))
                .andExpect(status().isOk())
                .andExpect(view().name("unit"))
                .andExpect(model().attributeExists("daftar"))
                .andExpect(model().attribute("menuAktif", "unit"));
    }

    @Test
    @DisplayName("GET /units/baru menyiapkan FormUnit mode tambah")
    void formTambah() throws Exception {
        mvc.perform(get("/units/baru"))
                .andExpect(status().isOk())
                .andExpect(view().name("unit-form"))
                .andExpect(model().attributeExists("form"))
                .andExpect(model().attribute("aksi", "/units"));
    }

    @Test
    @DisplayName("POST /units dengan field kosong ditolak validator dan tidak menyimpan")
    void simpanDitolakSaatKosong() throws Exception {
        mvc.perform(post("/units"))
                .andExpect(status().isOk())
                .andExpect(view().name("unit-form"))
                .andExpect(model().attributeHasFieldErrors("form",
                        "idUnit", "namaKonsol", "nomorBilik", "tipeBilik",
                        "tarifPerJam", "jumlahStikBawaan"));

        verify(service, never()).simpan(any());
    }

    @Test
    @DisplayName("POST /units valid menyimpan lalu redirect ke /units dengan flash sukses")
    void simpanBerhasil() throws Exception {
        mvc.perform(post("/units")
                        .param("idUnit", "PS5-09")
                        .param("namaKonsol", "PlayStation 5")
                        .param("nomorBilik", "B-09")
                        .param("tipeBilik", "Reguler")
                        .param("tarifPerJam", "12000")
                        .param("jumlahStikBawaan", "2")
                        .param("statusUnit", "Tersedia"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/units"))
                .andExpect(flash().attributeExists("sukses"));

        verify(service).simpan(any(FormUnit.class));
    }

    @Test
    @DisplayName("Aturan bisnis dari service ditampilkan sebagai error field, bukan 500")
    void aturanBisnisJadiErrorField() throws Exception {
        doThrow(new AturanBisnisException("Unit PS5-09 sudah terdaftar."))
                .when(service).simpan(any(FormUnit.class));

        mvc.perform(post("/units")
                        .param("idUnit", "PS5-09")
                        .param("namaKonsol", "PlayStation 5")
                        .param("nomorBilik", "B-09")
                        .param("tipeBilik", "Reguler")
                        .param("tarifPerJam", "12000")
                        .param("jumlahStikBawaan", "2")
                        .param("statusUnit", "Tersedia"))
                .andExpect(status().isOk())
                .andExpect(view().name("unit-form"))
                .andExpect(model().attributeHasFieldErrors("form"));
    }
}
