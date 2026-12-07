package id.ac.rentgame.app.web;

import id.ac.rentgame.core.domain.BookingSesi;
import id.ac.rentgame.core.dto.FormBooking;
import id.ac.rentgame.core.service.BookingService;
import id.ac.rentgame.core.service.BookingTulisService;
import id.ac.rentgame.core.service.JaminanService;
import id.ac.rentgame.core.service.MemberService;
import id.ac.rentgame.core.service.UnitService;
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
 * A5 Booking & Sesi — daftar, form buat, validasi bean, dan alur tulis
 * (serah unit, batalkan) yang selalu berakhir sebagai redirect ke /bookings.
 */
class BookingControllerTest {

    private BookingService booking;
    private BookingTulisService tulis;
    private MemberService member;
    private UnitService unit;
    private JaminanService jaminan;
    private MockMvc mvc;

    private static InternalResourceViewResolver pemandangan() {
        InternalResourceViewResolver r = new InternalResourceViewResolver();
        r.setPrefix("/WEB-INF/views/");
        r.setSuffix(".html");
        return r;
    }

    @BeforeEach
    void siapkan() {
        booking = mock(BookingService.class);
        tulis = mock(BookingTulisService.class);
        member = mock(MemberService.class);
        unit = mock(UnitService.class);
        jaminan = mock(JaminanService.class);

        when(booking.berdasarkanStatus(any())).thenReturn(List.of());
        when(member.semua()).thenReturn(List.of());
        when(unit.semua()).thenReturn(List.of());

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mvc = MockMvcBuilders
                .standaloneSetup(new BookingController(booking, tulis, member, unit, jaminan))
                .setViewResolvers(pemandangan())
                .setValidator(validator)
                .build();
    }

    @Test
    @DisplayName("GET /bookings menampilkan daftar + semua penghitung status")
    void daftarBooking() throws Exception {
        mvc.perform(get("/bookings"))
                .andExpect(status().isOk())
                .andExpect(view().name("booking"))
                .andExpect(model().attributeExists("daftar"))
                .andExpect(model().attribute("dipilih", "Semua"))
                .andExpect(model().attribute("menuAktif", "booking"));
    }

    @Test
    @DisplayName("GET /bookings?status=Berjalan meneruskan filter status")
    void daftarBookingTerfilter() throws Exception {
        mvc.perform(get("/bookings").param("status", "Berjalan"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("dipilih", "Berjalan"));
        verify(booking).berdasarkanStatus("Berjalan");
    }

    @Test
    @DisplayName("GET /bookings/baru menyiapkan FormBooking default Di Tempat")
    void formBookingBaru() throws Exception {
        mvc.perform(get("/bookings/baru"))
                .andExpect(status().isOk())
                .andExpect(view().name("booking-form"))
                .andExpect(model().attributeExists("form"))
                .andExpect(model().attributeExists("pilihanMember"))
                .andExpect(model().attributeExists("pilihanUnit"));
    }

    @Test
    @DisplayName("POST /bookings tanpa isian -> kembali ke form, service tidak dipanggil")
    void simpanBookingTidakValid() throws Exception {
        mvc.perform(post("/bookings"))
                .andExpect(status().isOk())
                .andExpect(view().name("booking-form"))
                .andExpect(model().attributeHasFieldErrors("form"));

        verify(tulis, never()).buat(any(FormBooking.class));
    }

    @Test
    @DisplayName("POST /bookings/{id}/serah dengan aturan bisnis -> flash gagal")
    void serahUnitDitolakAturanBisnis() throws Exception {
        doThrow(new AturanBisnisException("Jaminan wajib ditahan sebelum unit diserahkan."))
                .when(tulis).serahUnit("BKG-1");

        mvc.perform(post("/bookings/BKG-1/serah"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/bookings"))
                .andExpect(flash().attributeExists("gagal"));
    }

    @Test
    @DisplayName("POST /bookings/{id}/batal berhasil -> flash sukses")
    void batalkanBooking() throws Exception {
        mvc.perform(post("/bookings/BKG-1/batal"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/bookings"))
                .andExpect(flash().attributeExists("sukses"));
    }
}
