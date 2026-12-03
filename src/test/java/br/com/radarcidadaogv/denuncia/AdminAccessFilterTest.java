package br.com.radarcidadaogv.denuncia;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.*;
import static org.assertj.core.api.Assertions.assertThat;

class AdminAccessFilterTest {
    @Test void bloqueiaAtualizacaoAnonima() throws Exception { assertThat(call("PATCH", "/api/denuncias/1/situacao", null, "secret")).isEqualTo(401); }
    @Test void bloqueiaTokenIncorreto() throws Exception { assertThat(call("GET", "/api/admin/denuncias", "Bearer errado", "secret")).isEqualTo(401); }
    @Test void permiteTokenCorreto() throws Exception { assertThat(call("GET", "/api/admin/denuncias", "Bearer secret", "secret")).isEqualTo(200); }
    @Test void semConfiguracaoAdminFicaIndisponivel() throws Exception { assertThat(call("GET", "/api/admin/denuncias", "Bearer secret", "")).isEqualTo(503); }
    @Test void consultaPublicaContinuaLivre() throws Exception { assertThat(call("GET", "/api/denuncias", null, "secret")).isEqualTo(200); }
    private int call(String method, String path, String authorization, String token) throws Exception {
        var request=new MockHttpServletRequest(method,path);var response=new MockHttpServletResponse();
        if(authorization!=null) request.addHeader("Authorization",authorization);
        new AdminAccessFilter(token).doFilter(request,response,new MockFilterChain());return response.getStatus();
    }
}
