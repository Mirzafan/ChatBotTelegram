package com.mycompany.chatbottelegram.dao;

import com.mycompany.chatbottelegram.entity.Message;
import com.mycompany.chatbottelegram.entity.Member;
import com.mycompany.chatbottelegram.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class MessageDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageDAO.class);
    
    public Message save(Message message) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(message);
            transaction.commit();
            logger.info("Message saved successfully: ID={}, Type={}, Direction={}", 
                       message.getId(), message.getMessageType(), message.getDirection());
            return message;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error saving message", e);
            throw e;
        }
    }
    
    public Message update(Message message) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(message);
            transaction.commit();
            logger.info("Message updated successfully: ID={}", message.getId());
            return message;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating message: ID={}", message.getId(), e);
            throw e;
        }
    }
    
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Message message = session.get(Message.class, id);
            if (message != null) {
                session.remove(message);
                logger.info("Message deleted successfully: ID={}", message.getId());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting message with id: {}", id, e);
            throw e;
        }
    }
    
    public Optional<Message> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Message message = session.get(Message.class, id);
            return Optional.ofNullable(message);
        } catch (Exception e) {
            logger.error("Error finding message by id: {}", id, e);
            throw e;
        }
    }
    
    public Optional<Message> findByMessageId(Long messageId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message WHERE messageId = :messageId", Message.class);
            query.setParameter("messageId", messageId);
            Message message = query.uniqueResult();
            return Optional.ofNullable(message);
        } catch (Exception e) {
            logger.error("Error finding message by message id: {}", messageId, e);
            throw e;
        }
    }
    
    public List<Message> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message m LEFT JOIN FETCH m.member ORDER BY m.createdAt DESC", Message.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding all messages", e);
            throw e;
        }
    }
    
    public List<Message> findByDirection(Message.Direction direction) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message m LEFT JOIN FETCH m.member WHERE m.direction = :direction ORDER BY m.createdAt DESC", Message.class);
            query.setParameter("direction", direction);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding messages by direction: {}", direction, e);
            throw e;
        }
    }
    
    public List<Message> findByMessageType(Message.MessageType messageType) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message WHERE messageType = :messageType ORDER BY createdAt DESC", Message.class);
            query.setParameter("messageType", messageType);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding messages by type: {}", messageType, e);
            throw e;
        }
    }
    
    public List<Message> findByMember(Member member) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message WHERE member = :member ORDER BY createdAt DESC", Message.class);
            query.setParameter("member", member);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding messages by member: {}", member.getFullName(), e);
            throw e;
        }
    }
    
    public List<Message> findByChatId(Long chatId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message WHERE chatId = :chatId ORDER BY createdAt DESC", Message.class);
            query.setParameter("chatId", chatId);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding messages by chat id: {}", chatId, e);
            throw e;
        }
    }
    
    public List<Message> findUnprocessedMessages() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message WHERE isProcessed = false ORDER BY createdAt ASC", Message.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding unprocessed messages", e);
            throw e;
        }
    }
    
    public List<Message> findProcessedMessages() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message WHERE isProcessed = true ORDER BY processedAt DESC", Message.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding processed messages", e);
            throw e;
        }
    }
    
    public List<Message> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Message> query = session.createQuery(
                "FROM Message WHERE createdAt BETWEEN :startDate AND :endDate ORDER BY createdAt DESC", Message.class);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding messages by date range: {} to {}", startDate, endDate, e);
            throw e;
        }
    }
    
    public List<Message> findIncomingMessages() {
        return findByDirection(Message.Direction.INCOMING);
    }
    
    public List<Message> findOutgoingMessages() {
        return findByDirection(Message.Direction.OUTGOING);
    }
    
    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM Message", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting messages", e);
            throw e;
        }
    }
    
    public long countByDirection(Message.Direction direction) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                "SELECT COUNT(*) FROM Message WHERE direction = :direction", Long.class);
            query.setParameter("direction", direction);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting messages by direction: {}", direction, e);
            throw e;
        }
    }
    
    public long countUnprocessed() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                "SELECT COUNT(*) FROM Message WHERE isProcessed = false", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting unprocessed messages", e);
            throw e;
        }
    }
    
    public void markAsProcessed(Long messageId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Message message = session.get(Message.class, messageId);
            if (message != null) {
                message.setProcessed(true);
                session.merge(message);
                logger.info("Message marked as processed: ID={}", messageId);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error marking message as processed: ID={}", messageId, e);
            throw e;
        }
    }
    
    public void deleteByMemberId(Long memberId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Query<?> query = session.createNativeQuery("DELETE FROM messages WHERE member_id = :memberId");
            query.setParameter("memberId", memberId);
            query.executeUpdate();
            transaction.commit();
            logger.info("All messages for member id {} deleted successfully", memberId);
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting messages for member id: {}", memberId, e);
            throw e;
        }
    }
} 