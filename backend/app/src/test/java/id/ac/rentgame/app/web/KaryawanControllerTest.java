package id.ac.rentgame.app.web;

import id.ac.rentgame.core.domain.Karyawan;
import id.ac.rentgame.core.dto.FormKaryawan;
import id.ac.rentgame.core.service.KaryawanService;
import id.ac.rentgame.core.support.AturanBisnisException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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

/** A10 Data Master Karyawan (tb_karyawan) — daftar, form, simpan, hapus. */
class KaryawanControllerTest {

    private KaryawanService service;
    private MockMvc mvc;

    private static InternalResourceViewResolver pemandangan() {
        InternalResourceViewResolver r = new InternalResourceViewResolver();
        r.setPrefix("/WEB-INF/views/");
        r.setSuffix(".html");
        return r;
    }

    @BeforeEach
    void siapkan() {
        service = mock(KaryawanService.class);
        when(service.cari(any())).thenReturn(List.of());
        when(service.jumlah()).thenReturn(0L);
        when(service.jumlahAdminAktif()).thenReturn(0L);
        when(service.formUbah(anyString())).thenReturn(formContoh());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mvc = MockMvcBuilders.standaloneSetup(new KaryawanController(service))
                .setViewResolvers(pemandangan())
                .setValidator(validator)
                .build();
    }

    private static FormKaryawan formContoh() {
        FormKaryawan f = new FormKaryawan();
        f.setIdKaryawan("ADM-001");
        f.setNamaLengkap("Rina Kartika");
        f.setUsername("admin");
        f.setRole("Admin");
        f.setStatusAktif(Boolean.TRUE);
        f.setTglMasuk(LocalDate.of(2026, 1, 5));
        return f;
    }

    @Test
    @DisplayName("GET /karyawan menampilkan daftar karyawan")
    void daftarKaryawan() throws Exception {
        mvc.perform(get("/karyawan"))
                .andExpect(status().isOk())
                .andExpect(view().name("karyawan"))
                .andExpect(model().attributeExists("daftar", "jumlah", "jumlahAdminAktif"))
                .andExpect(model().attribute("menuAktif", "karyawan"));
    }

    @Test
    @DisplayName("GET /karyawan/baru menyiapkan form mode tambah")
    void formKaryawanBaru() throws Exception {
        mvc.perform(get("/karyawan/baru"))
                .andExpect(status().isOk())
                .andExpect(view().name("karyawan-form"))
                .andExpect(model().attributeExists("form", "aksi", "judul"));
    }

    @Test
    @DisplayName("GET /karyawan/{id}/hapus menampilkan rincian konfirmasi")
    void konfirmasiHapus() throws Exception {
        mvc.perform(get("/karyawan/ADM-001/hapus"))
                .andExpect(status().isOk())
                .andExpect(view().name("hapus"))
                .andExpect(model().attributeExists("rincian"))
                .andExpect(model().attribute("aksiHapus", "/karyawan/ADM-001/hapus"));
    }

    @Test
    @DisplayName("POST /karyawan tanpa field wajib kembali ke form, service tidak dipanggil")
    void simpanTidakValid() throws Exception {
        mvc.perform(post("/karyawan"))
                .andExpect(status().isOk())
                .andExpect(view().name("karyawan-form"))
                .andExpect(model().attributeHasFieldErrors("form", "idKaryawan", "namaLengkap", "username"));
    }

    @Test
    @DisplayName("POST /karyawan/{id} valid menyimpan lalu redirect")
    void simpanUbahValid() throws Exception {
        mvc.perform(post("/karyawan/ADM-001")
                        .param("idKaryawan", "ADM-001")
                        .param("namaLengkap", "Rina Kartika")
                        .param("username", "admin")
                        .param("role", "Admin")
                        .param("tglMasuk", "2026-01-05"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/karyawan"))
                .andExpect(flash().attributeExists("sukses"));
    }

    @Test
    @DisplayName("POST hapus yang ditolak aturan bisnis -> flash gagal, tetap redirect")
    void hapusDitolak() throws Exception {
        doThrow(new AturanBisnisException("Ini satu-satunya Admin aktif."))
                .when(service).hapus("ADM-001");

        mvc.perform(post("/karyawan/ADM-001/hapus"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/karyawan"))
                .andExpect(flash().attributeExists("gagal"));
    }
}
