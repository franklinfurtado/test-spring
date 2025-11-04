# Implementation Plan - Sistema de Gestão de Catequese

## Step-by-step build sequence (mindless micro-tasks)

### SETUP (Semana 1)

**1. Configuração inicial Lovable Cloud**
- **Ação**: Ativar Lovable Cloud, criar projeto base React + TypeScript + Tailwind.
- **Resultado**: Projeto funcional com autenticação básica, estrutura de pastas criada.
- **Pré-requisitos**: Nenhum.

**2. Design system e componentes base**
- **Ação**: Configurar `index.css` e `tailwind.config.ts` com cores, tokens, gradientes semânticos.
- **Resultado**: Sistema de design completo, botões/cards/forms com variantes hero/primary/secondary.
- **Pré-requisitos**: Projeto base criado.
- **Exemplo**: Definir `--primary: 220 70% 50%` (azul católico), `--accent: 42 100% 50%` (dourado litúrgico).

**3. Schema de base de dados (Fase 1)**
- **Ação**: Criar tabelas: `centros`, `salas`, `etapas`, `horarios`, `ano_letivo`, `usuarios`, `user_roles`.
- **Resultado**: 7 tabelas criadas com RLS ativado, enum `app_role` (admin, coordenador, catequista, secretaria).
- **Pré-requisitos**: Lovable Cloud ativo.
- **Exemplo**: `centros (id, nome, morada, coordenador_id FK usuarios)`, chave única `(nome)`.

**4. Função de segurança `has_role`**
- **Ação**: Criar função SQL `security definer` para verificar roles sem recursão RLS.
- **Resultado**: Função `public.has_role(user_id, role)` retorna boolean.
- **Pré-requisitos**: Tabela `user_roles` criada.

**5. RLS policies básicas**
- **Ação**: Aplicar políticas: admin vê tudo, coordenador vê seus centros, catequista vê suas turmas.
- **Resultado**: 12 políticas RLS ativas (4 por entidade: select, insert, update, delete).
- **Pré-requisitos**: Função `has_role` criada.
- **Exemplo**: `create policy "coord_select_centros" on centros for select using (coordenador_id = auth.uid())`.

**6. Seed data de teste**
- **Ação**: Popular BD com 2 centros, 6 salas, 5 etapas padrão, 4 horários típicos.
- **Resultado**: Dados prontos para testes, 1 admin e 2 coordenadores criados.
- **Pré-requisitos**: Schema completo.
- **Exemplo**: Etapa "Primeira Comunhão" (idade_min=8, idade_max=10, ordem_seq=2).

---

### MVP (Semanas 2–7)

#### Módulo: Autenticação e Perfis

**7. Página de login/signup**
- **Ação**: Criar `/auth` com formulário email/password, toggle login↔signup, validação Zod.
- **Resultado**: Usuários registam-se e fazem login, redirecionamento automático para dashboard.
- **Pré-requisitos**: Lovable Cloud auth configurado.

**8. Gestão de sessões**
- **Ação**: Implementar `useAuth` hook com `onAuthStateChange`, guardar session + user state.
- **Resultado**: Sessão persiste após refresh, logout limpa estado, token auto-refresh funciona.
- **Pré-requisitos**: Página auth criada.

**9. Atribuição inicial de roles**
- **Ação**: Edge function `assign-role` adiciona role 'secretaria' ao primeiro signup (manual upgrade para admin depois).
- **Resultado**: Novos users têm role default, admin pode promover via interface.
- **Pré-requisitos**: Tabela `user_roles`, função `has_role`.

#### Módulo: Centros e Salas

**10. CRUD de centros (UI)**
- **Ação**: Criar página `/centros` com tabela (shadcn Table), botões Adicionar/Editar/Eliminar.
- **Resultado**: Admin/coordenador cria/edita centros, filtro por nome funciona.
- **Pré-requisitos**: Auth funcional, tabela `centros` criada.

**11. CRUD de centros (lógica)**
- **Ação**: Edge function `manage-centro` valida nome único, associa coordenador, verifica permissões.
- **Resultado**: Erros amigáveis se nome duplicado, RLS impede acesso não autorizado.
- **Pré-requisitos**: UI de centros criada.

**12. CRUD de salas**
- **Ação**: Nested dentro de `/centros/:id`, listar/adicionar/editar salas com campo `capacidade > 0`.
- **Resultado**: Cada centro mostra suas salas, validação inline de capacidade.
- **Pré-requisitos**: CRUD centros funcional.
- **Exemplo**: Sala "São José" capacidade 25, chave única `(centro_id, nome)`.

**13. Dashboard de coordenador**
- **Ação**: Criar `/dashboard` com cards: "Centros geridos", "Turmas ativas", "Matrículas pendentes", "Ocupação salas".
- **Resultado**: Coordenador vê estatísticas em tempo real, clique em card navega para detalhe.
- **Pré-requisitos**: Módulo centros completo.

#### Módulo: Etapas e Horários

**14. CRUD de etapas**
- **Ação**: Página `/etapas` com formulário: nome, idade_min, idade_max, ordem_sequencial.
- **Resultado**: Admin cria etapas personalizadas, validação `idade_min < idade_max`, ordem única.
- **Pré-requisitos**: Auth admin.
- **Exemplo**: Etapa "Confirmação" (idade 14-16, ordem 4).

**15. CRUD de horários**
- **Ação**: Página `/horarios` com campos: dia_semana (dropdown), hora_inicio, hora_fim.
- **Resultado**: Horários reutilizáveis por turmas, validação `hora_inicio < hora_fim`.
- **Pré-requisitos**: Nenhum adicional.

#### Módulo: Catecúmenos e Matrículas

**16. CRUD de catecúmenos**
- **Ação**: Página `/catecumenos` com formulário: nome, data_nascimento, encarregado (select de pessoas), observações.
- **Resultado**: Secretária adiciona catecúmenos, idade calculada automaticamente.
- **Pré-requisitos**: Tabela `pessoas` (encarregados) criada.

**17. Validação de idade por etapa (trigger DB)**
- **Ação**: Criar trigger `validate_age_before_matricula` que verifica `idade BETWEEN etapa.idade_min AND idade_max`.
- **Resultado**: Matrícula rejeitada se idade incompatível, mensagem clara ao usuário.
- **Pré-requisitos**: Tabelas `catecumenos`, `etapas`, `matriculas` criadas.

**18. Formulário de matrícula (UI)**
- **Ação**: Página `/matriculas/nova` com steps: 1) Selecionar catecúmeno, 2) Escolher etapa, 3) Confirmar.
- **Resultado**: Wizard multi-step, validação inline, botão "Voltar" funciona.
- **Pré-requisitos**: CRUD catecúmenos, etapas.

**19. Lógica de matrícula (edge function)**
- **Ação**: Edge function `create-matricula` valida pré-requisitos (sacramento anterior feito), insere em `matriculas`.
- **Resultado**: Bloqueia matrícula se Confirmação sem Primeira Comunhão, retorna erro específico.
- **Pré-requisitos**: Trigger de idade, tabela `matriculas`.
- **Exemplo**: Catecúmeno 10 anos em etapa "Confirmação" (min 14) → erro "Idade insuficiente".

**20. Listagem de matrículas**
- **Ação**: Página `/matriculas` com filtros: centro, etapa, ano letivo, estado (pendente/ativa/reprovada).
- **Resultado**: Coordenador vê todas matrículas do seu centro, exporta lista Excel.
- **Pré-requisitos**: Matrículas criadas.

#### Módulo: Alocação Automática de Turmas

**21. Algoritmo de alocação (edge function)**
- **Ação**: Edge function `auto-allocate-turmas` agrupa matrículas por (centro, etapa, faixa_idade), atribui horário + sala disponível.
- **Resultado**: Turmas criadas automaticamente, respeitando limite `sala.capacidade`, horários sem conflito.
- **Pré-requisitos**: Matrículas, salas, horários criados.
- **Exemplo**: 30 matrículas etapa "Primeira Comunhão" → 2 turmas (15+15), salas diferentes.

**22. Interface de revisão de turmas**
- **Ação**: Página `/turmas/revisao` mostra turmas geradas, botão "Aprovar" ou "Editar manualmente".
- **Resultado**: Coordenador ajusta se necessário (mover aluno entre turmas), confirma alocação.
- **Pré-requisitos**: Alocação automática funcional.

**23. CRUD de turmas manual**
- **Ação**: Página `/turmas/:id/editar` permite alterar sala, horário, catequista, adicionar/remover alunos.
- **Resultado**: Override manual da alocação automática, validações mantêm limite de capacidade.
- **Pré-requisitos**: Interface de revisão.

#### Módulo: Catequistas e Formações

**24. CRUD de catequistas**
- **Ação**: Página `/catequistas` com formulário: pessoa (FK), formações concluídas (multi-select), etapas_preferidas.
- **Resultado**: Admin cadastra catequistas, associa formações.
- **Pré-requisitos**: Tabela `catequistas`, `formacoes` criada.

**25. Alocação prioritária de catequistas**
- **Ação**: Modificar edge function `auto-allocate-turmas` para atribuir catequista com etapa_preferida = etapa_turma.
- **Resultado**: Turmas de "Primeira Comunhão" alocam catequista que preferiu essa etapa.
- **Pré-requisitos**: CRUD catequistas, alocação automática v1.

**26. Dashboard do catequista**
- **Ação**: Página `/catequista/dashboard` mostra turmas atribuídas, próximas aulas, lista de alunos.
- **Resultado**: Catequista acede rápido às suas turmas, botão "Marcar presenças".
- **Pré-requisitos**: Catequistas associados a turmas.

#### Módulo: Exportação e Relatórios

**27. Exportação PDF de listas**
- **Ação**: Edge function `generate-pdf` usa biblioteca jsPDF, cria lista de turma com cabeçalho paroquial.
- **Resultado**: Botão "Exportar PDF" em `/turmas/:id` gera ficheiro `Turma_SaoJoao_PrimeiraComunhao.pdf`.
- **Pré-requisitos**: Turmas criadas.

**28. Exportação Excel de estatísticas**
- **Ação**: Edge function `export-excel` usa ExcelJS, gera relatório: total matrículas, ocupação salas, taxa por etapa.
- **Resultado**: Dashboard tem botão "Exportar Estatísticas", ficheiro `Estatisticas_2024-2025.xlsx` baixado.
- **Pré-requisitos**: Dashboard coordenador funcional.

**29. Checkpoint MVP**
- **Ação**: Teste de usabilidade 3×30 min com coordenadores reais, matricular 10 alunos, alocar turmas, exportar lista.
- **Resultado**: NPS ≥7, tempo de matrícula <5 min, zero erros de alocação.
- **Pré-requisitos**: Todos os módulos MVP completos.

---

### V1 (Semanas 8–11)

#### Módulo: Presenças e Aprovações

**30. Marcação de presenças (UI)**
- **Ação**: Página `/turmas/:id/presencas` com lista de alunos, checkboxes por data, botão "Guardar".
- **Resultado**: Catequista marca presenças de uma sessão em <2 min.
- **Pré-requisitos**: Dashboard catequista.

**31. Cálculo automático de taxa de presença**
- **Ação**: Trigger DB `update_taxa_presenca` recalcula `presencas/total_aulas * 100` após cada insert em `presencas`.
- **Resultado**: Dashboard mostra taxa em tempo real, alerta se <75%.
- **Pré-requisitos**: Marcação de presenças funcional.

**32. Promoção/reprovação (lógica)**
- **Ação**: Edge function `finalize-ano-letivo` move matrículas com taxa ≥75% para próxima etapa, marca <75% como reprovadas.
- **Resultado**: Botão "Finalizar Ano" no dashboard, confirmação modal, log de ações.
- **Pré-requisitos**: Taxa de presença calculada.
- **Exemplo**: Aluno com 70% presença em "Primeira Comunhão" → repete etapa no ano seguinte.

**33. Interface de gestão de reprovações**
- **Ação**: Página `/matriculas/reprovadas` lista alunos reprovados, botão "Promover manualmente" (admin only).
- **Resultado**: Coordenador justifica promoção excepcional, log de auditoria registado.
- **Pré-requisitos**: Lógica de promoção implementada.

#### Módulo: Calendário de Sacramentos

**34. CRUD de sacramentos**
- **Ação**: Página `/sacramentos` com campos: nome, data_realizacao, centro, descrição.
- **Resultado**: Admin cria evento "Primeira Comunhão Paroquial 2025-05-10".
- **Pré-requisitos**: Tabela `sacramentos`.

**35. Associação sacramento ↔ turmas**
- **Ação**: Interface drag-drop em `/calendario` permite arrastar turma para data de sacramento.
- **Resultado**: Tabela `calendario_sacramento` liga turma_id + sacramento_id + data_prevista.
- **Pré-requisitos**: CRUD sacramentos, turmas finalizadas.

**36. Geração de lista de participantes**
- **Ação**: Página `/sacramentos/:id/participantes` mostra alunos de todas as turmas associadas, exporta PDF.
- **Resultado**: Lista oficial para padre/cerimónia com nomes ordenados alfabeticamente.
- **Pré-requisitos**: Calendário de sacramentos funcional.

#### Módulo: Notificações Email

**37. Setup SMTP (edge function)**
- **Ação**: Configurar secret `SMTP_HOST`, `SMTP_USER`, `SMTP_PASSWORD` via Lovable Cloud secrets.
- **Resultado**: Edge function `send-email` envia emails usando Resend/SendGrid.
- **Pré-requisitos**: Lovable Cloud secrets ativo.

**38. Email de confirmação de matrícula**
- **Ação**: Trigger `after_matricula_insert` chama edge function `send-email` com template "Matrícula confirmada".
- **Resultado**: Encarregado recebe email 30s após matrícula, inclui link para portal (V2).
- **Pré-requisitos**: Setup SMTP completo.

**39. Lembrete de sacramento (7 dias antes)**
- **Ação**: Cron job diário verifica `calendario_sacramento.data_prevista = hoje+7`, envia email a encarregados.
- **Resultado**: Famílias recebem lembrete automático, taxa de presença aumenta.
- **Pré-requisitos**: Calendário de sacramentos, email funcional.

**40. Checkpoint V1**
- **Ação**: Smoke test com 2 centros reais (50 alunos cada), marcar presenças 10 sessões, finalizar ano.
- **Resultado**: Zero erros de promoção, emails entregues 100%, tempo de finalização <15 min.
- **Pré-requisitos**: Todos os módulos V1 completos.

---

### V2 (Semanas 12–17)

#### Módulo: Portal do Encarregado

**41. Login com código único**
- **Ação**: Gerar código 6 dígitos por encarregado (tabela `encarregado_codes`), login em `/portal`.
- **Resultado**: Encarregado acede sem password, vê dados dos filhos.
- **Pré-requisitos**: Tabela `pessoas` tem campo `codigo_acesso`.

**42. Dashboard do encarregado**
- **Ação**: Página `/portal/dashboard` mostra calendário de aulas, faltas, próximos sacramentos.
- **Resultado**: Pais consultam informação 24/7, reduz chamadas telefónicas para secretaria.
- **Pré-requisitos**: Login portal funcional.

**43. Download de recibos**
- **Ação**: Página `/portal/financeiro` lista pagamentos, botão "Descarregar Recibo" gera PDF.
- **Resultado**: Recibos acessíveis a qualquer momento, conforme exigência fiscal.
- **Pré-requisitos**: Módulo financeiro V2 criado.

#### Módulo: Gestão Financeira

**44. Integração Stripe/MB Way**
- **Ação**: Edge function `create-payment-intent` cria sessão Stripe, redireciona para checkout.
- **Resultado**: Encarregados pagam online, webhook atualiza `pagamentos.estado`.
- **Pré-requisitos**: Lovable Cloud secrets com `STRIPE_SECRET_KEY`.

**45. Controlo de mensalidades**
- **Ação**: Página `/financeiro/mensalidades` mostra lista de devedores, botão "Enviar lembrete".
- **Resultado**: Secretária identifica pagamentos em atraso, email automático enviado.
- **Pré-requisitos**: Integração Stripe, tabela `pagamentos`.

**46. Descontos automáticos para irmãos**
- **Ação**: Trigger `calculate_sibling_discount` aplica 20% desconto se 2+ catecúmenos do mesmo encarregado.
- **Resultado**: Desconto aplicado automaticamente ao criar matrícula, visível em recibo.
- **Pré-requisitos**: Lógica de matrícula V1.

#### Módulo: Análise Preditiva

**47. Script ML de detecção de abandono**
- **Ação**: Edge function `predict-dropout` usa regressão logística (taxa_presenca, contactos_faltosos) → score 0-1.
- **Resultado**: Dashboard mostra alerta se score >0.7, sugere ação (visita pastoral).
- **Pré-requisitos**: Dados históricos de ≥2 anos letivos.

**48. Dashboard de análise**
- **Ação**: Página `/analise` com gráficos: evolução de matrículas, taxa de conclusão por etapa, heatmap de ocupação.
- **Resultado**: Coordenador toma decisões baseadas em dados, identifica tendências.
- **Pré-requisitos**: Biblioteca Recharts, queries agregadas.

#### Módulo: Mobile App (React Native)

**49. Setup React Native**
- **Ação**: Criar projeto Expo, partilhar 80% componentes com web, autenticação unificada.
- **Resultado**: App compila para iOS/Android, login funciona offline-first.
- **Pré-requisitos**: Web app V1 estável.

**50. Marcação offline de presenças**
- **Ação**: Usar AsyncStorage para guardar presenças, sincronizar quando online via edge function.
- **Resultado**: Catequista marca presenças sem internet, dados sobem após ligar WiFi.
- **Pré-requisitos**: App mobile básico funcional.

#### Módulo: Integração Diocesana

**51. API REST pública**
- **Ação**: Edge function `diocesan-stats` (autenticada com API key) retorna JSON: total_batismos, taxa_conclusao.
- **Resultado**: Diocese consulta estatísticas agregadas de todas as paróquias.
- **Pré-requisitos**: Dados de múltiplos centros.

**52. Multilingual (PT-PT, PT-BR, EN, ES)**
- **Ação**: Instalar i18next, criar ficheiros de tradução, toggle de idioma no header.
- **Resultado**: Interface muda idioma instantaneamente, textos BD mantêm-se PT-PT.
- **Pré-requisitos**: Nenhum adicional.

**53. Checkpoint V2**
- **Ação**: Beta com 5 paróquias, NPS ≥70, ≥80% catequistas usam app mobile.
- **Resultado**: Zero critical bugs, feedback positivo em 90% casos.
- **Pré-requisitos**: Todos os módulos V2 completos.

---

## Timeline with checkpoints

### SETUP (Semana 1)
- **Marcos**: Lovable Cloud ativo | Design system completo | Schema DB v1 | RLS policies ativas | Seed data populado.
- **Checkpoint**: Revisão técnica 1h com Tech Lead, validar arquitetura 3 camadas.

### MVP (Semanas 2–7)
- **Marcos**: Auth funcional | CRUD centros/salas/etapas completo | Matrículas com validação | Alocação automática turmas | Dashboard coordenador | Exportação PDF/Excel.
- **Checkpoint**: **Teste de usabilidade 3×30 min** (coordenadores reais matriculam 10 alunos, validam erros de idade, exportam lista). Critério: NPS ≥7, tempo matrícula <5 min.

### V1 (Semanas 8–11)
- **Marcos**: Marcação presenças | Taxa automática | Promoção/reprovação | Calendário sacramentos | Notificações email.
- **Checkpoint**: **Smoke test 2 centros reais** (50 alunos cada), marcar presenças 10 sessões, finalizar ano letivo. Critério: zero erros de promoção, emails 100% entregues.

### V2 (Semanas 12–17)
- **Marcos**: Portal encarregado | Pagamentos online | Análise preditiva | App mobile | Integração diocesana | Multilingual.
- **Checkpoint**: **Beta com 5 paróquias**, NPS ≥70, adoção app mobile ≥80% catequistas. Critério: zero critical bugs, feedback positivo ≥90%.

---

## Team roles & recommended rituals

### Product Owner (PO)
- **Responsabilidades**: Priorizar backlog, validar entregáveis com coordenadores reais, decidir trade-offs MVP vs V1.
- **Ritual**: Revisão quinzenal de 30 min com stakeholders (párocos, coordenadores), ajustar prioridades.

### Tech Lead
- **Responsabilidades**: Arquitetura 3 camadas, revisão de código, decisões técnicas (indexes DB, otimizações).
- **Ritual**: Code review diário 15 min manhã, pair programming 2h/semana com devs júnior.

### Designer UI/UX
- **Responsabilidades**: Design system, wireframes, testes de usabilidade, acessibilidade AA+.
- **Ritual**: **Usabilidade 3×30 min/mês** com utilizadores finais (coordenadores, catequistas, encarregados), documentar insights.

### Dev Backend
- **Responsabilidades**: Edge functions, triggers DB, RLS policies, integrações API (Stripe, SMTP).
- **Ritual**: Deploy diário edge functions, ler logs 10 min/dia, documentar erros em Notion.

### Dev Frontend
- **Responsabilidades**: Componentes React, formulários, dashboards, exportações PDF/Excel.
- **Ritual**: Sprint demo semanal 1h (sexta 16h), mostrar features funcionais, receber feedback.

### QA Tester
- **Responsabilidades**: Testes manuais, automação Playwright, validação de acessibilidade, smoke tests.
- **Ritual**: Regressão completa antes de cada release, checklist de 20 pontos, bloquear deploy se critical bug.

---

## Optional integrations & stretch goals

### PDF Avançado (jsPDF-autotable)
- **Objetivo**: Relatórios multi-página com tabelas complexas, gráficos embebidos, rodapé personalizado.
- **Pré-condições**: MVP completo, exportação básica funcional.

### Excel com Macros (ExcelJS)
- **Objetivo**: Planilhas editáveis com fórmulas, gráficos dinâmicos, proteção de células.
- **Pré-condições**: Estatísticas V1 implementadas.

### WhatsApp Business API
- **Objetivo**: Notificações via WhatsApp (lembretes de sacramento, avisos de falta), taxa de leitura >95%.
- **Pré-condições**: Número verificado WhatsApp Business, webhook configurado.

### Email SMTP Avançado (templates HTML)
- **Objetivo**: Emails personalizados com CSS inline, imagens embebidas, tracking de abertura.
- **Pré-condições**: Setup SMTP básico V1, biblioteca Handlebars.

### Login Social (Google OAuth)
- **Objetivo**: Encarregados fazem login com Google, reduz fricção, taxa de adoção +30%.
- **Pré-condições**: Lovable Cloud auth social ativo, consentimento GDPR.

### Analytics (Google Analytics 4)
- **Objetivo**: Medir uso (páginas visitadas, tempo de permanência), identificar drop-offs.
- **Pré-condições**: Consentimento cookies, tag manager configurado.

---

## Quality & release checklist

1. **Deploy seguro**: Rollback automático se health check falha, blue-green deployment.
2. **Backups automáticos**: Daily Supabase + export mensal manual encriptado (AES-256), teste restore trimestral.
3. **Logs centralizados**: Todas edge functions loggam erros em tabela `audit_log`, retenção 2 anos.
4. **Permissões granulares**: RLS policies testadas com 4 roles, zero vazamento de dados entre centros.
5. **Testes automatizados**: ≥80% cobertura Jest (lógica crítica), Playwright E2E (fluxos principais).
6. **Rollback testado**: Simular falha de deploy, reverter para versão anterior em <5 min.
7. **Exportações validadas**: PDF/Excel abrem sem erros em 3 softwares (Adobe, Excel, LibreOffice).
8. **Performance <1s**: Queries principais (dashboard, lista turmas) respondem em <1s com 1000 registos.
9. **Acessibilidade WCAG AA**: Contrast ratio ≥4.5:1, navegação por teclado, leitores de ecrã compatíveis.
10. **Suporte mobile**: Todos os formulários funcionam em touchscreen, botões ≥44px, responsive até 320px.

---

## Extras obrigatórios

### Tabela de milestones

| **Fase** | **Duração** | **Critério de Conclusão** |
|----------|-------------|---------------------------|
| Setup    | 1 semana    | Schema DB criado, RLS ativo, seed data, design system completo. |
| MVP      | 6 semanas   | Matrículas funcionais, alocação automática, exportação PDF, NPS ≥7 em testes. |
| V1       | 4 semanas   | Presenças marcadas, promoções automáticas, emails enviados, smoke test 100% sucesso. |
| V2       | 6 semanas   | Portal encarregado, pagamentos Stripe, app mobile, beta 5 paróquias NPS ≥70. |

### Roteiro de testes de aceitação

1. **Teste de matrícula inválida**: Tentar matricular aluno 12 anos em etapa idade 8-10 → sistema bloqueia com erro claro.
2. **Teste de alocação automática**: 30 matrículas mesma etapa → cria 2 turmas, nenhuma excede capacidade sala.
3. **Teste de promoção**: Aluno com 76% presença → promovido automaticamente, aluno com 74% → reprovado.
4. **Teste de permissões**: Coordenador Centro A tenta ver turmas Centro B → acesso negado (RLS).
5. **Teste de exportação**: PDF de lista turma 25 alunos → abre sem erros, todos os nomes presentes, cabeçalho correto.

### Resumo de riscos técnicos

1. **Risco**: Queries lentas com >1000 catecúmenos. **Mitigação**: Índices em `(centro_id, ano_letivo_id, etapa_id)`, pagination 25 items.
2. **Risco**: RLS recursivo trava app. **Mitigação**: Função `has_role` com `security definer`, zero queries RLS dentro dela.
3. **Risco**: Alocação automática cria turmas com 0 alunos. **Mitigação**: Validação mínima 5 alunos/turma, alerta se <5.

---

## Next step — Próximos 7 dias

**Quem**: Tech Lead + Dev Backend + Dev Frontend.

**Dia 1**:  
- Tech Lead cria projeto Lovable, ativa Lovable Cloud, configura repositório Git.  
- Dev Backend cria schema DB (7 tabelas: `centros`, `salas`, `etapas`, `horarios`, `ano_letivo`, `usuarios`, `user_roles`).  
- Dev Frontend configura design system (`index.css`, `tailwind.config.ts`) com tokens semânticos.

**Dia 2**:  
- Dev Backend cria enum `app_role`, função `has_role`, políticas RLS básicas (12 policies).  
- Dev Frontend cria componentes base: Button (variantes hero/primary), Card, Table, Form.

**Dia 3**:  
- Dev Backend popula seed data (2 centros, 6 salas, 5 etapas, 4 horários, 1 admin).  
- Dev Frontend cria página `/auth` (login/signup, validação Zod, redirect após login).

**Dia 4**:  
- Dev Backend cria edge function `manage-centro` (CRUD com validações).  
- Dev Frontend cria página `/centros` (tabela, botões Adicionar/Editar/Eliminar).

**Dia 5**:  
- Dev Backend cria trigger `validate_age_before_matricula`.  
- Dev Frontend cria página `/catecumenos` (formulário com idade calculada).

**Dia 6**:  
- Dev Backend cria edge function `create-matricula` (valida pré-requisitos).  
- Dev Frontend cria página `/matriculas/nova` (wizard 3 steps).

**Dia 7**:  
- **Review interno 2h**: Tech Lead + PO + Designer testam matrícula completa (criar centro, sala, catecúmeno, matricular).  
- **Entregável**: Demo funcional de matrícula com validação de idade, erro amigável se idade incompatível.  
- **Decisão**: Se ok, avança para semana 2 (alocação automática). Se bugs críticos, iterar mais 2 dias.

---

## Checklist de aceitação do implementation-plan

- [ ] **Micro-tarefas sequenciais**: Cada tarefa tem ação + resultado + pré-requisitos, ordem cronológica lógica?
- [ ] **Timeline realista**: 4 fases (Setup 1 semana, MVP 6, V1 4, V2 6), checkpoints de validação em cada fase?
- [ ] **Papéis definidos**: 6 roles (PO, Tech Lead, Designer, Backend, Frontend, QA), rituais específicos por papel?
- [ ] **Checklist de qualidade**: 10 itens concretos (deploy, backups, logs, acessibilidade, performance)?
- [ ] **Next step acionável**: 7 dias detalhados com tarefas por pessoa, entregável demo funcional?

---

👉 **Se o `implementation-plan.md` estiver ok, diga 'OK — seguir Fase 3' para receber o prompt da Fase 3.**
