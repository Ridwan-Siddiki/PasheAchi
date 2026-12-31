package com.pasheachi.config;

import com.pasheachi.form.NeedForm;
import com.pasheachi.model.Need;
import com.pasheachi.model.Pledge;
import com.pasheachi.model.Role;
import com.pasheachi.model.Urgency;
import com.pasheachi.model.User;
import com.pasheachi.repository.UserRepository;
import com.pasheachi.service.NeedService;
import com.pasheachi.service.PledgeService;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final NeedService needService;
    private final PledgeService pledgeService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            NeedService needService,
            PledgeService pledgeService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.needService = needService;
        this.pledgeService = pledgeService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        String encodedDemoPassword = passwordEncoder.encode("demo123");

        User ngo = userRepository.save(new User(
                "ngo@pasheachi.demo",
                encodedDemoPassword,
                "Dhaka Relief Foundation",
                Role.NGO
        ));
        User apexDonor = userRepository.save(new User(
                "donor@pasheachi.demo",
                encodedDemoPassword,
                "Apex Textiles CSR",
                Role.DONOR
        ));
        User seuDonor = userRepository.save(new User(
                "club@pasheachi.demo",
                encodedDemoPassword,
                "SEU Volunteer Club",
                Role.DONOR
        ));
        userRepository.save(new User(
                "coordinator@pasheachi.demo",
                encodedDemoPassword,
                "Dhaka Ward Coordination Cell",
                Role.COORDINATOR
        ));

        LocalDate today = LocalDate.now();

        Need ward7Filters = needService.createNeed(
                buildForm(
                        "Ward 7",
                        "Water Filters",
                        "Clean Water",
                        120,
                        "filters",
                        Urgency.CRITICAL,
                        today.plusDays(2),
                        "Household gravity filters for flood prone waterlogged blocks near Mirpur section."
                ),
                ngo
        );
        needService.approveNeed(ward7Filters.getId());
        Pledge ward7Pledge1 = pledgeService.createPledge(
                ward7Filters.getId(), 50, "Dispatched from Gazipur warehouse", apexDonor
        );
        pledgeService.markAsSent(ward7Pledge1.getId(), apexDonor);
        Pledge ward7Pledge2 = pledgeService.createPledge(
                ward7Filters.getId(), 20, "Delivered by student volunteers", seuDonor
        );
        pledgeService.markAsSent(ward7Pledge2.getId(), seuDonor);
        pledgeService.confirmDelivery(ward7Pledge2.getId(), ngo);

        Need ward19Saline = needService.createNeed(
                buildForm(
                        "Ward 19",
                        "Oral Rehydration Saline Packs",
                        "Medical",
                        400,
                        "packs",
                        Urgency.CRITICAL,
                        today.plusDays(4),
                        "Emergency ORS packets for community health booths."
                ),
                ngo
        );
        needService.approveNeed(ward19Saline.getId());
        pledgeService.createPledge(
                ward19Saline.getId(), 150, "Packing scheduled for tomorrow morning", apexDonor
        );

        Need ward22Food = needService.createNeed(
                buildForm(
                        "Ward 22",
                        "Dry Food Packs",
                        "Food",
                        300,
                        "packs",
                        Urgency.HIGH,
                        today.plusDays(5),
                        "Flattened rice, molasses, biscuits, and clean drinking water for daily wage families."
                ),
                ngo
        );
        needService.approveNeed(ward22Food.getId());
        Pledge ward22Pledge = pledgeService.createPledge(
                ward22Food.getId(), 100, "En route via campus pickup van", seuDonor
        );
        pledgeService.markAsSent(ward22Pledge.getId(), seuDonor);

        Need ward11Hygiene = needService.createNeed(
                buildForm(
                        "Ward 11",
                        "School Hygiene Kits",
                        "Sanitation",
                        180,
                        "kits",
                        Urgency.NORMAL,
                        today.plusDays(12),
                        "Soap bars, antiseptic liquid, and clean towels for primary school students."
                ),
                ngo
        );
        needService.approveNeed(ward11Hygiene.getId());
        Pledge ward11Pledge = pledgeService.createPledge(
                ward11Hygiene.getId(), 80, "Handed over at ward community center", apexDonor
        );
        pledgeService.markAsSent(ward11Pledge.getId(), apexDonor);
        pledgeService.confirmDelivery(ward11Pledge.getId(), ngo);

        Need ward14Blankets = needService.createNeed(
                buildForm(
                        "Ward 14",
                        "Winter Blankets",
                        "Warm Clothing",
                        500,
                        "blankets",
                        Urgency.HIGH,
                        today.plusDays(6),
                        "Heavy thermal blankets for elderly residents and night shelter families."
                ),
                ngo
        );
        needService.approveNeed(ward14Blankets.getId());
        Pledge ward14Pledge1 = pledgeService.createPledge(
                ward14Blankets.getId(), 300, "CSR winter relief batch 1", apexDonor
        );
        pledgeService.markAsSent(ward14Pledge1.getId(), apexDonor);
        pledgeService.confirmDelivery(ward14Pledge1.getId(), ngo);
        Pledge ward14Pledge2 = pledgeService.createPledge(
                ward14Blankets.getId(), 200, "Student drive batch in transit", seuDonor
        );
        pledgeService.markAsSent(ward14Pledge2.getId(), seuDonor);

        Need ward9Lanterns = needService.createNeed(
                buildForm(
                        "Ward 9",
                        "Solar Lanterns",
                        "Emergency Power",
                        100,
                        "lanterns",
                        Urgency.NORMAL,
                        today.plusDays(10),
                        "Rechargeable lanterns for evening study shelters and clinics."
                ),
                ngo
        );
        needService.approveNeed(ward9Lanterns.getId());
        Pledge ward9Pledge = pledgeService.createPledge(
                ward9Lanterns.getId(), 100, "Full consignment delivered", apexDonor
        );
        pledgeService.markAsSent(ward9Pledge.getId(), apexDonor);
        pledgeService.confirmDelivery(ward9Pledge.getId(), ngo);

        needService.createNeed(
                buildForm(
                        "Ward 22",
                        "Dry Food Packs",
                        "Food",
                        150,
                        "packs",
                        Urgency.HIGH,
                        today.plusDays(6),
                        "Secondary field request for eastern alley households in Ward 22."
                ),
                ngo
        );

        needService.createNeed(
                buildForm(
                        "Ward 5",
                        "Infant Nutrition Packs",
                        "Nutrition",
                        90,
                        "packs",
                        Urgency.CRITICAL,
                        today.plusDays(3),
                        "Fortified cereal and clean feeding supplies for ward maternity clinic."
                ),
                ngo
        );
    }

    private NeedForm buildForm(
            String ward,
            String itemName,
            String category,
            int quantityNeeded,
            String unit,
            Urgency urgency,
            LocalDate deadline,
            String description
    ) {
        NeedForm form = new NeedForm();
        form.setWard(ward);
        form.setItemName(itemName);
        form.setCategory(category);
        form.setQuantityNeeded(quantityNeeded);
        form.setUnit(unit);
        form.setUrgency(urgency);
        form.setDeadline(deadline);
        form.setDescription(description);
        return form;
    }
}
