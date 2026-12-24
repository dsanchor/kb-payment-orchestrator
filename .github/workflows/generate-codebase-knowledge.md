---
on:
  workflow_dispatch:

engine: copilot

permissions:
  contents: read
  copilot-requests: write

skills:
  - skill: dsanchor/knowledge-base-poc/skills/acquire-codebase-knowledge@0205208ddd355a41ddf4936838748f74047f08fa
    # github-token: ${{ secrets.KNOWLEDGE_BASE_READ_TOKEN }}
  - skill: dsanchor/knowledge-base-poc/skills/map-repository-relationships@7f808993b0ff251abd0afcbaa300796fd08dff18
    # github-token: ${{ secrets.KNOWLEDGE_BASE_READ_TOKEN }}

pre-agent-steps:
  - name: Preparar directorio de documentación
    run: mkdir -p docs/codebase docs/graph
  - name: Configurar identidad Git local
    run: |
      git config --local user.name "github-actions[bot]"
      git config --local user.email "41898282+github-actions[bot]@users.noreply.github.com"

post-steps:
  - name: Limpiar scan temporal
    if: always()
    run: rm -f -- .codebase-scan.txt

tools:
  edit:
  bash: ["python3:*", "git log:*", "git rev-parse:*", "git status:*", "ls", "cat", "rg:*"]

safe-outputs:
  report-failed-jobs: false
  create-pull-request:
    title-prefix: "[knowledge] "
    draft: true
    max: 1
    if-no-changes: ignore
    fallback-as-issue: false
    max-patch-files: 8
    allowed-files:
      - docs/codebase/STACK.md
      - docs/codebase/STRUCTURE.md
      - docs/codebase/ARCHITECTURE.md
      - docs/codebase/CONVENTIONS.md
      - docs/codebase/INTEGRATIONS.md
      - docs/codebase/TESTING.md
      - docs/codebase/CONCERNS.md
      - docs/graph/RELATIONSHIPS.md

timeout-minutes: 30
---

# Generar conocimiento del repositorio

Utiliza los skills acquire-codebase-knowledge y map-repository-relationships
instalados para esta ejecución.
Trabaja exclusivamente sobre el repositorio y commit que se han descargado.
Registra el SHA analizado mediante git rev-parse HEAD y lee los SHA de los skills
configurados en .github/workflows/generate-codebase-knowledge.md.

Sigue el skill: inspecciona el código y la configuración, ejecuta su scan desde
la raíz y mantén los siete documentos de docs/codebase/. La limpieza del scan
es la única excepción: la realiza el paso post-steps después de tu ejecución.
Usa map-repository-relationships para generar docs/graph/RELATIONSHIPS.md,
conforme a su contrato y con evidencias del código analizado. Incluye solo
relaciones respaldadas; comunica las cuestiones sin resolver en la PR, no
en el documento del grafo. Usa secciones y prosa clara, sin numerar relaciones
ni exigir los nombres literales de los predicados de la ontología.
Sustenta las afirmaciones con rutas concretas y, cuando sea posible, líneas.
No infieras requisitos ni intención de negocio no confirmados.
No incluyas nombres de organizaciones cliente, datos de clientes ni referencias
a proyectos reales o potenciales. Describe solo el código y su dominio ficticio.

Si falta información, márcala [TODO] o [ASK USER] en los documentos de
codebase o en la PR, no en RELATIONSHIPS.md; no esperes una respuesta
interactiva ni inventes una. Incluye las preguntas pendientes en la PR.
No incluyas el archivo temporal de scan, secretos, código ni otros archivos.
No intentes borrar el scan: lo limpiará el workflow después de tu ejecución.

Si los documentos cambian, crea una rama local y añade únicamente los ocho
archivos permitidos con git add. Haz el commit con git commit -m, sin opciones
git -c; ejecuta cada comando Git por separado. Solicita después una única PR
borrador mediante create_pull_request en este repositorio. Incluye el SHA de
código analizado, los SHA de los skills configurados, las evidencias y las
limitaciones. No hagas merge ni incluyas el scan en el commit.
Si no hay cambios, finaliza sin crear PR. Si no puedes completar el análisis,
informa del error y no solicites una PR parcial como si hubiera tenido éxito.