# Control flow instructions test
# Tests: BEQ, J, NOP, labels

# Initialize test values
ADDI $t0, $zero, 5       # $t0 = 5
ADDI $t1, $zero, 5       # $t1 = 5 (equal to $t0)
ADDI $t2, $zero, 10      # $t2 = 10 (not equal to $t0)

# Test BEQ with equal values (branch taken)
BEQ $t0, $t1, equal_case
ADDI $s0, $zero, 1       # skipped if branch taken

equal_case:
ADDI $s1, $zero, 100     # $s1 = 100 (executed after branch)

# Test NOP instructions
NOP
NOP
ADDI $s2, $zero, 200     # $s2 = 200

# Test J (unconditional jump)
J skip_section
ADDI $s3, $zero, 999     # skipped by jump
ADDI $s4, $zero, 888     # skipped by jump

skip_section:
ADDI $s5, $zero, 300     # $s5 = 300 (executed after jump)

# End with NOP
NOP
