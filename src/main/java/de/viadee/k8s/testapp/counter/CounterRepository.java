package de.viadee.k8s.testapp.counter;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface CounterRepository extends CrudRepository<CounterEntity, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CounterEntity c where c.id = :id")
    Optional<CounterEntity> findLockedById(String id);

}
