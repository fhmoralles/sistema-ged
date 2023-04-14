package br.com.qualyvet.ged.sysfile;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.jaxrs.upload.ByteArrayFile;
import br.com.qualyvet.ged.infra.jaxrs.upload.MultipartFormData;
import br.com.qualyvet.ged.infra.storage.StorageService;
import br.com.qualyvet.ged.user.User;
import br.com.qualyvet.ged.user.UserRepository;
import java.io.File;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import org.apache.commons.lang3.StringUtils;

@ApplicationScoped
@Transactional
public class SysFileService {

    @Inject
    SysFileRepository sysFileRepository;

    @Inject
    UserRepository userRepository;

    @Inject
    StorageService storageService;

    @Inject
    @CurrentUser
    User user;

    public static final Integer I_1024 = 1024;
    public static final Integer I_150 = 150;
    
    public SysFile findByIdOrThrow(long companyId) {
        return sysFileRepository.findByIdOptional(companyId)
            .orElseThrow(() -> new BusinessException("Arquivo não encontrado"));
    }

    public SysFile extractedAndCreateFile(SysFileParams params, MultipartFormData formData) {
        return create(extractedImageFile(params.getFilePath(), formData), params.getName());
    }

    public SysFile extractedAndUpdateFile(long sysFileId, SysFileParams params, MultipartFormData formData) {
        return update(sysFileId, extractedImageFile(params.getFilePath(), formData), params.getName());
    }

    public ByteArrayFile extractedImageFile(String imagemPath, MultipartFormData formData) {
        if (imagemPath != null && formData.hasKey(imagemPath)) {
            ByteArrayFile file = formData.getFile(imagemPath);
            return file;
        }
        return null;
    }

    public SysFile create(ByteArrayFile file, String name) {

        long fileSize = file.getBytes().length;
        long mbTotal = fileSize / (I_1024 * I_1024);

        if (mbTotal > I_150) {
            throw new BusinessException("Atingiu o limite de 150mb em arquivos!");
        }

        String fileNameKey = storageService.generateFileName(file);
        storageService.saveFile(file, fileNameKey);

        User userLogged = userRepository.findById(this.user.getId());
        String nameSysFile = getNameSysFile(file, name);
        SysFile sysFile = new SysFile(nameSysFile,
            storageService.getFileExtension(file.getFileName()),
            (int)fileSize, fileNameKey, userLogged);

        return sysFileRepository.persist(sysFile);
    }

    public SysFile update(Long sysFileId, ByteArrayFile file, String name) {

        String nameSysFile = getNameSysFile(file, name);

        long fileSize = file.getBytes().length;
        String fileNameKey = storageService.generateFileName(file);
        storageService.saveFile(file, fileNameKey);

        User userLogged = userRepository.findById(this.user.getId());
        SysFile sysFile = findByIdOrThrow(sysFileId);
        sysFile.update(
            nameSysFile,
            storageService.getFileExtension(file.getFileName()),
            (int)fileSize,
            fileNameKey,
            userLogged
        );

        return sysFileRepository.persist(sysFile);
    }

    private String getNameSysFile(ByteArrayFile file, String name) {
        return StringUtils.isNotBlank(name)
            ? name
            : storageService.getFileNameExceptExtension(file.getFileName());
    }

    public void delete(long sysFileId) {
        SysFile sysFile = findByIdOrThrow(sysFileId);
        sysFileRepository.delete(sysFile);
    }

    public Long fetchTotalSizeOfFiles(List<Long> sysFilesId) {
        Long sumSize = sysFileRepository.fetchTotalSizeOfFiles(sysFilesId);
        return sumSize / (SysFileService.I_1024 * SysFileService.I_1024);
        
    }

    public File downloadFile(SysFile sysFile) {
        File fileObjectKey = storageService.downloadFile(sysFile.getObjectKey());
        File fileNamed = new File(sysFile.getName() + "." + sysFile.getType());
        fileObjectKey.renameTo(fileNamed);
        return fileNamed;
    }
    
}
