module YoutubeArchiverDatabase {
    requires jakarta.persistence;
    requires jakarta.annotation;
    requires org.hibernate.orm.core;
    requires tools.jackson.databind;

    requires java.desktop;
    requires jakarta.transaction;

    requires google.api.client;
    requires com.google.errorprone.annotations;
    requires com.google.api.client.extensions.jetty.auth;
    requires com.google.api.client.extensions.java6.auth;
    requires com.google.api.client;
    requires com.google.api.client.auth;
    requires com.google.api.services.youtube;
    requires com.google.api.client.json.gson;
    requires google.cloud.cloudquotas;
    requires jdk.httpserver;
    requires jsr305;
    requires org.jspecify;
    requires gax;
    requires jdk.xml.dom;
    requires com.google.common;
    requires opencensus.api;
    requires jdk.jdi;
    requires java.naming;

    // Jakarta / Hibernate Issue:  It's trying to reflect the private fields rather that use the properties. So,
    //                             instead of making them public, we'll follow the suggested route of "opening the
    //                             package to hibernate" .. which is a psychotic teenager's approach to "getting my
    //                             code to work" which is guaranteed to create "security vulnerabilities".
    //
    //                             Why not expose the private fields using properties? Why not just make them public??
    //
    //                             ... but, that was the argument with which two Java devs never spoke again and, thus,
    //                             MSFT lived and thrived again...
    //
    opens YoutubeArchiverDatabase.database.model to net.bytebuddy, org.hibernate.orm.core;
    opens YoutubeArchiverDatabase.database.annotation to net.bytebuddy, org.hibernate.orm.core;

    exports YoutubeArchiverDatabase.database.model;
    exports YoutubeArchiverDatabase.database.annotation;
    exports YoutubeArchiverDatabase.service;
    exports YoutubeArchiverDatabase.service.model;
    exports YoutubeArchiverDatabase.utility;
    exports YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader;
    exports YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.LiveChat;
    exports YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata;
    exports YoutubeArchiverDatabase;
    exports YoutubeArchiverDatabase.event;
    exports YoutubeArchiverDatabase.logging;
    exports YoutubeArchiverDatabase.shell;
    exports YoutubeArchiverDatabase.model.configuration;
    exports YoutubeArchiverDatabase.exception;
    exports YoutubeArchiverDatabase.model.service;
    exports YoutubeArchiverDatabase.model.shellRunner;
    exports YoutubeArchiverDatabase.model.service.search;
    exports YoutubeArchiverDatabase.database.enumTable;
    exports YoutubeArchiverDatabase.model.shellRunner.event;
    exports YoutubeArchiverDatabase.utility.youtube;
    exports YoutubeArchiverDatabase.service.databaseSession;
    exports YoutubeArchiverDatabase.service.entity;
}