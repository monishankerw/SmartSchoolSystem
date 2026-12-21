package com.school;

import com.school.entity.EmailAttachment;
import com.school.entity.EmailNotification;
import com.school.entity.EmailTemplate;
import com.school.entity.MediaContent;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.mapping.Column;
import org.hibernate.mapping.PersistentClass;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests run on H2, which is lenient about column types. This builds Hibernate's mapping with the MySQL
 * dialect (no database needed) to check the column types Hibernate will validate against on a real MySQL server.
 */
class MySqlMappingTest {

    private StandardServiceRegistry registry;

    @AfterEach
    void close() {
        StandardServiceRegistryBuilder.destroy(registry);
    }

    @Test
    void emailColumnsMatchTheV4MigrationOnMySql() {
        registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.dialect", "org.hibernate.dialect.MySQLDialect")
                .applySetting("hibernate.boot.allow_jdbc_metadata_access", "false")
                .build();
        Metadata metadata = new MetadataSources(registry)
                .addAnnotatedClasses(EmailNotification.class, EmailTemplate.class, EmailAttachment.class,
                        com.school.entity.User.class, com.school.entity.Role.class)
                .buildMetadata();
        assertThat(sqlType(metadata, EmailNotification.class, "htmlBody")).isEqualToIgnoringCase("mediumtext");
        assertThat(sqlType(metadata, EmailNotification.class, "textBody")).isEqualToIgnoringCase("mediumtext");
        assertThat(sqlType(metadata, EmailTemplate.class, "htmlBody")).isEqualToIgnoringCase("mediumtext");
        assertThat(sqlType(metadata, EmailAttachment.class, "content")).isEqualToIgnoringCase("longblob");
    }

    private static String sqlType(Metadata metadata, Class<?> entity, String property) {
        PersistentClass pc = metadata.getEntityBinding(entity.getName());
        return pc.getProperty(property).getColumns().get(0).getSqlType(metadata);
    }

    @Test
    void mediaContentIsLongblobOnMySql() {
        registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.dialect", "org.hibernate.dialect.MySQLDialect")
                .applySetting("hibernate.boot.allow_jdbc_metadata_access", "false")
                .build();
        Metadata metadata = new MetadataSources(registry).addAnnotatedClass(MediaContent.class).buildMetadata();
        PersistentClass entity = metadata.getEntityBinding(MediaContent.class.getName());
        Column content = entity.getProperty("content").getColumns().get(0);
        assertThat(content.getSqlType(metadata)).isEqualToIgnoringCase("longblob");   // matches V3__media.sql
    }
}
