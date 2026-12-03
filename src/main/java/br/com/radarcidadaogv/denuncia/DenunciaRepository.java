package br.com.radarcidadaogv.denuncia;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DenunciaRepository extends JpaRepository<Denuncia, Long>, org.springframework.data.jpa.repository.JpaSpecificationExecutor<Denuncia> { long countBySituacao(Situacao situacao); }
