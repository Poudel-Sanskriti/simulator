import java.util.List;

/**
 * MIPSSimulator - Main entry point for the MIPS Pipeline Simulator
 *
 * Usage:
 *   java MIPSSimulator <program.asm>           - Run program, show final state
 *   java MIPSSimulator <program.asm> --debug   - Run with debug output each cycle
 *   java MIPSSimulator <program.asm> -d        - Same as --debug
 *
 * Output:
 *   - Final register file contents
 *   - Final memory contents (locations that were written)
 *   - In debug mode: cycle-by-cycle pipeline state
 */
public class MIPSSimulator {

    public static void main(String[] args) {
        // Check command line arguments
        if (args.length < 1) {
            printUsage();
            return;
        }

        String filename = args[0];
        boolean debugMode = false;

        // Check for debug flag
        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--debug") || args[i].equals("-d")) {
                debugMode = true;
            }
        }

        try {
            // Load and parse the program
            System.out.println("MIPS Pipeline Simulator");
            System.out.println("=======================");
            System.out.println("Loading program: " + filename);

            ProgramLoader loader = new ProgramLoader();
            List<Instruction> instructions = loader.loadProgram(filename);

            System.out.println("Loaded " + instructions.size() + " instructions\n");

            // Print parsed instructions
            System.out.println("Parsed Instructions:");
            System.out.println("-".repeat(40));
            for (int i = 0; i < instructions.size(); i++) {
                System.out.printf("[%2d] PC=%3d: %s%n", i, i * 4, instructions.get(i));
            }
            System.out.println();

            // Create and configure pipeline
            Pipeline pipeline = new Pipeline();
            pipeline.loadProgram(instructions);
            pipeline.setDebugMode(debugMode);

            // Run simulation
            if (debugMode) {
                System.out.println("Running in DEBUG mode...");
                System.out.println("(Showing pipeline state after each cycle)\n");
            } else {
                System.out.println("Running simulation...\n");
            }

            pipeline.run();

            // Print final state
            System.out.println(pipeline.getFinalState());

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printUsage() {
        System.out.println("MIPS Pipeline Simulator");
        System.out.println();
        System.out.println("Usage:");
        System.out.println("  java MIPSSimulator <program.asm>           Run program");
        System.out.println("  java MIPSSimulator <program.asm> --debug   Run with debug output");
        System.out.println("  java MIPSSimulator <program.asm> -d        Same as --debug");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java MIPSSimulator test_programs/arithmetic.asm");
        System.out.println("  java MIPSSimulator test_programs/all_instructions.asm --debug");
    }
}
