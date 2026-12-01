import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

public class IteratorTest 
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

    private static List<String> contents(Iterator<Message> it) 
    {
        List<String> out = new ArrayList<>();
        while (it.hasNext())
        {
            out.add(it.next().getContent());
        }
        return out;
    }

    @Test
    public void chatHistoryAndUserImplementIterableByUser() 
    {
        assertTrue(new ChatHistory() instanceof IterableByUser);
        assertTrue(alice instanceof IterableByUser);
    }

    @Test
    public void iteratorOnEmptyHistoryHasNoNext() 
    {
        Iterator<Message> it = alice.iterator(bob);
        assertFalse(it.hasNext());
    }

    @Test
    public void nextOnExhaustedIteratorThrows() 
    {
        Iterator<Message> it = alice.iterator(bob);
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    public void iteratesMessagesSentToSpecificUser() 
    {
        alice.send("to bob", bob);
        alice.send("to carol", carol);
        assertEquals(List.of("to bob"), contents(alice.iterator(bob)));
    }

    @Test
    public void iteratesMessagesReceivedFromSpecificUser() 
    {
        bob.send("from bob", alice);
        carol.send("from carol", alice);
        assertEquals(List.of("from bob"), contents(alice.iterator(bob)));
        assertEquals(List.of("from carol"), contents(alice.iterator(carol)));
    }

    @Test
    public void iteratesSentAndReceivedInOrder() 
    {
        alice.send("1 to bob", bob);
        bob.send("2 from bob", alice);
        carol.send("3 from carol", alice);
        alice.send("4 to bob", bob);
        assertEquals(List.of("1 to bob", "2 from bob", "4 to bob"), contents(alice.iterator(bob)));
    }

    @Test
    public void groupMessageIncludesEachRecipient() 
    {
        alice.send("group", bob, carol);
        assertEquals(List.of("group"), contents(alice.iterator(bob)));
        assertEquals(List.of("group"), contents(alice.iterator(carol)));
    }

    @Test
    public void userWithNoMessagesYieldsNothing() 
    {
        alice.send("to bob", bob);
        assertFalse(alice.iterator(carol).hasNext());
    }

    @Test
    public void hasNextIsIdempotent() 
    {
        alice.send("x", bob);
        Iterator<Message> it = alice.iterator(bob);
        assertTrue(it.hasNext());
        assertTrue(it.hasNext());
        assertEquals("x", it.next().getContent());
        assertFalse(it.hasNext());
    }

    @Test
    public void nextWithoutHasNextStillWorks() 
    {
        alice.send("x", bob);
        alice.send("y", carol);
        alice.send("z", bob);
        Iterator<Message> it = alice.iterator(bob);
        assertEquals("x", it.next().getContent());
        assertEquals("z", it.next().getContent());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    public void userIteratorDelegatesToChatHistoryIterator() 
    {
        alice.send("a", bob);
        bob.send("b", alice);
        assertEquals(contents(alice.getChatHistory().iterator(bob)), contents(alice.iterator(bob)));
    }

    @Test
    public void searchMessagesByUserWorksDirectlyOnList() 
    {
        List<Message> msgs = new ArrayList<>();
        msgs.add(new Message(alice, List.of(bob), "a"));
        msgs.add(new Message(carol, List.of(alice), "b"));
        msgs.add(new Message(bob, List.of(alice), "c"));
        Iterator<Message> it = new searchMessagesByUser(msgs, bob);
        assertEquals(List.of("a", "c"), contents(it));
    }

    @Test
    public void blockedMessagesNotSeenByBlockerButSeenBySender() 
    {
        carol.block(bob);
        bob.send("blocked", carol);
        assertFalse(carol.iterator(bob).hasNext());
        assertEquals(List.of("blocked"), contents(bob.iterator(carol)));
    }

    @Test
    public void undoneMessagesAreNotIterated() 
    {
        alice.send("keep", bob);
        alice.send("undo me", bob);
        alice.undoLastMessage();
        assertEquals(List.of("keep"), contents(alice.iterator(bob)));
        assertEquals(List.of("keep"), contents(bob.iterator(alice)));
    }

    @Test
    public void separateIteratorsAreIndependent() 
    {
        alice.send("a", bob);
        alice.send("b", bob);
        Iterator<Message> it1 = alice.iterator(bob);
        Iterator<Message> it2 = alice.iterator(bob);
        assertEquals("a", it1.next().getContent());
        assertEquals("a", it2.next().getContent());
        assertEquals("b", it1.next().getContent());
        assertEquals("b", it2.next().getContent());
    }
}