package br.com.qualyvet.ged.sysfile;

import br.com.qualyvet.ged.infra.persistence.repository.CrudEntityRepository;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.persistence.Query;
import javax.transaction.Transactional;

import org.apache.commons.lang3.StringUtils;

@ApplicationScoped
@Transactional
public class SysFileRepository extends CrudEntityRepository<SysFile> {

    private static final QSysFile SYS_FILE = QSysFile.sysFile;

    SysFileRepository() {
        super(SysFile.class, SYS_FILE);
    }

    public Long fetchTotalSizeOfFiles(List<Long> sysFilesId) {
        String sysFilesIdStr = sysFilesId.toString()
                .replace("[", "")
                .replace("]", "");

        if (sysFilesIdStr != null && !sysFilesIdStr.equals(StringUtils.EMPTY)) {
            String sql = "SELECT sum(sf.size) FROM SysFile sf" + 
                    " where sf.id in (" + sysFilesIdStr + ")";
    
            Query q = entityManager.createQuery(sql, Long.class);
            return (Long) q.getResultList().get(0);
        } else {
            return 0L;
        }
    }
}
