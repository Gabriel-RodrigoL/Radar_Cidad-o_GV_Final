package br.com.radarcidadaogv.denuncia;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Stateless administrative access: no browser cookies or default credentials. */
@Component
public class AdminAccessFilter extends OncePerRequestFilter {
    private final String token;
    public AdminAccessFilter(@Value("${ADMIN_API_TOKEN:}") String token) { this.token=token; }
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
        String path=request.getRequestURI().substring(request.getContextPath().length());
        boolean restricted=path.startsWith("/api/admin/") || (path.startsWith("/api/") && java.util.Set.of("PATCH","PUT","DELETE").contains(request.getMethod()));
        if(restricted && !"OPTIONS".equals(request.getMethod())) {
            if("http://localhost:4200".equals(request.getHeader("Origin"))) {
                response.setHeader("Access-Control-Allow-Origin","http://localhost:4200");
                response.setHeader("Vary","Origin");
            }
            response.setHeader("Cache-Control","no-store");
            if(token.isBlank()) { reject(response,503,"Acesso administrativo não configurado.");return; }
            String supplied=request.getHeader("Authorization");
            if(supplied==null || !MessageDigest.isEqual(("Bearer "+token).getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8))) { reject(response,401,"Credencial administrativa inválida.");return; }
        }
        chain.doFilter(request,response);
    }
    private void reject(HttpServletResponse response,int status,String message) throws IOException {
        response.setStatus(status);response.setContentType("application/json;charset=UTF-8");response.getWriter().write("{\"mensagem\":\""+message+"\"}");
    }
}
