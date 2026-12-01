import java.time.Instant;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

public class MediatorMementoTest 
{
    private ChatServer server;
    private User alice, bob, carol;

    @Before
    public void setUp() 
    {
        server = new ChatServer();
        alice = new User("Alice");
        bob = new User("Bob");
        carol = new User("Carol");
        server.registerUser(alice);
        server.registerUser(bob);
        server.registerUser(carol);
    }

    // ---- Message ----
    @Test
    public void messageStoresSenderRecipientsTimestampContent() 
    {
        Instant t = Instant.parse("2026-01-01T00:00:00Z");
        Message m = new Message(alice, List.of(bob, carol), "hi", t);
        assertSame(alice, m.getSender());
        assertEquals(List.of(bob, carol), m.getRecipients());
        assertEquals("hi", m.getContent());
        assertEquals(t, m.getTimestamp());
    }

    @Test
    public void messageRecipientsListIsUnmodifiable() 
    {
        Message m = new Message(alice, List.of(bob), "hi");
        assertThrows(UnsupportedOperationException.class, () -> m.getRecipients().add(carol));
    }

    // ---- MessageMemento ----
    @Test
    public void mementoCapturesContentAndTimestamp() 
    {
        Instant t = Instant.parse("2026-01-01T00:00:00Z");
        Message m = new Message(alice, List.of(bob), "snap", t);
        MessageMemento memento = m.saveToMemento();
        assertEquals("snap", memento.getContent());
        assertEquals(t, memento.getTimestamp());
        assertTrue(m.matches(memento));
    }

    // ---- ChatServer: register / unregister ----
    @Test
    public void registerAndUnregisterUsers() 
    {
        User dave = new User("Dave");
        assertFalse(server.isRegistered(dave));
        server.registerUser(dave);
        assertTrue(server.isRegistered(dave));
        server.unregisterUser(dave);
        assertFalse(server.isRegistered(dave));
    }

    @Test
    public void unregisteredUserDoesNotReceiveMessages() 
    {
        server.unregisterUser(bob);
        alice.send("hello", bob);
        assertTrue(bob.getMessages().isEmpty());
    }

    @Test
    public void unregisteredUserCannotSend() 
    {
        server.unregisterUser(bob);
        assertThrows(IllegalStateException.class, () -> bob.send("hi", alice));
    }

    @Test
    public void userNotRegisteredAnywhereCannotSend() 
    {
        User loner = new User("Loner");
        assertThrows(IllegalStateException.class, () -> loner.send("hi", alice));
    }

    // ---- Sending via the mediator ----
    @Test
    public void sendToOneUser() 
    {
        alice.send("hi Bob", bob);
        assertEquals(1, bob.getMessages().size());
        assertEquals("hi Bob", bob.getMessages().get(0).getContent());
        assertSame(alice, bob.getMessages().get(0).getSender());
        assertTrue(carol.getMessages().isEmpty());
    }

    @Test
    public void sendToMultipleUsers() 
    {
        alice.send("hi all", bob, carol);
        assertEquals(1, bob.getMessages().size());
        assertEquals(1, carol.getMessages().size());
    }

    @Test
    public void senderKeepsCopyInOwnHistory() 
    {
        alice.send("hi", bob);
        assertEquals(1, alice.getMessages().size());
        assertEquals("hi", alice.getChatHistory().getLastMessage().getContent());
    }

    // ---- ChatHistory ----
    @Test
    public void chatHistoryAddAndGetLastMessage() 
    {
        ChatHistory h = new ChatHistory();
        assertNull(h.getLastMessage());
        Message m1 = new Message(alice, List.of(bob), "one");
        Message m2 = new Message(alice, List.of(bob), "two");
        h.addMessage(m1);
        h.addMessage(m2);
        assertSame(m2, h.getLastMessage());
        assertEquals(2, h.size());
    }

    @Test
    public void receivingMessagesAddsToHistory() 
    {
        alice.send("a", bob);
        carol.send("c", bob);
        assertEquals(2, bob.getMessages().size());
    }

    // ---- Memento: undo ----
    @Test
    public void undoRemovesLastMessageFromSenderAndRecipients() 
    {
        alice.send("first", bob, carol);
        alice.send("second", bob, carol);
        alice.undoLastMessage();
        for (User u : List.of(alice, bob, carol)) {
            assertEquals(1, u.getMessages().size());
            assertEquals("first", u.getMessages().get(0).getContent());
        }
    }

    @Test
    public void undoTwiceRemovesTwoMessagesInOrder() 
    {
        alice.send("1", bob);
        alice.send("2", bob);
        alice.send("3", bob);
        alice.undoLastMessage();
        alice.undoLastMessage();
        assertEquals(1, bob.getMessages().size());
        assertEquals("1", bob.getMessages().get(0).getContent());
    }

    @Test
    public void undoWithNothingSentDoesNothing() 
    {
        alice.undoLastMessage(); 
        assertTrue(alice.getMessages().isEmpty());
    }

    @Test
    public void undoOnlyAffectsOwnMessages() {

        alice.send("from alice", carol);
        bob.send("from bob", carol);
        alice.undoLastMessage();
        assertEquals(1, carol.getMessages().size());
        assertEquals("from bob", carol.getMessages().get(0).getContent());
    }

    @Test
    public void undoDoesNotRemoveReceivedMessageFromSender() 
    {
        bob.send("from bob", alice);
        alice.send("from alice", bob);
        alice.undoLastMessage();
        assertEquals(1, alice.getMessages().size());
        assertEquals("from bob", alice.getMessages().get(0).getContent());
    }

    @Test
    public void undoOnlyRemovesOneOfTwoIdenticalMessages() 
    {
        alice.send("same", bob);
        alice.send("same", bob);
        alice.undoLastMessage();
        assertEquals(1, bob.getMessages().size());
        assertEquals(1, alice.getMessages().size());
    }

    @Test
    public void historyExposesLastSentMemento() 
    {
        alice.send("remember me", bob);
        MessageMemento memento = alice.getChatHistory().getLastSentMemento();
        assertNotNull(memento);
        assertEquals("remember me", memento.getContent());
    }

    // ---- Mediator: blocking ----
    @Test
    public void blockedSenderMessagesAreNotDelivered() 
    {
        carol.block(bob);
        bob.send("hello Carol", carol);
        assertTrue(carol.getMessages().isEmpty());
        assertTrue(server.isBlocked(carol, bob));
    }

    @Test
    public void blockingIsOneDirectional() 
    {
        carol.block(bob);
        carol.send("hello Bob", bob);
        assertEquals(1, bob.getMessages().size());
    }

    @Test
    public void blockingOnlyAffectsBlockedUser() 
    {
        carol.block(bob);
        alice.send("hello Carol", carol);
        assertEquals(1, carol.getMessages().size());
    }

    @Test
    public void blockedMessageStillDeliveredToOtherRecipients() 
    {
        carol.block(bob);
        bob.send("group msg", carol, alice);
        assertTrue(carol.getMessages().isEmpty());
        assertEquals(1, alice.getMessages().size());
    }

    @Test
    public void blockedMessageStillInSendersHistory() 
    {
        carol.block(bob);
        bob.send("hello", carol);
        assertEquals(1, bob.getMessages().size());
    }

    @Test
    public void unblockRestoresDelivery() 
    {
        carol.block(bob);
        carol.unblock(bob);
        bob.send("hello", carol);
        assertEquals(1, carol.getMessages().size());
        assertFalse(server.isBlocked(carol, bob));
    }

    @Test
    public void messagesBeforeBlockAreKept() 
    {
        bob.send("before", carol);
        carol.block(bob);
        bob.send("after", carol);
        assertEquals(1, carol.getMessages().size());
        assertEquals("before", carol.getMessages().get(0).getContent());
    }
}