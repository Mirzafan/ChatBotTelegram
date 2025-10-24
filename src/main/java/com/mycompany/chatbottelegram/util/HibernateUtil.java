package com.mycompany.chatbottelegram.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HibernateUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(HibernateUtil.class);
    private static SessionFactory sessionFactory;
    
    static {
        try {
            // Create the SessionFactory using programmatic configuration
            Configuration configuration = new Configuration();
            
            // Database connection settings
            configuration.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
            configuration.setProperty("hibernate.connection.url", "jdbc:h2:./chatbot_db;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");
            configuration.setProperty("hibernate.connection.username", "sa");
            configuration.setProperty("hibernate.connection.password", "");
            
            // Hibernate properties
            configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
            configuration.setProperty("hibernate.show_sql", "true");
            configuration.setProperty("hibernate.format_sql", "true");
            configuration.setProperty("hibernate.hbm2ddl.auto", "update");
            
            // Entity mappings
            configuration.addAnnotatedClass(com.mycompany.chatbottelegram.entity.User.class);
            configuration.addAnnotatedClass(com.mycompany.chatbottelegram.entity.Member.class);
            configuration.addAnnotatedClass(com.mycompany.chatbottelegram.entity.Keyword.class);
            configuration.addAnnotatedClass(com.mycompany.chatbottelegram.entity.Message.class);
            configuration.addAnnotatedClass(com.mycompany.chatbottelegram.entity.Broadcast.class);
            
            sessionFactory = configuration.buildSessionFactory();
            logger.info("Hibernate SessionFactory created successfully");
        } catch (Exception e) {
            logger.error("Error creating Hibernate SessionFactory", e);
            throw new ExceptionInInitializerError(e);
        }
    }
    
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
    
    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            logger.info("Hibernate SessionFactory closed");
        }
    }
} 