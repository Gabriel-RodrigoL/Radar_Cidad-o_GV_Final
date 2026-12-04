package br.com.radarcidadaogv.denuncia;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

/**
 * Massa fictícia para demonstração. Insere registros apenas se o banco estiver vazio.
 * Desative/remova esta configuração antes de usar o sistema em produção.
 */
@Configuration
public class DadosDemonstracaoConfig {
    @Bean
    ApplicationRunner carregarDadosDemonstracao(DenunciaRepository repository) {
        return args -> {
            if (repository.count() > 0) return;

            List<Denuncia> dados = List.of(
                criar("RGV-DEMO-001", "Buraco grande no asfalto, oferecendo risco a motociclistas.", "Avenida Jerônimo Monteiro, Centro, Vila Velha - ES", -20.3298, -40.2927, Categoria.BURACO_VIA, Prioridade.ALTA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-002", "Lâmpada de poste apagada há vários dias em trecho com pouca iluminação.", "Rua Luciano das Neves, Centro, Vila Velha - ES", -20.3309, -40.292, Categoria.ILUMINACAO, Prioridade.MEDIA, Situacao.RECEBIDA),
                criar("RGV-DEMO-003", "Calçada com piso quebrado dificulta a passagem de cadeirantes.", "Avenida Hugo Musso, Praia da Costa, Vila Velha - ES", -20.339, -40.285, Categoria.ACESSIBILIDADE, Prioridade.ALTA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-004", "Descarte irregular de sacos de lixo e móveis na via pública.", "Rua Santa Catarina, Itapuã, Vila Velha - ES", -20.354, -40.297, Categoria.LIMPEZA_URBANA, Prioridade.MEDIA, Situacao.RECEBIDA),
                criar("RGV-DEMO-005", "Buracos e desníveis na pista podem causar acidentes.", "Avenida Saturnino Rangel Mauro, Coqueiral de Itaparica, Vila Velha - ES", -20.365, -40.307, Categoria.BURACO_VIA, Prioridade.ALTA, Situacao.RESOLVIDA),
                criar("RGV-DEMO-006", "Ponto de ônibus com acesso obstruído por entulho na calçada.", "Avenida Carlos Lindenberg, Cobilândia, Vila Velha - ES", -20.344, -40.335, Categoria.ACESSIBILIDADE, Prioridade.MEDIA, Situacao.RECEBIDA),
                criar("RGV-DEMO-007", "Área pública com acúmulo de resíduos e necessidade de limpeza.", "Rua Mestre Gomes, Glória, Vila Velha - ES", -20.347, -40.3, Categoria.LIMPEZA_URBANA, Prioridade.BAIXA, Situacao.RECEBIDA),
                criar("RGV-DEMO-008", "Poste com iluminação intermitente em rua residencial.", "Rua São Paulo, Praia da Costa, Vila Velha - ES", -20.341, -40.286, Categoria.ILUMINACAO, Prioridade.MEDIA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-009", "Calçada estreita e com obstáculos bloqueia a circulação de pedestres.", "Rua Ceará, Itapuã, Vila Velha - ES", -20.352, -40.294, Categoria.ACESSIBILIDADE, Prioridade.ALTA, Situacao.RECEBIDA),
                criar("RGV-DEMO-010", "Descarte de restos de construção em terreno público.", "Rua Castelo Branco, Ilha dos Ayres, Vila Velha - ES", -20.337, -40.309, Categoria.LIMPEZA_URBANA, Prioridade.MEDIA, Situacao.RESOLVIDA),
                criar("RGV-DEMO-011", "Trecho da rua apresenta buracos após período de chuva.", "Rua Antônio Ataíde, Centro, Vila Velha - ES", -20.331, -40.295, Categoria.BURACO_VIA, Prioridade.MEDIA, Situacao.RECEBIDA),
                criar("RGV-DEMO-012", "Lâmpadas apagadas deixam a praça com baixa visibilidade à noite.", "Praça Duque de Caxias, Centro, Vila Velha - ES", -20.3317, -40.2938, Categoria.ILUMINACAO, Prioridade.ALTA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-013", "Rampa de acesso à calçada está danificada.", "Avenida Champagnat, Praia da Costa, Vila Velha - ES", -20.337, -40.289, Categoria.ACESSIBILIDADE, Prioridade.MEDIA, Situacao.RECEBIDA),
                criar("RGV-DEMO-014", "Lixo acumulado próximo a contêiner transbordando.", "Avenida Rui Braga Ribeiro, Boa Vista, Vila Velha - ES", -20.35, -40.321, Categoria.LIMPEZA_URBANA, Prioridade.MEDIA, Situacao.RECEBIDA),
                criar("RGV-DEMO-015", "Pavimento afundado próximo ao cruzamento.", "Rua Resplendor, Itapuã, Vila Velha - ES", -20.356, -40.299, Categoria.BURACO_VIA, Prioridade.CRITICA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-016", "Ponto da via permanece escuro devido a luminária queimada.", "Rua Belém, Jockey de Itaparica, Vila Velha - ES", -20.379, -40.316, Categoria.ILUMINACAO, Prioridade.MEDIA, Situacao.RESOLVIDA),
                criar("RGV-DEMO-017", "Calçada sem rebaixamento adequado para cadeira de rodas.", "Avenida São Paulo, Praia da Costa, Vila Velha - ES", -20.34, -40.287, Categoria.ACESSIBILIDADE, Prioridade.ALTA, Situacao.RECEBIDA),
                criar("RGV-DEMO-018", "Entulho e galhos ocupando parte da calçada.", "Rua do Canal, Santa Mônica, Vila Velha - ES", -20.365, -40.326, Categoria.LIMPEZA_URBANA, Prioridade.BAIXA, Situacao.RECEBIDA),
                criar("RGV-DEMO-019", "Buraco próximo à faixa de pedestres exige reparo.", "Avenida Antônio Gil Veloso, Praia da Costa, Vila Velha - ES", -20.3375, -40.284, Categoria.BURACO_VIA, Prioridade.ALTA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-020", "Iluminação pública insuficiente em trecho de circulação de pedestres.", "Rua Curitiba, Itaparica, Vila Velha - ES", -20.371, -40.309, Categoria.ILUMINACAO, Prioridade.MEDIA, Situacao.RECEBIDA),
                criar("RGV-DEMO-021", "Calçada com placas soltas e risco de queda.", "Rua Araribóia, Centro, Vila Velha - ES", -20.33, -40.296, Categoria.ACESSIBILIDADE, Prioridade.MEDIA, Situacao.RESOLVIDA),
                criar("RGV-DEMO-022", "Resíduos descartados irregularmente em área verde.", "Rua Humberto Serrano, Praia de Itaparica, Vila Velha - ES", -20.376, -40.312, Categoria.LIMPEZA_URBANA, Prioridade.MEDIA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-023", "Asfalto danificado formando poças e dificultando o tráfego.", "Avenida Ministro Salgado Filho, Soteco, Vila Velha - ES", -20.348, -40.316, Categoria.BURACO_VIA, Prioridade.ALTA, Situacao.RECEBIDA),
                criar("RGV-DEMO-024", "Luminária apagada em frente a ponto de ônibus.", "Avenida Luciano das Neves, Divino Espírito Santo, Vila Velha - ES", -20.345, -40.3, Categoria.ILUMINACAO, Prioridade.MEDIA, Situacao.RECEBIDA),
                criar("RGV-DEMO-025", "Acesso de pedestres bloqueado por poste e obstáculos na calçada.", "Rua João Pessoa, Boa Vista, Vila Velha - ES", -20.349, -40.32, Categoria.ACESSIBILIDADE, Prioridade.ALTA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-026", "Acúmulo de lixo domiciliar fora do horário de coleta.", "Rua Castelo, Ibes, Vila Velha - ES", -20.356, -40.323, Categoria.LIMPEZA_URBANA, Prioridade.BAIXA, Situacao.RESOLVIDA),
                criar("RGV-DEMO-027", "Buraco aberto na pista próximo a uma esquina.", "Rua Antônio Régis dos Santos, Araçás, Vila Velha - ES", -20.365, -40.333, Categoria.BURACO_VIA, Prioridade.CRITICA, Situacao.RECEBIDA),
                criar("RGV-DEMO-028", "Poste com lâmpada queimada em via de acesso ao bairro.", "Rua Vitória, Cristóvão Colombo, Vila Velha - ES", -20.34, -40.31, Categoria.ILUMINACAO, Prioridade.MEDIA, Situacao.EM_ANALISE),
                criar("RGV-DEMO-029", "Rampa de travessia apresenta desnível e dificulta acessibilidade.", "Avenida Santa Leopoldina, Coqueiral de Itaparica, Vila Velha - ES", -20.364, -40.306, Categoria.ACESSIBILIDADE, Prioridade.ALTA, Situacao.RECEBIDA),
                criar("RGV-DEMO-030", "Descarte de móveis velhos e sacolas em calçada pública.", "Rua Sete, Cobilândia, Vila Velha - ES", -20.346, -40.339, Categoria.LIMPEZA_URBANA, Prioridade.MEDIA, Situacao.RECEBIDA)
            );
            repository.saveAll(dados);
            System.out.println("Massa de demonstração carregada: " + dados.size() + " denúncias fictícias.");
        };
    }

    private static Denuncia criar(String protocolo, String descricao, String endereco,
                                  double latitude, double longitude, Categoria categoria,
                                  Prioridade prioridade, Situacao situacao) {
        Denuncia d = new Denuncia();
        d.setProtocolo(protocolo);
        d.setDescricao(descricao);
        d.setEndereco(endereco);
        d.setLatitude(latitude);
        d.setLongitude(longitude);
        d.setCategoriaInformada(categoria);
        d.setCategoriaSugerida(categoria);
        d.setPrioridadeSugerida(prioridade);
        d.setSituacao(situacao);
        d.setJustificativaIa("Registro fictício inserido para demonstração do sistema.");
        d.setMetodoClassificacao("DEMONSTRACAO");
        return d;
    }
}
