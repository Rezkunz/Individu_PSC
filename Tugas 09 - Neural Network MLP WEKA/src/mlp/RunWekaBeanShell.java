package mlp;

import bsh.Interpreter;

// Tanpa argumen: konsol BeanShell interaktif. Dengan --script: jalankan eksplorasi_weka.bsh.
public class RunWekaBeanShell {
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && "--script".equalsIgnoreCase(args[0])) {
            Interpreter bsh = new Interpreter();
            bsh.source("scripts/eksplorasi_weka.bsh");
        } else {
            Interpreter.main(args);
        }
    }
}
