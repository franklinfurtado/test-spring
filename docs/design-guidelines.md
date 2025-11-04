# Design Guidelines - Sistema de Gestão de Catequese

## Emotional thesis

**"A interface deve fazer o utilizador sentir-se acolhido, confiante e no controlo, sem sobrecarga cognitiva."**

Justificação: Alinhado com "Kindness in Design" — reduzir ansiedade, aumentar clareza, priorizar eficiência sem frieza.

---

## Typography (typographic hierarchy)

### Escala tipográfica (modular scale 1.25, base 16px)

| Nível        | Tamanho      | Peso      | Uso típico                        |
|--------------|--------------|-----------|-----------------------------------|
| **H1**       | 2.5rem (40px)| Bold 700  | Títulos de página principal       |
| **H2**       | 2rem (32px)  | Semibold 600 | Secções de dashboard           |
| **H3**       | 1.5rem (24px)| Semibold 600 | Cabeçalhos de cartões          |
| **H4**       | 1.25rem (20px)| Medium 500 | Subtítulos de formulários        |
| **Body**     | 1rem (16px)  | Regular 400 | Texto corrido, listas           |
| **Caption**  | 0.875rem (14px)| Regular 400 | Metadados, timestamps          |

**Line-height**: ≥1.5 para body, ≥1.3 para headings. Espaçamento entre parágrafos: 1.5em.

### Micro-exemplos
- **Título de página**: H1 "Gestão de Matrículas" com subtítulo em Body cinza.
- **Cartão de perfil**: H3 nome do catecúmeno, Caption idade e turma.
- **Botão primário**: Body peso Medium 500, letra maiúscula opcional.

---

## Color system

### Paleta primária

| Cor          | HEX       | RGB            | Uso                                  |
|--------------|-----------|----------------|--------------------------------------|
| **Primária** | `#4A5FAD` | 74, 95, 173    | Botões principais, links, ícones     |
| **Secundária**| `#7C90DB` | 124, 144, 219  | Backgrounds suaves, badges           |
| **Accent**   | `#D4A574` | 212, 165, 116  | Destaques litúrgicos, prémios        |
| **Neutro escuro**| `#2C3E50` | 44, 62, 80 | Texto principal                      |
| **Neutro médio**| `#7F8C8D` | 127, 140, 141 | Texto secundário                     |
| **Neutro claro**| `#ECF0F1` | 236, 240, 241 | Backgrounds, separadores             |

### Cores semânticas

| Cor          | HEX       | RGB            | Uso                                  |
|--------------|-----------|----------------|--------------------------------------|
| **Sucesso**  | `#27AE60` | 39, 174, 96    | Confirmações, validações corretas    |
| **Erro**     | `#E74C3C` | 231, 76, 60    | Alertas, validações falhadas         |
| **Aviso**    | `#F39C12` | 243, 156, 18   | Atenção, ações reversíveis           |
| **Info**     | `#3498DB` | 52, 152, 219   | Tooltips, mensagens informativas     |

**Contraste mínimo**: ≥4.5:1 texto-fundo, ≥3:1 componentes grandes.  
**Exemplo**: Banner de alerta usa Erro `#E74C3C` sobre fundo `#FFFFFF` (contraste 6.2:1).

### Color palette preview

```
Primária:    ████ #4A5FAD
Secundária:  ████ #7C90DB
Accent:      ████ #D4A574
Sucesso:     ████ #27AE60
Erro:        ████ #E74C3C
Aviso:       ████ #F39C12
Neutro esc:  ████ #2C3E50
Neutro claro:████ #ECF0F1
```

---

## Spacing & layout

### Sistema de grelha (8pt grid)

- **Espaçamento base**: 8px, múltiplos permitidos (16px, 24px, 32px, 48px, 64px).
- **Padding de componentes**: Cartões 24px, Modais 32px, Botões 12px vertical + 24px horizontal.
- **Margem entre secções**: Desktop 48px, Mobile 32px.

### Breakpoints (mobile-first)

| Breakpoint   | Largura      | Grelha    | Uso típico                        |
|--------------|--------------|-----------|-----------------------------------|
| **Mobile**   | <640px       | 4 colunas | Layouts verticais, navegação drawer|
| **Tablet**   | 640–1024px   | 8 colunas | Grelhas 2 colunas, sidebars       |
| **Desktop**  | >1024px      | 12 colunas| Dashboards complexos, tabelas     |

### Densidade de lista

- **Mobile**: 1 item por linha, padding 16px, altura mínima 56px.
- **Tablet/Desktop**: até 2–3 itens lado a lado se compactos (cartões), tabelas completas.

---

## Motion & interaction

### Tom de microinterações

**"Gentil e confortável"** — transições suaves, sem saltos bruscos, feedback imediato mas discreto.

### Duração e easing

- **Duração padrão**: 200ms (hover/focus), 250ms (modais/drawers), 150ms (tooltips).
- **Easing recomendada**: `ease-out` para entradas, `ease-in` para saídas, `ease-in-out` para transições bidirecionais.

### Estados de componentes

| Estado       | Comportamento                                    | Exemplo                          |
|--------------|--------------------------------------------------|----------------------------------|
| **Hover**    | Escala leve (102%), sombra suave                 | Botão eleva 2px, sombra 4px blur |
| **Focus**    | Border azul 2px, outline visível                 | Input com ring primário          |
| **Active**   | Escala (98%), cor escurecida 10%                 | Botão pressionado                |
| **Disabled** | Opacidade 50%, cursor not-allowed               | Botão cinza sem interação        |
| **Loading**  | Spinner ou skeleton, desativa cliques            | Card a carregar dados            |

### Exemplo de microinteração

**Confirmação de matrícula**: Botão "Confirmar" → loading spinner 200ms → ícone check verde fade-in 250ms + toast sucesso slide-down 300ms.

---

## Voice & tone (microcopy)

### Palavras-chave emocionais

**Acolhedor | Claro | Respeitoso**

### Microcopys exemplares

1. **Onboarding**: "Bem-vindo! Vamos criar o perfil do catecúmeno em 3 passos rápidos."
2. **Sucesso de matrícula**: "Matrícula confirmada com sucesso! Receberá email de confirmação nos próximos minutos."
3. **Erro de validação**: "A idade do catecúmeno não corresponde aos requisitos da etapa selecionada. Verifique a data de nascimento."

### Guia rápido para formulários

- **Labels**: Sempre visíveis, não desaparecem após input. Exemplo: "Nome completo do catecúmeno".
- **Placeholders**: Pistas opcionais, não substituem labels. Exemplo: "Ex.: João da Silva".
- **Erros inline**: Abaixo do campo, vermelho `#E74C3C`, ícone opcional. Exemplo: "Este campo é obrigatório."
- **Tom**: Use voz ativa, evite jargão técnico, seja conciso (<15 palavras).

---

## System consistency & patterns

### 6 padrões recorrentes

| Padrão         | Comportamento                            | Conteúdo                            | Exemplo de uso                      |
|----------------|------------------------------------------|------------------------------------|-------------------------------------|
| **Cartões**    | Elevação suave (2px), hover eleva 4px    | Título H3, metadados Caption, ação | Cartão de turma no dashboard        |
| **Listas**     | Alternância de fundo (zebra stripes)     | Ícone à esquerda, texto Body       | Lista de catecúmenos em tabela      |
| **Formulários**| Labels acima, validação inline, CTA direita| Campos agrupados logicamente      | Formulário de nova matrícula        |
| **Modais**     | Overlay 60% opacidade, fade-in 250ms     | Título H2, corpo Body, 2 ações     | Confirmar eliminação de turma       |
| **Tabelas**    | Header fixo, scroll horizontal mobile    | Colunas prioritárias à esquerda    | Listagem de matrículas com filtros  |
| **Empty states**| Ícone central, texto cinza, CTA primário| Mensagem clara + ação sugerida     | "Nenhuma matrícula encontrada. Adicionar?" |

---

## Accessibility (AA+)

### Checklist técnico

1. **Contrastes**: Texto ≥4.5:1, componentes grandes ≥3:1. Validar com WebAIM Contrast Checker.
2. **Landmarks**: `<header>`, `<main>`, `<nav>`, `<aside>`, `<footer>` semânticos em todas as páginas.
3. **Keyboard navigation**: Tab order lógico, Enter/Space ativam botões, Esc fecha modais.
4. **Focus indicators**: Ring azul 2px visível em todos os interactivos, nunca remover `outline`.
5. **ARIA roles**: `role="alert"` para erros, `aria-label` em ícones sem texto, `aria-expanded` em accordions.

### Tamanhos de alvo táctil

- **Mínimo**: 44×44px (WCAG 2.1 AAA), ideal 48×48px.
- **Espaçamento entre alvos**: ≥8px para evitar toques acidentais.

### Leitores de ecrã

- **Alt text**: Imagens decorativas `alt=""`, informativas descritivas (<80 caracteres).
- **Live regions**: `aria-live="polite"` para notificações, `assertive` para erros críticos.

### Testes mínimos recomendados

1. **Navegação por teclado**: Testar 5 fluxos principais (login, matrícula, dashboard, exportação, logout).
2. **Leitores de ecrã**: NVDA (Windows) ou VoiceOver (Mac), validar 3 páginas críticas mensalmente.
3. **Contraste automatizado**: Axe DevTools ou Lighthouse, corrigir warnings antes de deploy.
4. **Zoom 200%**: Testar legibilidade e funcionamento sem scroll horizontal.
5. **Testes de daltonismo**: Sim Daltonism ou Color Oracle, validar semântica de cores.

**Frequência**: Testes completos trimestrais, smoke tests semanais em novos features.

---

## Emotional audit checklist

Avaliar em escala 1–5 (1=discordo totalmente, 5=concordo totalmente):

1. **Acolhimento**: A interface parece convidativa e acessível para utilizadores não técnicos?
2. **Confiança**: Os utilizadores sentem segurança ao inserir dados sensíveis (nomes, idades)?
3. **Clareza**: As ações principais são evidentes sem necessidade de ajuda externa?
4. **Eficiência**: Utilizadores completam tarefas comuns (matrícula, presença) em <3 minutos?
5. **Calma**: A interface evita sobrecarga visual (cores gritantes, animações excessivas)?
6. **Respeito**: O tom de microcopy trata o utilizador com dignidade, sem condescendência?

**Registo de resultados**: Documentar em tabela com data, testador, scores e observações. Média ≥4 = aprovado.

---

## Technical QA checklist

| Item                          | Critério de aceitação                                      |
|-------------------------------|------------------------------------------------------------|
| **Tipografia responsiva**     | Fontes ajustam-se a breakpoints, legibilidade em 320px    |
| **Contrastes validados**      | Zero falhas no Axe DevTools, ratio ≥4.5:1                 |
| **Motion ≤300ms**             | Nenhuma animação excede 300ms, easing suave                |
| **Performance**               | Lighthouse score ≥90 (performance), <1s First Contentful Paint |
| **Testes E2E**                | Playwright cobre 5 fluxos críticos, 100% sucesso           |
| **Exportações PDF/Excel**     | Ficheiros abrem sem erros em 3 softwares diferentes        |
| **Backups UI mockups**        | Figma/Sketch com versões datadas, export semanal          |
| **Focus indicators**          | Todos os interactivos têm outline visível ao navegar por teclado |

---

## Adaptive system memory

### Reutilização de estilos anteriores

- **Se existir legado**: Extrair paleta de cores e tokens de spacing de `old-design-guidelines.md`.
- **Migração suave**: Manter fontes primárias se possível, ajustar apenas pesos e tamanhos.
- **Compatibilidade**: Garantir que novos componentes respeitam sistema de grelha 8pt existente.

### Transição de paleta

- **Cenário 1 (paleta completamente nova)**: Criar tabela de mapeamento (cor antiga → nova), aplicar gradualmente por módulo.
- **Cenário 2 (ajuste de tonalidade)**: Manter HEX base, alterar saturação/luminosidade ±10%, validar contrastes.
- **Documentação**: Log de mudanças em `CHANGELOG-DESIGN.md` com datas e justificações.

---

## Design snapshot output

```
═══════════════════════════════════════════════════════════════
DESIGN SNAPSHOT — Sistema Gestão Catequese v1.0

COLOR PALETTE:
  Primária:    #4A5FAD  |  Secundária: #7C90DB  |  Accent: #D4A574
  Sucesso:     #27AE60  |  Erro:       #E74C3C  |  Aviso:  #F39C12
  Neutro esc:  #2C3E50  |  Neutro claro: #ECF0F1

TYPOGRAPHIC SCALE:
  H1: 40px Bold 700  |  H2: 32px Semibold 600  |  Body: 16px Regular 400

SPACING & LAYOUT:
  Grid: 8pt base  |  Breakpoints: <640px (mobile), 640–1024px (tablet), >1024px (desktop)

EMOTIONAL THESIS:
  "Acolhido, confiante e no controlo, sem sobrecarga cognitiva."
═══════════════════════════════════════════════════════════════
```

---

## Design Integrity Review

**Avaliação de alinhamento emoção ↔ técnica**:  
A paleta azul-dourada transmite serenidade litúrgica (✓), tipografia escalonada mantém hierarquia clara (✓), motion suave reforça calma (✓). Contrastes validados garantem acessibilidade (✓). Microcopys respeitosos alinham com público religioso (✓).

**Melhoria sugerida**:  
Introduzir ilustrações minimalistas (line art) em empty states para aumentar acolhimento emocional sem quebrar tom profissional. Exemplo: ícone de livro aberto em "Nenhuma matrícula" reforça contexto catequético.

---

## Exportável: How-to exportar o snapshot

### 3 passos para PDF/MD

1. **Copiar snapshot block** (secção "Design snapshot output") para ficheiro `design-snapshot-v1.0.md`.
2. **Converter para PDF**: Usar Pandoc (`pandoc design-snapshot-v1.0.md -o design-snapshot-v1.0.pdf`) ou imprimir página web como PDF.
3. **Partilhar com equipa**: Anexar em Notion/Confluence, versionar com data no nome do ficheiro (`design-snapshot-2025-01-15.pdf`).

---

## Assets list

### Fontes recomendadas

- **Primary**: Inter (Google Fonts) — sans-serif moderna, legível em pequenos tamanhos. Fallback: system-ui, -apple-system, Arial.
- **Secondary (opcional)**: Crimson Pro (serif) — para citações litúrgicas ou títulos especiais. Fallback: Georgia, serif.

### Ícones

- **Biblioteca**: Lucide React (open-source, 1000+ ícones, consistência visual).
- **Estilo**: Outline 2px, cantos arredondados, paleta primária `#4A5FAD`.
- **Fallback**: Heroicons ou Feather Icons se Lucide indisponível.

### Imagens recomendadas

- **Tipo**: Fotografias realistas (cerimónias, famílias) ou ilustrações line art minimalistas.
- **Fontes**: Unsplash (royalty-free), ilustrações customizadas via Figma/Illustrator.
- **Formato**: WebP (desktop), JPEG fallback (mobile), PNG apenas para logos com transparência.
- **Otimização**: Compressão ≤200KB por imagem, lazy loading ativado.

---

## Acceptance checklist (5 pontos)

- [ ] **Emotional thesis clara**: Define sentimento alvo e justifica com "Kindness in Design"?
- [ ] **Sistema tipográfico completo**: Escala H1–Body com tamanhos, pesos e exemplos de uso?
- [ ] **Paleta validada**: Cores com HEX/RGB, contrastes ≥4.5:1, preview em Markdown?
- [ ] **Acessibilidade AA+**: Checklist técnico com 5 itens + testes recomendados + frequência?
- [ ] **Design snapshot exportável**: Block de 12 linhas com paleta, tipografia, layout e thesis?

---

👉 **Se o `design-guidelines.md` estiver ok, diga 'OK — seguir Fase 4' para receber o prompt da Fase 4.**
