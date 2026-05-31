# Relatório Técnico Do Teste de Caixa Branca

## **1. Introdução**

- Objetivo: Revisar, analisar e corrigir a implementação de autenticação presente em `Login/User.java`.
- Código analisado: [Login/User.java](Login/User.java#L1)
- Escopo: análise estática, grafo de fluxo, cálculo de complexidade ciclomática e caminhos básicos.

## **2. Análise Estática do Código**

- Documentação: adicionados comentários e javadoc mínimos; recomenda-se documentação adicional e logs estruturados.
- Nomenclatura: métodos com nomes claros (`conectarBD`, `verificarUsuario`), porém recomenda-se usar inglês em projetos profissionais.
- Legibilidade: código organizado; uso de `try-with-resources` melhora compreensão.
- Tratamento de exceções: antes havia `catch (Exception) { }` silencioso; foi substituído por tratamento que registra mensagens. Recomenda-se uso de `SLF4J`/`Logback`.
- Segurança: removida concatenação de SQL; agora usa `PreparedStatement`. Recomendado: hashing de senhas (bcrypt/argon2) em vez de comparar texto plano.
- Conexões: driver corrigido para `com.mysql.cj.jdbc.Driver`; credenciais lidas de variáveis de ambiente com fallback (inseguro em produção).
- Vulnerabilidades: senhas em texto plano, possibilidade de vazamento de informações via logs; melhorar gestão de credenciais.
- Boas práticas: encapsulamento de campos (`nome`, `authenticated`) e getters adicionados; separação de responsabilidades (DAO vs serviço) recomendada.

## **3. Grafo de Fluxo**

![Grafo de Fluxo](grafo.drawio.png)

Explicação dos fluxos (corresponde ao método `verificarUsuario`):
- Início → `conectarBD()` → se `conn == null` retorna `false`.
- Se conexão OK → preparar e parametrizar SQL → executar consulta.
- `rs.next()` true → `authenticated = true` e `nome = rs.getString("nome")` → retorno `true`.
- `rs.next()` false → retorno `false`.
- Qualquer `SQLException` durante preparo/executação → captura e retorno `false`.

**4. Complexidade Ciclomática**

A fórmula usada:  
V(G) = E − N + 2P

Consideramos P = 1 (grafo conexo).

A seguir, duas análises conforme inclusão/exclusão do nó de `catch` no grafo:

A) Análise excluindo nó de `catch` (contagem das decisões lógicas principais)
- Nós (N) enumerados: Start (1), conectarBD (2), decisão `conn==null?` (3), preparar SQL (4), executar query (5), decisão `rs.next?` (6), atribuir resultado true (7), retorno/End (8).  
  N = 8
- Arestas (E) enumeradas: Start→Conectar (1), Conectar→decisão (2), decisão true→Return (3), decisão false→Preparar (4), Preparar→Executar (5), Executar→decisão rs.next (6), rs.next true→Atribuir (7), Atribuir→Return (8), rs.next false→Return (9).
  E = 9

V(G) = 9 − 8 + 2·1 = 3

Interpretação: V(G) = 3 → número mínimo de caminhos independentes = 3.

B) Análise incluindo nó de `catch` (contabilizando fluxo de exceção explicitamente)
- Nós (N): os anteriores + nó Catch (9).  N = 9
- Arestas (E): as anteriores + aresta de erro para Catch + aresta Catch→Return.  E = 11

V(G) = 11 − 9 + 2·1 = 4

Interpretação: contando caminho de exceção, V(G) = 4.

Observação: ambas as análises são válidas; deve-se justificar no relatório qual representação do grafo foi adotada. A prática comum é usar número de decisões + 1 (aqui 2 decisões → 3 caminhos).

## **5. Caminhos Básicos**

Identificamos os caminhos independentes a seguir (cobrem cenários de teste):

- Caminho 1 — Conexão bem-sucedida + usuário encontrado
  - Fluxo: Start → conectarBD() (conn != null) → preparar SQL → executar query → rs.next() == true → set authenticated = true; obter `nome` → return true
  - Cenário: credenciais corretas; resultado esperado: `true` e `getNome()` com o nome.

- Caminho 2 — Conexão bem-sucedida + usuário NÃO encontrado
  - Fluxo: Start → conectarBD() (conn != null) → preparar SQL → executar query → rs.next() == false → return false
  - Cenário: login inexistente ou senha incorreta; resultado esperado: `false`.

- Caminho 3 — Conexão NÃO estabelecida (conn == null)
  - Fluxo: Start → conectarBD() retorna `null` → return false
  - Cenário: BD indisponível, driver ausente, credenciais inválidas; resultado esperado: `false` e log de erro.

- Caminho 4 — Exceção em tempo de execução (SQLException)
  - Fluxo: Start → conectarBD() (conn != null) → preparar/executar → SQLException → catch → return false
  - Cenário: falha de execução SQL/timeout/erro de driver; resultado esperado: `false` e log do erro.

Relação com casos de teste: os casos mínimos para cobrir caminhos (1–3) correspondem a V(G)=3; incluir teste para exceção cobre o caminho 4 quando V(G)=4.

## **6. Melhorias Implementadas**

- Uso de `PreparedStatement` para evitar SQL Injection.
- Uso de `try-with-resources` para fechamento seguro de `Connection`, `PreparedStatement` e `ResultSet`.
- Correção do driver JDBC para `com.mysql.cj.jdbc.Driver` e refinamento da URL JDBC.
- Encapsulamento de campos e adição de getters (`getNome()`, `isAuthenticated()`).
- Inclusão de logging mínimo para facilitar depuração (recomenda-se logger profissional).
- Recomendações: armazenar senhas com hashing (bcrypt/argon2), mover credenciais para variáveis de ambiente ou cofre de segredos, e separar camada de acesso a dados (DAO).

## **7. Conclusão**

- Testes estruturais (com base na complexidade ciclomática) ajudam a definir um conjunto mínimo de casos de teste que aumentam a cobertura lógica.
- Dificuldades encontradas: código inicial tinha práticas inseguras (concatenação SQL, swallow exceptions) e configuração de driver/URL incorreta.
- Impacto da revisão: redução direta de vulnerabilidades (prevenção de SQL Injection), melhor manutenção e observabilidade.
- Importância da qualidade: práticas de codificação simples reduzem riscos em produção e facilitam testes.



Arquivo analisado: [Login/User.java](Login/User.java#L1)

Imagem do grafo: [grafo.drawio.png](grafo.drawio.png)



## Autor 
Giovanni Pereira Valente 
