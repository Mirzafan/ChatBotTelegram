package com.mycompany.chatbottelegram.dao;

import com.mycompany.chatbottelegram.entity.Keyword;
import com.mycompany.chatbottelegram.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class KeywordDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(KeywordDAO.class);
    
    public Keyword save(Keyword keyword) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(keyword);
            transaction.commit();
            logger.info("Keyword saved successfully: {}", keyword.getKeyword());
            return keyword;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error saving keyword: {}", keyword.getKeyword(), e);
            throw e;
        }
    }
    
    public Keyword update(Keyword keyword) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(keyword);
            transaction.commit();
            logger.info("Keyword updated successfully: {}", keyword.getKeyword());
            return keyword;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating keyword: {}", keyword.getKeyword(), e);
            throw e;
        }
    }
    
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Keyword keyword = session.get(Keyword.class, id);
            if (keyword != null) {
                session.remove(keyword);
                logger.info("Keyword deleted successfully: {}", keyword.getKeyword());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting keyword with id: {}", id, e);
            throw e;
        }
    }
    
    public Optional<Keyword> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Keyword keyword = session.get(Keyword.class, id);
            return Optional.ofNullable(keyword);
        } catch (Exception e) {
            logger.error("Error finding keyword by id: {}", id, e);
            throw e;
        }
    }
    
    public List<Keyword> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Keyword> query = session.createQuery("FROM Keyword ORDER BY priority DESC, createdAt DESC", Keyword.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding all keywords", e);
            throw e;
        }
    }
    
    public List<Keyword> findActiveKeywords() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Keyword> query = session.createQuery(
                "FROM Keyword WHERE isActive = true ORDER BY priority DESC, createdAt DESC", Keyword.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding active keywords", e);
            throw e;
        }
    }
    
    public List<Keyword> findByKeyword(String keywordText) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Keyword> query = session.createQuery(
                "FROM Keyword WHERE keyword = :keyword", Keyword.class);
            query.setParameter("keyword", keywordText);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding keywords by keyword: {}", keywordText, e);
            throw e;
        }
    }
    
    public List<Keyword> findByPriority(int priority) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Keyword> query = session.createQuery(
                "FROM Keyword WHERE priority = :priority ORDER BY createdAt DESC", Keyword.class);
            query.setParameter("priority", priority);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding keywords by priority: {}", priority, e);
            throw e;
        }
    }
    
    public List<Keyword> findRegexKeywords() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Keyword> query = session.createQuery(
                "FROM Keyword WHERE isRegex = true AND isActive = true ORDER BY priority DESC", Keyword.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding regex keywords", e);
            throw e;
        }
    }
    
    public List<Keyword> findCaseSensitiveKeywords() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Keyword> query = session.createQuery(
                "FROM Keyword WHERE caseSensitive = true AND isActive = true ORDER BY priority DESC", Keyword.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding case sensitive keywords", e);
            throw e;
        }
    }
    
    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM Keyword", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting keywords", e);
            throw e;
        }
    }
    
    public long countActive() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                "SELECT COUNT(*) FROM Keyword WHERE isActive = true", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting active keywords", e);
            throw e;
        }
    }
    
    public List<Keyword> findMostUsedKeywords(int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Keyword> query = session.createQuery(
                "FROM Keyword WHERE isActive = true ORDER BY usageCount DESC", Keyword.class);
            query.setMaxResults(limit);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding most used keywords", e);
            throw e;
        }
    }
} 