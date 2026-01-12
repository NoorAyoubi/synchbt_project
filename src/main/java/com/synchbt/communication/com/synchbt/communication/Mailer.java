package com.synchbt.communication;

import com.synchbt.messages.Message;
import java.util.*;

public class Mailer {
    private final Map<Integer, List<Message>> mailboxes;
    
    public Mailer() {
        this.mailboxes = new HashMap<>();
    }
    
    public void initializeMailbox(int agentId) {
        mailboxes.put(agentId, new ArrayList<>());
    }
    
    public void send(int receiverId, Message message) {
        List<Message> mailbox = mailboxes.get(receiverId);
        if (mailbox != null) {
            synchronized (mailbox) {
                mailbox.add(message);
            }
        }
    }
    
    public Message readOne(int receiverId) {
        List<Message> mailbox = mailboxes.get(receiverId);
        if (mailbox == null || mailbox.isEmpty()) {
            return null;
        }
        
        synchronized (mailbox) {
            if (mailbox.isEmpty()) {
                return null;
            }
            return mailbox.remove(0);
        }
    }
    
    public boolean hasMessage(int receiverId) {
        List<Message> mailbox = mailboxes.get(receiverId);
        return mailbox != null && !mailbox.isEmpty();
    }
    
    public void clearAll() {
        for (List<Message> mailbox : mailboxes.values()) {
            mailbox.clear();
        }
    }
}