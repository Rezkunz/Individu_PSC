package multiagent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

// State yang dibaca dan ditulis semua agen. logs dan researchNotes ditambah, lainnya ditimpa.
public class WorkflowState extends AgentState {

    public static final Map<String, Channel<?>> SCHEMA = Map.of(
        "logs", Channels.appender(ArrayList::new),
        "researchNotes", Channels.appender(ArrayList::new)
    );

    public WorkflowState(Map<String, Object> initData) {
        super(initData);
    }

    public String input() {
        return this.<String>value("input").orElse("");
    }

    public String routeCategory() {
        return this.<String>value("routeCategory").orElse("technical");
    }

    public String draft() {
        return this.<String>value("draft").orElse("");
    }

    public String critique() {
        return this.<String>value("critique").orElse("");
    }

    public int qualityScore() {
        return this.<Integer>value("qualityScore").orElse(0);
    }

    public int revisionCount() {
        return this.<Integer>value("revisionCount").orElse(0);
    }

    public String finalResponse() {
        return this.<String>value("finalResponse").orElse("");
    }

    public List<String> logs() {
        return this.<List<String>>value("logs").orElse(List.of());
    }

    public List<String> researchNotes() {
        return this.<List<String>>value("researchNotes").orElse(List.of());
    }
}
