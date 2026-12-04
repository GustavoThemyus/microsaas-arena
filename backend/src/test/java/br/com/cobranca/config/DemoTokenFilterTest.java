package br.com.cobranca.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class DemoTokenFilterTest {

    private static final String FRONT = "https://front.exemplo";
    private final DemoTokenFilter filtro = new DemoTokenFilter(new AppProperties(1, FRONT, "segredo", "5583900000000"));

    private MockHttpServletResponse chamar(String origem, String token) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/painel");
        req.addHeader("Origin", origem);
        if (token != null) {
            req.addHeader("X-Demo-Token", token);
        }
        MockHttpServletResponse resp = new MockHttpServletResponse();
        filtro.doFilter(req, resp, new MockFilterChain());
        return resp;
    }

    @Test
    void recusaSemTokenMasDeixaOFrontLerOErro() throws Exception {
        MockHttpServletResponse r = chamar(FRONT, null);

        assertThat(r.getStatus()).isEqualTo(401);
        assertThat(r.getHeader("Access-Control-Allow-Origin")).isEqualTo(FRONT);
    }

    @Test
    void naoLiberaCorsParaOutraOrigem() throws Exception {
        assertThat(chamar("https://outro.exemplo", "errado").getHeader("Access-Control-Allow-Origin")).isNull();
    }

    @Test
    void deixaPassarComOTokenCerto() throws Exception {
        assertThat(chamar(FRONT, "segredo").getStatus()).isEqualTo(200);
    }
}
