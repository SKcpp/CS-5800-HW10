import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class User implements IterableByUser 
{
    private final String name;
    private final ChatHistory chatHistory = new ChatHistory();
    private Mediator mediator;

    public User(String name) 
    {
        this.name = name;
    }

    public String getName() 
    { 
        return name; 
    }

    public ChatHistory getChatHistory() 
    { 
        return chatHistory; 
    }

    void setMediator(Mediator mediator) 
    {
         this.mediator = mediator; 
         }

    public void send(String content, User... recipients) 
    {
        send(content, Arrays.asList(recipients));
    }

    public void send(String content, List<User> recipients) 
    {
        requireMediator();
        mediator.sendMessage(this, recipients, content);
    }

    public void receive(Message message) 
    {
        chatHistory.addMessage(message);
    }

    public void undoLastMessage() 
    {
        requireMediator();
        mediator.undoLastMessage(this);
    }

    public void block(User other) 
    {
        requireMediator();
        mediator.blockUser(this, other);
    }

    public void unblock(User other) 
    {
        requireMediator();
        mediator.unblockUser(this, other);
    }

    @Override
    public Iterator<Message> iterator(User userToSearchWith) 
    {
        return chatHistory.iterator(userToSearchWith);
    }

    public List<Message> getMessages() 
    { 
        return chatHistory.getMessages(); 
    }

    private void requireMediator() 
    {
        if (mediator == null)
        {
            throw new IllegalStateException(name + " is not registered with a server");
        }
    }

    @Override
    public String toString() 
    { 
        return name; 
    }
}