import java.util.Iterator;

public class Main 
{
    public static void main(String[] args) 
    {
        ChatServer server = new ChatServer();
        User alice = new User("Alice");
        User bob = new User("Bob");
        User carol = new User("Carol");
        server.registerUser(alice);
        server.registerUser(bob);
        server.registerUser(carol);

        System.out.println("== Send to one and to several users ==");
        alice.send("Hi Bob!", bob);
        bob.send("Hey Alice, hi Carol!", alice, carol);
        alice.send("Hello everyone", bob, carol);
        print("Bob's history", bob);

        System.out.println("\n== Undo Alice's last message (Memento) ==");
        alice.undoLastMessage();
        print("Alice's history", alice);
        print("Bob's history", bob);
        print("Carol's history", carol);

        System.out.println("\n== Carol blocks Bob (Mediator) ==");
        carol.block(bob);
        bob.send("Carol, can you see this?", carol, alice);
        print("Carol's history", carol);
        print("Alice's history", alice);

        System.out.println("\n== Iterate Alice's history by user (Iterator) ==");
        Iterator<Message> it = alice.iterator(bob);
        System.out.println("Messages involving Bob:");
        while (it.hasNext()) System.out.println("  " + it.next());
        it = alice.iterator(carol);
        System.out.println("Messages involving Carol:");
        while (it.hasNext()) System.out.println("  " + it.next());
    }

    private static void print(String title, User user) 
    {
        System.out.println(title + ":");
        if (user.getMessages().isEmpty())
        { 
            System.out.println("  (empty)");
        }

        for (Message m : user.getMessages())
        { 
            System.out.println("  " + m);
        }
    }
}