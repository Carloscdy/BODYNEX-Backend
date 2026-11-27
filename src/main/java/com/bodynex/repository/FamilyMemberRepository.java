package com.bodynex.repository;

import com.bodynex.entity.FamilyMember;
import com.bodynex.entity.enums.FamilyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FamilyMemberRepository extends JpaRepository<FamilyMember, Long> {
    List<FamilyMember> findByHeadUserIdOrderByIdDesc(Long headUserId);
    List<FamilyMember> findByMemberEmailAndStatus(String memberEmail, FamilyStatus status);
    List<FamilyMember> findByMemberUserIdAndStatus(Long memberUserId, FamilyStatus status);
    Optional<FamilyMember> findByIdAndMemberUserId(Long id, Long memberUserId);
    Optional<FamilyMember> findByIdAndHeadUserId(Long id, Long headUserId);
    Optional<FamilyMember> findByHeadUserIdAndMemberEmail(Long headUserId, String memberEmail);
}