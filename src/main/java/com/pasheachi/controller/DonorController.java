package com.pasheachi.controller;

import com.pasheachi.model.Urgency;
import com.pasheachi.model.User;
import com.pasheachi.repository.UserRepository;
import com.pasheachi.service.NeedService;
import com.pasheachi.service.PledgeService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/donor")
public class DonorController {

    private final NeedService needService;
    private final PledgeService pledgeService;
    private final UserRepository userRepository;

    public DonorController(
            NeedService needService,
            PledgeService pledgeService,
            UserRepository userRepository
    ) {
        this.needService = needService;
        this.pledgeService = pledgeService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String dashboard(
            @RequestParam(required = false) String ward,
            @RequestParam(required = false) String urgency,
            Authentication authentication,
            Model model
    ) {
        User donor = getLoggedInUser(authentication);

        model.addAttribute("needs", needService.getPublicBoardNeeds(ward, urgency));
        model.addAttribute("myPledges", pledgeService.getPledgesByDonor(donor));
        model.addAttribute("wards", needService.getDistinctApprovedWards());
        model.addAttribute("urgencies", Urgency.values());
        model.addAttribute("selectedWard", ward == null ? "" : ward.trim());
        model.addAttribute("selectedUrgency", urgency == null ? "" : urgency.trim().toUpperCase());

        return "donor-dashboard";
    }

    @PostMapping("/needs/{id}/pledge")
    public String makePledge(
            @PathVariable Long id,
            @RequestParam(required = false) Integer quantity,
            @RequestParam(required = false) String note,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        User donor = getLoggedInUser(authentication);
        if (quantity == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid pledge quantity.");
            return "redirect:/donor";
        }
        try {
            pledgeService.createPledge(id, quantity, note, donor);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Pledge recorded successfully. Mark it as sent once dispatched."
            );
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/donor";
    }

    @PostMapping("/pledges/{id}/send")
    public String markAsSent(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        User donor = getLoggedInUser(authentication);
        try {
            pledgeService.markAsSent(id, donor);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Pledge marked as sent. Awaiting NGO delivery confirmation."
            );
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/donor";
    }

    private User getLoggedInUser(Authentication authentication) {
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }
}
