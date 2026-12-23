# Tugas 12: Multi-Agent Workflows dengan LangGraph4j (Java)

Implementasi sistem multi-agen berbasis graf (*stateful multi-agent workflows*) di Java menggunakan pustaka resmi **`org.bsc.langgraph4j:langgraph4j-core:1.8.27`**, mengacu pada artikel *Building Multi-Agent Workflows with LangGraph4j: Practical Examples* oleh James Tang.

## Contoh dari Artikel (`src/multiagent/artikel/`)

1. `SimpleExample`: `START -> greeter -> processor -> responder -> END`
2. `ConditionalRoutingGraphExample`: `intent_analyzer` memilih `tool_executor` atau langsung `response_generator`
3. `AsyncLlmExample`: `START -> llm_node -> END` (panggilan LLM disimulasikan)

Artikel menghilangkan beberapa `import` dan satu kurung kurawal; keduanya sudah dilengkapi.

## Pengembangan Tambahan

1. **Example 1 - Linear Multi-Agent Pipeline (`LinearPipelineExample.java`)**:
   - Alur: `START -> greeter -> processor -> responder -> END`
   - Mendemonstrasikan fondasi `StateGraph`, `AgentState`, `NodeAction`, serta `Channels.appender` untuk menggabungkan log lintas agen.
2. **Example 2 - Supervisor Conditional Routing (`SupervisorRoutingExample.java`)**:
   - Alur: `START -> supervisor --(EdgeAction)--> [technical_agent | billing_agent | security_agent] -> synthesizer -> END`
   - Mendemonstrasikan *dynamic conditional routing* (`addConditionalEdges`) pada 3 studi kasus tiket berbeda.
3. **Example 3 - Cyclic Multi-Agent Self-Correction Loop (`CyclicResearchCriticExample.java`)**:
   - Alur: `START -> planner -> researcher -> writer <-> critic -> publisher -> END`
   - Mendemonstrasikan siklus umpan balik (*cyclical graph*) di mana `CriticAgent` menolak draf pertama (`skor = 68/100`), mengembalikannya ke `WriterAgent` untuk diperbaiki, lalu menyetujui hasil revisi (`skor = 92/100`) untuk dipublikasikan oleh `PublisherAgent`, lengkap dengan ekspor otomatis diagram Mermaid dari `CompiledGraph`.

## Cara Menjalankan

Seluruh dependensi JAR (`langgraph4j-core`, `async-generator`, `slf4j`) sudah disertakan di folder `lib/` sehingga tidak memerlukan instalasi Maven eksternal.

- **Di Eclipse IDE**: Import project `Tugas 12 - LangGraph4j Multiagent`, lalu klik kanan `LangGraphMultiAgentApp.java` > `Run As > Java Application`.
- **Di Terminal Windows**: `.\run.bat`.
