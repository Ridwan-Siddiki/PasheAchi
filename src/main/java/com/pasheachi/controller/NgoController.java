package com.pasheachi.controller;

import com.pasheachi.form.NeedForm;
import com.pasheachi.model.Need;
import com.pasheachi.model.Urgency;
import com.pasheachi.model.User;
import com.pasheachi.repository.UserRepository;
import com.pasheachi.service.NeedService;
import com.pasheachi.service.PledgeService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ngo")
public class NgoController {

    private final NeedService needService;
    private final PledgeService pledgeService;
    private final UserRepository userRepository;

    public NgoController(
            NeedService needService,
            PledgeService pledgeService,
            UserRepository userRepository
    ) {
        this.needService = needService;
        this.pledgeService = pledgeService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        User ngo = getLoggedInUser(authentication);
        if (!model.containsAttribute("needForm")) {
            NeedForm defaultForm = new NeedForm();
            defaultForm.setDeadline(LocalDate.now().plusDays(7));
            model.addAttribute("needForm", defaultForm);
        }
        populateDashboardModel(model, ngo);
        return "ngo-dashboard";
    }

    @PostMapping("/needs")
    public String createNeed(
            @Valid @ModelAttribute("needForm") NeedForm needForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        User ngo = getLoggedInUser(authentication);
        if (bindingResult.hasErrors()) {
            populateDashboardModel(model, ngo);
            return "ngo-dashboard";
        }

        Need created = needService.createNeed(needForm, ngo);
        if (created.isDuplicateWarning()) {
            redirectAttributes.addFlashAttribute("warningMessage", created.getDuplicateNotice());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Need submitted for coordinator review with a same ward duplicate warning."
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Need submitted for coordinator review."
            );
        }
        return "redirect:/ngo";
    }

    @PostMapping("/pledges/{id}/deliver")
    public String confirmDelivery(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        User ngo = getLoggedInUser(authentication);
        try {
            pledgeService.confirmDelivery(id, ngo);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Delivery confirmed and ward progress totals updated."
            );
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/ngo";
    }

    private void populateDashboardModel(Model model, User ngo) {
        model.addAttribute("myNeeds", needService.getNeedsByNgo(ngo));
        model.addAttribute("incomingPledges", pledgeService.getPledgesForNgo(ngo));
        model.addAttribute("urgencies", Urgency.values());
    }

    private User getLoggedInUser(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }
}
