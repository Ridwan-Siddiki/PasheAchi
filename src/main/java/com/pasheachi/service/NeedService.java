package com.pasheachi.service;

import com.pasheachi.form.NeedForm;
import com.pasheachi.model.Need;
import com.pasheachi.model.NeedStatus;
import com.pasheachi.model.Urgency;
import com.pasheachi.model.User;
import com.pasheachi.repository.NeedRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NeedService {

    public static final Comparator<Need> PRIORITY_COMPARATOR = Comparator
            .comparingInt(Need::getPriorityTier)
            .thenComparingInt(Need::getUrgencyRank)
            .thenComparing(Need::getDeadline)
            .thenComparing(Need::getId, Comparator.nullsLast(Comparator.naturalOrder()));

    private static final List<NeedStatus> PUBLIC_STATUSES = List.of(
            NeedStatus.APPROVED,
            NeedStatus.FULLY_PLEDGED
    );

    private static final List<NeedStatus> ACTIVE_DUPLICATE_STATUSES = List.of(
            NeedStatus.PENDING,
            NeedStatus.APPROVED,
            NeedStatus.FULLY_PLEDGED
    );

    private final NeedRepository needRepository;

    public NeedService(NeedRepository needRepository) {
        this.needRepository = needRepository;
    }

    @Transactional
    public Need createNeed(NeedForm form, User ngo) {
        String ward = form.getWard().trim();
        String itemName = form.getItemName().trim();
        String category = form.getCategory().trim();
        String unit = form.getUnit().trim();
        String description = form.getDescription() == null ? "" : form.getDescription().trim();

        Optional<Need> duplicateMatch = findActiveSameWardDuplicate(ward, itemName, category);

        Need need = new Need();
        need.setWard(ward);
        need.setItemName(itemName);
        need.setCategory(category);
        need.setQuantityNeeded(form.getQuantityNeeded());
        need.setQuantityPledged(0);
        need.setQuantityDelivered(0);
        need.setUnit(unit);
        need.setUrgency(form.getUrgency());
        need.setDeadline(form.getDeadline());
        need.setDescription(description);
        need.setStatus(NeedStatus.PENDING);
        need.setCreatedBy(ngo);
        need.setCreatedAt(LocalDateTime.now());

        if (duplicateMatch.isPresent()) {
            Need existing = duplicateMatch.get();
            need.setDuplicateWarning(true);
            need.setDuplicateNotice(
                    "Same ward duplicate alert: an active request in "
                            + existing.getWard()
                            + " already exists for "
                            + existing.getItemName()
                            + " (" + existing.getCategory() + ")."
            );
        } else {
            need.setDuplicateWarning(false);
            need.setDuplicateNotice(null);
        }

        return needRepository.save(need);
    }

    public Optional<Need> findActiveSameWardDuplicate(String ward, String itemName, String category) {
        List<Need> sameWardActive = needRepository.findByWardIgnoreCaseAndStatusIn(ward, ACTIVE_DUPLICATE_STATUSES);
        return sameWardActive.stream()
                .filter(existing -> !existing.isFullyDelivered())
                .filter(existing -> existing.getItemName().trim().equalsIgnoreCase(itemName)
                        || existing.getCategory().trim().equalsIgnoreCase(category))
                .findFirst();
    }

    public List<Need> getPublicBoardNeeds(String wardFilter, String urgencyFilter) {
        List<Need> publicNeeds = needRepository.findByStatusIn(PUBLIC_STATUSES);
        Urgency parsedUrgency = parseUrgency(urgencyFilter);

        return publicNeeds.stream()
                .filter(need -> wardFilter == null || wardFilter.isBlank()
                        || need.getWard().equalsIgnoreCase(wardFilter.trim()))
                .filter(need -> parsedUrgency == null || need.getUrgency() == parsedUrgency)
                .sorted(PRIORITY_COMPARATOR)
                .toList();
    }

    public List<Need> getAllPublicNeeds() {
        return needRepository.findByStatusIn(PUBLIC_STATUSES).stream()
                .sorted(PRIORITY_COMPARATOR)
                .toList();
    }

    public List<String> getDistinctApprovedWards() {
        return needRepository.findByStatusIn(PUBLIC_STATUSES).stream()
                .map(Need::getWard)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    public List<Need> getPendingNeeds() {
        return needRepository.findByStatusOrderByCreatedAtDesc(NeedStatus.PENDING).stream()
                .sorted(Comparator.comparingInt(Need::getUrgencyRank)
                        .thenComparing(Need::getDeadline))
                .toList();
    }

    public List<Need> getUnmetUrgentNeeds() {
        return needRepository.findByStatusIn(PUBLIC_STATUSES).stream()
                .filter(need -> !need.isFullyDelivered())
                .sorted(PRIORITY_COMPARATOR)
                .toList();
    }

    public List<Need> getNeedsByNgo(User ngo) {
        return needRepository.findByCreatedByOrderByCreatedAtDesc(ngo);
    }

    @Transactional
    public Need approveNeed(Long needId) {
        Need need = needRepository.findById(needId)
                .orElseThrow(() -> new IllegalArgumentException("Need not found."));
        if (need.getStatus() != NeedStatus.PENDING) {
            throw new IllegalArgumentException("Only pending needs can be approved.");
        }
        need.setStatus(NeedStatus.APPROVED);
        return needRepository.save(need);
    }

    @Transactional
    public Need rejectNeed(Long needId) {
        Need need = needRepository.findById(needId)
                .orElseThrow(() -> new IllegalArgumentException("Need not found."));
        if (need.getStatus() != NeedStatus.PENDING) {
            throw new IllegalArgumentException("Only pending needs can be rejected.");
        }
        need.setStatus(NeedStatus.REJECTED);
        return needRepository.save(need);
    }

    public long countActiveNeeds(List<Need> needs) {
        return needs.stream().filter(need -> !need.isFullyDelivered()).count();
    }

    public int sumItemsPledged(List<Need> needs) {
        return needs.stream().mapToInt(Need::getQuantityPledged).sum();
    }

    public int sumItemsDelivered(List<Need> needs) {
        return needs.stream().mapToInt(Need::getQuantityDelivered).sum();
    }

    private Urgency parseUrgency(String urgencyFilter) {
        if (urgencyFilter == null || urgencyFilter.isBlank()) {
            return null;
        }
        try {
            return Urgency.valueOf(urgencyFilter.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
