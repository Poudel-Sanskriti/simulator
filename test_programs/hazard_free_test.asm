# Hazard-free test program for MIPS simulator
# NOPs inserted to avoid data hazards (3 NOPs between producer and consumer)
# This tests all 13 instructions

# Initialize $t0 = 10
ADDI $t0, $zero, 10
NOP
NOP
NOP

# Initialize $t1 = 3 (uses $zero, no hazard)
ADDI $t1, $zero, 3
NOP
NOP
NOP

# ADD: $t2 = $t0 + $t1 = 13
ADD $t2, $t0, $t1
NOP
NOP
NOP

# SUB: $t3 = $t0 - $t1 = 7
SUB $t3, $t0, $t1
NOP
NOP
NOP

# MUL: $t4 = $t0 * $t1 = 30
MUL $t4, $t0, $t1
NOP
NOP
NOP

# AND: $t5 = $t0 & $t1 = 10 & 3 = 2
AND $t5, $t0, $t1
NOP
NOP
NOP

# OR: $t6 = $t0 | $t1 = 10 | 3 = 11
OR $t6, $t0, $t1
NOP
NOP
NOP

# SLL: $t7 = $t0 << 2 = 40
SLL $t7, $t0, 2
NOP
NOP
NOP

# SRL: $t8 = $t0 >> 1 = 5
SRL $t8, $t0, 1
NOP
NOP
NOP

# Memory test - set base address
ADDI $s0, $zero, 100
NOP
NOP
NOP

# SW: Store $t2 (13) to memory[100]
SW $t2, 0($s0)
NOP
NOP
NOP

# LW: Load from memory[100] into $s1
LW $s1, 0($s0)
NOP
NOP
NOP

# Branch test - compare equal values
ADDI $s2, $zero, 5
NOP
NOP
NOP
ADDI $s3, $zero, 5
NOP
NOP
NOP

# BEQ: Branch to skip if $s2 == $s3 (should branch)
BEQ $s2, $s3, skip
NOP
ADDI $s4, $zero, 999   # Should be skipped
NOP

skip:
ADDI $s5, $zero, 42    # $s5 = 42 (executed after branch)
NOP
NOP
NOP

# Jump test
J end
NOP
ADDI $s6, $zero, 888   # Should be skipped

end:
NOP
