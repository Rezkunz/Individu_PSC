package multiagent.artikel;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

import java.util.Map;
import java.util.Optional;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.NodeAction;

// Contoh 3 artikel: START -> llm_node -> END.
public class AsyncLlmExample {
    public static void main(String[] args) throws GraphStateException {
        NodeAction<ConversationState> llmNode = (state) -> {
            System.out.println("Simulating LLM call...");
            // Jeda 3 detik meniru waktu tunggu LLM, tidak ada model yang dipanggil.
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return Map.of(
                    ConversationState.MESSAGES_KEY, "AI Response: I've analyzed your request asynchronously!",
                    ConversationState.STEP_COUNT_KEY, state.stepCount() + 1);
        };

        StateGraph<ConversationState> stateGraph =
                new StateGraph<>(ConversationState.SCHEMA, ConversationState::new)
                .addNode("llm_node", node_async(llmNode))
                .addEdge(START, "llm_node")
                .addEdge("llm_node", END);

        CompiledGraph<ConversationState> compiledGraph = stateGraph.compile();
        Map<String, Object> initialState = Map.of(ConversationState.MESSAGES_KEY, "Process this asynchronously");
        Optional<ConversationState> finalState = compiledGraph.invoke(initialState);

        System.out.println("Final Messages: " + finalState.get().messages());
        System.out.println("Final Step Count: " + finalState.get().stepCount());
    }
}
