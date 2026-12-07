package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.JaminanService;
import id.ac.rentgame.core.service.PerpanjanganService;
import id.ac.rentgame.core.support.AturanBisnisException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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
 * A6 Jaminan & A7 Perpanjangan — rute daftar, simpan, dan aksi status.
 *
 * Validator dipasang eksplisit supaya anotasi @Valid pada FormJaminan /
 * FormPerpanjangan benar-benar dijalankan.
 */
class TransaksiControllerTest {

    private JaminanService jaminan;
    private PerpanjanganService perpanjangan;
    private MockMvc mvc;

    private static InternalResourceViewResolver pemandangan() {
        InternalResourceViewResolver r = new InternalResourceViewResolver();
        r.setPrefix("/WEB-INF/views/");
        r.setSuffix(".html");
        return r;
    }

    @BeforeEach
    void siapkan() {
        jaminan = mock(JaminanService.class);
        perpanjangan = mock(PerpanjanganService.class);

        when(jaminan.semua()).thenReturn(List.of());
        when(jaminan.bookingBawaPulangAktif()).thenReturn(List.of());
        when(jaminan.menungguJaminan()).thenReturn(List.of());
        when(perpanjangan.semua()).thenReturn(List.of());
        when(perpanjangan.bookingBerjalan()).thenReturn(List.of());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mvc = MockMvcBuilders.standaloneSetup(new TransaksiController(jaminan, perpanjangan))
                .setViewResolvers(pemandangan())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("GET /jaminan menampilkan form jaminan dengan default KTP")
    void halamanJaminan() throws Exception {
        mvc.perform(get("/jaminan"))
                .andExpect(status().isOk())
                .andExpect(view().name("jaminan"))
                .andExpect(model().attributeExists("form", "daftar", "pilihanBooking", "menungguJaminan"))
                .andExpect(model().attribute("menuAktif", "jaminan"));
    }

    @Test
    @DisplayName("POST /jaminan tanpa field wajib kembali ke form, service tidak dipanggil")
    void simpanJaminanTidakValid() throws Exception {
        mvc.perform(post("/jaminan"))
                .andExpect(status().isOk())
                .andExpect(view().name("jaminan"))
                .andExpect(model().attributeHasFieldErrors("form", "idJaminan", "idBooking", "jenisJaminan"));
    }

    @Test
    @DisplayName("POST /jaminan valid menyimpan lalu redirect ke daftar")
    void simpanJaminanValid() throws Exception {
        mvc.perform(post("/jaminan")
                        .param("idJaminan", "JMN-001")
                        .param("idBooking", "BKG-001")
                        .param("jenisJaminan", "KTP")
                        .param("nomorIdentitas", "3273010101010001"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/jaminan"))
                .andExpect(flash().attributeExists("sukses"));
    }

    @Test
    @DisplayName("POST /jaminan yang ditolak aturan bisnis kembali ke form dengan error global")
    void simpanJaminanDitolakAturan() throws Exception {
        doThrow(new AturanBisnisException("Booking bukan Bawa Pulang."))
                .when(jaminan).simpan(any());

        mvc.perform(post("/jaminan")
                        .param("idJaminan", "JMN-002")
                        .param("idBooking", "BKG-002")
                        .param("jenisJaminan", "KTP")
                        .param("nomorIdentitas", "3273010101010002"))
                .andExpect(status().isOk())
                .andExpect(view().name("jaminan"))
                // Controller memakai hasil.reject("global", ...) => global error,
                // bukan field error. Asersi field error adalah cacat test, bukan cacat kode.
                .andExpect(model().attributeHasErrors("form"));
    }

    @Test
    @DisplayName("POST /jaminan/{id}/kembalikan menandai Dikembalikan")
    void kembalikanJaminan() throws Exception {
        mvc.perform(post("/jaminan/JMN-001/kembalikan"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/jaminan"))
                .andExpect(flash().attributeExists("sukses"));
    }

    @Test
    @DisplayName("POST /jaminan/{id}/sita menandai Disita")
    void sitaJaminan() throws Exception {
        mvc.perform(post("/jaminan/JMN-001/sita"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/jaminan"))
                .andExpect(flash().attributeExists("sukses"));
    }

    @Test
    @DisplayName("GET /extend menampilkan form perpanjangan dengan durasi default 1")
    void halamanExtend() throws Exception {
        mvc.perform(get("/extend"))
                .andExpect(status().isOk())
                .andExpect(view().name("extend"))
                .andExpect(model().attributeExists("form", "daftar", "pilihanBooking"))
                .andExpect(model().attribute("menuAktif", "extend"));
    }

    @Test
    @DisplayName("POST /extend valid menyimpan lalu redirect")
    void simpanPerpanjanganValid() throws Exception {
        mvc.perform(post("/extend")
                        .param("idPerpanjangan", "PRP-001")
                        .param("idBooking", "BKG-001")
                        .param("tambahanDurasi", "2")
                        .param("biayaPerpanjangan", "20000")
                        .param("metodeBayar", "Tunai"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/extend"))
                .andExpect(flash().attributeExists("sukses"));
    }

    @Test
    @DisplayName("POST /extend dengan durasi 0 ditolak validasi")
    void simpanPerpanjanganDurasiNol() throws Exception {
        mvc.perform(post("/extend")
                        .param("idPerpanjangan", "PRP-002")
                        .param("idBooking", "BKG-001")
                        .param("tambahanDurasi", "0")
                        .param("biayaPerpanjangan", "0")
                        .param("metodeBayar", "Tunai"))
                .andExpect(status().isOk())
                .andExpect(view().name("extend"))
                .andExpect(model().attributeHasFieldErrors("form", "tambahanDurasi"));
    }

    @Test
    @DisplayName("GET /extend/{id}/batas mengembalikan pratinjau batas kembali")
    void pratinjauBatas() throws Exception {
        when(perpanjangan.batasSekarang("BKG-001"))
                .thenReturn(java.time.LocalDateTime.of(2026, 12, 7, 21, 0));

        mvc.perform(get("/extend/BKG-001/batas"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/extend"))
                .andExpect(flash().attributeExists("sukses"));
    }
}
