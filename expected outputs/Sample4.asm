LOAD_STEPSCORE_ARGS MACRO P0, P1
    MOV AX, P0
    MOV val, AX
    MOV AX, P1
    MOV modBase, AX
ENDM


.MODEL SMALL
.STACK 100h

.DATA
    val DW 0
    modBase DW 0
    rem DW 0
    boosted DW 0
    trimmed DW 0
    start DW 0
    count DW 0
    i DW 0
    cur DW 0
    res DW 0
    idx DW 0
    numVal DW 0
    half DW 0
    dbl DW 0
    tag DB 0
    tagVal DB 0
    outTags DB 5 DUP(0)
    outNums DW 5 DUP(0)
    CRLF_STR DB 13, 10, '$'
    STR_0 DB 'Enter start num: $'
    STR_1 DB 'Enter tag char: $'
    STR_2 DB 'Evened: $'

MAIN PROC
    MOV AX, @DATA
    MOV DS, AX

    LEA DX, STR_0
    MOV AH, 09h
    INT 21h

    MOV start, 0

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

    MOV AX, start
    MOV CX, 10
    MUL CX
    ADD AX, BX
    MOV start, AX

    JMP READ_INT_START_2

READ_INT_DONE_3:

    CALL PRINT_CRLF

    LEA DX, STR_1
    MOV AH, 09h
    INT 21h

    MOV AH, 01h
    INT 21h

    MOV tag, AL

    CALL PRINT_CRLF

    MOV AX, 0
    MOV count, AX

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

    MOV AX, start
    ADD AX, i
    MOV cur, AX

    MOV AX, cur
    PUSH AX
    MOV AX, 3
    PUSH AX
    POP CX
    POP DX
    LOAD_STEPSCORE_ARGS DX, CX
    CALL STEPSCORE

    MOV res, AX

    MOV AX, res
    PUSH AX
    MOV AX, count
    MOV BX, 2
    MUL BX
    MOV BX, AX
    POP AX
    MOV outNums[BX], AX

    MOV AH, 0
    MOV AL, tag
    PUSH AX
    MOV AX, count
    MOV BX, AX
    POP AX
    MOV outTags[BX], AL

    MOV AX, count
    ADD AX, 1
    MOV count, AX

FOR_STEP_5:
    INC i

    JMP FOR_START_4
FOR_END_6:

    MOV AX, 0
    MOV idx, AX

LOOP_START_11:
    MOV AX, idx
    PUSH AX
    MOV AX, count
    MOV BX, AX
    POP AX
    CMP AX, BX
    JGE LOOP_END_12

    MOV AX, idx
    MOV BX, 2
    MUL BX
    MOV BX, AX
    MOV AX, outNums[BX]
    MOV numVal, AX

    MOV AX, idx
    MOV BX, AX
    MOV AH, 0
    MOV AL, outTags[BX]
    MOV tagVal, AL

    MOV AX, numVal
    PUSH AX
    CALL PRINT_INT
    POP BX

    MOV DL, ':'
    MOV AH, 02h
    INT 21h

    MOV DL, tagVal
    MOV AH, 02h
    INT 21h

    CALL PRINT_CRLF

    MOV AX, idx
    ADD AX, 1
    MOV idx, AX

    JMP LOOP_START_11
LOOP_END_12:

    MOV AX, start
    MOV DX, 0
    MOV BX, 2
    DIV BX
    MOV half, AX

    MOV AX, half
    MOV BX, 2
    MUL BX
    MOV dbl, AX

    LEA DX, STR_2
    MOV AH, 09h
    INT 21h

    MOV AX, dbl
    PUSH AX
    CALL PRINT_INT
    POP BX

    CALL PRINT_CRLF

    MOV AH, 4Ch
    INT 21h
MAIN ENDP

STEPSCORE PROC
    PUSH BX
    PUSH CX
    PUSH DX

    MOV AX, val
    MOV DX, 0
    MOV BX, modBase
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

    MOV AX, val
    ADD AX, 5
    MOV boosted, AX

    MOV AX, boosted
    JMP STEPSCORE_EXIT

    JMP ENDIF_1

ELSE_0:
    MOV AX, val
    SUB AX, rem
    MOV trimmed, AX

    MOV AX, trimmed
    JMP STEPSCORE_EXIT

ENDIF_1:

STEPSCORE_EXIT:
    POP DX
    POP CX
    POP BX
    RET
STEPSCORE ENDP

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