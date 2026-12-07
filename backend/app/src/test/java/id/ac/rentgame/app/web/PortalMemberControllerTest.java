package id.ac.rentgame.app.web;

import id.ac.rentgame.core.domain.Member;
import id.ac.rentgame.core.service.BookingTulisService;
import id.ac.rentgame.core.service.MemberService;
import id.ac.rentgame.core.service.PortalMemberService;
import id.ac.rentgame.core.support.AturanBisnisException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Portal Member M0-M5 — gerbang sesi, pencocokan id/hp, dan tampilan halaman.
 *
 * Portal ini BUKAN autentikasi berkata sandi: yang diuji adalah kontrak desain
 * M0 (cocokkan id_member + no_hp) dan gerbang sesi {@code memberId} pada setiap
 * halaman setelahnya. Kunci sesi diverifikasi dari perilaku nyata: request tanpa
 * sesi harus dialihkan ke /member, bukan menampilkan data.
 */
class PortalMemberControllerTest {

    private PortalMemberService portal;
    private BookingTulisService bookingTulis;
    private MemberService memberService;
    private MockMvc mvc;

    private static InternalResourceViewResolver pemandangan() {
        InternalResourceViewResolver r = new InternalResourceViewResolver();
        r.setPrefix("/WEB-INF/views/");
        r.setSuffix(".html");
        return r;
    }

    private static Member anggota(String id, String nama) {
        Member m = new Member();
        m.setIdMember(id);
        m.setNamaLengkap(nama);
        m.setNoHp("081234567801");
        return m;
    }

    @BeforeEach
    void siapkan() {
        portal = mock(PortalMemberService.class);
        bookingTulis = mock(BookingTulisService.class);
        memberService = mock(MemberService.class);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mvc = MockMvcBuilders
                .standaloneSetup(new PortalMemberController(portal, bookingTulis, memberService))
                .setViewResolvers(pemandangan())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("GET /member menampilkan form masuk bila belum ada sesi")
    void formMasuk() throws Exception {
        mvc.perform(get("/member"))
                .andExpect(status().isOk())
                .andExpect(view().name("member-masuk"))
                .andExpect(model().attributeExists("form"))
                .andExpect(model().attribute("menuAktif", "masuk"));
    }

    @Test
    @DisplayName("GET /member/beranda tanpa sesi dialihkan ke /member")
    void berandaTanpaSesiDialihkan() throws Exception {
        mvc.perform(get("/member/beranda"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/member"));

        verify(portal, never()).member(any());
    }

    @Test
    @DisplayName("GET /member/katalog tanpa sesi dialihkan ke /member")
    void katalogTanpaSesiDialihkan() throws Exception {
        mvc.perform(get("/member/katalog"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/member"));
    }

    @Test
    @DisplayName("POST /member/masuk berhasil menyimpan sesi dan mengalihkan ke beranda")
    void masukBerhasil() throws Exception {
        when(portal.cocokkan("MBR-001", "081234567801")).thenReturn(anggota("MBR-001", "Raka Pratama"));

        MockHttpSession sesi = new MockHttpSession();

        mvc.perform(post("/member/masuk")
                        .param("idMember", "MBR-001")
                        .param("noHp", "081234567801")
                        .session(sesi))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/member/beranda"));

        org.assertj.core.api.Assertions.assertThat(sesi.getAttribute("memberId")).isEqualTo("MBR-001");
    }

    @Test
    @DisplayName("POST /member/masuk dengan pasangan salah tetap di form dan menampilkan pesan")
    void masukGagal() throws Exception {
        when(portal.cocokkan(any(), any()))
                .thenThrow(new AturanBisnisException("ID member dan nomor HP tidak cocok."));

        mvc.perform(post("/member/masuk")
                        .param("idMember", "MBR-001")
                        .param("noHp", "080000000000"))
                .andExpect(status().isOk())
                .andExpect(view().name("member-masuk"));
    }

    @Test
    @DisplayName("POST /member/masuk dengan field kosong ditolak validasi sebelum menyentuh service")
    void masukValidasiKosong() throws Exception {
        mvc.perform(post("/member/masuk")
                        .param("idMember", "")
                        .param("noHp", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("member-masuk"));

        verify(portal, never()).cocokkan(any(), any());
    }

    @Test
    @DisplayName("GET /member/beranda dengan sesi menampilkan data milik member")
    void berandaDenganSesi() throws Exception {
        when(portal.member("MBR-001")).thenReturn(anggota("MBR-001", "Raka Pratama"));
        when(portal.bookingSaya("MBR-001")).thenReturn(List.of());
        when(portal.sesiAktif("MBR-001")).thenReturn(null);
        when(portal.unitTersedia()).thenReturn(List.of());
        when(portal.jumlahUnitTersediaVip()).thenReturn(0L);
        when(portal.jumlahUnitTersediaReguler()).thenReturn(0L);

        MockHttpSession sesi = new MockHttpSession();
        sesi.setAttribute("memberId", "MBR-001");

        mvc.perform(get("/member/beranda").session(sesi))
                .andExpect(status().isOk())
                .andExpect(view().name("member-beranda"))
                .andExpect(model().attribute("menuAktif", "beranda"));
    }

    @Test
    @DisplayName("GET /member/profil tanpa sesi dialihkan ke /member")
    void profilTanpaSesiDialihkan() throws Exception {
        mvc.perform(get("/member/profil"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/member"));
    }

    @Test
    @DisplayName("POST /member/keluar menghapus sesi dan kembali ke /member")
    void keluar() throws Exception {
        MockHttpSession sesi = new MockHttpSession();
        sesi.setAttribute("memberId", "MBR-001");

        mvc.perform(post("/member/keluar").session(sesi))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/member"));

        org.assertj.core.api.Assertions.assertThat(sesi.getAttribute("memberId")).isNull();
    }
}
