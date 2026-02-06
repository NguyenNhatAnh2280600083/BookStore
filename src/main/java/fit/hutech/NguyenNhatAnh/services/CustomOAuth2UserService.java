package fit.hutech.NguyenNhatAnh.services;

import fit.hutech.NguyenNhatAnh.entities.Provider;
import fit.hutech.NguyenNhatAnh.entities.Role;
import fit.hutech.NguyenNhatAnh.entities.User;
import fit.hutech.NguyenNhatAnh.repositories.RoleRepository;
import fit.hutech.NguyenNhatAnh.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. Láº¥y thÃ´ng tin user tá»« Google
        OAuth2User oAuth2User = super.loadUser(userRequest);
        
        // 2. Láº¥y email tá»« káº¿t quáº£ tráº£ vá»
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        // 3. Kiá»ƒm tra user trong DB
        // LÆ°u Ã½: Báº¡n cáº§n Ä‘áº£m báº£o UserRepository Ä‘Ã£ cÃ³ hÃ m findByEmail hoáº·c findByUsername
        User user = userRepository.findByEmail(email);

        if (user == null) {
            // TrÆ°á»ng há»£p 1: User má»›i -> Táº¡o má»›i
            user = new User();
            user.setUsername(email); // Láº¥y email lÃ m username luÃ´n
            user.setEmail(email);
            user.setName(name);
            user.setPassword(""); // Máº­t kháº©u Ä‘á»ƒ trá»‘ng vÃ¬ Ä‘Äƒng nháº­p báº±ng Google
            user.setProvider(Provider.GOOGLE); // Set loáº¡i tÃ i khoáº£n lÃ  Google
            
            // GÃ¡n quyá»n máº·c Ä‘á»‹nh lÃ  USER
            Role userRole = roleRepository.findByName("USER");
            if (userRole != null) {
                user.setRoles(List.of(userRole));
            }
            
            userRepository.save(user);
        } else {
            // TrÆ°á»ng há»£p 2: User cÅ© -> Cáº­p nháº­t láº¡i Provider náº¿u cáº§n
            user.setProvider(Provider.GOOGLE);
            user.setName(name); // Cáº­p nháº­t láº¡i tÃªn náº¿u bÃªn Google Ä‘á»•i
            userRepository.save(user);
        }

        return new CustomOAuth2User(oAuth2User);
    }
}
