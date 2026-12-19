package multiagent;

import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

import java.util.List;
import java.util.Map;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphRepresentation;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.StateGraph;

/**
 * Practical Example 3:
 * Cyclical Multi-Agent Collaboration (Planner -> Researcher -> Writer <-> Critic -> Publisher).
 * Menunjukkan keunggulan utama LangGraph4j dibanding rantai DAG biasa:
 * siklus umpan balik (loop) di mana CriticAgent mengevaluasi draf WriterAgent
 * dan mengirimnya kembali untuk direvisi apabila skor kualitas belum memenuhi ambang batas.
 */
public class CyclicResearchCriticExample {

    public static void runDemo() throws Exception {
        System.out.println("\n==========================================================================");
        System.out.println("  EXAMPLE 3: CYCLIC MULTI-AGENT COLLABORATION (Writer <-> Critic Loop)");
        System.out.println("==========================================================================");

        StateGraph<WorkflowState> graph = new StateGraph<>(WorkflowState.SCHEMA, WorkflowState::new);

        // 1. Planner Agent
        graph.addNode("planner", node_async(state -> {
            String topic = state.input();
            String plan = "1) Definisi arsitektur; 2) Metrik evaluasi kuantitatif; 3) Rekomendasi produksi.";
            return Map.of(
                "plan", plan,
                "revisionCount", 0,
                "logs", List.of("[PlannerAgent] Menyusun kerangka kerja untuk topik: " + topic)
            );
        }));

        // 2. Researcher Agent
        graph.addNode("researcher", node_async(state -> Map.of(
            "researchNotes", List.of(
                "Fakta-1: StateGraph memisahkan definisi node (NodeAction) dari transisi bersyarat (EdgeAction).",
                "Fakta-2: Penggunaan Checkpointer memungkinkan fitur pause/resume untuk Human-in-the-Loop.",
                "Fakta-3: Pengujian benchmark internal menunjukkan penurunan kegagalan orkestrasi agen sebesar 38% berkat validasi siklik."
            ),
            "logs", List.of("[ResearcherAgent] Mengumpulkan 3 fakta teknis ke channel researchNotes.")
        )));

        // 3. Writer Agent (membuat draf awal pada iterasi 0, lalu menyempurnakan draf berdasarkan kritik)
        graph.addNode("writer", node_async(state -> {
            int rev = state.revisionCount() + 1;
            List<String> notes = state.researchNotes();
            String draft;
            if (rev == 1) {
                // Draf pertama masih ringkas dan belum memuat data metrik kuantitatif Fakta-3
                draft = "Ringkasan Awal (" + state.input() + "): " + notes.get(0) + " " + notes.get(1);
            } else {
                // Revisi menyertakan metrik kuantitatif & rekomendasi sesuai masukan CriticAgent
                draft = "Laporan Teknis Final (" + state.input() + " - Revisi #" + (rev - 1) + "):\n"
                        + "    - Arsitektur : " + notes.get(0) + "\n"
                        + "    - Reliabilitas: " + notes.get(1) + "\n"
                        + "    - Bukti Metrik: " + notes.get(2) + "\n"
                        + "    - Rekomendasi : Terapkan batas iterasi maksimum pada siklus agen untuk mencegah infinite loop.";
            }
            return Map.of(
                "draft", draft,
                "revisionCount", rev,
                "logs", List.of("[WriterAgent] Menghasilkan draf versi ke-" + rev + ".")
            );
        }));

        // 4. Critic / Reviewer Agent (mengevaluasi kualitas draf & memberi skor)
        graph.addNode("critic", node_async(state -> {
            String draft = state.draft();
            boolean hasMetrics = draft.contains("38%") && draft.contains("Rekomendasi");
            int score = hasMetrics ? 92 : 68;
            String critique = hasMetrics
                    ? "Draf sudah lengkap mencakup arsitektur, bukti metrik kuantitatif, dan rekomendasi."
                    : "Draf belum mencantumkan bukti metrik kuantitatif (38%) serta bagian rekomendasi praktis.";
            return Map.of(
                "qualityScore", score,
                "critique", critique,
                "logs", List.of("[CriticAgent] Skor kualitas = " + score + "/100 (" + critique + ")")
            );
        }));

        // 5. Publisher Agent
        graph.addNode("publisher", node_async(state -> Map.of(
            "finalResponse", state.draft() + "\n    [Status Publikasi: DISETUJUI | Skor Kualitas: "
                    + state.qualityScore() + "/100 | Total Siklus Writer: " + state.revisionCount() + "]",
            "logs", List.of("[PublisherAgent] Mempublikasikan dokumen akhir yang telah lolos review.")
        )));

        // Definisi alur dan siklus (cycle)
        graph.addEdge(StateGraph.START, "planner");
        graph.addEdge("planner", "researcher");
        graph.addEdge("researcher", "writer");
        graph.addEdge("writer", "critic");

        graph.addConditionalEdges(
            "critic",
            edge_async(state -> (state.qualityScore() >= 85 || state.revisionCount() >= 3) ? "approve" : "revise"),
            Map.of(
                "revise", "writer",
                "approve", "publisher"
            )
        );
        graph.addEdge("publisher", StateGraph.END);

        CompiledGraph<WorkflowState> compiled = graph.compile();

        System.out.println("\n[Struktur Graf Mermaid dengan Siklus (Writer <-> Critic)]:");
        System.out.println(compiled.getGraph(GraphRepresentation.Type.MERMAID, "CyclicMultiAgent", false).content());

        System.out.println("[Streaming Eksekusi Node demi Node]:");
        WorkflowState lastState = null;
        for (NodeOutput<WorkflowState> step : compiled.stream(
                Map.of("input", "Implementasi Multi-Agent Workflow dengan LangGraph4j"))) {
            System.out.println("  * Node selesai dieksekusi: " + step.node());
            lastState = step.state();
        }

        if (lastState != null) {
            System.out.println("\n[Riwayat Kolaborasi Agen]:");
            for (String log : lastState.logs()) {
                System.out.println("  -> " + log);
            }
            System.out.println("\n[Dokumen Hasil Kolaborasi Multi-Agent]:");
            System.out.println("  " + lastState.finalResponse());
        }
    }
}
