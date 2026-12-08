package id.ac.rentgame.app.web;

import id.ac.rentgame.core.domain.Karyawan;
import id.ac.rentgame.core.service.KaryawanService;
import id.ac.rentgame.core.support.AturanBisnisException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Halaman entry aplikasi (SKEMA v5): /masuk tanpa kredensial dan
 * /masuk/staf berbasis tb_karyawan (username + kata sandi PBKDF2).
 */
class MasukControllerTest {

    private KaryawanService karyawan;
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
        karyawan = mock(KaryawanService.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mvc = MockMvcBuilders.standaloneSetup(new MasukController(karyawan))
                .setViewResolvers(pemandangan())
                .setValidator(validator)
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

    @Test
    @DisplayName("GET /masuk/staf menampilkan form login karyawan")
    void halamanMasukStaf() throws Exception {
        mvc.perform(get("/masuk/staf"))
                .andExpect(status().isOk())
                .andExpect(view().name("masuk-staf"))
                .andExpect(model().attributeExists("form"));
    }

    @Test
    @DisplayName("GET /masuk/staf dialihkan ke dashboard bila sesi staf sudah ada")
    void masukStafSudahLogin() throws Exception {
        mvc.perform(get("/masuk/staf").sessionAttr(MasukController.SESI_KARYAWAN, "ADM-001"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("POST /masuk/staf kredensial salah -> kembali ke form dengan error global")
    void loginStafGagal() throws Exception {
        when(karyawan.masuk(anyString(), anyString()))
                .thenThrow(new AturanBisnisException("Username atau kata sandi tidak cocok."));

        mvc.perform(post("/masuk/staf")
                        .param("username", "admin")
                        .param("kataSandi", "salah"))
                .andExpect(status().isOk())
                .andExpect(view().name("masuk-staf"))
                .andExpect(model().attributeHasErrors("form"));
    }

    @Test
    @DisplayName("POST /masuk/staf kredensial benar -> sesi terisi lalu redirect ke dashboard")
    void loginStafBerhasil() throws Exception {
        Karyawan k = new Karyawan();
        k.setIdKaryawan("ADM-001");
        k.setNamaLengkap("Rina Kartika");
        k.setRole("Admin");
        when(karyawan.masuk("admin", "admin123")).thenReturn(k);

        mvc.perform(post("/masuk/staf")
                        .param("username", "admin")
                        .param("kataSandi", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("sukses"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .request().sessionAttribute(MasukController.SESI_KARYAWAN, "ADM-001"));
    }

    @Test
    @DisplayName("POST /masuk/staf tanpa field wajib ditolak validator")
    void loginStafKosong() throws Exception {
        mvc.perform(post("/masuk/staf"))
                .andExpect(status().isOk())
                .andExpect(view().name("masuk-staf"))
                .andExpect(model().attributeHasFieldErrors("form", "username", "kataSandi"));
    }

    @Test
    @DisplayName("POST /masuk/keluar menghapus sesi staf lalu kembali ke /masuk")
    void keluarStaf() throws Exception {
        mvc.perform(post("/masuk/keluar").sessionAttr(MasukController.SESI_KARYAWAN, "ADM-001"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/masuk"))
                .andExpect(flash().attributeExists("sukses"));
    }
}
