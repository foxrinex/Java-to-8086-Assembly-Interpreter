.MODEL SMALL
.STACK 100h

.DATA
    n DW 0
    sum DW 0
    i DW 0
    half DW 0
    twiceHalf DW 0
    CRLF_STR DB 13, 10, '$'
    STR_0 DB 'Enter n: $'
    STR_1 DB 'Sum: $'
    STR_2 DB 'Even sum$'
    STR_3 DB 'Odd sum$'

MAIN PROC
    MOV AX, @DATA
    MOV DS, AX

    LEA DX, STR_0
    MOV AH, 09h
    INT 21h

    MOV n, 0

READ_INT_START_0:
    MOV AH, 01h
    INT 21h

    CMP AL, 13
    JE READ_INT_DONE_1

    CMP AL, '0'
    JL READ_INT_DONE_1
    CMP AL, '9'
    JG READ_INT_DONE_1

    SUB AL, '0'
    MOV AH, 0
    MOV BX, AX

    MOV AX, n
    MOV CX, 10
    MUL CX
    ADD AX, BX
    MOV n, AX

    JMP READ_INT_START_0

READ_INT_DONE_1:

    MOV AX, 0
    MOV sum, AX

    MOV AX, 1
    MOV i, AX

FOR_START_2:
    MOV AX, i
    PUSH AX
    MOV AX, n
    MOV BX, AX
    POP AX
    CMP AX, BX
    JG FOR_END_4

    MOV AX, sum
    ADD AX, i
    MOV sum, AX

FOR_STEP_3:
    INC i

    JMP FOR_START_2
FOR_END_4:

    CALL PRINT_CRLF

    LEA DX, STR_1
    MOV AH, 09h
    INT 21h

    MOV AX, sum
    PUSH AX
    CALL PRINT_INT
    POP BX

    CALL PRINT_CRLF

    MOV AX, sum
    MOV DX, 0
    MOV BX, 2
    DIV BX
    MOV half, AX

    MOV AX, half
    MOV BX, 2
    MUL BX
    MOV twiceHalf, AX

    MOV AX, twiceHalf
    PUSH AX
    MOV AX, sum
    MOV BX, AX
    POP AX
    CMP AX, BX
    JNE ELSE_5

    LEA DX, STR_2
    MOV AH, 09h
    INT 21h

    JMP ENDIF_6

ELSE_5:
    LEA DX, STR_3
    MOV AH, 09h
    INT 21h

ENDIF_6:

    MOV AH, 4Ch
    INT 21h
MAIN ENDP

PRINT_CRLF PROC
    PUSH AX
    PUSH DX

    LEA DX, CRLF_STR
    MOV AH, 09h
    INT 21h

    POP DX
    POP AX
    RET
PRINT_CRLF ENDP

PRINT_INT PROC
    PUSH BP
    MOV BP, SP
    PUSH AX
    PUSH BX
    PUSH CX
    PUSH DX

    MOV AX, [BP+4]
    MOV CX, 0
    MOV BX, 10

    CMP AX, 0
    JNE DIV_LOOP

    MOV DL, '0'
    MOV AH, 02h
    INT 21h
    JMP PRINT_DONE

DIV_LOOP:
    CMP AX, 0
    JE POP_LOOP

    MOV DX, 0
    DIV BX
    ADD DL, '0'
    PUSH DX
    INC CX
    JMP DIV_LOOP

POP_LOOP:
    CMP CX, 0
    JE PRINT_DONE

    POP DX
    MOV AH, 02h
    INT 21h
    DEC CX
    JMP POP_LOOP

PRINT_DONE:
    POP DX
    POP CX
    POP BX
    POP AX
    POP BP
    RET
PRINT_INT ENDP

END MAIN