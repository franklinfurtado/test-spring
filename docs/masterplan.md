# Masterplan - Sistema de Gestão de Catequese

## 30-second elevator pitch

Plataforma web que automatiza matrículas, turmas e sacramentos em múltiplos centros de catequese, eliminando erros manuais e poupando 70% do tempo administrativo.

## Problem & mission

- **Problema**: Coordenadores perdem horas em Excel, duplicam dados e cometem erros em matrículas/validações de idade.
- **Consequência**: Turmas mal formadas, pais insatisfeitos, catequistas sobrecarregados, falta de visão global.
- **Missão**: Digitalizar toda a gestão catequética com alocação automática, validações inteligentes e relatórios instantâneos.

## Target audience

- **Ana (Coordenadora)**: Gere 3 centros, 200 catecúmenos/ano. Precisa ver ocupação de salas e gerar listas rapidamente.
- **Pedro (Catequista)**: Ensina 2 turmas. Quer aceder à lista de alunos, marcar presenças e consultar histórico de sacramentos.
- **Maria (Secretária Paroquial)**: Recebe inscrições presenciais/online. Precisa validar documentos, cobrar e emitir recibos.

## Core features (scannable bullets)

**MVP (fase inicial)**
- Gestão de centros/salas — exemplo: Centro "São João" tem 4 salas, cada sala com 25 lugares
- Cadastro de catecúmenos com validação de idade por etapa — exemplo: etapa Primeira Comunhão exige idade 8–10 anos
- Matrícula com verificação automática de pré-requisitos — exemplo: bloqueia Confirmação se Primeira Comunhão não foi realizada
- Alocação automática de turmas por faixa etária + horário + sala disponível
- Dashboard do coordenador (ocupação, listas, turmas sem catequista)
- Perfis de acesso (Admin, Coordenador, Catequista, Secretária) com permissões granulares

**V1 (importante)**
- Marcação de presenças e controlo de aprovação/reprovação — exemplo: <75% presença = automático "Não Aprovado"
- Calendário de sacramentos com geração automática de listas por turma
- Exportação PDF/Excel de listas, recibos, estatísticas
- Intensivos: modo especial sem pré-requisito de etapa anterior
- Histórico completo do catecúmeno (sacramentos, turmas, observações)
- Notificações por email (confirmação de matrícula, lembretes de sacramento)

**V2 (nice-to-have)**
- Portal do encarregado de educação (consulta de calendário, faltas, documentos)
- Gestão financeira (pagamentos, prestações, descontos para irmãos)
- Análise preditiva de abandono (ML identifica catecúmenos em risco)
- Integração com plataforma diocesana (exportação para sistema central)
- App mobile para catequistas (marcação offline de presenças)
- Multilingual (PT-PT, PT-BR, EN, ES)

## High-level tech stack (why each choice fits)

**Frontend**
- React + TypeScript + Vite: Rápido, type-safe, ecossistema rico em componentes (shadcn/ui).
- Tailwind CSS: Design system consistente, responsive sem CSS customizado, manutenção fácil.

**Backend (Lovable Cloud / Supabase)**
- PostgreSQL: Relações complexas (matrículas, turmas, sacramentos), ACID garantido, triggers para validações.
- Edge Functions: Lógica server-side (validações, alocação automática, PDF generation), isolada da apresentação.

**Autenticação**
- Supabase Auth: Email/password nativo, roles integradas, RLS no DB, zero configuração externa.

**Hosting**
- Lovable Deploy: CI/CD automático, preview branches, custom domain, zero DevOps.

**Reporting/Export**
- jsPDF + ExcelJS: Geração client-side de recibos/listas, sem servidor adicional.

**Backup**
- Supabase daily snapshots + export manual mensal para arquivo externo (Dropbox/Drive).

## Conceptual data model (simple ERD sketch in words)

**Centro** (id, nome, morada, coordenador_id) — um coordenador gere vários centros.

**Sala** (id, centro_id, nome, capacidade, observacoes) — múltiplas salas por centro. Index: centro_id.

**Horário** (id, dia_semana, hora_inicio, hora_fim) — reutilizável por várias turmas.

**Etapa** (id, nome, idade_minima, idade_maxima, ordem_sequencial) — exemplo: "Primeira Comunhão" ordem=2, idade 8–10. Sacramento é pré-requisito para etapa seguinte.

**Sacramento** (id, nome, data_realizacao, centro_id, descricao) — Batismo, Primeira Comunhão, Confirmação.

**Formação** (id, nome, duracao_horas, tipo) — cursos obrigatórios para catequistas.

**AnoLetivo** (id, ano_inicio, ano_fim, ativo) — apenas um ativo por vez. Chave composta (ano_inicio, ano_fim) única.

**Catecumeno** (id, nome, data_nascimento, encarregado_id, observacoes) — relacionado com Pessoa (encarregado). Index: data_nascimento, encarregado_id.

**Catequista** (id, pessoa_id, formacoes[], etapas_preferidas[], ativo) — N:M com Formação via tabela junction.

**Matrícula** (id, catecumeno_id, ano_letivo_id, etapa_id, data_matricula, estado) — chave composta (catecumeno_id, ano_letivo_id) única. Trigger valida idade vs etapa.

**Turma** (id, centro_id, horario_id, sala_id, etapa_id, catequista_id, ano_letivo_id, nome) — chave composta (centro_id, horario_id, sala_id, ano_letivo_id) única. Limite de alunos <= sala.capacidade.

**CalendarioSacramento** (id, sacramento_id, turma_id, data_prevista) — M:N entre Sacramento e Turma.

**Presenca** (id, catecumeno_id, turma_id, data, presente) — cálculo automático de taxa de presença por trigger.

**Usuario** (id, email, role, centros_associados[]) — roles: ADMIN, COORDENADOR, CATEQUISTA, SECRETARIA. RLS filtra por centros_associados.

## UI design principles (tie back to Krug's laws)

1. **Don't make me think** — menu principal tem no máx 5 itens: Dashboard, Catecúmenos, Turmas, Calendário, Relatórios.
2. **Scannable hierarquia** — cards com ícones coloridos, títulos em negrito, números grandes (ocupação 80% sala = verde/laranja/vermelho).
3. **Eliminação de cliques** — formulário de matrícula em 1 página com steps visuais (dados → validação → confirmação).
4. **Feedback imediato** — validação inline: "Idade incompatível com etapa Confirmação (mínimo 14 anos)".
5. **Convenções visuais** — botão primário sempre à direita (Guardar), secundário à esquerda (Cancelar); cores semânticas (verde=sucesso, vermelho=erro).
6. **Mobile-first** — tabelas tornam-se cards empilhados, filtros colapsam em dropdown, toque substitui hover.

## Security & compliance notes

- **Autenticação**: Email/password obrigatório, reset via link temporário (15 min), sessões expiram após 7 dias de inatividade.
- **Roles**: ADMIN (tudo), COORDENADOR (seus centros), CATEQUISTA (suas turmas), SECRETARIA (matrículas + consulta). RLS no DB impede acesso cruzado.
- **Permissões**: Coordenador não pode editar turmas de outros centros; catequista apenas marca presenças de suas turmas.
- **Logs**: Auditoria de todas as alterações (quem, quando, o quê) em tabela `audit_log` com retenção 2 anos.
- **Backups**: Daily automático (Supabase), export mensal manual para Dropbox encriptado (AES-256).
- **GDPR-like**: Catecúmeno pode solicitar cópia de dados (PDF gerado) ou eliminação (soft delete mantém histórico sacramental obrigatório por lei canónica).

## Phased roadmap (MVP → V1 → V2)

### MVP (must-have) — 6 semanas
1. Setup Lovable Cloud (DB schema, auth, RLS policies).
2. CRUD completo de centros, salas, etapas, catecúmenos.
3. Matrícula com validação de idade + pré-requisitos (triggers DB).
4. Alocação automática de turmas (edge function: agrupa por idade + horário + sala disponível).
5. Dashboard coordenador: cards de ocupação, tabela de turmas, botão "Exportar lista PDF".
6. **Checkpoint**: 3 testes de usabilidade 30 min (coordenador real matricula 10 alunos, valida erros de idade, exporta lista).

### V1 (important) — 4 semanas
1. Marcação de presenças (interface drag-drop ou checkboxes), cálculo automático de taxa.
2. Promoção/reprovação: botão "Finalizar ano letivo" move aprovados para próxima etapa, marca reprovados.
3. Calendário de sacramentos: arrastar turma para data, gera lista de participantes PDF.
4. Gestão de catequistas (formações, etapas preferidas, alocação prioritária).
5. Notificações email (matrícula confirmada, lembrete sacramento 7 dias antes).
6. **Checkpoint**: Smoke test com 2 centros reais (50 alunos cada), medir tempo de matrícula vs Excel (objetivo: redução 60%).

### V2 (nice-to-have) — 6 semanas
1. Portal encarregado: login com código único, vê calendário/faltas/recibos.
2. Pagamentos: integração Stripe/MB Way, controlo de mensalidades, descontos automáticos irmãos.
3. Análise preditiva: ML identifica padrão de abandono (faltas > 30% + sem contacto = alerta ao coordenador).
4. App mobile catequista: React Native, marcação offline, sync quando online.
5. Integração diocesana: endpoint REST para exportar estatísticas (formato JSON padronizado).
6. **Checkpoint**: Beta com 5 paróquias diferentes, NPS ≥ 70, taxa de adoção > 80% dos catequistas.

## Risks & mitigations

1. **Risco**: Coordenadores resistem a mudança (Excel há 15 anos). **Mitigação**: Formação presencial 2h + suporte WhatsApp primeiras 4 semanas.
2. **Risco**: Alocação automática cria turmas desbalanceadas (ex: 30 alunos, capacidade 25). **Mitigação**: Validação hard-coded, alertas ao coordenador, botão manual override.
3. **Risco**: Dados sensíveis de menores vazam. **Mitigação**: RLS rigoroso, audit log completo, testes de penetração trimestrais.
4. **Risco**: Backup falha e perdem-se dados. **Mitigação**: Daily + weekly + monthly backups, teste de restore mensal documentado.
5. **Risco**: Performance degrada com >1000 catecúmenos por centro. **Mitigação**: Índices DB otimizados, pagination obrigatória (25 items/página), cache Redis se necessário V2.
6. **Risco**: Requisitos diocesanos mudam (novas etapas, sacramentos). **Mitigação**: Tabelas configuráveis (Etapa, Sacramento sem hardcode), migration scripts versionados.

## Future expansion ideas

1. **API pública REST** — dioceses acedem a estatísticas agregadas (número de batismos/ano, taxa de conclusão por paróquia).
2. **Mobile app nativa** — catequistas marcam presenças offline, encarregados recebem push notifications de sacramentos.
3. **Análise preditiva** — ML prevê taxa de abandono, sugere ações (ex: "Turma X tem 40% faltas, recomendar visita pastoral").
4. **Notificações push** — lembretes 48h antes de sacramento, avisos de falta prolongada (>3 semanas).
5. **Integração sistema financeiro paroquial** — sincroniza pagamentos de catequese com contabilidade geral da igreja.
6. **Multilingual** — interface PT-PT/PT-BR/EN/ES para comunidades internacionais ou dioceses missionárias.

---

## Mini tabela de entidades → tabelas BD

| **Entidade**         | **Campos essenciais**                                   | **Observações de validação**                                    |
|----------------------|--------------------------------------------------------|-----------------------------------------------------------------|
| Centro               | id, nome, morada, coordenador_id                       | nome único por diocese, coordenador_id FK válido                |
| Sala                 | id, centro_id, nome, capacidade                        | capacidade > 0, chave única (centro_id, nome)                   |
| Etapa                | id, nome, idade_min, idade_max, ordem_seq              | idade_min < idade_max, ordem_seq única                          |
| Catecumeno           | id, nome, data_nasc, encarregado_id                    | data_nasc no passado, idade calculada vs etapa na matrícula     |
| Matrícula            | id, catecumeno_id, ano_letivo_id, etapa_id, estado     | chave composta (catecumeno_id, ano_letivo_id) única, trigger valida idade |
| Turma                | id, centro_id, horario_id, sala_id, etapa_id, catequista_id, ano_letivo_id | chave composta (centro_id, horario_id, sala_id, ano_letivo_id) única, limite <= sala.capacidade |
| Sacramento           | id, nome, data_realizacao, centro_id                   | data_realizacao não pode ser futura                             |
| CalendarioSacramento | id, sacramento_id, turma_id, data_prevista             | data_prevista > hoje, turma.etapa compatível com sacramento     |
| Presenca             | id, catecumeno_id, turma_id, data, presente            | catecumeno deve estar matriculado na turma, data <= hoje        |
| Usuario              | id, email, role, centros_associados[]                  | email único, role ENUM válido, RLS filtra por centros_associados |

## One-page ERD summary

1. **Centro 1:N Sala** — cada centro tem múltiplas salas, sala pertence a um centro.
2. **Catecumeno N:1 Pessoa (Encarregado)** — catecúmenos partilham encarregado via pessoa_id.
3. **Matrícula M:N (Catecumeno, AnoLetivo, Etapa)** — liga catecúmeno a etapa num ano específico, validação de idade via trigger.
4. **Turma M:N (Centro, Horário, Sala, Etapa, Catequista, AnoLetivo)** — chave composta garante unicidade (centro, horário, sala, ano), capacidade limitada por sala.
5. **Turma N:M Sacramento via CalendarioSacramento** — múltiplas turmas podem ter o mesmo sacramento em datas diferentes.
6. **Presenca M:N (Catecumeno, Turma)** — regista presenças individuais, taxa calculada automaticamente por query agregada.

## Métricas chave (KPI) — primeiro ano

1. **Tempo médio de matrícula**: objetivo <5 min (baseline Excel: 15 min), medido via timestamp (início form → confirmação).
2. **Taxa de adoção**: ≥80% dos coordenadores/catequistas usa sistema semanalmente, medido via analytics (login ativo).
3. **Erro de alocação**: <5% turmas requerem ajuste manual (baseline Excel: 30% erros idade/sala), medido via override logs.

---

## Next step recomendado (7 dias)

**Quem**: Coordenador técnico (você) + 1 dev backend + 1 dev frontend.  
**O quê**:  
- Dia 1–2: Setup Lovable Cloud, criar schema DB (10 tabelas principais), triggers de validação idade/capacidade.  
- Dia 3–4: Implementar CRUD de centros, salas, etapas (API + UI básica com tabelas shadcn).  
- Dia 5–6: Protótipo de matrícula com validação inline (formulário multi-step), dashboard mock com cards de ocupação.  
- Dia 7: Review interno, smoke test com 1 coordenador real (10 matrículas teste), ajustes UX.  
**Entregável**: Demo funcional de matrícula + dashboard, pronto para Fase 2 (alocação automática de turmas).

---

## Checklist de aceitação do masterplan

- [ ] **Clareza de propósito**: Elevator pitch + missão são compreensíveis por não-técnicos?
- [ ] **Viabilidade técnica**: Stack escolhido é realista para equipa 2–3 devs em 6 semanas MVP?
- [ ] **Modelo de dados sólido**: Entidades principais + relações + validações estão documentadas sem ambiguidade?
- [ ] **Roadmap acionável**: MVP tem micro-tarefas concretas + checkpoint de validação com utilizadores reais?
- [ ] **Gestão de risco**: 6 riscos principais têm mitigações específicas (não genéricas)?

---

**Se o `masterplan.md` estiver ok, diga 'OK — seguir Fase 2' para receber o prompt da Fase 2.**
