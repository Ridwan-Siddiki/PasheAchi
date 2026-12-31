package com.pasheachi.service;

import com.pasheachi.model.Need;
import com.pasheachi.model.NeedStatus;
import com.pasheachi.model.Pledge;
import com.pasheachi.model.PledgeStatus;
import com.pasheachi.model.User;
import com.pasheachi.repository.NeedRepository;
import com.pasheachi.repository.PledgeRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PledgeService {

    private final PledgeRepository pledgeRepository;
    private final NeedRepository needRepository;

    public PledgeService(PledgeRepository pledgeRepository, NeedRepository needRepository) {
        this.pledgeRepository = pledgeRepository;
        this.needRepository = needRepository;
    }

    @Transactional
    public Pledge createPledge(Long needId, int quantity, String note, User donor) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Pledge quantity must be at least 1.");
        }

        Need need = needRepository.findById(needId)
                .orElseThrow(() -> new IllegalArgumentException("Need not found."));

        if (need.getStatus() == NeedStatus.FULLY_PLEDGED) {
            throw new IllegalArgumentException("This need is already fully pledged.");
        }
        if (need.getStatus() != NeedStatus.APPROVED) {
            throw new IllegalArgumentException("Only approved needs can accept pledges.");
        }

        int remaining = need.getQuantityNeeded() - need.getQuantityPledged();
        if (quantity > remaining) {
            throw new IllegalArgumentException(
                    "Pledge quantity (" + quantity + ") exceeds remaining needed quantity (" + remaining + ")."
            );
        }

        Pledge pledge = new Pledge();
        pledge.setNeed(need);
        pledge.setDonor(donor);
        pledge.setQuantity(quantity);
        pledge.setStatus(PledgeStatus.PLEDGED);
        pledge.setNote(note == null ? "" : note.trim());
        pledge.setCreatedAt(LocalDateTime.now());
        Pledge savedPledge = pledgeRepository.saveAndFlush(pledge);

        int updatedPledged = need.getQuantityPledged() + quantity;
        need.setQuantityPledged(updatedPledged);
        if (updatedPledged == need.getQuantityNeeded()) {
            need.setStatus(NeedStatus.FULLY_PLEDGED);
        }
        needRepository.saveAndFlush(need);

        return savedPledge;
    }

    @Transactional
    public Pledge markAsSent(Long pledgeId, User donor) {
        Pledge pledge = pledgeRepository.findById(pledgeId)
                .orElseThrow(() -> new IllegalArgumentException("Pledge not found."));

        if (!pledge.getDonor().getId().equals(donor.getId())) {
            throw new IllegalArgumentException("You can only mark your own pledges as sent.");
        }
        if (pledge.getStatus() != PledgeStatus.PLEDGED) {
            throw new IllegalArgumentException("Only pledges in PLEDGED status can be marked as sent.");
        }

        pledge.setStatus(PledgeStatus.SENT);
        pledge.setSentAt(LocalDateTime.now());
        return pledgeRepository.saveAndFlush(pledge);
    }

    @Transactional
    public Pledge confirmDelivery(Long pledgeId, User ngo) {
        Pledge pledge = pledgeRepository.findById(pledgeId)
                .orElseThrow(() -> new IllegalArgumentException("Pledge not found."));

        Need need = pledge.getNeed();
        if (!need.getCreatedBy().getId().equals(ngo.getId())) {
            throw new IllegalArgumentException("You can only confirm delivery for needs posted by your organization.");
        }
        if (pledge.getStatus() != PledgeStatus.SENT) {
            throw new IllegalArgumentException("Delivery can only be confirmed after the donor marks the pledge as sent.");
        }

        pledge.setStatus(PledgeStatus.DELIVERED);
        pledge.setDeliveredAt(LocalDateTime.now());
        Pledge savedPledge = pledgeRepository.saveAndFlush(pledge);

        int totalDelivered = pledgeRepository.sumQuantityByNeedIdAndStatus(need.getId(), PledgeStatus.DELIVERED);
        need.setQuantityDelivered(totalDelivered);
        needRepository.saveAndFlush(need);

        return savedPledge;
    }

    public List<Pledge> getPledgesByDonor(User donor) {
        return pledgeRepository.findByDonorOrderByCreatedAtDesc(donor);
    }

    public List<Pledge> getPledgesForNgo(User ngo) {
        return pledgeRepository.findByNeedCreatedByOrderByCreatedAtDesc(ngo);
    }
}
