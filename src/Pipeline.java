import java.util.List;

/**
 * Pipeline - 5-Stage MIPS Pipeline Engine (Person 4)
 *
 * Implements the classic 5-stage MIPS pipeline:
 *   IF  - Instruction Fetch
 *   ID  - Instruction Decode
 *   EX  - Execute
 *   MEM - Memory Access
 *   WB  - Write Back
 *
 * Pipeline registers between stages:
 *   IF/ID, ID/EX, EX/MEM, MEM/WB
 *
 * Assumes hazard-free input (no forwarding or stalling needed).
 */
public class Pipeline {

    // Pipeline registers
    private IF_ID ifId;
    private ID_EX idEx;
    private EX_MEM exMem;
    private MEM_WB memWb;

    // Processor components
    private RegisterFile registerFile;
    private Memory memory;
    private ALU alu;

    // Instruction memory (loaded program)
    private List<Instruction> instructionMemory;

    // Program counter
    private int pc;

    // Cycle counter
    private int cycleCount;

    // Debug mode flag
    private boolean debugMode;

    // Flag to indicate program completion
    private boolean finished;

    /**
     * Constructor - initializes all pipeline components.
     */
    public Pipeline() {
        // Initialize pipeline registers
        ifId = new IF_ID();
        idEx = new ID_EX();
        exMem = new EX_MEM();
        memWb = new MEM_WB();

        // Initialize processor components
        registerFile = new RegisterFile();
        memory = new Memory();
        alu = new ALU();

        // Initialize state
        pc = 0;
        cycleCount = 0;
        debugMode = false;
        finished = false;
    }

    /**
     * Load a program into instruction memory.
     */
    public void loadProgram(List<Instruction> instructions) {
        this.instructionMemory = instructions;
        reset();
    }

    /**
     * Reset the pipeline to initial state.
     */
    public void reset() {
        pc = 0;
        cycleCount = 0;
        finished = false;

        ifId.clear();
        idEx.clear();
        exMem.clear();
        memWb.clear();

        registerFile.reset();
        memory.reset();
    }

    /**
     * Set debug mode.
     */
    public void setDebugMode(boolean debug) {
        this.debugMode = debug;
    }

    /**
     * Check if pipeline has finished execution.
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Get current cycle count.
     */
    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * Run one clock cycle.
     * Stages execute in reverse order to avoid overwriting data.
     */
    public void cycle() {
        cycleCount++;

        // Execute stages in reverse order (WB -> MEM -> EX -> ID -> IF)
        // This ensures each stage reads from the previous cycle's registers
        writeBack();
        memoryAccess();
        execute();
        decode();
        fetch();

        // Check if pipeline is empty and no more instructions
        checkFinished();

        // Print debug info if enabled
        if (debugMode) {
            printDebugInfo();
        }
    }

    /**
     * Run the entire program until completion.
     */
    public void run() {
        while (!finished) {
            cycle();
        }
    }

    // ==================== Pipeline Stages ====================

    /**
     * IF Stage - Instruction Fetch
     */
    private void fetch() {
        // Check if we have more instructions to fetch
        int instrIndex = pc / 4;

        if (instrIndex < instructionMemory.size()) {
            Instruction instr = instructionMemory.get(instrIndex);
            ifId.set(instr, pc);
            pc += 4;  // Increment PC for next instruction
        } else {
            // No more instructions, insert NOP
            ifId.clear();
        }
    }

    /**
     * ID Stage - Instruction Decode
     */
    private void decode() {
        if (ifId.isNOP || ifId.instruction == null) {
            idEx.clear();
            return;
        }

        Instruction instr = ifId.instruction;

        // Generate control signals
        ControlSignals control = ControlSignals.decode(instr.getOpcode());

        // Read register values
        int rsVal = registerFile.read(instr.getRs());
        int rtVal = registerFile.read(instr.getRt());

        // Get immediate value
        int immediate = instr.getImmediate();

        // For shift instructions, use shamt
        if (instr.getOpcode().equals("SLL") || instr.getOpcode().equals("SRL")) {
            immediate = instr.getShamt();
        }

        // Fill ID/EX register
        idEx.set(
            instr,
            ifId.pc,
            instr.getRs(), instr.getRt(), instr.getRd(),
            rsVal, rtVal,
            immediate,
            control
        );
    }

    /**
     * EX Stage - Execute
     */
    private void execute() {
        if (idEx.isNOP || idEx.instruction == null) {
            exMem.clear();
            return;
        }

        Instruction instr = idEx.instruction;
        ControlSignals control = idEx.control;

        // Determine ALU inputs
        int aluInput1 = idEx.rsVal;
        int aluInput2;

        // For shift operations, input1 is rtVal (the value to shift)
        if (instr.getOpcode().equals("SLL") || instr.getOpcode().equals("SRL")) {
            aluInput1 = idEx.rtVal;
            aluInput2 = 0;  // Not used, shamt is separate
        } else if (control.aluSrc) {
            // Use immediate
            aluInput2 = idEx.immediate;
        } else {
            // Use register rt
            aluInput2 = idEx.rtVal;
        }

        // Execute ALU operation
        int aluResult;
        if (instr.getOpcode().equals("SLL") || instr.getOpcode().equals("SRL")) {
            aluResult = alu.execute(control.aluOp, aluInput1, aluInput2, idEx.immediate);
        } else {
            aluResult = alu.execute(control.aluOp, aluInput1, aluInput2);
        }

        // Determine destination register
        int writeReg = control.regDst ? idEx.rd : idEx.rt;

        // Check branch condition
        boolean branchTaken = false;
        int branchTarget = 0;

        if (control.branch) {
            // BEQ: branch if rs == rt
            branchTaken = (idEx.rsVal == idEx.rtVal);
            branchTarget = instr.getTargetPC();
        } else if (control.jump) {
            // J: unconditional jump
            branchTaken = true;
            branchTarget = instr.getTargetPC();
        }

        // Handle branch/jump - update PC
        if (branchTaken) {
            pc = branchTarget;
            // Flush IF/ID (the instruction fetched after branch is invalid)
            ifId.clear();
        }

        // Fill EX/MEM register
        exMem.set(
            instr,
            aluResult,
            idEx.rtVal,  // Data for SW
            writeReg,
            branchTaken,
            branchTarget,
            new ControlSignals(control)
        );
    }

    /**
     * MEM Stage - Memory Access
     */
    private void memoryAccess() {
        if (exMem.isNOP || exMem.instruction == null) {
            memWb.clear();
            return;
        }

        ControlSignals control = exMem.control;
        int memoryData = 0;

        // Memory read (LW)
        if (control.memRead) {
            memoryData = memory.loadWord(exMem.aluResult);
        }

        // Memory write (SW)
        if (control.memWrite) {
            memory.storeWord(exMem.aluResult, exMem.rtVal);
        }

        // Fill MEM/WB register
        memWb.set(
            exMem.instruction,
            memoryData,
            exMem.aluResult,
            exMem.writeReg,
            new ControlSignals(control)
        );
    }

    /**
     * WB Stage - Write Back
     */
    private void writeBack() {
        if (memWb.isNOP || memWb.instruction == null) {
            return;
        }

        ControlSignals control = memWb.control;

        // Write to register file if enabled
        if (control.regWrite) {
            int writeData = control.memToReg ? memWb.memoryData : memWb.aluResult;
            registerFile.write(memWb.writeReg, writeData);
        }
    }

    /**
     * Check if execution is complete.
     * Pipeline is finished when all stages are empty and no more instructions.
     */
    private void checkFinished() {
        int instrIndex = pc / 4;
        boolean noMoreInstructions = instrIndex >= instructionMemory.size();

        boolean pipelineEmpty =
            ifId.isNOP &&
            idEx.isNOP &&
            exMem.isNOP &&
            memWb.isNOP;

        finished = noMoreInstructions && pipelineEmpty;
    }

    // ==================== Debug Output ====================

    /**
     * Print debug information for current cycle.
     */
    public void printDebugInfo() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("Cycle " + cycleCount);
        System.out.println("=".repeat(60));

        // Print pipeline stages
        System.out.println("\nPipeline Stages:");
        System.out.println("  IF:  " + getStageInstruction(ifId.instruction, ifId.isNOP));
        System.out.println("  ID:  " + getStageInstruction(idEx.instruction, idEx.isNOP));
        System.out.println("  EX:  " + getStageInstruction(exMem.instruction, exMem.isNOP));
        System.out.println("  MEM: " + getStageInstruction(memWb.instruction, memWb.isNOP));
        System.out.println("  WB:  " + (memWb.isNOP ? "-" : "completing"));

        // Print pipeline registers
        System.out.println("\nPipeline Registers:");
        printIfId();
        printIdEx();
        printExMem();
        printMemWb();

        // Print control signals (from ID stage)
        if (!idEx.isNOP && idEx.control != null) {
            System.out.println("\nControl Signals (ID stage):");
            System.out.println("  " + idEx.control.toString());
        }

        // Print register file (non-zero only)
        System.out.println("\n" + registerFile.dumpNonZero());

        System.out.println("PC = " + pc);
    }

    private String getStageInstruction(Instruction instr, boolean isNOP) {
        if (isNOP || instr == null) {
            return "-";
        }
        return instr.toString();
    }

    private void printIfId() {
        System.out.print("  IF/ID: ");
        if (ifId.isNOP) {
            System.out.println("[empty]");
        } else {
            System.out.println("[instr=" + ifId.instruction.getOpcode() + ", PC=" + ifId.pc + "]");
        }
    }

    private void printIdEx() {
        System.out.print("  ID/EX: ");
        if (idEx.isNOP) {
            System.out.println("[empty]");
        } else {
            System.out.println("[rsVal=" + idEx.rsVal + ", rtVal=" + idEx.rtVal +
                ", imm=" + idEx.immediate + ", rd=" + idEx.rd +
                ", ctrl=" + idEx.control.toCompactString() + "]");
        }
    }

    private void printExMem() {
        System.out.print("  EX/MEM: ");
        if (exMem.isNOP) {
            System.out.println("[empty]");
        } else {
            System.out.println("[aluResult=" + exMem.aluResult + ", writeReg=" + exMem.writeReg +
                ", branch=" + exMem.branchTaken + "]");
        }
    }

    private void printMemWb() {
        System.out.print("  MEM/WB: ");
        if (memWb.isNOP) {
            System.out.println("[empty]");
        } else {
            System.out.println("[memData=" + memWb.memoryData + ", aluResult=" + memWb.aluResult +
                ", writeReg=" + memWb.writeReg + "]");
        }
    }

    /**
     * Get final state output.
     */
    public String getFinalState() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n").append("=".repeat(60)).append("\n");
        sb.append("SIMULATION COMPLETE\n");
        sb.append("=".repeat(60)).append("\n");
        sb.append("Total cycles: ").append(cycleCount).append("\n\n");
        sb.append(registerFile.dumpNonZero());
        sb.append("\n");
        sb.append(memory.dumpWritten());
        return sb.toString();
    }

    // Getters for testing
    public RegisterFile getRegisterFile() { return registerFile; }
    public Memory getMemory() { return memory; }
    public int getPC() { return pc; }
}
