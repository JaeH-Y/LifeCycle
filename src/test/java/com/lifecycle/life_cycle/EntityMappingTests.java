package com.lifecycle.life_cycle;

import com.lifecycle.life_cycle.item.entity.Item;
import com.lifecycle.life_cycle.item.entity.ItemCategory;
import com.lifecycle.life_cycle.member.entity.Authority;
import com.lifecycle.life_cycle.member.entity.Member;
import com.lifecycle.life_cycle.member.entity.MemberAuthority;
import com.lifecycle.life_cycle.member.entity.MemberProfile;
import com.lifecycle.life_cycle.member.entity.MemberProfileImage;
import com.lifecycle.life_cycle.member.entity.MemberShare;
import com.lifecycle.life_cycle.member.entity.MemberShareItem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class EntityMappingTests {

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsAndReloadsMemberItemAndSharingGraph() {
        Member owner = persist(Member.builder().username("owner").password("encoded-password").status("ACTIVE").build());
        Member grantee = persist(Member.builder().username("grantee").password("encoded-password").status("ACTIVE").build());
        MemberProfile profile = persist(MemberProfile.builder().member(owner).name("Owner").nickname("nickname").build());
        MemberProfileImage image = persist(MemberProfileImage.builder().memberProfile(profile)
                .path("/images/uuid.png").name("photo.png").uuidName("uuid.png").build());
        Authority authority = persist(Authority.builder().authorityName("ROLE_USER").build());
        MemberAuthority memberAuthority = persist(MemberAuthority.builder().member(owner).authority(authority).build());
        ItemCategory root = persist(ItemCategory.builder().categoryDepth(0L).categoryName("Electronics").build());
        ItemCategory child = persist(ItemCategory.builder().categoryDepth(1L).categoryName("Laptops").parent(root).build());
        Item item = persist(Item.builder().owner(owner).itemCategory(child).name("Laptop")
                .purchasePrice(1000000L).attributePath("/attributes/item.json").build());
        MemberShare share = persist(MemberShare.builder().owner(owner).grantee(grantee).build());
        MemberShareItem sharedItem = persist(MemberShareItem.builder().memberShare(share).item(item).build());
        entityManager.flush();
        entityManager.clear();

        MemberShareItem loaded = entityManager.find(MemberShareItem.class, sharedItem.getId());
        assertThat(loaded.getMemberShare().getOwner().getUsername()).isEqualTo("owner");
        assertThat(loaded.getMemberShare().getGrantee().getUsername()).isEqualTo("grantee");
        assertThat(loaded.getItem().getOwner().getId()).isEqualTo(owner.getId());
        assertThat(loaded.getItem().getItemCategory().getParent().getCategoryName()).isEqualTo("Electronics");
        assertThat(loaded.getCreatedAt()).isNotNull();
        assertThat(loaded.getItem().getModifiedAt()).isNotNull();
        assertThat(entityManager.find(MemberProfileImage.class, image.getId()).getMemberProfile().getMember().getId())
                .isEqualTo(owner.getId());

        MemberAuthority loadedAuthority = entityManager.find(MemberAuthority.class, memberAuthority.getId());
        assertThat(loadedAuthority.getAuthority().getAuthorityName()).isEqualTo("ROLE_USER");
        assertThat(loadedAuthority.getCreatedAt()).isNotNull();
        assertThat(loadedAuthority.getModifiedAt()).isNull();
        loadedAuthority.changeAuthority(persist(Authority.builder().authorityName("ROLE_ADMIN").build()));

        Member loadedOwner = entityManager.find(Member.class, owner.getId());
        var createdAt = loadedOwner.getCreatedAt();
        assertThat(loadedOwner.getPasswordChangedAt()).isNotNull();
        loadedOwner.changePassword("new-encoded-password");
        entityManager.flush();
        entityManager.clear();

        Member updatedOwner = entityManager.find(Member.class, owner.getId());
        assertThat(updatedOwner.getPassword()).isEqualTo("new-encoded-password");
        assertThat(updatedOwner.getCreatedAt()).isEqualTo(createdAt);
        assertThat(entityManager.find(MemberAuthority.class, memberAuthority.getId()).getModifiedAt()).isNotNull();
    }

    @Test
    void rejectsSecondProfileForSameMember() {
        Member member = persist(Member.builder().username("member").password("encoded-password").status("ACTIVE").build());
        persist(MemberProfile.builder().member(member).name("Name").nickname("first").build());
        entityManager.flush();

        assertThatThrownBy(() -> {
            persist(MemberProfile.builder().member(member).name("Name").nickname("second").build());
            entityManager.flush();
        }).isInstanceOf(PersistenceException.class);
    }

    private <T> T persist(T entity) {
        entityManager.persist(entity);
        return entity;
    }
}
