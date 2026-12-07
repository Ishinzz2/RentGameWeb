package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.DashboardService;
import id.ac.rentgame.core.service.RingkasanDashboard;
import id.ac.rentgame.core.support.AturanBisnisException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * A1 Dashboard — kontrak rute dan model, diuji tanpa database.
 *
 * MockMvc standalone: controller dibuat langsung dengan service tiruan, jadi
 * test tidak memerlukan konteks Spring, koneksi MySQL, atau template.
 */
class DashboardControllerTest {

    private DashboardService service;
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
        service = mock(DashboardService.class);
        when(service.ringkas()).thenReturn(new RingkasanDashboard());
        mvc = MockMvcBuilders.standaloneSetup(new DashboardController(service))
                .setViewResolvers(pemandangan())
                .build();
    }

    @Test
    @DisplayName("GET / menampilkan dashboard beserta ringkasan dari service")
    void dashboardMenampilkanRingkasan() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("ringkasan"))
                .andExpect(model().attributeExists("sekarang"))
                .andExpect(model().attribute("menuAktif", "dashboard"));

        verify(service).ringkas();
    }
}
