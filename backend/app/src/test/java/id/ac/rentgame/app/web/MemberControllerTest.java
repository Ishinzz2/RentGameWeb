package id.ac.rentgame.app.web;

import id.ac.rentgame.core.dto.FormMember;
import id.ac.rentgame.core.service.MemberService;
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

/** A2 Member — daftar, form, dan penolakan hapus oleh aturan bisnis. */
class MemberControllerTest {

    private MemberService service;
    private MockMvc mvc;

    private static InternalResourceViewResolver pemandangan() {
        InternalResourceViewResolver r = new InternalResourceViewResolver();
        r.setPrefix("/WEB-INF/views/");
        r.setSuffix(".html");
        return r;
    }

    @BeforeEach
    void siapkan() {
        service = mock(MemberService.class);
        when(service.cari(any())).thenReturn(List.of());
        when(service.idAktif()).thenReturn(java.util.Set.of());
        when(service.jumlah()).thenReturn(0L);
        when(service.formUbah(anyString())).thenReturn(formContoh());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mvc = MockMvcBuilders.standaloneSetup(new MemberController(service))
                .setViewResolvers(pemandangan())
                .setValidator(validator)
                .build();
    }

    private static FormMember formContoh() {
        FormMember f = new FormMember();
        f.setIdMember("MBR-001");
        f.setNamaLengkap("Raka Pratama");
        f.setNoHp("081234567801");
        return f;
    }

    @Test
    @DisplayName("GET /members menampilkan daftar member")
    void daftarMember() throws Exception {
        mvc.perform(get("/members"))
                .andExpect(status().isOk())
                .andExpect(view().name("member"))
                .andExpect(model().attributeExists("daftar"))
                .andExpect(model().attribute("menuAktif", "member"));
    }

    @Test
    @DisplayName("GET /members/baru menyiapkan form mode tambah")
    void formMemberBaru() throws Exception {
        mvc.perform(get("/members/baru"))
                .andExpect(status().isOk())
                .andExpect(view().name("member-form"))
                .andExpect(model().attributeExists("form"));
    }

    @Test
    @DisplayName("GET /members/{id}/hapus menampilkan rincian konfirmasi")
    void konfirmasiHapus() throws Exception {
        mvc.perform(get("/members/MBR-001/hapus"))
                .andExpect(status().isOk())
                .andExpect(view().name("hapus"))
                .andExpect(model().attributeExists("rincian"))
                .andExpect(model().attribute("aksiHapus", "/members/MBR-001/hapus"));
    }

    @Test
    @DisplayName("POST hapus yang ditolak database -> flash gagal, tetap redirect")
    void hapusDitolak() throws Exception {
        doThrow(new AturanBisnisException("Member masih punya booking."))
                .when(service).hapus("MBR-001");

        mvc.perform(post("/members/MBR-001/hapus"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/members"))
                .andExpect(flash().attributeExists("gagal"));
    }
}
