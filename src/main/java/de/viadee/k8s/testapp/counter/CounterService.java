package de.viadee.k8s.testapp.counter;

import java.sql.Timestamp;
import java.util.Optional;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@DependsOnDatabaseInitialization
public class CounterService {

    private static final Logger log = LoggerFactory.getLogger(CounterService.class);

    private static final String ID = "k8s-demo";

    @Autowired
    private CounterRepository counterRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Transactional
    public CounterEntity getCounterAndIncrement() {
        CounterEntity counterEntity = counterRepository.findLockedById(ID)
                .orElseThrow(() -> new IllegalStateException("Counter is missing from the database"));
        counterEntity.setCounter(counterEntity.getCounter() + 1);
        counterRepository.save(counterEntity);
        log.debug("New counter value = {}", counterEntity.getCounter());
        return counterEntity;
    }

    public Optional<CounterEntity> getCounter() {
        return counterRepository.findById(ID);
    }

    @PostConstruct
    void initCounter() {

        try {
            jdbcTemplate.update("insert into counter_entity (id, counter, created) values (?, ?, ?)",
                    ID, 0L, new Timestamp(System.currentTimeMillis()));
        } catch (DuplicateKeyException e) {
            log.debug("Counter already initialized");
        }
    }

}
