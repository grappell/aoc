JAVAC = javac
JAVA = java
SRC_DIR ?= src
BIN_DIR ?= bin
DAY ?= 1
CLASS = day$(DAY)/Day$(DAY)

SOURCE = $(SRC_DIR)/$(CLASS).java
MAIN_CLASS = src.$(subst /,.,$(CLASS))

all: compile run clean

$(BIN_DIR):
	@mkdir $(BIN_DIR)

compile: $(SOURCE) | $(BIN_DIR)
	@$(JAVAC) -d $(BIN_DIR) -sourcepath . $<

run: compile
	@$(JAVA) -cp $(BIN_DIR) $(MAIN_CLASS)

clean:
	@rm -rf $(BIN_DIR)

.PHONY: all compile run clean
