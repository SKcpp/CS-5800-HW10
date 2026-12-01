import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Message 
{
    private final User sender;
    private final List<User> recipients;
    private final Instant timestamp;
    private final String content;

    public Message(User sender, List<User> recipients, String content) 
    {
        this(sender, recipients, content, Instant.now());
    }

    public Message(User sender, List<User> recipients, String content, Instant timestamp) 
    {
        this.sender = sender;
        this.recipients = Collections.unmodifiableList(new ArrayList<>(recipients));
        this.content = content;
        this.timestamp = timestamp;
    }

    public User getSender() 
    { 
        return sender; 
    }
    
    public List<User> getRecipients() 
    { 
        return recipients; 
    }

    public Instant getTimestamp() 
    { 
        return timestamp; 
    }

    public String getContent() 
    { 
        return content; 
    }

    public MessageMemento saveToMemento() 
    {
        return new MessageMemento(content, timestamp);
    }

    public boolean matches(MessageMemento memento) 
    {
        return content.equals(memento.getContent()) && timestamp.equals(memento.getTimestamp());
    }

    public boolean involves(User user) 
    {
        return sender.equals(user) || recipients.contains(user);
    }

    @Override
    public String toString() {
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < recipients.size(); i++) 
        {
            if (i > 0)
            { 
                names.append(", ");
            }
            names.append(recipients.get(i).getName());
        }
        return "[" + timestamp + "] " + sender.getName() + " -> " + names + ": " + content;
    }
}