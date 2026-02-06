package fit.hutech.NguyenNhatAnh.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import fit.hutech.NguyenNhatAnh.entities.User;
import fit.hutech.NguyenNhatAnh.services.UserService;
import jakarta.validation.Valid;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String login() {
        return "user/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "user/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                               BindingResult bindingResult,
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "user/register";
        }
        
        // Kiá»ƒm tra username trÃ¹ng
        if(userService.findByUsername(user.getUsername()).isPresent()){
             bindingResult.rejectValue("username", "error.user", "Username already exists");
             return "user/register";
        }

        userService.save(user); // LÆ°u user
        userService.setDefaultRole(user.getUsername()); // GÃ¡n quyá»n USER máº·c Ä‘á»‹nh
        return "redirect:/login";
    }
}
