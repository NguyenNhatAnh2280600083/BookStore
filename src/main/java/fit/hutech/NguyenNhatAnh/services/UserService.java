package fit.hutech.NguyenNhatAnh.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fit.hutech.NguyenNhatAnh.entities.Provider;
import fit.hutech.NguyenNhatAnh.entities.Role;
import fit.hutech.NguyenNhatAnh.entities.User;
import fit.hutech.NguyenNhatAnh.repositories.RoleRepository;
import fit.hutech.NguyenNhatAnh.repositories.UserRepository;

@Service
@Transactional
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired @Lazy
    private PasswordEncoder passwordEncoder;

    public void save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
    }

    public void update(User user) {
        userRepository.save(user);
    }

    // --- HÃ€M Má»šI THÃŠM Äá»‚ FIX Lá»–I ---
    public void saveOauthUser(String email, String name) {
        // Kiá»ƒm tra xem Ä‘Ã£ cÃ³ user nÃ y chÆ°a, náº¿u cÃ³ rá»“i thÃ¬ thÃ´i khÃ´ng táº¡o láº¡i
        if (userRepository.findByUsername(email) != null) return;
        if (userRepository.findByEmail(email) != null) return;

        var user = new User();
        user.setUsername(email); 
        user.setEmail(email);
        user.setName(name);
        
        // QUAN TRá»ŒNG: Pháº£i set password giáº£ (Ä‘Ã£ mÃ£ hÃ³a) Ä‘á»ƒ khÃ´ng bá»‹ lá»—i Database
        user.setPassword(passwordEncoder.encode("123@123")); 
        
        user.setProvider(Provider.GOOGLE);
        
        // GÃ¡n quyá»n USER trong Database
        Role role = roleRepository.findByName("USER");
        if(role != null) user.getRoles().add(role);
        
        userRepository.save(user);
    }
    // --------------------------------

    public void setDefaultRole(String username) {
        User user = userRepository.findByUsername(username);
        Role role = roleRepository.findByName("USER");
        if (role != null && user != null) {
            user.getRoles().add(role);
            userRepository.save(user);
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) throw new UsernameNotFoundException("User not found");
        var authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toList());
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getPassword(), true, true, true, true, authorities);
    }
    
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(userRepository.findByUsername(username));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }
}
