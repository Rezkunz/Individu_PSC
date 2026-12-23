package multiagent.artikel;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

import java.util.List;
import java.util.Map;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.NodeAction;

// Contoh 1 artikel: greeter -> processor -> responder.
public class SimpleExample {

    static class GreeterNodeAction implements NodeAction<ConversationState> {
        @Override
        public Map<String, Object> apply(ConversationState state) {
            System.out.println("GreeterNodeAction:");
            System.out.println("    Current state.toString(): " + state.toString());
            String outputMessage = "Hi, this is greeter.";
            System.out.println("    Output message: " + outputMessage);
            System.out.println();
            return Map.of(ConversationState.MESSAGES_KEY, outputMessage);
        }
    }

    static class ProcessorNodeAction implements NodeAction<ConversationState> {
        @Override
        public Map<String, Object> apply(ConversationState state) {
            System.out.println("ProcessorNodeAction:");
            System.out.println("    Current state.toString(): " + state.toString());
            String outputMessage = "I am processor, I've processed your request.";
            System.out.println("    Output message: " + outputMessage);
            System.out.println("    Step count: " + (state.stepCount() + 1));
            System.out.println();
            return Map.of(
                    ConversationState.MESSAGES_KEY,   outputMessage,
                    ConversationState.STEP_COUNT_KEY, state.stepCount() + 1);
        }
    }

    static class ResponderNodeAction implements NodeAction<ConversationState> {
        @Override
        public Map<String, Object> apply(ConversationState state) {
            System.out.println("ResponderNodeAction:");
            System.out.println("    Current state.toString(): " + state.toString());
            List<String> currentMessages = state.messages();
            String outputMessage = currentMessages.contains("Hi, this is greeter.")
                    ? "This responder. I acknowledged greeting!"
                    : "This responder. No greeting found.";
            System.out.println("    Output message: " + outputMessage);
            System.out.println();
            return Map.of(ConversationState.MESSAGES_KEY, outputMessage);
        }
    }

    public static void main(String[] args) throws GraphStateException {
        StateGraph<ConversationState> stateGraph =
                new StateGraph<>(ConversationState.SCHEMA, ConversationState::new)
                .addNode("greeter", node_async(new GreeterNodeAction()))
                .addNode("processor", node_async(new ProcessorNodeAction()))
                .addNode("responder", node_async(new ResponderNodeAction()))
                .addEdge(START, "greeter")
                .addEdge("greeter", "processor")
                .addEdge("processor", "responder")
                .addEdge("responder", END);

        CompiledGraph<ConversationState> compiledGraph = stateGraph.compile();
        Map<String, Object> initialState = Map.of(ConversationState.MESSAGES_KEY, "User Message: Hi, there!");
        compiledGraph.invoke(initialState)
                .ifPresent(finalState -> {
                    System.out.println("Final State: " + finalState);
                    System.out.println("Final Messages: " + finalState.messages());
                    System.out.println("Final Step Count: " + finalState.stepCount());
                });
    }
}
