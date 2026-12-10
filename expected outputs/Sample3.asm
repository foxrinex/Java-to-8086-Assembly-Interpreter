LOAD_CALCSCORE_ARGS MACRO P0, P1
    MOV AX, P0
    MOV base, AX
    MOV AX, P1
    MOV bonus, AX
ENDM


.MODEL SMALL
.STACK 100h

.DATA
    base DW 0
    bonus DW 0
    total DW 0
    rem DW 0
    adjusted DW 0
    code DW 0
    n DW 0
    idx DW 0
    i DW 0
    val DW 0
    k DW 0
    s DW 0
    half DW 0
    twice DW 0
    ch DB 0
    m DB 0
    marks DB 5 DUP(0)
    scores DW 5 DUP(0)
    CRLF_STR DB 13, 10, '$'
    STR_0 DB 'Enter char: $'
    STR_1 DB 'Cast char: $'
    STR_2 DB 'Enter n: $'
    STR_3 DB 'Twice half: $'

MAIN PROC
    MOV AX, @DATA
    MOV DS, AX

    LEA DX, STR_0
    MOV AH, 09h
    INT 21h

    MOV AH, 01h
    INT 21h

    MOV ch, AL

    CALL PRINT_CRLF

    MOV AH, 0
    MOV AL, ch
    SUB AX, 32
    MOV code, AX

    LEA DX, STR_1
    MOV AH, 09h
    INT 21h

    MOV AX, code
    MOV DL, AL
    MOV AH, 02h
    INT 21h

    CALL PRINT_CRLF

    LEA DX, STR_2
    MOV AH, 09h
    INT 21h

    MOV n, 0

READ_INT_START_2:
    MOV AH, 01h
    INT 21h

    CMP AL, 13
    JE READ_INT_DONE_3

    CMP AL, '0'
    JL READ_INT_DONE_3
    CMP AL, '9'
    JG READ_INT_DONE_3

    SUB AL, '0'
    MOV AH, 0
    MOV BX, AX

    MOV AX, n
    MOV CX, 10
    MUL CX
    ADD AX, BX
    MOV n, AX

    JMP READ_INT_START_2

READ_INT_DONE_3:

    CALL PRINT_CRLF

    MOV AX, 0
    MOV idx, AX

    MOV AX, 0
    MOV i, AX

FOR_START_4:
    MOV AX, i
    PUSH AX
    MOV AX, 5
    MOV BX, AX
    POP AX
    CMP AX, BX
    JGE FOR_END_6

    MOV AX, i
    PUSH AX
    MOV AX, 1
    MOV BX, AX
    POP AX
    CMP AX, BX
    JNE ELSE_7

    JMP FOR_STEP_5

ELSE_7:

    MOV AX, i
    PUSH AX
    MOV AX, 4
    MOV BX, AX
    POP AX
    CMP AX, BX
    JNE ELSE_9

    JMP FOR_END_6

ELSE_9:

    MOV AX, n
    PUSH AX
    MOV AX, i
    PUSH AX
    POP CX
    POP DX
    LOAD_CALCSCORE_ARGS DX, CX
    CALL CALCSCORE

    MOV val, AX

    MOV AX, val
    PUSH AX
    MOV AX, idx
    MOV BX, 2
    MUL BX
    MOV BX, AX
    POP AX
    MOV scores[BX], AX

    MOV AX, 'A'
    PUSH AX
    MOV AX, idx
    MOV BX, AX
    POP AX
    MOV marks[BX], AL

    MOV AX, idx
    ADD AX, 1
    MOV idx, AX

FOR_STEP_5:
    INC i

    JMP FOR_START_4
FOR_END_6:

    MOV AX, 0
    MOV k, AX

LOOP_START_11:
    MOV AX, k
    PUSH AX
    MOV AX, idx
    MOV BX, AX
    POP AX
    CMP AX, BX
    JGE LOOP_END_12

    MOV AX, k
    MOV BX, 2
    MUL BX
    MOV BX, AX
    MOV AX, scores[BX]
    MOV s, AX

    MOV AX, k
    MOV BX, AX
    MOV AH, 0
    MOV AL, marks[BX]
    MOV m, AL

    MOV AX, s
    PUSH AX
    CALL PRINT_INT
    POP BX

    MOV DL, ' '
    MOV AH, 02h
    INT 21h

    MOV DL, m
    MOV AH, 02h
    INT 21h

    CALL PRINT_CRLF

    MOV AX, k
    ADD AX, 1
    MOV k, AX

    JMP LOOP_START_11
LOOP_END_12:

    MOV AX, n
    MOV DX, 0
    MOV BX, 2
    DIV BX
    MOV half, AX

    MOV AX, half
    MOV BX, 2
    MUL BX
    MOV twice, AX

    LEA DX, STR_3
    MOV AH, 09h
    INT 21h

    MOV AX, twice
    PUSH AX
    CALL PRINT_INT
    POP BX

    CALL PRINT_CRLF

    MOV AH, 4Ch
    INT 21h
MAIN ENDP

CALCSCORE PROC
    PUSH BX
    PUSH CX
    PUSH DX

    MOV AX, base
    ADD AX, bonus
    MOV total, AX

    MOV AX, total
    MOV DX, 0
    MOV BX, 5
    DIV BX
    MOV AX, DX
    MOV rem, AX

    MOV AX, rem
    PUSH AX
    MOV AX, 0
    MOV BX, AX
    POP AX
    CMP AX, BX
    JNE ELSE_0

    MOV AX, total
    JMP CALCSCORE_EXIT

    JMP ENDIF_1

ELSE_0:
    MOV AX, total
    SUB AX, rem
    MOV adjusted, AX

    MOV AX, adjusted
    JMP CALCSCORE_EXIT

ENDIF_1:

CALCSCORE_EXIT:
    POP DX
    POP CX
    POP BX
    RET
CALCSCORE ENDP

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