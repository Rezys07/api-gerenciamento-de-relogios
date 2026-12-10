package dev.relogio.Repository;

import dev.relogio.Entity.Relogio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface RelogioRepository extends JpaRepository<Relogio , UUID> , JpaSpecificationExecutor<Relogio> {

}
