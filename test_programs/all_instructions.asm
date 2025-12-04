# Comprehensive test: All 13 MIPS instructions
# Tests: ADD, ADDI, SUB, MUL, AND, OR, SLL, SRL, LW, SW, BEQ, J, NOP

# Initialize registers with values
ADDI $t0, $zero, 10      # $t0 = 10
ADDI $t1, $zero, 3       # $t1 = 3

# Arithmetic operations
ADD $t2, $t0, $t1        # $t2 = 10 + 3 = 13
SUB $t3, $t0, $t1        # $t3 = 10 - 3 = 7
MUL $t4, $t0, $t1        # $t4 = 10 * 3 = 30

# Logical operations
AND $t5, $t0, $t1        # $t5 = 10 & 3 = 2
OR $t6, $t0, $t1         # $t6 = 10 | 3 = 11

# Shift operations
SLL $t7, $t0, 2          # $t7 = 10 << 2 = 40
SRL $t8, $t0, 1          # $t8 = 10 >> 1 = 5

# Memory operations
ADDI $s0, $zero, 200     # $s0 = base address 200
SW $t2, 0($s0)           # mem[200] = 13
LW $s1, 0($s0)           # $s1 = mem[200] = 13

# Control flow - branch
BEQ $t0, $t0, continue   # branch (always taken since $t0 == $t0)
NOP                      # pipeline delay slot

continue:
ADDI $s2, $zero, 99      # $s2 = 99

# Control flow - jump
J end                    # jump to end
ADDI $s3, $zero, 88      # skipped instruction

end:
NOP                      # end of program
