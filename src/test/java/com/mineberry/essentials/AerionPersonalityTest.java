package com.mineberry.essentials;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Aerion is friendly, but a guide first: a run of small talk earns a gentle reminder, and a real question in
 * between always resets it. The reminder must never land on a useful answer.
 */
class AerionPersonalityTest {

    private final AerionBrain brain = AerionBrain.forServer("mineberry");

    /** Any of the shipped reminder lines, so the test does not depend on the random pick. */
    private static boolean reminded(String reply) {
        return reply.contains("chat buddy") || reply.contains("small talk") || reply.contains("MineBerry questions");
    }

    @Test
    void theGreetingSaysWhatTheGuideIsFor() {
        String greeting = brain.greeting();
        assertTrue(greeting.contains("small talk") || greeting.contains("server chat"), greeting);
    }

    @Test
    void aRunOfSmallTalkEarnsAReminder() {
        AerionBrain.Chat chat = brain.newChat(7);
        assertFalse(reminded(chat.say("hello")));
        assertFalse(reminded(chat.say("how are you")));
        String third = chat.say("nice to meet you");
        assertTrue(reminded(third), "no reminder after three chatty messages: " + third);
    }

    @Test
    void aRealQuestionResetsTheRun() {
        AerionBrain.Chat chat = brain.newChat(11);
        chat.say("hello");
        chat.say("how are you");
        String answer = chat.say("how much is legend rank on survival");
        assertTrue(answer.contains("Legend"), answer);
        assertFalse(reminded(answer), "a price answer must not carry the reminder: " + answer);

        chat.say("thanks");
        String second = chat.say("thanks");
        assertFalse(reminded(second), "the run was reset, so two 'thanks' is not three: " + second);
        String third = chat.say("thanks");
        assertTrue(reminded(third), "three 'thanks' in a row should earn the reminder: " + third);
    }
}
