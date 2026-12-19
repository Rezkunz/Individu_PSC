package multiagent;

/**
 * Entry point utama Tugas 12: LangGraph4j Multi-Agent Workflows di Java.
 * Menjalankan ketiga pola arsitektur multi-agen:
 * 1. Linear Multi-Agent Pipeline (Greeter -> Processor -> Responder)
 * 2. Supervisor Conditional Routing (Supervisor -> Spesialis Teknis/Billing/Security -> Synthesizer)
 * 3. Cyclic Research & Self-Correction Loop (Planner -> Researcher -> Writer <-> Critic -> Publisher)
 */
public class LangGraphMultiAgentApp {

    public static void main(String[] args) throws Exception {
        System.out.println("##########################################################################");
        System.out.println("  TUGAS 12 - BUILDING MULTI-AGENT WORKFLOWS WITH LANGGRAPH4J (JAVA)");
        System.out.println("##########################################################################\n");

        LinearPipelineExample.runDemo();
        SupervisorRoutingExample.runDemo();
        CyclicResearchCriticExample.runDemo();
    }
}
