# Arquitetura e evolução da versão final

## Componentes

Angular → ApiService (HTTP) → Controller → Service → Repository/Specifications → H2.

- Controller: contratos HTTP, validação da entrada e respostas públicas sem anexos.
- Service: cadastro, consulta filtrada, ordenação e persistência dos relatos.
- Repository: execução dos filtros no banco, antes da paginação.
- CsvDenunciaExporter: serialização independente de HTTP, com escape de aspas e neutralização de fórmulas de planilha.
- ClassificadorDenuncia: integração Groq e contingência local. Chaves exclusivamente no ambiente.
- PainelComponent: filtros, cancelamento de requisições antigas, estados de carregamento/erro e limpeza do mapa ao sair.

Optou-se por um monólito modular por funcionalidade, com frontend separado. Não há necessidade de microsserviços para esta entrega acadêmica.

## Contrato de consulta

`GET /api/denuncias?pagina=0&tamanho=6&categoria=BURACO_VIA&prioridade=ALTA&situacao=RECEBIDA`

Retorna `itens`, `pagina`, `tamanho`, `total` e `totalPaginas`. Ordem: criação descendente, ID descendente como desempate. Filtros opcionais. Os indicadores do painel representam a base completa; mapa e lista representam a página filtrada.

`GET /api/denuncias/exportar.csv` aceita os mesmos filtros e exporta todos os resultados, sem limite de 50 e sem paginação.

## TDD e verificação

Os commits registram os testes antes da implementação (RED), seguidos das correções (GREEN). Cenários: filtro antes de paginar, total filtrado, exportação acima de 50 registros, escape CSV, campos ausentes e neutralização de fórmulas.

Execute `./mvnw test` (Windows: `.\mvnw.cmd test`). Os testes usam H2 em memória, isolado dos dados locais. No frontend: `cd frontend`, `pnpm install`, `pnpm build`.

O workflow Quality roda testes do backend e build do Angular. Não usa tokens de serviços externos.

## Limitações conhecidas e preparação para publicação

- A gestão em `/gestao` e a atualização de situação exigem `Authorization: Bearer` com `ADMIN_API_TOKEN`. Sem configuração, ficam indisponíveis (503); credencial ausente/incorreta retorna 401. O navegador mantém a credencial somente na memória da tela, sem cookies ou armazenamento persistente. Para implantação pública, usar HTTPS, token aleatório longo, rotação e preferencialmente identidade individual com auditoria.
- Anexos permanecem locais. Validação pelo conteúdo real do arquivo, compensação em falhas de persistência e migração para armazenamento gerenciado ainda precisam ser implementadas.
- O mapa depende do token LocationIQ; a classificação depende de Groq e pode recorrer às regras locais.
- Validação manual no navegador executada: descrição obrigatória, criação com protocolo, confirmação, painel atualizado, filtro com estado vazio, credencial inválida, entrada autorizada, mudança de situação e saída. Testes visuais automatizados ainda não foram adicionados.
- H2 atende à demonstração local; migração PostgreSQL e versionamento de schema são próximos passos.

## Roteiro de aceite manual

1. Criar denúncia por endereço e por pino; conferir protocolo e classificação.
2. Entrar e sair do painel; conferir os novos relatos no topo.
3. Combinar filtros e avançar/voltar páginas; verificar contagem e mapa.
4. Exportar CSV e conferir filtros, acentos e ausência de anexos.
5. Repetir em tela estreita, pelo teclado e com backend indisponível.
