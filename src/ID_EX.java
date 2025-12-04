// Pipeline register between ID (Instruction Decode)
// and EX (Execute) stages.
//
// The ID stage fills this structure with:
// - Register read values
// - Immediate values
// - Control signals (from Control Unit)
// - Instruction fields (rs, rt, rd)
// - PC for branch calculations
//
// The EX stage reads these values on the next cycle.
// This class contains NO logic — it is only a container.

public class ID_EX {
    // The full decoded instruction from IF_ID
    public Instruction instruction;

    // The PC value of this instruction (used for branches)
    public int pc;

    // Register numbers (from instruction fields)
    public int rs, rt, rd;

    // Values read from RegisterFile (Person 2)
    public int rsVal;
    public int rtVal;

    // Immediate value (for I-type instructions)
    public int immediate;

    // Control signals generated in ID stage (Person 3)
    public ControlSignals control;

    // Indicates whether this pipeline stage contains a NOP
    public boolean isNOP;

    // Constructor initializes ID/EX to a NOP (empty)
    public ID_EX() {
        clear();
    }

    // Clear the pipeline register — inserts a bubble (NOP)
    public void clear() {
        instruction = null;
        pc = 0;

        rs = rt = rd = 0;
        rsVal= rtVal = 0;
        immediate = 0;

        control = new ControlSignals(); // all false, ALUOp = 0 by default
        isNOP = true;
    }

    // Load new values from ID stage in one step
    // isNOP becomes false unless the instruction is null
    public void set(
        Instruction instr,
        int pc,
        int rs, int rt, int rd,
        int rsVal, int rtVal,
        int immediate,
        ControlSignals control
    ) {
        this.instruction = instr;
        this.pc = pc;

        this.rs = rs;
        this.rt = rt;
        this.rd = rd;

        this.rsVal = rsVal;
        this.rtVal = rtVal;

        this.immediate = immediate;
        this.control = control;

        this.isNOP = (instr == null);
    }
}
