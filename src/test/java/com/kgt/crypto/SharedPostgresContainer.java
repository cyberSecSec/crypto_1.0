package com.kgt.crypto;

import org.testcontainers.containers.PostgreSQLContainer;

public class SharedPostgresContainer extends PostgreSQLContainer<SharedPostgresContainer> {
    private static final String IMAGE = "postgres:16";
    private static SharedPostgresContainer INSTANCE;

    private SharedPostgresContainer() {
        super(IMAGE);
        withDatabaseName("testdb");
        withUsername("admin");
        withPassword("admin");
        withInitScript("db/init.sql"); // схема создастся один раз при первом старте
//      withReuse(true); // см. раздел про reuse
    }

    public static synchronized SharedPostgresContainer getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new SharedPostgresContainer();
            INSTANCE.start(); // запускаем один раз
        }
        return INSTANCE;
    }
}
