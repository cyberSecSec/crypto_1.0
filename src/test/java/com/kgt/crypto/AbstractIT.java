package com.kgt.crypto;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class AbstractIT {

    static {
        // гарантируем, что контейнер поднят ДО старта контекста Spring
        SharedPostgresContainer.getInstance();
    }

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        var c = SharedPostgresContainer.getInstance();
        registry.add("spring.datasource.url", c::getJdbcUrl);
        registry.add("spring.datasource.username", c::getUsername);
        registry.add("spring.datasource.password", c::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
    }

//    @BeforeEach
//    void cleanDb(@Autowired DataSource ds) throws Exception {
//        try (Connection conn = ds.getConnection(); Statement st = conn.createStatement()) {
//            // очищаем все таблицы, которые участвуют в тестах
//            st.execute("TRUNCATE TABLE person RESTART IDENTITY CASCADE");
//            // при необходимости добавь и другие таблицы:
//            // st.execute("TRUNCATE TABLE order RESTART IDENTITY CASCADE");
//            // st.execute("TRUNCATE TABLE product RESTART IDENTITY CASCADE");
//        }
//    }
}

