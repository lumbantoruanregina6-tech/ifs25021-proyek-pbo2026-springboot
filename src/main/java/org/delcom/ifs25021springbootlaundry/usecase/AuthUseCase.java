package org.delcom.ifs25021springbootlaundry.usecase;

import org.delcom.ifs25021springbootlaundry.domain.entity.Role;
import org.delcom.ifs25021springbootlaundry.domain.entity.User;
import org.delcom.ifs25021springbootlaundry.domain.exception.ValidationException;
import org.delcom.ifs25021springbootlaundry.domain.repository.IUserRepository;
import java.nio.charset.StandardCharsets;
import java.util.function.BiPredicate;
import java.util.function.UnaryOperator;

public class AuthUseCase {
    private final IUserRepository users;
    private final UnaryOperator<String> hash;
    private final BiPredicate<String, String> cocok;

    public AuthUseCase(IUserRepository users, UnaryOperator<String> hash, BiPredicate<String, String> cocok) {
        this.users = users;
        this.hash = hash;
        this.cocok = cocok;
    }

    public User register(String username, String nama, String password) {
        if (kosong(username) || kosong(nama)) throw new ValidationException("Username dan nama wajib diisi");
        if (password == null || password.length() < 8) throw new ValidationException("Password minimal 8 karakter");
        if (terlaluPanjang(password)) throw new ValidationException("Password terlalu panjang");
        String u = username.trim();
        if (users.findByUsername(u).isPresent()) throw new ValidationException("Username sudah dipakai");
        return users.save(new User(null, u, hash.apply(password), nama.trim(), Role.USER));
    }

    public User login(String username, String password) {
        if (kosong(username) || kosong(password)) throw new ValidationException("Username dan password wajib diisi");
        return users.findByUsername(username.trim())
            .filter(u -> !terlaluPanjang(password) && cocok.test(password, u.passwordHash()))
            .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    public User ubahProfil(User user, String nama, String lama, String baru) {
        if (kosong(nama)) throw new ValidationException("Nama wajib diisi");
        String sandi = user.passwordHash();
        if (!kosong(baru)) {
            if (kosong(lama) || terlaluPanjang(lama) || !cocok.test(lama, sandi))
                throw new ValidationException("Password lama salah");
            if (baru.length() < 8 || terlaluPanjang(baru))
                throw new ValidationException("Password baru tidak valid (min. 8 karakter)");
            sandi = hash.apply(baru);
        }
        return users.save(new User(user.id(), user.username(), sandi, nama.trim(), user.role()));
    }

    public java.util.List<User> daftarUser(User pelaku) {
        if (pelaku == null || pelaku.role() != Role.ADMIN) throw new ValidationException("Khusus admin");
        return users.findAll();
    }

    private static boolean kosong(String s) { return s == null || s.isBlank(); }

    private static boolean terlaluPanjang(String s) { return s.getBytes(StandardCharsets.UTF_8).length > 72; }
}
