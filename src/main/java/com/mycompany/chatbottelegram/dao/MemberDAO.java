package com.mycompany.chatbottelegram.dao;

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

public class MemberDAO {
    
    private static final Logger logger = LoggerFactory.getLogger(MemberDAO.class);
    
    public Member save(Member member) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(member);
            transaction.commit();
            logger.info("Member saved successfully: {}", member.getFullName());
            return member;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error saving member: {}", member.getFullName(), e);
            throw e;
        }
    }
    
    public Member update(Member member) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(member);
            transaction.commit();
            logger.info("Member updated successfully: {}", member.getFullName());
            return member;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating member: {}", member.getFullName(), e);
            throw e;
        }
    }
    
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Member member = session.get(Member.class, id);
            if (member != null) {
                new MessageDAO().deleteByMemberId(member.getId());
                session.remove(member);
                logger.info("Member deleted successfully: {}", member.getFullName());
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error deleting member with id: {}", id, e);
            throw e;
        }
    }
    
    public Optional<Member> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Member member = session.get(Member.class, id);
            return Optional.ofNullable(member);
        } catch (Exception e) {
            logger.error("Error finding member by id: {}", id, e);
            throw e;
        }
    }
    
    public Optional<Member> findByTelegramId(Long telegramId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Member> query = session.createQuery(
                "FROM Member WHERE telegramId = :telegramId", Member.class);
            query.setParameter("telegramId", telegramId);
            Member member = query.uniqueResult();
            return Optional.ofNullable(member);
        } catch (Exception e) {
            logger.error("Error finding member by telegram id: {}", telegramId, e);
            throw e;
        }
    }
    
    public Optional<Member> findByUsername(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Member> query = session.createQuery(
                "FROM Member WHERE username = :username", Member.class);
            query.setParameter("username", username);
            Member member = query.uniqueResult();
            return Optional.ofNullable(member);
        } catch (Exception e) {
            logger.error("Error finding member by username: {}", username, e);
            throw e;
        }
    }
    
    public List<Member> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Member> query = session.createQuery("FROM Member ORDER BY createdAt DESC", Member.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding all members", e);
            throw e;
        }
    }
    
    public List<Member> findVerifiedMembers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Member> query = session.createQuery(
                "FROM Member WHERE isVerified = true AND isActive = true ORDER BY createdAt DESC", Member.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding verified members", e);
            throw e;
        }
    }
    
    public List<Member> findUnverifiedMembers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Member> query = session.createQuery(
                "FROM Member WHERE isVerified = false AND isActive = true ORDER BY createdAt DESC", Member.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding unverified members", e);
            throw e;
        }
    }
    
    public List<Member> findActiveMembers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Member> query = session.createQuery(
                "FROM Member WHERE isActive = true ORDER BY createdAt DESC", Member.class);
            return query.list();
        } catch (Exception e) {
            logger.error("Error finding active members", e);
            throw e;
        }
    }
    
    public void updateLastActivity(Long telegramId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Query<Member> query = session.createQuery(
                "FROM Member WHERE telegramId = :telegramId", Member.class);
            query.setParameter("telegramId", telegramId);
            Member member = query.uniqueResult();
            if (member != null) {
                member.setLastActivity(LocalDateTime.now());
                session.merge(member);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Error updating last activity for telegram id: {}", telegramId, e);
            throw e;
        }
    }
    
    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM Member", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting members", e);
            throw e;
        }
    }
    
    public long countVerified() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                "SELECT COUNT(*) FROM Member WHERE isVerified = true AND isActive = true", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            logger.error("Error counting verified members", e);
            throw e;
        }
    }
} 