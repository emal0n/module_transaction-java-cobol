      *===============================================================
      * PROGRAMA: TRANSACTION_PROCESSOR
      * DESCRIÇÃO: Processa transações financeiras
      * LINGUAGEM: COBOL (GnuCOBOL)
      * USO: transaction_processor <arquivo_entrada> <diretorio_saida>
      *===============================================================
       IDENTIFICATION DIVISION.
       PROGRAM-ID. TRANSACTION_PROCESSOR.
       AUTHOR. MODULE-TRANSACTION-JAVA-COBOL.
       DATE-WRITTEN. 2024.
       
       ENVIRONMENT DIVISION.
       INPUT-OUTPUT SECTION.
       FILE-CONTROL.
           SELECT INPUT-FILE ASSIGN TO DYNAMIC WS-INPUT-FILE
               ORGANIZATION IS LINE SEQUENTIAL
               FILE STATUS IS WS-INPUT-STATUS.
               
           SELECT OUTPUT-FILE ASSIGN TO DYNAMIC WS-OUTPUT-FILE
               ORGANIZATION IS LINE SEQUENTIAL
               FILE STATUS IS WS-OUTPUT-STATUS.
       
       DATA DIVISION.
       FILE SECTION.
       FD  INPUT-FILE.
       01  INPUT-RECORD          PIC X(200).
       
       FD  OUTPUT-FILE.
       01  OUTPUT-RECORD         PIC X(200).
       
       WORKING-STORAGE SECTION.
       01  WS-INPUT-FILE         PIC X(200).
       01  WS-OUTPUT-FILE        PIC X(200).
       01  WS-INPUT-STATUS       PIC XX.
       01  WS-OUTPUT-STATUS      PIC XX.
       
       01  WS-INPUT-LINE         PIC X(200).
       01  WS-INPUT-PARSED.
           05  WS-ACCOUNT-NUMBER     PIC X(20).
           05  FILLER                PIC X.
           05  WS-TRANSACTION-TYPE   PIC X(10).
           05  FILLER                PIC X.
           05  WS-AMOUNT-STR         PIC X(15).
           05  FILLER                PIC X.
           05  WS-DESCRIPTION        PIC X(50).
           05  FILLER                PIC X.
           05  WS-TIMESTAMP          PIC X(14).
       
       01  WS-AMOUNT                PIC 9(13)V99.
       01  WS-CURRENT-BALANCE        PIC 9(13)V99 VALUE 1000.00.
       01  WS-NEW-BALANCE            PIC 9(13)V99.
       
       01  WS-OUTPUT-LINE.
           05  WS-OUT-ACCOUNT        PIC X(20).
           05  FILLER                PIC X VALUE '|'.
           05  WS-OUT-AMOUNT         PIC Z(13)9.99.
           05  FILLER                PIC X VALUE '|'.
           05  WS-OUT-BALANCE        PIC Z(13)9.99.
           05  FILLER                PIC X VALUE '|'.
           05  WS-OUT-STATUS         PIC X(10).
           05  FILLER                PIC X VALUE '|'.
           05  WS-OUT-MESSAGE        PIC X(50).
       
       01  WS-TRANSACTION-ID         PIC X(36).
       01  WS-IDX                    PIC 9(02).
       01  WS-POS                    PIC 9(03).
       01  WS-LEN                    PIC 9(03).
       
       PROCEDURE DIVISION.
       
       MAIN-PROCESSING.
           DISPLAY "=== TRANSACTION PROCESSOR INICIADO ==="
           
           *> Obtém argumentos da linha de comando
           ACCEPT WS-INPUT-FILE FROM COMMAND-LINE
           
           *> Verifica se foi fornecido arquivo de entrada
           IF WS-INPUT-FILE = SPACES
               DISPLAY "ERRO: Arquivo de entrada não fornecido"
               DISPLAY "Uso: transaction_processor <arquivo_entrada> <diretorio_saida>"
               MOVE 1 TO RETURN-CODE
               GOBACK
           END-IF
           
           *> Extrai nome do arquivo (primeiro argumento)
           UNSTRING WS-INPUT-FILE DELIMITED BY SPACE
               INTO WS-INPUT-FILE
           END-UNSTRING
           
           *> Extrai ID da transação do nome do arquivo
           MOVE FUNCTION REVERSE(WS-INPUT-FILE) TO WS-TRANSACTION-ID
           UNSTRING WS-TRANSACTION-ID DELIMITED BY '/'
               INTO WS-TRANSACTION-ID
           END-UNSTRING
           MOVE FUNCTION REVERSE(WS-TRANSACTION-ID) TO WS-TRANSACTION-ID
           
           *> Remove prefixo "input_" e sufixo ".dat"
           IF WS-TRANSACTION-ID(1:6) = "input_"
               MOVE WS-TRANSACTION-ID(7:) TO WS-TRANSACTION-ID
           END-IF
           
           COMPUTE WS-LEN = FUNCTION LENGTH(
               FUNCTION TRIM(WS-TRANSACTION-ID))
           IF WS-LEN > 4
               IF WS-TRANSACTION-ID(WS-LEN - 3:4) = ".dat"
                   SUBTRACT 4 FROM WS-LEN
                   MOVE WS-TRANSACTION-ID(1:WS-LEN) TO WS-TRANSACTION-ID
               END-IF
           END-IF
           
           *> Constrói nome do arquivo de saída
           UNSTRING WS-INPUT-FILE DELIMITED BY '/'
               INTO WS-OUTPUT-FILE
               COUNT IN WS-POS
           END-UNSTRING
           
           IF WS-POS > 0
               STRING WS-INPUT-FILE(1:WS-POS) DELIMITED BY SIZE
                      "/output_" DELIMITED BY SIZE
                      FUNCTION TRIM(WS-TRANSACTION-ID) DELIMITED BY SIZE
                      ".dat" DELIMITED BY SIZE
                      INTO WS-OUTPUT-FILE
               END-STRING
           ELSE
               STRING "./output_" DELIMITED BY SIZE
                      FUNCTION TRIM(WS-TRANSACTION-ID) DELIMITED BY SIZE
                      ".dat" DELIMITED BY SIZE
                      INTO WS-OUTPUT-FILE
               END-STRING
           END-IF
           
           DISPLAY "Arquivo de entrada: " FUNCTION TRIM(WS-INPUT-FILE)
           DISPLAY "Arquivo de saída: " FUNCTION TRIM(WS-OUTPUT-FILE)
           
           *> Abre arquivo de entrada
           OPEN INPUT INPUT-FILE
           IF WS-INPUT-STATUS NOT = "00"
               DISPLAY "ERRO ao abrir arquivo de entrada: " WS-INPUT-STATUS
               MOVE 1 TO RETURN-CODE
               GOBACK
           END-IF
           
           *> Abre arquivo de saída
           OPEN OUTPUT OUTPUT-FILE
           IF WS-OUTPUT-STATUS NOT = "00"
               DISPLAY "ERRO ao abrir arquivo de saída: " WS-OUTPUT-STATUS
               CLOSE INPUT-FILE
               MOVE 2 TO RETURN-CODE
               GOBACK
           END-IF
           
           *> Lê registro de entrada
           READ INPUT-FILE INTO WS-INPUT-LINE
           IF WS-INPUT-STATUS NOT = "00" AND WS-INPUT-STATUS NOT = "10"
               DISPLAY "ERRO ao ler arquivo de entrada: " WS-INPUT-STATUS
               CLOSE INPUT-FILE OUTPUT-FILE
               MOVE 3 TO RETURN-CODE
               GOBACK
           END-IF
           
           IF WS-INPUT-STATUS = "10"
               DISPLAY "Arquivo de entrada vazio"
               CLOSE INPUT-FILE OUTPUT-FILE
               MOVE 4 TO RETURN-CODE
               GOBACK
           END-IF
           
           *> Processa transação
           PERFORM PROCESS-TRANSACTION
           
           *> Escreve resultado
           WRITE OUTPUT-RECORD FROM WS-OUTPUT-LINE
           IF WS-OUTPUT-STATUS NOT = "00"
               DISPLAY "ERRO ao escrever arquivo de saída: " WS-OUTPUT-STATUS
           END-IF
           
           *> Fecha arquivos
           CLOSE INPUT-FILE OUTPUT-FILE
           
           DISPLAY "=== TRANSACTION PROCESSOR CONCLUÍDO ==="
           MOVE 0 TO RETURN-CODE
           GOBACK.
       
       PROCESS-TRANSACTION.
           *> Extrai dados do registro
           MOVE WS-INPUT-LINE TO WS-INPUT-PARSED
           
           *> Remove espaços em branco
           INSPECT WS-ACCOUNT-NUMBER REPLACING LEADING SPACE BY ZERO
           INSPECT WS-TRANSACTION-TYPE REPLACING TRAILING SPACE BY SPACE
           INSPECT WS-AMOUNT-STR REPLACING LEADING SPACE BY ZERO
           
           *> Converte valor para numérico
           MOVE WS-AMOUNT-STR TO WS-AMOUNT
           
           *> Valida tipo de transação
           IF WS-TRANSACTION-TYPE = "CREDIT"
               COMPUTE WS-NEW-BALANCE = WS-CURRENT-BALANCE + WS-AMOUNT
               MOVE "SUCCESS" TO WS-OUT-STATUS
               MOVE "Crédito processado com sucesso" TO WS-OUT-MESSAGE
           ELSE
               IF WS-TRANSACTION-TYPE = "DEBIT"
                   IF WS-AMOUNT > WS-CURRENT-BALANCE
                       MOVE WS-CURRENT-BALANCE TO WS-NEW-BALANCE
                       MOVE "FAILED" TO WS-OUT-STATUS
                       MOVE "Saldo insuficiente" TO WS-OUT-MESSAGE
                   ELSE
                       COMPUTE WS-NEW-BALANCE = WS-CURRENT-BALANCE - WS-AMOUNT
                       MOVE "SUCCESS" TO WS-OUT-STATUS
                       MOVE "Débito processado com sucesso" TO WS-OUT-MESSAGE
                   END-IF
               ELSE
                   MOVE WS-CURRENT-BALANCE TO WS-NEW-BALANCE
                   MOVE "FAILED" TO WS-OUT-STATUS
                   MOVE "Tipo de transação inválido" TO WS-OUT-MESSAGE
               END-IF
           END-IF
           
           *> Prepara linha de saída
           MOVE WS-ACCOUNT-NUMBER TO WS-OUT-ACCOUNT
           MOVE WS-AMOUNT TO WS-OUT-AMOUNT
           MOVE WS-NEW-BALANCE TO WS-OUT-BALANCE.
       
       END PROGRAM TRANSACTION_PROCESSOR.
