package multiagent;

import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphRepresentation;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.NodeAction;

/**
 * Practical Example 1 (Acuan artikel James Tang - LangGraph4j):
 * Linear Multi-Agent Pipeline (START -> greeter -> processor -> responder -> END)
 * menunjukkan penggunaan StateGraph, AgentState, Channels, dan NodeAction.
 */
public class LinearPipelineExample {

    static class GreeterNodeAction implements NodeAction<WorkflowState> {
        @Override
        public Map<String, Object> apply(WorkflowState state) {
            String user = state.input().isEmpty() ? "Mahasiswa PSC" : state.input();
            String greeting = "Halo, " + user + "!";
            return Map.of(
                "greeting", greeting,
                "logs", List.of("[GreeterAgent] Menginisialisasi sesi untuk pengguna: " + user)
            );
        }
    }

    static class ProcessorNodeAction implements NodeAction<WorkflowState> {
        @Override
        public Map<String, Object> apply(WorkflowState state) {
            String greeting = state.<String>value("greeting").orElse("");
            String topic = state.<String>value("topic").orElse("Orkestrasi Multi-Agent Java");
            String processed = greeting + " Permintaan analisis topik '" + topic
                    + "' telah diproses menggunakan StateGraph & shared AgentState.";
            return Map.of(
                "processedMessage", processed,
                "logs", List.of("[ProcessorAgent] Memperkaya konteks dengan topik: " + topic)
            );
        }
    }

    static class ResponderNodeAction implements NodeAction<WorkflowState> {
        @Override
        public Map<String, Object> apply(WorkflowState state) {
            String msg = state.<String>value("processedMessage").orElse("");
            String formatted = "HASIL AKHIR PIPELINE: " + msg;
            return Map.of(
                "finalResponse", formatted,
                "logs", List.of("[ResponderAgent] Menyusun format respons final ke pengguna.")
            );
        }
    }

    public static void runDemo() throws Exception {
        System.out.println("==========================================================================");
        System.out.println("  EXAMPLE 1: LINEAR MULTI-AGENT WORKFLOW (Greeter -> Processor -> Responder)");
        System.out.println("==========================================================================");

        StateGraph<WorkflowState> graph = new StateGraph<>(WorkflowState.SCHEMA, WorkflowState::new);
        graph.addNode("greeter", node_async(new GreeterNodeAction()));
        graph.addNode("processor", node_async(new ProcessorNodeAction()));
        graph.addNode("responder", node_async(new ResponderNodeAction()));

        graph.addEdge(StateGraph.START, "greeter");
        graph.addEdge("greeter", "processor");
        graph.addEdge("processor", "responder");
        graph.addEdge("responder", StateGraph.END);

        CompiledGraph<WorkflowState> compiled = graph.compile();

        System.out.println("\n[Struktur Graf Mermaid LangGraph4j]:");
        System.out.println(compiled.getGraph(GraphRepresentation.Type.MERMAID, "LinearPipeline", false).content());

        Map<String, Object> inputs = Map.of(
            "input", "Reza",
            "topic", "Stateful Multi-Agent Systems di JVM"
        );

        Optional<WorkflowState> finalState = compiled.invoke(inputs);
        if (finalState.isPresent()) {
            System.out.println("[Jejak Eksekusi Agen (Appender Channel)]:");
            for (String log : finalState.get().logs()) {
                System.out.println("  -> " + log);
            }
            System.out.println("\n[Output]: " + finalState.get().finalResponse());
        }
    }
}
