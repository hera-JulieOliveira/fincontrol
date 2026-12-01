package com.fincontrol;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Precisa do PostgreSQL de pé. Na Parte 9 isso passa a usar Testcontainers.
@SpringBootTest(properties = "fincontrol.jwt.secret=segredo-apenas-para-testes-com-32-bytes-ou-mais")
class FincontrolBackendApplicationTests {

    @Test
    void contextLoads() {
    }
}
