// Pipeline register between EX (Execute)
// and MEM (Memory Access) stages.
//
// The EX stage fills this with:
// - ALU result
// - Value to store to memory (rtVal)
// - Destination register number (for WB selection)
// - Branch decision & target PC (if branch taken)
// - Control signals (MemRead, MemWrite, MemToReg, RegWrite)
//
// The MEM stage reads this on the next cycle.
// This class contains NO logic — it is only a container.

public class EX_MEM {
    // The instruction being processed
    public Instruction instruction;

    // ALU output (used by MEM stage or WB stage)
    public int aluResult;

    // Value that may need to be written to memory (sw)
    public int rtVal;

    // Register number to write at WB stage
    public int writeReg;

    // Branch/jump flow control
    public boolean branchTaken;
    public int branchTargetPC;

    // Control signals passed to MEM stage
    public ControlSignals control;

    public boolean isNOP;

    // Constructor start as empty/NOP
    public EX_MEM() {
        clear();
    }

    // Clear = insert NOP (bubble)
    // Used for:
    // - Reset
    // - Branch flush
    // - Hazard resolution
    public void clear() {
        instruction = null;

        aluResult = 0;
        rtVal = 0;
        writeReg = 0;

        branchTaken = false;
        branchTargetPC = 0;

        control = new ControlSignals();
        isNOP = true;
    }

    // Set the pipeline register values from EX stage
    public void set(
        Instruction instr,
        int aluResult,
        int rtVal,
        int writeReg,
        boolean branchTaken,
        int branchTargetPC,
        ControlSignals control
    ) {
        this.instruction = instr;
        
        this.aluResult = aluResult;
        this.rtVal = rtVal;
        this.writeReg = writeReg;

        this.branchTaken = branchTaken;
        this.branchTargetPC = branchTargetPC;

        this.control = control;

        this.isNOP = (instr == null);
    }

}
