package com.example.transfer_demo.support;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.example.transfer_demo.accounts.AccountService;
import com.example.transfer_demo.clients.ClientService;

@SpringBootTest(properties = { "logging.level.org.springframework.orm.jpa.JpaTransactionManager=DEBUG" }) // to really
                                                                                                          // highlight
                                                                                                          // the
                                                                                                          // transactions
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public abstract class IntegrationTest {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected ClientService clientService;

    @Autowired
    protected AccountService accountService;

    @BeforeEach
    void emptyAllTables() {
        List<String> tables = jdbc.queryForList("""
                    SELECT tablename FROM pg_tables
                    WHERE schemaname = 'public' AND tablename <> 'flyway_schema_history'
                """, String.class);
        if (!tables.isEmpty()) {
            jdbc.execute("TRUNCATE " + String.join(", ", tables) + " RESTART IDENTITY CASCADE");
        }
    }

    // create data
    protected Long newClient(String name) {
        return clientService.create(name, name.toLowerCase().replace(" ", ".") + "@example.com").getId();
    }

    protected Long newAccount(Long clientId, String openingBalance) {
        return accountService.open(clientId, new BigDecimal(openingBalance)).getId();
    }

    // get data
    protected BigDecimal balanceOf(Long accountId) {
        return jdbc.queryForObject("SELECT balance FROM accounts WHERE id = ?", BigDecimal.class, accountId);
    }

    protected int rowsIn(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
    }

}
