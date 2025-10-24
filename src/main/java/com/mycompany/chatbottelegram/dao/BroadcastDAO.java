package com.mycompany.chatbottelegram.dao;

import com.mycompany.chatbottelegram.entity.Broadcast;
import com.mycompany.chatbottelegram.entity.User;
import com.mycompany.chatbottelegram.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class BroadcastDAO {
    private static final Logger logger = LoggerFactory.getLogger(BroadcastDAO.class);

    public Broadcast save(Broadcast broadcast) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(broadcast);
            transaction.commit();
            logger.info("Broadcast saved successfully: {}", broadcast.getTitle());
            return broadcast;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error saving broadcast: {}", broadcast.getTitle(), e);
            throw e;
        }
    }

    public Broadcast update(Broadcast broadcast) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(broadcast);
            transaction.commit();
            logger.info("Broadcast updated successfully: {}", broadcast.getTitle());
            return broadcast;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating broadcast: {}", broadcast.getTitle(), e);
            throw e;
        }
    }

    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Broadcast broadcast = session.get(Broadcast.class, id);
            if (broadcast != null) {
                session.remove(broadcast);
                logger.info("Broadcast deleted successfully: {}", broadcast.getTitle());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting broadcast with id: {}", id, e);
            throw e;
        }
    }

    public Optional<Broadcast> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Broadcast broadcast = session.get(Broadcast.class, id);
            return Optional.ofNullable(broadcast);
        } catch (Exception e) {
            logger.error("Error finding broadcast by id: {}", id, e);
            throw e;
        }
    }

    public List<Broadcast> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast b LEFT JOIN FETCH b.createdBy ORDER BY b.createdAt DESC", Broadcast.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding all broadcasts", e);
            throw e;
        }
    }

    public List<Broadcast> findByStatus(Broadcast.BroadcastStatus status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast WHERE status = :status ORDER BY createdAt DESC", Broadcast.class);
            query.setParameter("status", status);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding broadcasts by status: {}", status, e);
            throw e;
        }
    }

    public List<Broadcast> findByCreatedBy(User createdBy) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast WHERE createdBy = :createdBy ORDER BY createdAt DESC", Broadcast.class);
            query.setParameter("createdBy", createdBy);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding broadcasts by created by: {}", createdBy.getFullName(), e);
            throw e;
        }
    }

    public List<Broadcast> findScheduledBroadcasts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast WHERE status = 'SCHEDULED' AND scheduledAt IS NOT NULL ORDER BY scheduledAt ASC", Broadcast.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding scheduled broadcasts", e);
            throw e;
        }
    }

    public List<Broadcast> findPendingBroadcasts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast WHERE status IN ('DRAFT', 'SCHEDULED') ORDER BY createdAt DESC", Broadcast.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding pending broadcasts", e);
            throw e;
        }
    }

    public List<Broadcast> findCompletedBroadcasts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast WHERE status = 'COMPLETED' ORDER BY sentAt DESC", Broadcast.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding completed broadcasts", e);
            throw e;
        }
    }

    public List<Broadcast> findFailedBroadcasts() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast WHERE status = 'FAILED' ORDER BY createdAt DESC", Broadcast.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding failed broadcasts", e);
            throw e;
        }
    }

    public List<Broadcast> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast WHERE createdAt BETWEEN :startDate AND :endDate ORDER BY createdAt DESC", Broadcast.class);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding broadcasts by date range: {} to {}", startDate, endDate, e);
            throw e;
        }
    }

    public List<Broadcast> findBroadcastsToSend() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Broadcast> query = session.createQuery(
                "FROM Broadcast WHERE status = 'SCHEDULED' AND scheduledAt <= :now ORDER BY scheduledAt ASC", Broadcast.class);
            query.setParameter("now", LocalDateTime.now());
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding broadcasts to send", e);
            throw e;
        }
    }

    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM Broadcast", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting broadcasts", e);
            throw e;
        }
    }

    public long countByStatus(Broadcast.BroadcastStatus status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                "SELECT COUNT(*) FROM Broadcast WHERE status = :status", Long.class);
            query.setParameter("status", status);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting broadcasts by status: {}", status, e);
            throw e;
        }
    }

    public long countPending() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                "SELECT COUNT(*) FROM Broadcast WHERE status IN ('DRAFT', 'SCHEDULED')", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting pending broadcasts", e);
            throw e;
        }
    }

    public void updateBroadcastStatus(Long broadcastId, Broadcast.BroadcastStatus status) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Broadcast broadcast = session.get(Broadcast.class, broadcastId);
            if (broadcast != null) {
                broadcast.setStatus(status);
                if (status == Broadcast.BroadcastStatus.COMPLETED || status == Broadcast.BroadcastStatus.SENDING) {
                    broadcast.setSentAt(LocalDateTime.now());
                }
                session.merge(broadcast);
                logger.info("Broadcast status updated: ID={}, Status={}", broadcastId, status);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating broadcast status: ID={}, Status={}", broadcastId, status, e);
            throw e;
        }
    }

    public void incrementSentCount(Long broadcastId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Broadcast broadcast = session.get(Broadcast.class, broadcastId);
            if (broadcast != null) {
                broadcast.incrementSentCount();
                session.merge(broadcast);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error incrementing sent count: ID={}", broadcastId, e);
            throw e;
        }
    }

    public void incrementFailedCount(Long broadcastId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Broadcast broadcast = session.get(Broadcast.class, broadcastId);
            if (broadcast != null) {
                broadcast.incrementFailedCount();
                session.merge(broadcast);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error incrementing failed count: ID={}", broadcastId, e);
            throw e;
        }
    }
} 