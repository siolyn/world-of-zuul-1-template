package cn.edu.whut.sept.zuul;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class GameTest {
    @Test
    void helpListsRegisteredCommands() {
        String output = play("help\nquit\n");

        assertTrue(output.contains("Your command words are:"));
        assertTrue(output.contains("go  quit  help  look  back  take  drop  items  eat"));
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

    @Test
    void backRetracesSuccessfulMovesWithoutRecordingFailedCommands() {
        String output = play("back\ngo south\ngo east\ngo east\nback now\nback\nback\nback\nquit\n");
        List<String> rooms = output.lines()
                .filter(line -> line.contains("You are "))
                .map(line -> line.replace("> ", ""))
                .toList();

        assertEquals(List.of(
                "You are outside the main entrance of the university.",
                "You are in a computing lab.",
                "You are in the computing admin office.",
                "You are in a computing lab.",
                "You are outside the main entrance of the university."
        ), rooms);
        assertEquals(2, output.lines().filter(line -> line.contains("There are no rooms to go back to.")).count());
        assertTrue(output.contains("There is no door!"));
        assertTrue(output.contains("Use 'back' without an argument."));
    }

    @Test
    void inventoryCommandsReportWeightAndTransferItems() {
        String output = play("""
                take map
                go south
                take toolbox
                take cable
                items
                go north
                go east
                take book
                drop toolbox
                take book
                items
                drop all
                items
                quit
                """);

        assertTrue(output.contains("Carried items (total weight: 10/10):"));
        assertTrue(output.contains("You cannot carry book: weight limit exceeded."));
        assertTrue(output.contains("You dropped toolbox."));
        assertTrue(output.contains("You took book."));
        assertTrue(output.contains("Carried items (total weight: 7/10):"));
        assertTrue(output.contains("Dropped 3 of 3 carried item(s)."));
        assertTrue(output.contains("Room items (total weight: 14):"));
        assertTrue(output.contains("Carried items (total weight: 0/10):"));
    }

    @Test
    void inventoryCommandsHandleMissingArgumentsAndItems() {
        String output = play("take\ntake book\ndrop\ndrop map\ndrop all\nitems now\nquit\n");

        assertTrue(output.contains("Take what?"));
        assertTrue(output.contains("There is no book here."));
        assertTrue(output.contains("Drop what?"));
        assertTrue(output.contains("You are not carrying map."));
        assertTrue(output.contains("You are not carrying anything."));
        assertTrue(output.contains("Use 'items' without an argument."));
    }

    @Test
    void magicCookieCanOnlyBeEatenOnceAfterPickingItUp() {
        String output = play("""
                eat
                go west
                look
                eat cookie
                take cookie
                items
                eat cookie
                items
                eat cookie
                quit
                """);

        assertTrue(output.contains("Use 'eat cookie' to eat a magic cookie."));
        assertTrue(output.contains("cookie (1): A magic cookie that increases carrying capacity"));
        assertTrue(output.contains("Carried items (total weight: 1/10):"));
        assertTrue(output.contains("You ate the magic cookie. Carrying capacity: 15."));
        assertTrue(output.contains("Carried items (total weight: 0/15):"));
        assertEquals(2, output.lines().filter(line -> line.contains("You are not carrying a cookie.")).count());
    }

    private String play(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner reader = new Scanner(input);
             PrintStream output = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            new Game(reader, output, new Random(0)).play();
        }
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
