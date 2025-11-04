# App Flow, Pages and Roles - Sistema de Gestão de Catequese

## Site map (top-level pages only)

1. **Dashboard** — Visão geral personalizada com métricas e ações rápidas por perfil.
2. **Centros** — Gerir centros de catequese (adicionar, editar, arquivar).
3. **Salas** — Configurar salas por centro (capacidade, nome, observações).
4. **Horários** — Definir horários disponíveis para turmas (dia, hora início/fim).
5. **Etapas** — Configurar etapas catequéticas (nome, idades, ordem sequencial).
6. **Catequistas** — Gerir catequistas (formações, etapas preferidas, disponibilidade).
7. **Catecúmenos** — Cadastro de catecúmenos (dados pessoais, encarregados, histórico).
8. **Matrículas** — Inscrever catecúmenos em etapas e anos letivos (validação automática).
9. **Turmas** — Criar, alocar e gerir turmas (manual ou automática).
10. **Sacramentos** — Registar sacramentos realizados e agendar cerimónias.
11. **Presenças** — Marcar presenças e consultar taxas de frequência.
12. **Relatórios** — Gerar relatórios (listas, estatísticas, exportações PDF/Excel).
13. **Configuração** — Gerir utilizadores, perfis, notificações e backup.

---

## Purpose of each page

| **Página**        | **Propósito**                                                                                   |
|-------------------|-------------------------------------------------------------------------------------------------|
| **Dashboard**     | Centralizar métricas e ações urgentes (matrículas pendentes, turmas sem catequista, próximos sacramentos). |
| **Centros**       | Organizar centros de catequese por localização, coordenador e estado ativo.                    |
| **Salas**         | Definir capacidade e disponibilidade de espaços físicos para turmas.                           |
| **Horários**      | Criar horários reutilizáveis para alocação automática de turmas.                               |
| **Etapas**        | Configurar etapas catequéticas com requisitos de idade e sequência obrigatória.                |
| **Catequistas**   | Cadastrar catequistas, registar formações e preferências de etapas.                            |
| **Catecúmenos**   | Manter registo completo de catecúmenos (dados pessoais, histórico de etapas, sacramentos).     |
| **Matrículas**    | Inscrever catecúmenos validando idade, pré-requisitos e disponibilidade de vagas.              |
| **Turmas**        | Alocar automaticamente turmas ou ajustar manualmente (sala, horário, catequista).              |
| **Sacramentos**   | Agendar cerimónias, gerar listas de participantes e registar sacramentos concluídos.           |
| **Presenças**     | Marcar presenças por sessão, calcular taxa automática e identificar riscos de abandono.        |
| **Relatórios**    | Exportar listas oficiais, estatísticas anuais e dados para diocese.                            |
| **Configuração**  | Gerir utilizadores, perfis de acesso, notificações email e políticas de backup.                |

---

## User roles and access levels

| **Perfil**            | **Permissões-chave**                                      | **Secções acessíveis**                          | **Ações restritas**                              |
|-----------------------|-----------------------------------------------------------|-------------------------------------------------|--------------------------------------------------|
| **Administrador**     | Acesso total, criar/editar/eliminar qualquer dado        | Todas as secções do sistema                     | Nenhuma restrição (acesso privilegiado)          |
| **Coordenador Centro**| Gerir seus centros, salas, turmas, matrículas            | Dashboard, Centros (seus), Salas, Turmas, Matrículas, Catequistas, Catecúmenos, Relatórios (seus centros) | Não edita outros centros, não cria etapas globais, não elimina utilizadores |
| **Catequista**        | Ver suas turmas, marcar presenças, consultar alunos      | Dashboard (suas turmas), Presenças, Catecúmenos (suas turmas), Sacramentos (consulta) | Não cria matrículas, não edita turmas, não acede relatórios globais |
| **Catecumeno**        | Consultar seu perfil, histórico, calendário de aulas     | Dashboard pessoal, Perfil, Calendário, Sacramentos (próprios) | Acesso total bloqueado, apenas leitura de dados pessoais |

---

## Primary user journeys (3-step max each)

### 1. Nova matrícula de catecúmeno

**Intenção**: Inscrever catecúmeno numa etapa válida para o ano letivo ativo.

1. **Dashboard → Matrículas → "Nova Matrícula"**: Selecionar catecúmeno existente ou criar novo.
2. **Escolher etapa**: Sistema valida idade automaticamente (bloqueia se incompatível).
3. **Confirmar**: Matrícula registada, email de confirmação enviado ao encarregado.

**Resultado esperado**: Catecúmeno matriculado com validações cumpridas, pronto para alocação em turma.

---

### 2. Confirmação de matrícula

**Intenção**: Encarregado confirma recepção e valida dados após matrícula online.

1. **Email recebido**: Clicar em link de confirmação (redireciona para portal).
2. **Rever dados**: Verificar nome, idade, etapa, horário preferencial.
3. **Confirmar ou solicitar correção**: Estado muda para "Confirmada" ou gera notificação para secretaria.

**Resultado esperado**: Matrícula confirmada, coordenador notificado, catecúmeno elegível para alocação.

---

### 3. Criação de turma automática

**Intenção**: Alocar automaticamente matrículas em turmas respeitando capacidade de salas.

1. **Dashboard → Turmas → "Alocar Automaticamente"**: Sistema agrupa por (centro, etapa, faixa etária).
2. **Revisar sugestões**: Lista de turmas geradas com sala, horário, catequista sugerido.
3. **Aprovar ou ajustar**: Coordenador confirma ou move alunos manualmente entre turmas.

**Resultado esperado**: Turmas criadas com alocação otimizada, catequistas notificados.

---

### 4. Atribuição de catequistas a turmas

**Intenção**: Associar catequista disponível a turma sem responsável.

1. **Dashboard → Turmas → Selecionar turma sem catequista**: Abrir detalhes da turma.
2. **Escolher catequista**: Dropdown filtra por etapa preferida e disponibilidade de horário.
3. **Atribuir**: Catequista recebe notificação com lista de alunos e calendário.

**Resultado esperado**: Turma completa com catequista, pronta para iniciar sessões.

---

### 5. Registo de sacramento realizado

**Intenção**: Marcar sacramento como concluído após cerimónia.

1. **Sacramentos → Calendário → Selecionar evento**: Abrir sacramento agendado (ex.: Primeira Comunhão 2025-05-10).
2. **Marcar participantes presentes**: Checkboxes por catecúmeno, campo observações opcional.
3. **Finalizar**: Sacramento registado, certificados gerados automaticamente para impressão.

**Resultado esperado**: Histórico atualizado, catecúmenos elegíveis para próxima etapa.

---

### 6. Geração de relatório anual

**Intenção**: Exportar estatísticas completas do ano letivo para diocese.

1. **Relatórios → "Relatório Anual"**: Selecionar ano letivo e centro (ou "Todos").
2. **Escolher formato**: PDF (oficial) ou Excel (editável).
3. **Descarregar**: Ficheiro gerado com total de matrículas, taxa de conclusão, sacramentos por etapa.

**Resultado esperado**: Relatório completo disponível para envio à diocese ou arquivo.

---

## Navigation patterns & shortcuts

### 1. Menu lateral fixo (desktop)

**Critério**: Secções principais sempre visíveis, grupos colapsáveis (Gestão, Catequese, Relatórios).  
**Uso**: Navegação primária em ecrãs ≥1024px, ícones + labels, highlight de rota ativa.

### 2. Breadcrumbs (todas as páginas internas)

**Critério**: Mostrar caminho de navegação (ex.: Dashboard > Centros > São João > Salas).  
**Uso**: Facilitar retorno a níveis anteriores, máximo 4 níveis visíveis.

### 3. Barra superior com busca global

**Critério**: Pesquisar catecúmenos, turmas, catequistas por nome ou ID.  
**Uso**: Atalho para acesso direto sem navegar menus, resultados em dropdown com preview.

### 4. Ações rápidas contextuais

**Critério**: Botões flutuantes em listas (ex.: "Adicionar Matrícula" na página Matrículas).  
**Uso**: Ações primárias sempre visíveis, cor primária `#4A5FAD`, ícone + label.

### 5. Atalhos de teclado (power users)

**Critério**: `Ctrl+K` abre busca global, `Esc` fecha modais, `Enter` confirma ações.  
**Uso**: Acelerar navegação para coordenadores avançados, documentado em tooltip.

---

## Responsive behavior

### Mobile (<640px)

- **Layout**: Coluna única, menu lateral vira drawer (hamburguer), breadcrumbs colapsam para "< Voltar".
- **Interações**: Listas tornam-se cartões verticais, tabelas horizontais scroll, botões ocupam largura total.
- **Otimização**: Formulários multi-step com barra de progresso, campos grandes (44px altura mínima).

### Tablet (640–1024px)

- **Layout**: 2 colunas em dashboards, sidebar semi-aberta (ícones visíveis), breadcrumbs completos.
- **Interações**: Tabelas completas com scroll horizontal se necessário, modais ocupam 70% largura.
- **Otimização**: Touch targets 48×48px, hover states funcionam mas não obrigatórios.

### Desktop (>1024px)

- **Layout**: 12 colunas, sidebar fixa à esquerda (240px), área de conteúdo máx 1200px centrada.
- **Interações**: Hover effects ativos, tooltips em ícones, drag-and-drop em turmas/calendário.
- **Otimização**: Atalhos de teclado visíveis, multi-seleção em listas (Shift+Click).

---

## Accessibility & usability

### 5 regras práticas

1. **Foco visível**: Outline azul 2px em todos os interactivos (botões, links, inputs), nunca remover.
2. **Navegação por teclado**: Tab percorre elementos lógicos, Enter ativa, Esc cancela, Shift+Tab volta.
3. **Rótulos claros**: Labels sempre visíveis acima de inputs, placeholders não substituem labels.
4. **Feedback imediato**: Validação inline (<2s após blur), mensagens de sucesso/erro com ícones.
5. **Tolerância a erro**: Confirmação em ações destrutivas (eliminar turma), undo disponível em 5s.

### Exemplo de correção empática

❌ **Erro frio**: "Campo obrigatório."  
✅ **Correção empática**: "Preencha a data de nascimento para continuar. Necessária para validar a idade."

---

## Data visibility & hierarchy

### Regra: "Primeiro contexto, depois detalhe"

**Nível 1 (Dashboard)**: Cards com métricas agregadas (ex.: "15 matrículas pendentes", "3 turmas sem catequista").  
**Nível 2 (Listas)**: Tabelas ou cartões com dados essenciais (nome, idade, estado), ação primária visível.  
**Nível 3 (Detalhes)**: Modal ou página completa com todos os campos, histórico, ações secundárias.

### Exemplo de navegação hierárquica

1. **Dashboard → Card "Centro São João"**: Clicar abre lista de salas do centro.
2. **Lista de Salas → Linha "Sala A (25 lugares)"**: Clicar abre modal com detalhes (horários ocupados, turmas alocadas).
3. **Modal Sala A → Botão "Editar Capacidade"**: Inline edit sem sair do contexto.

### Tipos de apresentação

- **Dashboards**: Cards com ícones, números grandes, gráficos simples (barras, donuts).
- **Listas**: Tabelas com paginação (25 itens/página), filtros no topo, ordenação por coluna.
- **Modais**: Formulários centrados (máx 600px largura), 2 ações (Confirmar/Cancelar).
- **Gráficos**: Recharts para estatísticas (evolução de matrículas, ocupação por etapa), tooltips informativos.

---

## System flows summary

**Fluxo macro (6 linhas)**:

1. **Admin cria estrutura base**: Centros → Salas → Horários → Etapas (setup inicial).
2. **Coordenador gere matrículas**: Catecúmenos cadastrados → Matrículas validadas → Alocação automática de Turmas.
3. **Turmas recebem Catequistas**: Sistema sugere por etapa preferida, coordenador confirma ou ajusta.
4. **Catequistas marcam Presenças**: Interface semanal, taxa calculada automaticamente, alertas se <75%.
5. **Sacramentos agendados**: Calendário vincula turmas a cerimónias, listas geradas para padre.
6. **Relatórios exportados**: Estatísticas por centro/etapa/ano, PDFs oficiais para diocese/arquivo.

---

## Acceptance checklist

- [ ] **Site map completo**: 13 páginas principais listadas com propósito claro?
- [ ] **Perfis e permissões**: Tabela com 4 perfis (Admin, Coordenador, Catequista, Catecumeno) e ações restritas?
- [ ] **6 user journeys**: Cada um com 3 passos (Intenção → Ações → Resultado)?
- [ ] **Padrões de navegação**: 5 padrões descritos (menu lateral, breadcrumbs, busca, ações rápidas, atalhos)?
- [ ] **Breakpoints responsivos**: 3 dispositivos (mobile, tablet, desktop) com diferenças de layout?
- [ ] **Acessibilidade presente**: 5 regras práticas + exemplo de correção empática?
- [ ] **Hierarquia de dados**: Regra "contexto → detalhe" explicada com exemplo de 3 níveis?

---

👉 **Se o `app-flow-pages-and-roles.md` estiver completo, diga 'OK — concluído' para receber o resumo final e próximos passos.**
