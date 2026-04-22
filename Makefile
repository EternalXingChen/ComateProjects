# Makefile for file_organizer

CC = gcc
TARGET = file_organizer
SRC = file_organizer.c

all: $(TARGET)

$(TARGET): $(SRC)
	$(CC) -o $(TARGET) $(SRC) -lpthread -lm

clean:
	rm -f $(TARGET)

run: $(TARGET)
	./$(TARGET)

.PHONY: all clean run