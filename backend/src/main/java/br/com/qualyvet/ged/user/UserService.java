package br.com.qualyvet.ged.user;

import br.com.qualyvet.ged.auth.CurrentUser;
import br.com.qualyvet.ged.infra.exceptions.BusinessException;
import br.com.qualyvet.ged.infra.util.PaginationDTO;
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
    UserClientService userClientService;

    @Inject
    @CurrentUser
    User user;

    public User findByIdOrThrow(long userId) {
        return userRepository.findByIdOptional(userId)
            .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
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
            params.getActive()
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
            params.getActive()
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
        persist(user);
    }

    @Transactional(value = Transactional.TxType.REQUIRES_NEW)
    public void delete(long userId) {
        userClientService.deleteByUser(userId);

        User user = findByIdOrThrow(userId);
        userRepository.delete(user);
    }
}
