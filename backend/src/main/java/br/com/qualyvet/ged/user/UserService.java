package br.com.qualyvet.ged.user;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
import br.com.qualyvet.ged.user.access.UserAccess;
import br.com.qualyvet.ged.user.access.UserAccessRepository;
import br.com.qualyvet.ged.user.category.UserCategoryService;
import br.com.qualyvet.ged.user.client.UserClientService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;

@ApplicationScoped
@Transactional
public class UserService {

    @Inject
    UserRepository userRepository;

    @Inject
    UserAccessRepository userAccessRepository;
    
    @Inject
    UserClientService userClientService;

    @Inject
    UserCategoryService userCategoryService;
    
    @Inject
    @CurrentUser
    User user;

    public User findByIdOrThrow(long userId) {
        return userRepository.findByIdOptional(userId)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }

    public Optional<User> findByEmail(String email) {
        if (email != null) {
            return userRepository.findByEmail(email);
        } else {
            return Optional.empty();
        }
    }

    public User findByEmailOrThrow(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }

    public List<User> filter(UserFilter filters) {
        return userRepository.filter(filters);
    }

    public List<User> filterByClient(Long clientId) {
        return userRepository.filterByClient(clientId);
    }

    public PaginationDTO<UserBasicDTO> filterPagination(UserFilter filters) {
        return userRepository.filterPagination(filters);
    }

    public User create(UserParams params) {

        User userLogged = findByIdOrThrow(this.user.getId());

        User user = new User(
            params.getName(),
            params.getType(),
            params.getEmail(),
            params.getPassword(),
            userLogged,
            params.getActive(),
            params.getDisallowDownload()
        );

        validateUniqueEmail(user, params.getEmail());
        user = userRepository.persist(user);
        extractedUpdateReferences(params, user);

        return user;
    }

    public User persist(User user) {
        validateUniqueEmail(user, user.getEmail());
        return userRepository.persist(user);
    }

    public User update(long userId, UserParams params) {

        User user = findByIdOrThrow(userId);
        User userLogged = findByIdOrThrow(this.user.getId());

        validateUniqueEmail(user, params.getEmail());

        user.update(
            params.getName(),
            params.getType(),
            params.getEmail(),
            params.getPassword(),
            userLogged,
            params.getActive(),
            params.getDisallowDownload()
        );
        extractedUpdateReferences(params, user);

        return userRepository.persist(user);
    }

    public User updateProfile(long userId, UserProfileParams params) {
        User user = findByIdOrThrow(userId);

        validateUniqueEmail(user, params.getEmail());

        user.updateProfile(
            params.getName(),
            params.getEmail(),
            params.getPassword(),
            user
        );

        return userRepository.persist(user);
    }

    private void extractedUpdateReferences(UserParams params, User user) {

        userClientService.deleteByUser(user.getId());
        if (params.getClients() != null) {
            params.getClients().forEach(customerId -> userClientService.create(user.getId(), customerId));
        }
        
        userCategoryService.deleteByUser(user.getId());
        if (params.getCategories() != null) {
            params.getCategories().forEach(customerId -> userCategoryService.create(user.getId(), customerId));
        }
    }

    private void validateUniqueEmail(User user, String email) {
        if (userRepository.existsUserWithEmail(user, email)) {
            throw new BusinessException("Já existe um usuário com o login %s", email);
        }
    }

    public User updateSenha(String email, String novaSenha) {
        User user = findByEmailOrThrow(email);
        return user.updateSenha(novaSenha);
    }

    public void updateLastLoginToNow(User user) {
        user.setLastLogin(LocalDateTime.now());
        //user.setCountLong(user.getCountLong() + 1);
        if (user.getType() == UserType.CLIENT) {
            UserAccess userAccess = new UserAccess(user.getId(), 
                    user.getClients().get(0).getClient().getId());
            userAccessRepository.merge(userAccess);
        } else {
            UserAccess userAccess = new UserAccess(user.getId(), null);
            userAccessRepository.merge(userAccess);
        }
        persist(user);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long userId) {
        userClientService.deleteByUser(userId);

        User user = findByIdOrThrow(userId);
        userRepository.delete(user);
    }
}
