package com.pasheachi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pasheachi.form.NeedForm;
import com.pasheachi.form.RegisterForm;
import com.pasheachi.model.Need;
import com.pasheachi.model.NeedStatus;
import com.pasheachi.model.Pledge;
import com.pasheachi.model.PledgeStatus;
import com.pasheachi.model.Role;
import com.pasheachi.model.Urgency;
import com.pasheachi.model.User;
import com.pasheachi.repository.NeedRepository;
import com.pasheachi.repository.UserRepository;
import com.pasheachi.service.NeedService;
import com.pasheachi.service.PledgeService;
import com.pasheachi.service.UserService;
import java.time.LocalDate;
import java.util.List;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PasheAchiApplicationTests {

    @Autowired
    private NeedService needService;

    @Autowired
    private PledgeService pledgeService;

    @Autowired
    private NeedRepository needRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void partialPledgesSumToCapAndRejectOverPledge() {
        User ngo = userRepository.findByEmailIgnoreCase("ngo@pasheachi.demo").orElseThrow();
        User donor1 = userRepository.findByEmailIgnoreCase("donor@pasheachi.demo").orElseThrow();
        User donor2 = userRepository.findByEmailIgnoreCase("club@pasheachi.demo").orElseThrow();

        Need need = needService.createNeed(
                buildForm("Ward 81", "Winter Blankets", "Warm Clothing", 500, Urgency.HIGH, LocalDate.now().plusDays(5)),
                ngo
        );
        needService.approveNeed(need.getId());

        pledgeService.createPledge(need.getId(), 300, "First batch", donor1);
        Need afterFirst = needRepository.findById(need.getId()).orElseThrow();
        assertThat(afterFirst.getQuantityPledged()).isEqualTo(300);
        assertThat(afterFirst.getRemainingQuantity()).isEqualTo(200);
        assertThat(afterFirst.getStatus()).isEqualTo(NeedStatus.APPROVED);

        assertThatThrownBy(() -> pledgeService.createPledge(need.getId(), 250, "Too large", donor2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exceeds remaining needed quantity");

        Need afterRejected = needRepository.findById(need.getId()).orElseThrow();
        assertThat(afterRejected.getQuantityPledged()).isEqualTo(300);

        pledgeService.createPledge(need.getId(), 200, "Second batch", donor2);
        Need afterCap = needRepository.findById(need.getId()).orElseThrow();
        assertThat(afterCap.getQuantityPledged()).isEqualTo(500);
        assertThat(afterCap.getRemainingQuantity()).isEqualTo(0);
        assertThat(afterCap.getStatus()).isEqualTo(NeedStatus.FULLY_PLEDGED);

        assertThatThrownBy(() -> pledgeService.createPledge(need.getId(), 1, "Extra", donor1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already fully pledged");
    }

    @Test
    void threeStageTrackingUpdatesNeededPledgedAndDeliveredAcrossLifecycle() {
        User ngo = userRepository.findByEmailIgnoreCase("ngo@pasheachi.demo").orElseThrow();
        User donor1 = userRepository.findByEmailIgnoreCase("donor@pasheachi.demo").orElseThrow();
        User donor2 = userRepository.findByEmailIgnoreCase("club@pasheachi.demo").orElseThrow();

        Need need = needService.createNeed(
                buildForm("Ward 82", "Water Filters", "Clean Water", 200, Urgency.CRITICAL, LocalDate.now().plusDays(3)),
                ngo
        );
        needService.approveNeed(need.getId());

        Pledge pledge1 = pledgeService.createPledge(need.getId(), 80, "Batch A", donor1);
        Pledge pledge2 = pledgeService.createPledge(need.getId(), 50, "Batch B", donor2);

        Need afterPledges = needRepository.findById(need.getId()).orElseThrow();
        assertThat(afterPledges.getQuantityNeeded()).isEqualTo(200);
        assertThat(afterPledges.getQuantityPledged()).isEqualTo(130);
        assertThat(afterPledges.getQuantityDelivered()).isEqualTo(0);
        assertThat(pledge1.getStatus()).isEqualTo(PledgeStatus.PLEDGED);

        assertThatThrownBy(() -> pledgeService.confirmDelivery(pledge1.getId(), ngo))
                .isInstanceOf(IllegalArgumentException.class);

        Pledge sent1 = pledgeService.markAsSent(pledge1.getId(), donor1);
        assertThat(sent1.getStatus()).isEqualTo(PledgeStatus.SENT);
        assertThat(needRepository.findById(need.getId()).orElseThrow().getQuantityDelivered()).isEqualTo(0);

        Pledge delivered1 = pledgeService.confirmDelivery(pledge1.getId(), ngo);
        assertThat(delivered1.getStatus()).isEqualTo(PledgeStatus.DELIVERED);
        Need afterFirstDelivery = needRepository.findById(need.getId()).orElseThrow();
        assertThat(afterFirstDelivery.getQuantityNeeded()).isEqualTo(200);
        assertThat(afterFirstDelivery.getQuantityPledged()).isEqualTo(130);
        assertThat(afterFirstDelivery.getQuantityDelivered()).isEqualTo(80);

        pledgeService.markAsSent(pledge2.getId(), donor2);
        pledgeService.confirmDelivery(pledge2.getId(), ngo);
        Need afterSecondDelivery = needRepository.findById(need.getId()).orElseThrow();
        assertThat(afterSecondDelivery.getQuantityNeeded()).isEqualTo(200);
        assertThat(afterSecondDelivery.getQuantityPledged()).isEqualTo(130);
        assertThat(afterSecondDelivery.getQuantityDelivered()).isEqualTo(130);
    }

    @Test
    void urgencyAndDeadlineSortingPlacesOpenUrgentNeedsBeforeFullyDelivered() {
        User ngo = userRepository.findByEmailIgnoreCase("ngo@pasheachi.demo").orElseThrow();
        User donor = userRepository.findByEmailIgnoreCase("donor@pasheachi.demo").orElseThrow();
        LocalDate baseDate = LocalDate.now();

        Need normalOpen = needService.createNeed(
                buildForm("Ward 99", "Notebooks", "Education", 50, Urgency.NORMAL, baseDate.plusDays(2)),
                ngo
        );
        needService.approveNeed(normalOpen.getId());

        Need highOpen = needService.createNeed(
                buildForm("Ward 99", "Mosquito Nets", "Shelter", 50, Urgency.HIGH, baseDate.plusDays(2)),
                ngo
        );
        needService.approveNeed(highOpen.getId());

        Need criticalLater = needService.createNeed(
                buildForm("Ward 99", "Water Drums", "Clean Water", 50, Urgency.CRITICAL, baseDate.plusDays(5)),
                ngo
        );
        needService.approveNeed(criticalLater.getId());

        Need criticalEarlier = needService.createNeed(
                buildForm("Ward 99", "Emergency Saline", "Medical", 50, Urgency.CRITICAL, baseDate.plusDays(1)),
                ngo
        );
        needService.approveNeed(criticalEarlier.getId());

        Need criticalDelivered = needService.createNeed(
                buildForm("Ward 99", "First Aid Kits", "Trauma", 40, Urgency.CRITICAL, baseDate.plusDays(1)),
                ngo
        );
        needService.approveNeed(criticalDelivered.getId());
        Pledge fullPledge = pledgeService.createPledge(criticalDelivered.getId(), 40, "Full", donor);
        pledgeService.markAsSent(fullPledge.getId(), donor);
        pledgeService.confirmDelivery(fullPledge.getId(), ngo);

        List<Need> sorted = needService.getPublicBoardNeeds("Ward 99", null);
        assertThat(sorted)
                .extracting(Need::getItemName)
                .containsExactly(
                        "Emergency Saline",
                        "Water Drums",
                        "Mosquito Nets",
                        "Notebooks",
                        "First Aid Kits"
                );
    }

    @Test
    void sameWardDuplicateDetectionFlagsCaseInsensitiveItemOrCategoryMatches() {
        User ngo = userRepository.findByEmailIgnoreCase("ngo@pasheachi.demo").orElseThrow();

        Need original = needService.createNeed(
                buildForm("Ward 44", "Dry Food Packs", "Food", 100, Urgency.HIGH, LocalDate.now().plusDays(4)),
                ngo
        );
        assertThat(original.isDuplicateWarning()).isFalse();

        Need sameItemDifferentCase = needService.createNeed(
                buildForm("ward 44", "dry food packs", "Emergency", 60, Urgency.HIGH, LocalDate.now().plusDays(5)),
                ngo
        );
        assertThat(sameItemDifferentCase.isDuplicateWarning()).isTrue();
        assertThat(sameItemDifferentCase.getDuplicateNotice()).containsIgnoringCase("Ward 44");

        Need sameCategoryDifferentItem = needService.createNeed(
                buildForm("WARD 44", "Rice Sacks", "food", 80, Urgency.NORMAL, LocalDate.now().plusDays(6)),
                ngo
        );
        assertThat(sameCategoryDifferentItem.isDuplicateWarning()).isTrue();

        Need differentCategorySameWard = needService.createNeed(
                buildForm("Ward 44", "Solar Lamps", "Power", 40, Urgency.NORMAL, LocalDate.now().plusDays(8)),
                ngo
        );
        assertThat(differentCategorySameWard.isDuplicateWarning()).isFalse();

        Need sameItemDifferentWard = needService.createNeed(
                buildForm("Ward 45", "Dry Food Packs", "Food", 100, Urgency.HIGH, LocalDate.now().plusDays(4)),
                ngo
        );
        assertThat(sameItemDifferentWard.isDuplicateWarning()).isFalse();
    }

    @Test
    void publicBoardAndRoleProtectedRoutesWorkCorrectly() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Pashe")))
                .andExpect(content().string(Matchers.containsString("Ward 14")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("SDG"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Ward Aid Coordination"))));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("ngo@pasheachi.demo")))
                .andExpect(content().string(Matchers.containsString("coordinator@pasheachi.demo")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("SDG"))));

        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Create an NGO or Donor Account")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("SDG"))));

        mockMvc.perform(get("/ngo"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/donor").with(user("donor@pasheachi.demo").roles("DONOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Apex Textiles CSR")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("SDG"))));

        mockMvc.perform(get("/coordinator").with(user("donor@pasheachi.demo").roles("DONOR")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/ngo").with(user("ngo@pasheachi.demo").roles("NGO")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Dhaka Relief Foundation")))
                .andExpect(content().string(Matchers.containsString("Post New Ward Need")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("SDG"))));

        mockMvc.perform(get("/coordinator").with(user("coordinator@pasheachi.demo").roles("COORDINATOR")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Pending Needs Queue")))
                .andExpect(content().string(Matchers.containsString("Same ward duplicate alert")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("SDG"))));

        mockMvc.perform(get("/").param("ward", "Ward 14").param("urgency", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Winter Blankets")));
    }

    @Test
    void registrationSupportsNgoAndDonorAndBlocksCoordinatorOrDuplicates() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("organizationName", "Uttara Relief Society")
                        .param("email", "uttara@ngo.demo")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123")
                        .param("role", "NGO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        User registeredNgo = userRepository.findByEmailIgnoreCase("uttara@ngo.demo").orElseThrow();
        assertThat(registeredNgo.getRole()).isEqualTo(Role.NGO);
        assertThat(registeredNgo.getOrganizationName()).isEqualTo("Uttara Relief Society");
        assertThat(registeredNgo.getPassword()).isNotEqualTo("secret123");

        RegisterForm donorForm = new RegisterForm();
        donorForm.setOrganizationName("Green Delta CSR");
        donorForm.setEmail("csr@greendelta.demo");
        donorForm.setPassword("donor123");
        donorForm.setConfirmPassword("donor123");
        donorForm.setRole(Role.DONOR);

        User registeredDonor = userService.registerPartner(donorForm);
        assertThat(registeredDonor.getRole()).isEqualTo(Role.DONOR);

        assertThatThrownBy(() -> userService.registerPartner(donorForm))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");

        RegisterForm coordinatorAttempt = new RegisterForm();
        coordinatorAttempt.setOrganizationName("Fake Cell");
        coordinatorAttempt.setEmail("fake@coord.demo");
        coordinatorAttempt.setPassword("coord123");
        coordinatorAttempt.setConfirmPassword("coord123");
        coordinatorAttempt.setRole(Role.COORDINATOR);

        assertThatThrownBy(() -> userService.registerPartner(coordinatorAttempt))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Only NGO or Donor");
    }

    private NeedForm buildForm(
            String ward,
            String itemName,
            String category,
            int quantityNeeded,
            Urgency urgency,
            LocalDate deadline
    ) {
        NeedForm form = new NeedForm();
        form.setWard(ward);
        form.setItemName(itemName);
        form.setCategory(category);
        form.setQuantityNeeded(quantityNeeded);
        form.setUnit("units");
        form.setUrgency(urgency);
        form.setDeadline(deadline);
        form.setDescription("Automated test ward need.");
        return form;
    }
}
