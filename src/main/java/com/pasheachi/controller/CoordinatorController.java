package com.pasheachi.controller;

import com.pasheachi.model.Need;
import com.pasheachi.model.Urgency;
import com.pasheachi.service.NeedService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/coordinator")
public class CoordinatorController {

    private final NeedService needService;

    public CoordinatorController(NeedService needService) {
        this.needService = needService;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<Need> pendingNeeds = needService.getPendingNeeds();
        List<Need> unmetNeeds = needService.getUnmetUrgentNeeds();

        long duplicatePendingCount = pendingNeeds.stream()
                .filter(Need::isDuplicateWarning)
                .count();
        long criticalUnmetCount = unmetNeeds.stream()
                .filter(need -> need.getUrgency() == Urgency.CRITICAL)
                .count();

        model.addAttribute("pendingNeeds", pendingNeeds);
        model.addAttribute("unmetNeeds", unmetNeeds);
        model.addAttribute("pendingCount", pendingNeeds.size());
        model.addAttribute("duplicatePendingCount", duplicatePendingCount);
        model.addAttribute("criticalUnmetCount", criticalUnmetCount);

        return "coordinator-dashboard";
    }

    @PostMapping("/needs/{id}/approve")
    public String approveNeed(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            needService.approveNeed(id);
            redirectAttributes.addFlashAttribute("successMessage", "Need approved and published to the live board.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/coordinator";
    }

    @PostMapping("/needs/{id}/reject")
    public String rejectNeed(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            needService.rejectNeed(id);
            redirectAttributes.addFlashAttribute("successMessage", "Need rejected.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/coordinator";
    }
}
