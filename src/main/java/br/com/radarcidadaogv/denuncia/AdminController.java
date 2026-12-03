package br.com.radarcidadaogv.denuncia;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/denuncias")
@CrossOrigin(origins="http://localhost:4200")
public class AdminController {
    private final DenunciaService service;
    public AdminController(DenunciaService service){this.service=service;}
    @GetMapping public Map<String,Object> listar(@RequestParam(defaultValue="0") int pagina){
        var page=service.listar(pagina,20);
        return Map.of("itens",page.getContent().stream().map(d->new Registro(d.getId(),d.getProtocolo(),d.getDescricao(),d.getSituacao(),d.getMetodoClassificacao())).toList(),"totalPaginas",page.getTotalPages());
    }
    public record Registro(Long id,String protocolo,String descricao,Situacao situacao,String metodoClassificacao){}
}
