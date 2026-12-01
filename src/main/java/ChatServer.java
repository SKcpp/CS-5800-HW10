import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ChatServer implements Mediator 
{
    private final Set<User> users = new HashSet<>();
    private final Map<User, Set<User>> blocked = new HashMap<>();

    @Override
    public void registerUser(User user) 
    {
        users.add(user);
        user.setMediator(this);
    }

    @Override
    public void unregisterUser(User user) 
    {
        users.remove(user);
        blocked.remove(user);
    }

    public boolean isRegistered(User user) 
    {
        return users.contains(user);
    }

    @Override
    public void blockUser(User blocker, User blockedUser) 
    {
        blocked.computeIfAbsent(blocker, k -> new HashSet<>()).add(blockedUser);
    }

    @Override
    public void unblockUser(User blocker, User blockedUser) 
    {
        Set<User> set = blocked.get(blocker);
        if (set != null)
        {
            set.remove(blockedUser);
        }
    }

    public boolean isBlocked(User blocker, User sender) 
    {
        Set<User> set = blocked.get(blocker);
        return set != null && set.contains(sender);
    }

    @Override
    public void sendMessage(User sender, List<User> recipients, String content) 
    {
        if (!users.contains(sender)) 
        {
            throw new IllegalStateException(sender.getName() + " is not registered");
        }
        Message message = new Message(sender, recipients, content);
        sender.getChatHistory().addSentMessage(message);
        for (User recipient : recipients) 
        {
            if (!users.contains(recipient))
            {
                continue;
            }
            if (isBlocked(recipient, sender))
            {
                continue;
            }
            recipient.receive(message);
        }
    }

    @Override
    public void undoLastMessage(User sender) 
    {
        MessageMemento memento = sender.getChatHistory().popLastSentMemento();
        if (memento == null)
        {
            return;
        }
        sender.getChatHistory().removeMessage(memento);
        for (User user : new ArrayList<>(users)) 
        {
            if (!user.equals(sender))
            {
                user.getChatHistory().removeMessage(memento);
            }
        }
    }
}