package br.com.thinkproject.ged.sysfile;

import br.com.thinkproject.ged.infra.persistence.repository.CrudEntityRepository;
import java.math.BigDecimal;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.persistence.Query;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class SysFileRepository extends CrudEntityRepository<SysFile> {

    private static final QSysFile SYS_FILE = QSysFile.sysFile;

    SysFileRepository() {
        super(SysFile.class, SYS_FILE);
    }

    public Long fetchTotalSizeOfFiles(List<Long> sysFilesId) {
        String sysFilesIdStr = sysFilesId.toString().
            replace("[", "").replace("]", "");

        String sql = "SELECT sum(sf.size) FROM SysFile sf"
            + " where sf.id in (" + sysFilesIdStr + ")";

        Query q = entityManager.createQuery(sql, Long.class);
        return (Long) q.getResultList().get(0);
    }
}
