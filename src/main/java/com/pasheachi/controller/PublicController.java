package com.pasheachi.controller;

import com.pasheachi.form.RegisterForm;
import com.pasheachi.model.Need;
import com.pasheachi.model.Role;
import com.pasheachi.model.Urgency;
import com.pasheachi.service.NeedService;
import com.pasheachi.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicController {

    private static final List<Role> REGISTRABLE_ROLES = List.of(Role.NGO, Role.DONOR);

    private final NeedService needService;
    private final UserService userService;

    public PublicController(NeedService needService, UserService userService) {
        this.needService = needService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String publicBoard(
            @RequestParam(required = false) String ward,
            @RequestParam(required = false) String urgency,
            Model model
    ) {
        List<Need> allPublicNeeds = needService.getAllPublicNeeds();
        List<Need> filteredNeeds = needService.getPublicBoardNeeds(ward, urgency);

        model.addAttribute("needs", filteredNeeds);
        model.addAttribute("wards", needService.getDistinctApprovedWards());
        model.addAttribute("urgencies", Urgency.values());
        model.addAttribute("selectedWard", ward == null ? "" : ward.trim());
        model.addAttribute("selectedUrgency", urgency == null ? "" : urgency.trim().toUpperCase());

        model.addAttribute("totalActiveNeeds", needService.countActiveNeeds(allPublicNeeds));
        model.addAttribute("totalItemsPledged", needService.sumItemsPledged(allPublicNeeds));
        model.addAttribute("totalItemsDelivered", needService.sumItemsDelivered(allPublicNeeds));

        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        model.addAttribute("registerRoles", REGISTRABLE_ROLES);
        return "register";
    }

    @PostMapping("/register")
    public String registerAccount(
            @Valid @ModelAttribute("registerForm") RegisterForm registerForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("registerRoles", REGISTRABLE_ROLES);
            return "register";
        }

        try {
            userService.registerPartner(registerForm);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Account created successfully. Please sign in with your new credentials."
            );
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("registerRoles", REGISTRABLE_ROLES);
            return "register";
        }
    }
}
