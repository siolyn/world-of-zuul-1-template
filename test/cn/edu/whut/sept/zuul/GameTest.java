package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class GameTest {
    @Test
    void helpListsRegisteredCommands() {
        String output = play("help\nquit\n");

        assertTrue(output.contains("Your command words are:"));
        assertTrue(output.contains("go  quit  help  look"));
    }

    @Test
    void handlesKnownCommandsAndKeepsRunningAfterInvalidInput() {
        String output = play("\nbackflip\ngo\ngo up\ngo east\nquit now\ngo west\nquit\ngo south\n");

        assertTrue(output.contains("I don't know what you mean..."));
        assertTrue(output.contains("Go where?"));
        assertTrue(output.contains("There is no door!"));
        assertTrue(output.contains("You are in a lecture theater."));
        assertTrue(output.contains("Quit what?"));
        assertTrue(output.indexOf("outside the main entrance") < output.lastIndexOf("outside the main entrance"));
        assertTrue(output.contains("Good bye."));
        assertFalse(output.contains("You are in a computing lab."));
    }

    @Test
    void endsNormallyAtEndOfInput() {
        String output = play("go south");

        assertTrue(output.contains("You are in a computing lab."));
        assertTrue(output.contains("Good bye."));
    }

    @Test
    void lookDisplaysDescriptionExitsAndRoomItems() {
        String output = play("go south\nlook\ngo east\nlook\nquit\n");

        assertTrue(output.contains("You are in a computing lab.\nExits: north east"));
        assertTrue(output.contains("toolbox (7): A heavy box of tools"));
        assertTrue(output.contains("cable (2): A spare network cable"));
        assertTrue(output.contains("You are in the computing admin office.\nExits: west\nRoom items:\n  (none)"));
    }

    private String play(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner reader = new Scanner(input);
             PrintStream output = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            new Game(reader, output).play();
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
