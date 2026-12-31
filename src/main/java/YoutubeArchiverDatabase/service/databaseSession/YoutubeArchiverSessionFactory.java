package YoutubeArchiverDatabase.service.databaseSession;

import YoutubeArchiverDatabase.database.model.*;
import YoutubeArchiverDatabase.model.configuration.YoutubeArchiverConfiguration;
import YoutubeArchiverDatabase.utility.ApplicationData;
import YoutubeArchiverDatabase.utility.ApplicationLog;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.Properties;

public class YoutubeArchiverSessionFactory
{
    private YoutubeArchiverConfiguration configuration;

    // Hibernate:  Session Factory
    //
    //             1) Thread Safe
    //             2) Keep alive for the application, close on shutdown
    //             3) Create session instances (not thread safe)
    //
    // We'll use a null-reference to indicate that it needs to be opened the
    // first time. Then, it may be used to create sessions.
    //
    private static SessionFactory sessionFactory;

    /// Creates a new session; and closes any current session that still exists.
    /// @throws HibernateException Any issue closing or opening the session
    public static Session CreateNewSession() throws HibernateException
    {
        if (!IsInitialized())
            throw new IllegalStateException("Database connection has not been initialized. Please check configuration and restart.");

        // It's probably never a null reference.. We'll just check to make sure
//        if (sessionFactory.getCurrentSession() != null &&
//            sessionFactory.getCurrentSession().isOpen())
//        {
//            ApplicationLog.Database().Trace("Session connection not properly closed! Closing session...").Publish();
//            sessionFactory.getCurrentSession().clear();
//            sessionFactory.getCurrentSession().close();
//        }

        return sessionFactory.openSession();
    }

    public static boolean Initialize(YoutubeArchiverConfiguration configuration)
    {
        // Authenticate and build connection pool
        //
        try
        {
            OpenDB(configuration);
        }
        catch (Exception e)
        {
            ApplicationLog.System()
                          .Error("Cannot initialize database connection. Please check the application configuration file.")
                          .Publish();
        }

        return sessionFactory != null;
    }

    public static boolean IsInitialized()
    {
        return sessionFactory != null;
    }

    private static void OpenDB(YoutubeArchiverConfiguration configuration) throws Exception
    {
        // Configuration:  Some parts are in hibernate.cfg.xml. The other parts that depend on
        //                 user settings are applied here.
        //
        var hibernateConfiguration = new org.hibernate.cfg.Configuration();

        try
        {
            // Format:  Host, Port, Database
            var jdbcUrlFormat = "jdbc:mariadb://%1s:%2d/%3s";

            hibernateConfiguration.setJdbcUrl(String.format(jdbcUrlFormat, configuration.databaseHost, configuration.databasePort, ApplicationData.DatabaseName));
            hibernateConfiguration.setCredentials(configuration.databaseUser, configuration.databasePassword);

            // See persistence.xml
            var properties = new Properties();

            //properties.setProperty("hibernate.connection.provider_class", "org.hibernate.c3p0.internal.C3P0ConnectionProvider");
            //properties.setProperty("hibernate.hbm2ddl.auto", "update");
            //properties.setProperty("hibernate.show_sql", "true");
            //properties.setProperty("hibernate.format_sql", "true");
            properties.setProperty("org.hibernate.engine.transaction.jta.platform.internal.JtaPlatformInitiator.level",
                                   "WARNING");

            hibernateConfiguration.addProperties(properties);

            // ORM Classes (31 classes + views)
            hibernateConfiguration.addAnnotatedClass(ChannelGroupMap.class);
            hibernateConfiguration.addAnnotatedClass(ChannelView.class);
            hibernateConfiguration.addAnnotatedClass(ChatGroupMap.class);
            hibernateConfiguration.addAnnotatedClass(CommentGroupMap.class);
            hibernateConfiguration.addAnnotatedClass(CommentView.class);
            hibernateConfiguration.addAnnotatedClass(EntityGroup.class);
            hibernateConfiguration.addAnnotatedClass(EntityGroupType.class);
            hibernateConfiguration.addAnnotatedClass(GroupView.class);
            hibernateConfiguration.addAnnotatedClass(Language.class);
            hibernateConfiguration.addAnnotatedClass(LiveChatView.class);
            hibernateConfiguration.addAnnotatedClass(SearchFilter.class);
            hibernateConfiguration.addAnnotatedClass(ServiceRunnerChannel.class);
            hibernateConfiguration.addAnnotatedClass(ServiceRunnerVideo.class);
            hibernateConfiguration.addAnnotatedClass(UserGroupMap.class);
            hibernateConfiguration.addAnnotatedClass(UserView.class);
            hibernateConfiguration.addAnnotatedClass(VideoGroupMap.class);
            hibernateConfiguration.addAnnotatedClass(VideoView.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeArchiverDiskSpace.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeChannel.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeChannelOffline.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeChat.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeChatOffline.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeComment.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeCommentHistorical.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeCommentOffline.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeUser.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeUserChannelMap.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeUserOffline.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeVideo.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeVideoExtension.class);
            hibernateConfiguration.addAnnotatedClass(YoutubeVideoOffline.class);

            sessionFactory = hibernateConfiguration.buildSessionFactory();
        }
        catch (Exception e)
        {
            ApplicationLog.Database()
                          .Error("Error configuring database connection", e)
                          .Publish();
        }
    }

    public static void Dispose()
    {
        if (sessionFactory != null && sessionFactory.isOpen())
        {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
