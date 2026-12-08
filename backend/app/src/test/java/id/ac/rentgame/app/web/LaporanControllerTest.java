package id.ac.rentgame.app.web;

import id.ac.rentgame.core.service.LaporanService;
import id.ac.rentgame.core.service.RingkasanPendapatan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * A8/A9 Laporan Pendapatan & Inventaris, termasuk rute cetak A4.
 *
 * Angka pada halaman cetak dihitung controller dari data service; test ini
 * memastikan hitungan status unit konsisten walau daftar kosong (0/0/0),
 * sehingga template tidak perlu angka statis.
 */
class LaporanControllerTest {

    private LaporanService service;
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
        service = mock(LaporanService.class);
        when(service.pendapatan(org.mockito.ArgumentMatchers.any())).thenReturn(new RingkasanPendapatan());
        when(service.inventaris()).thenReturn(List.of());
        when(service.game()).thenReturn(List.of());

        mvc = MockMvcBuilders.standaloneSetup(new LaporanController(service))
                .setViewResolvers(pemandangan())
                .build();
    }

    @Test
    @DisplayName("GET /reports/revenue menampilkan ringkasan pendapatan")
    void halamanPendapatan() throws Exception {
        mvc.perform(get("/reports/revenue"))
                .andExpect(status().isOk())
                .andExpect(view().name("revenue"))
                .andExpect(model().attributeExists("r", "dicetak"))
                .andExpect(model().attribute("menuAktif", "pendapatan"));
    }

    @Test
    @DisplayName("GET /reports/inventory menampilkan inventaris unit dan game")
    void halamanInventaris() throws Exception {
        mvc.perform(get("/reports/inventory"))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory"))
                .andExpect(model().attributeExists("baris", "game", "dicetak"))
                .andExpect(model().attribute("menuAktif", "inventaris"));
    }

    @Test
    @DisplayName("GET /reports/revenue/cetak memakai template cetak tanpa menu sidebar")
    void cetakPendapatan() throws Exception {
        mvc.perform(get("/reports/revenue/cetak"))
                .andExpect(status().isOk())
                .andExpect(view().name("revenue-cetak"))
                .andExpect(model().attributeDoesNotExist("menuAktif"));
    }

    @Test
    @DisplayName("GET /reports/inventory/cetak menghitung ringkasan status unit dari service")
    void cetakInventaris() throws Exception {
        mvc.perform(get("/reports/inventory/cetak"))
                .andExpect(status().isOk())
                .andExpect(view().name("inventory-cetak"))
                .andExpect(model().attribute("jumlahUnit", 0))
                .andExpect(model().attribute("jumlahTersedia", 0L))
                .andExpect(model().attribute("jumlahDipakai", 0L))
                .andExpect(model().attribute("jumlahMaintenance", 0L))
                .andExpect(model().attribute("jumlahGame", 0));
    }
}
