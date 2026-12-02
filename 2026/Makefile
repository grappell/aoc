JAVAC = javac
JAVA = java
SRC_DIR ?= src
BIN_DIR ?= bin

ifeq ($(origin DAY),undefined)
DAY := $(shell month=$$(date +%-m); day=$$(date +%-d); if [ "$$month" -eq 12 ] && [ "$$day" -le 25 ]; then echo "$$day"; fi)
endif

VALID_DAYS := 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25
CLASS = day$(DAY)/Day$(DAY)

SOURCE = $(SRC_DIR)/$(CLASS).java
MAIN_CLASS = src.$(subst /,.,$(CLASS))

all: compile run clean

check-day:
ifeq ($(filter $(DAY),$(VALID_DAYS)),)
	@echo "Specify a day from 1 to 25, for example: make run DAY=2." >&2
	@exit 1
else
	@:
endif

$(BIN_DIR):
	@mkdir $(BIN_DIR)

ifeq ($(filter $(DAY),$(VALID_DAYS)),)
compile: check-day
else
compile: check-day $(SOURCE) | $(BIN_DIR)
endif
	@$(JAVAC) -d $(BIN_DIR) -sourcepath . $(SOURCE)

run: compile
	@$(JAVA) -cp $(BIN_DIR) $(MAIN_CLASS)

clean:
	@rm -rf $(BIN_DIR)

.PHONY: all check-day compile run clean
