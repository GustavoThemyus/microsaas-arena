package br.com.cobranca.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * "Login" da demo: um token único no header X-Demo-Token. Não é autenticação de usuário
 * (não existe cadastro); só evita que qualquer pessoa na internet mexa nos dados da demo.
 * O webhook do Asaas e o health ficam de fora (o webhook tem o próprio token).
 */
@Component
public class DemoTokenFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(DemoTokenFilter.class);
    private final byte[] esperado;
    private final String origemPermitida;

    public DemoTokenFilter(AppProperties props) {
        String token = props.demoToken() == null ? "" : props.demoToken();
        this.esperado = token.getBytes(StandardCharsets.UTF_8);
        this.origemPermitida = props.allowedOrigin();
        if (token.isBlank()) {
            log.warn("DEMO_TOKEN vazio: API ABERTA. Use apenas em desenvolvimento local.");
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return esperado.length == 0
                || "OPTIONS".equalsIgnoreCase(request.getMethod())
                || !path.startsWith("/api/")
                || path.equals("/api/health")
                || path.startsWith("/api/webhooks/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String recebido = request.getHeader("X-Demo-Token");
        byte[] bytes = recebido == null ? new byte[0] : recebido.getBytes(StandardCharsets.UTF_8);
        // Comparação em tempo constante (evita descobrir o token por diferença de tempo).
        if (MessageDigest.isEqual(esperado, bytes)) {
            chain.doFilter(request, response);
        } else {
            recusar(request, response);
        }
    }

    /**
     * O 401 sai antes do Spring MVC, então o CORS configurado lá não se aplica. Sem este header o navegador esconde a
     * resposta do front e o usuário vê só um erro de rede ("Load failed" no iPhone) em vez de "link inválido".
     */
    private void recusar(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (origemPermitida != null && origemPermitida.equals(request.getHeader("Origin"))) {
            response.setHeader("Access-Control-Allow-Origin", origemPermitida);
            response.setHeader("Vary", "Origin");
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"message\":\"Token de demo inválido\"}");
    }
}
