package fit.hutech.NguyenNhatAnh.controllers;

import fit.hutech.NguyenNhatAnh.entities.Role;
import fit.hutech.NguyenNhatAnh.entities.User;
import fit.hutech.NguyenNhatAnh.services.UserService;
import fit.hutech.NguyenNhatAnh.repositories.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleRepository roleRepository;

    @GetMapping("/login")
    public String adminLogin() {
        return "admin/login";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/user-list";
    }

    @GetMapping("/users/edit/{id}")
    public String editUser(@PathVariable("id") Long id, Model model) {
        User user = userService.getUserById(id);
        if (user == null) {
            return "redirect:/admin/users";
        }
        List<Role> allRoles = userService.getAllRoles();
        model.addAttribute("user", user);
        model.addAttribute("allRoles", allRoles);
        return "admin/user-edit";
    }

    @PostMapping("/users/edit/{id}")
    public String saveUserRoles(@PathVariable("id") Long id, @RequestParam(value = "roles", required = false) List<Long> roleIds) {
        User user = userService.getUserById(id);
        if (user != null) {
            // Clear existing roles
            user.getRoles().clear();
            
            if (roleIds != null) {
                for (Long roleId : roleIds) {
                    Role role = roleRepository.findById(roleId).orElse(null);
                    if (role != null) {
                        user.getRoles().add(role);
                    }
                }
            }
            userService.update(user);
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        User user = userService.getUserById(id);
        if (user != null) {
            String username = user.getUsername();
            userService.deleteUserById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xoá user \"" + username + "\" thành công.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "User không tồn tại hoặc đã bị xoá.");
        }
        return "redirect:/admin/users";
    }


    // Chat dashboard removed
}
