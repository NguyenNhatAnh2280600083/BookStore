package fit.hutech.NguyenNhatAnh.services;

import java.util.Collections;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class OAuthService extends DefaultOAuth2UserService {
    
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. Láº¥y user tá»« Google vá»
        OAuth2User user = super.loadUser(userRequest);
        
        // 2. Cáº¥p quyá»n "USER" cho tÃ i khoáº£n nÃ y ngay láº­p tá»©c
        // (Náº¿u khÃ´ng cÃ³ bÆ°á»›c nÃ y, Spring Security sáº½ cháº·n khÃ´ng cho vÃ o trang chá»§)
        return new DefaultOAuth2User(
                Collections.singleton(new SimpleGrantedAuthority("USER")), // Cáº¥p quyá»n
                user.getAttributes(),
                "name" // Key dÃ¹ng Ä‘á»ƒ Ä‘á»‹nh danh (Google thÆ°á»ng dÃ¹ng "name" hoáº·c "sub")
        );
    }
}
