import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class ChatHistory implements IterableByUser 
{
    private final List<Message> messages = new ArrayList<>();
    private final List<MessageMemento> sentMementos = new ArrayList<>();

    public void addMessage(Message message) 
    {
        messages.add(message);
    }

    public void addSentMessage(Message message) 
    {
        messages.add(message);
        sentMementos.add(message.saveToMemento());
    }

    public Message getLastMessage() 
    {
        return messages.isEmpty() ? null : messages.get(messages.size() - 1);
    }

    public MessageMemento getLastSentMemento() 
    {
        return sentMementos.isEmpty() ? null : sentMementos.get(sentMementos.size() - 1);
    }

    public MessageMemento popLastSentMemento() 
    {
        return sentMementos.isEmpty() ? null : sentMementos.remove(sentMementos.size() - 1);
    }

    public boolean removeMessage(MessageMemento memento) 
    {
        for (int i = messages.size() - 1; i >= 0; i--) 
        {
            if (messages.get(i).matches(memento)) 
            {
                messages.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<Message> getMessages() 
    {
        return Collections.unmodifiableList(messages);
    }

    public int size() 
    { 
        return messages.size(); 
    }

    @Override
    public Iterator<Message> iterator(User userToSearchWith) 
    {
        return new searchMessagesByUser(messages, userToSearchWith);
    }
}