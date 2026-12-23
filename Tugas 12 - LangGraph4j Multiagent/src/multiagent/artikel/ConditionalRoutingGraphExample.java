package multiagent.artikel;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncEdgeAction.edge_async;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

import java.util.List;
import java.util.Map;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.EdgeAction;
import org.bsc.langgraph4j.action.NodeAction;

// Contoh 2 artikel: intent_analyzer -> tool_executor (bila perlu) -> response_generator.
public class ConditionalRoutingGraphExample {

    static class IntentAnalyzerNodeAction implements NodeAction<ConversationState> {
        @Override
        public Map<String, Object> apply(ConversationState state) {
            System.out.println("IntentAnalyzerNodeAction:");
            System.out.println("    Current state.toString(): " + state.toString());

            List<String> messages = state.messages();
            String lastMessage = messages.isEmpty() ? "" : messages.get(messages.size() - 1);

            String intent;
            boolean needsTool = false;
            // Intent ditebak dari kata kunci, bukan oleh model.
            if (lastMessage.toLowerCase().contains("weather")) {
                intent = "weather_query";
                needsTool = true;
            } else if (lastMessage.toLowerCase().contains("calculate")
                    || lastMessage.toLowerCase().contains("math")) {
                intent = "calculation";
                needsTool = true;
            } else {
                intent = "general_chat";
            }

            System.out.println("    User intent: " + intent);
            System.out.println("    Needs tool:  " + needsTool);
            String outputMessage = "Intent analyzed: " + intent;
            System.out.println("    Output message: " + outputMessage);
            System.out.println();

            return Map.of(
                    ConversationState.USER_INTENT_KEY, intent,
                    ConversationState.NEEDS_TOOL_KEY, needsTool,
                    ConversationState.MESSAGES_KEY, outputMessage);
        }
    }

    static class ToolExecutorNodeAction implements NodeAction<ConversationState> {
        @Override
        public Map<String, Object> apply(ConversationState state) {
            System.out.println("ToolExecutorNodeAction:");
            System.out.println("    Current state.toString(): " + state.toString());

            String result;
            switch (state.userIntent()) {
                case "weather_query":
                    result = "Current weather: 68°F, sunny with light clouds";
                    break;
                case "calculation":
                    // Nilai simulasi dari artikel (bukan hitungan sungguhan)
                    result = "Calculation result: 625(the answer to everything!)";
                    break;
                default:
                    result = "No tool needed for this request";
            }

            System.out.println("    Tool output: " + result);
            System.out.println("    Output message: " + "Tool executed: " + result);
            System.out.println();

            return Map.of(
                    ConversationState.TOOL_RESULT_KEY, result,
                    ConversationState.MESSAGES_KEY, "Tool executed: " + result);
        }
    }

    static class ResponseGeneratorNodeAction implements NodeAction<ConversationState> {
        @Override
        public Map<String, Object> apply(ConversationState state) {
            System.out.println("ResponseGeneratorNodeAction:");
            System.out.println("    Current state.toString(): " + state.toString());

            String response = state.needsTool()
                    ? "This response generator. Based on the tool execution: " + state.toolResult()
                            + ". Is there anything else I can help you with?"
                    : "This response generator. I understand you want to chat. How can I assist you today?";
            System.out.println("    Output message: " + response);
            System.out.println();

            return Map.of(ConversationState.MESSAGES_KEY, response);
        }
    }

    // Menentukan node berikutnya dari needs_tool.
    static class RoutingEdgeAction implements EdgeAction<ConversationState> {
        @Override
        public String apply(ConversationState state) {
            System.out.println("RoutingEdgeAction:");
            System.out.println("    Current state.toString(): " + state.toString());
            String target = state.needsTool() ? "tool_executor" : "response_generator";
            System.out.println("    Routing to " + target);
            System.out.println();
            return target;
        }
    }

    public static void main(String[] args) throws GraphStateException {
        StateGraph<ConversationState> stateGraph =
                new StateGraph<>(ConversationState.SCHEMA, ConversationState::new)
                .addNode("intent_analyzer",    node_async(new IntentAnalyzerNodeAction()))
                .addNode("tool_executor",      node_async(new ToolExecutorNodeAction()))
                .addNode("response_generator", node_async(new ResponseGeneratorNodeAction()))
                .addEdge(START, "intent_analyzer")
                .addConditionalEdges("intent_analyzer", edge_async(new RoutingEdgeAction()),
                        Map.of("tool_executor",      "tool_executor",
                               "response_generator", "response_generator"))
                .addEdge("tool_executor",      "response_generator")
                .addEdge("response_generator", END);

        CompiledGraph<ConversationState> compiledGraph = stateGraph.compile();

        String[] userMessages = {
                "How's the weather today in San Francisco?",
                "Can you calculate 25 * 25?",
                "Hi, there! I just want to chat.",
        };

        for (String userMessage : userMessages) {
            Map<String, Object> initialState = Map.of(ConversationState.MESSAGES_KEY, userMessage);
            compiledGraph.invoke(initialState)
                    .ifPresent(finalState -> {
                        System.out.println("Final State: " + finalState);
                        System.out.println("Final Messages: " + finalState.messages());
                    });
        }
    }
}
