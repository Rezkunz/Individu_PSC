package multiagent;

// Tugas 12: jalankan tiga contoh artikel, lalu tiga pengembangannya.
public class LangGraphMultiAgentApp {

    public static void main(String[] args) throws Exception {
        System.out.println("##########################################################################");
        System.out.println("  TUGAS 12 - BUILDING MULTI-AGENT WORKFLOWS WITH LANGGRAPH4J (JAVA)");
        System.out.println("##########################################################################\n");

        // Tiga contoh dari artikel James Tang
        multiagent.artikel.SimpleExample.main(args);
        multiagent.artikel.ConditionalRoutingGraphExample.main(args);
        multiagent.artikel.AsyncLlmExample.main(args);

        // Pengembangan tambahan
        LinearPipelineExample.runDemo();
        SupervisorRoutingExample.runDemo();
        CyclicResearchCriticExample.runDemo();
    }
}
