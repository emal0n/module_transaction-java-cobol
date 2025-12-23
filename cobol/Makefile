# Makefile para compilar programa COBOL
# Requer: GnuCOBOL (cobc)

COBC = cobc
COBCFLAGS = -x -free -std=default
PROGRAM = transaction_processor
SOURCE = transaction_processor.cob
BINDIR = ./bin
DATADIR = ./data

.PHONY: all clean compile run test

all: compile

compile:
	@echo "Compilando programa COBOL..."
	@mkdir -p $(BINDIR)
	@mkdir -p $(DATADIR)
	$(COBC) $(COBCFLAGS) -o $(BINDIR)/$(PROGRAM) $(SOURCE)
	@echo "Compilação concluída: $(BINDIR)/$(PROGRAM)"

clean:
	@echo "Limpando arquivos compilados..."
	@rm -f $(BINDIR)/$(PROGRAM)
	@rm -f $(DATADIR)/*.dat
	@echo "Limpeza concluída"

test: compile
	@echo "Executando teste..."
	@echo "12345678901234567890|CREDIT|0000000000100.50|Teste de crédito|20240101120000" > $(DATADIR)/test_input.dat
	@$(BINDIR)/$(PROGRAM) $(DATADIR)/test_input.dat $(DATADIR)/test_output.dat
	@echo "Resultado:"
	@cat $(DATADIR)/test_output.dat

install-deps:
	@echo "Instalando dependências..."
	@echo "No Ubuntu/Debian: sudo apt-get install gnucobol"
	@echo "No Fedora: sudo dnf install gnucobol"
	@echo "No macOS: brew install gnucobol"

