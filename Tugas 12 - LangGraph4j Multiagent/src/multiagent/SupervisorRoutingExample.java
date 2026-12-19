package multiagent;

import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.EdgeAction;

/**
 * Practical Example 2:
 * Supervisor Multi-Agent dengan Conditional Routing (EdgeAction).
 * Agen Supervisor mengklasifikasikan tiket masuk dan meneruskannya secara dinamis
 * ke agen spesialis yang tepat (TechnicalAgent, BillingAgent, atau SecurityAgent),
 * lalu hasilnya digabungkan oleh AggregatorAgent.
 */
public class SupervisorRoutingExample {

    public static void runDemo() throws Exception {
        System.out.println("\n==========================================================================");
        System.out.println("  EXAMPLE 2: SUPERVISOR CONDITIONAL ROUTING (Dynamic EdgeAction)");
        System.out.println("==========================================================================");

        StateGraph<WorkflowState> workflow = new StateGraph<>(WorkflowState.SCHEMA, WorkflowState::new);

        // 1. Supervisor Agent: menganalisis intent & menentukan rute spesialis
        workflow.addNode("supervisor", node_async(state -> {
            String query = state.input().toLowerCase();
            String route;
            if (query.contains("tagihan") || query.contains("invoice") || query.contains("pembayaran")) {
                route = "billing";
            } else if (query.contains("akses") || query.contains("token") || query.contains("keamanan")) {
                route = "security";
            } else {
                route = "technical";
            }
            return Map.of(
                "routeCategory", route,
                "logs", List.of("[SupervisorAgent] Mengarahkan tiket ke spesialis: " + route.toUpperCase())
            );
        }));

        // 2. Tiga Agen Spesialis
        workflow.addNode("technical_agent", node_async(state -> Map.of(
            "specialistAnalysis", "Analisis Teknis: Terdeteksi bottleneck koneksi pool database; naikkan batas HikariCP maximumPoolSize ke 30.",
            "logs", List.of("[TechnicalAgent] Menyusun solusi optimasi infrastruktur.")
        )));

        workflow.addNode("billing_agent", node_async(state -> Map.of(
            "specialistAnalysis", "Analisis Billing: Ditemukan duplikasi penagihan prorata invoice #INV-2026; pengembalian dana otomatis dijadwalkan.",
            "logs", List.of("[BillingAgent] Memverifikasi histori transaksi dan rekonsiliasi.")
        )));

        workflow.addNode("security_agent", node_async(state -> Map.of(
            "specialistAnalysis", "Analisis Keamanan: Anomali login lintas lokasi terdeteksi; rotasi token JWT dan paksa verifikasi MFA.",
            "logs", List.of("[SecurityAgent] Menjalankan protokol mitigasi kredensial.")
        )));

        // 3. Response Synthesizer Agent
        workflow.addNode("synthesizer", node_async(state -> {
            String analysis = state.<String>value("specialistAnalysis").orElse("-");
            String summary = "[Tiket #" + state.routeCategory().toUpperCase() + "] " + analysis;
            return Map.of(
                "finalResponse", summary,
                "logs", List.of("[SynthesizerAgent] Merangkum respons resmi lintas agen.")
            );
        }));

        EdgeAction<WorkflowState> routerEdge = WorkflowState::routeCategory;

        workflow.addEdge(StateGraph.START, "supervisor");
        workflow.addConditionalEdges(
            "supervisor",
            edge_async(routerEdge),
            Map.of(
                "technical", "technical_agent",
                "billing", "billing_agent",
                "security", "security_agent"
            )
        );
        workflow.addEdge("technical_agent", "synthesizer");
        workflow.addEdge("billing_agent", "synthesizer");
        workflow.addEdge("security_agent", "synthesizer");
        workflow.addEdge("synthesizer", StateGraph.END);

        CompiledGraph<WorkflowState> app = workflow.compile();

        String[] sampleTickets = {
            "Server API mengalami timeout saat lonjakan trafik pagi hari",
            "Terdapat selisih nominal pada invoice pembayaran bulan Desember",
            "Ada percobaan akses token tidak dikenal dari IP luar negeri"
        };

        for (int i = 0; i < sampleTickets.length; i++) {
            System.out.println("\n--- Uji Tiket #" + (i + 1) + ": \"" + sampleTickets[i] + "\" ---");
            Optional<WorkflowState> res = app.invoke(Map.of("input", sampleTickets[i]));
            if (res.isPresent()) {
                for (String log : res.get().logs()) {
                    System.out.println("  " + log);
                }
                System.out.println("  ==> Respons: " + res.get().finalResponse());
            }
        }
    }
}
