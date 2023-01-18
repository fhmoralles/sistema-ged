package br.com.thinkproject.ged.user;

import at.favre.lib.crypto.bcrypt.BCrypt;
import br.com.thinkproject.ged.infra.exceptions.BusinessException;
import br.com.thinkproject.ged.infra.util.Checks;
import java.util.Objects;

public class Password {

    private static final int BCRYPT_COST = 12;

    private final String unhashedPassword;

    private Password(String unhashedPassword) {
        this.unhashedPassword = unhashedPassword;
    }

    public static Password of(String password) {
        try {
            Checks.checkNotNull(password);
        } catch (NullPointerException e) {
            throw new BusinessException("Senha não pode ser nula.");
        }
        try {
            Checks.checkArgument(!password.trim().equals(""));
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Senha não pode estar em branco.");
        }


        return new Password(password);
    }

    public static boolean matches(String hashedPassword, String guess) {
        return BCrypt
            .verifyer()
            .verify(guess.toCharArray(), hashedPassword.toCharArray())
            .verified;
    }

    public String hash() {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, unhashedPassword.toCharArray());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Password password = (Password) o;
        return unhashedPassword.equals(password.unhashedPassword);
    }

    @Override
    public int hashCode() {
        return Objects.hash(unhashedPassword);
    }

    @Override
    public String toString() {
        return hash();
    }

}
