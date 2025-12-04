public class Instruction {
    private String opcode;
    private int rs;
    private int rt;
    private int rd;
    private int immediate;
    private int targetPC;
    private int shamt;  // shift amount for SLL/SRL

    // Constructor
    public Instruction(String opcode) {
        this.opcode = opcode;
        this.rs = 0;
        this.rt = 0;
        this.rd = 0;
        this.immediate = 0;
        this.targetPC = 0;
        this.shamt = 0;
    }

    // Getters
    public String getOpcode() {
        return opcode;
    }

    public int getRs() {
        return rs;
    }

    public int getRt() {
        return rt;
    }

    public int getRd() {
        return rd;
    }

    public int getImmediate() {
        return immediate;
    }

    public int getTargetPC() {
        return targetPC;
    }

    public int getShamt() {
        return shamt;
    }

    // Setters
    public void setOpcode(String opcode) {
        this.opcode = opcode;
    }

    public void setRs(int rs) {
        this.rs = rs;
    }

    public void setRt(int rt) {
        this.rt = rt;
    }

    public void setRd(int rd) {
        this.rd = rd;
    }

    public void setImmediate(int immediate) {
        this.immediate = immediate;
    }

    public void setTargetPC(int targetPC) {
        this.targetPC = targetPC;
    }

    public void setShamt(int shamt) {
        this.shamt = shamt;
    }

    // toString for debugging
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Instruction: ").append(opcode);

        if (opcode.equals("NOP")) {
            return sb.toString();
        }

        // R-type instructions
        if (opcode.equals("ADD") || opcode.equals("SUB") || opcode.equals("MUL") ||
            opcode.equals("AND") || opcode.equals("OR")) {
            sb.append(" rd=").append(rd);
            sb.append(" rs=").append(rs);
            sb.append(" rt=").append(rt);
        }
        // I-type with immediate (ADDI)
        else if (opcode.equals("ADDI")) {
            sb.append(" rt=").append(rt);
            sb.append(" rs=").append(rs);
            sb.append(" imm=").append(immediate);
        }
        // Shift instructions
        else if (opcode.equals("SLL") || opcode.equals("SRL")) {
            sb.append(" rd=").append(rd);
            sb.append(" rt=").append(rt);
            sb.append(" shamt=").append(shamt);
        }
        // Memory instructions
        else if (opcode.equals("LW") || opcode.equals("SW")) {
            sb.append(" rt=").append(rt);
            sb.append(" offset=").append(immediate);
            sb.append(" base=").append(rs);
        }
        // Branch instructions
        else if (opcode.equals("BEQ")) {
            sb.append(" rs=").append(rs);
            sb.append(" rt=").append(rt);
            sb.append(" targetPC=").append(targetPC);
        }
        // Jump instructions
        else if (opcode.equals("J")) {
            sb.append(" targetPC=").append(targetPC);
        }

        return sb.toString();
    }
}
