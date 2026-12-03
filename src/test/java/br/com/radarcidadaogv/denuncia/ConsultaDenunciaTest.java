package br.com.radarcidadaogv.denuncia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ConsultaDenunciaTest {
    @Autowired DenunciaRepository repository;
    @Autowired DenunciaService service;

    @Test void filtraAntesDePaginarEInformaTotal() {
        salvar("A", Categoria.BURACO_VIA);
        salvar("B", Categoria.ILUMINACAO);
        salvar("C", Categoria.ILUMINACAO);
        var page = service.listar(0, 1, Categoria.ILUMINACAO, null, null);
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(1).allMatch(d -> d.getCategoriaSugerida() == Categoria.ILUMINACAO);
    }

    @Test void exportaTodosOsResultadosSemLimiteDeCinquenta() {
        for (int i = 0; i < 55; i++) salvar("P" + i, Categoria.BURACO_VIA);
        assertThat(service.exportar(Categoria.BURACO_VIA, null, null)).hasSize(55);
    }

    private void salvar(String protocolo, Categoria categoria) {
        var d = new Denuncia();
        d.setProtocolo(protocolo); d.setDescricao("Relato de demonstração");
        d.setCategoriaInformada(categoria); d.setCategoriaSugerida(categoria);
        d.setPrioridadeSugerida(Prioridade.MEDIA); d.setMetodoClassificacao("TESTE");
        repository.saveAndFlush(d);
    }
}
