package com.taskmanager.service;

import com.taskmanager.dto.MemberDto;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.model.Member;
import com.taskmanager.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    // ── CREATE ────────────────────────────────────────────────────────────
    public MemberDto.Response createMember(MemberDto.Request request) {
        if (memberRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("A member with email '" + request.getEmail() + "' already exists");
        }
        Member member = Member.builder()
                .name(request.getName())
                .email(request.getEmail())
                .role(request.getRole())
                .build();
        return toResponse(memberRepository.save(member));
    }

    // ── READ ALL ──────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<MemberDto.Response> getAllMembers() {
        return memberRepository.findAll().stream().map(this::toResponse).toList();
    }

    // ── READ ONE ──────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public MemberDto.Response getMemberById(Long id) {
        return toResponse(findMember(id));
    }

    // ── UPDATE ────────────────────────────────────────────────────────────
    public MemberDto.Response updateMember(Long id, MemberDto.Request request) {
        Member member = findMember(id);

        // Email uniqueness check (only if changed)
        if (!member.getEmail().equalsIgnoreCase(request.getEmail())
                && memberRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email '" + request.getEmail() + "' is already in use");
        }

        member.setName(request.getName());
        member.setEmail(request.getEmail());
        member.setRole(request.getRole());
        return toResponse(memberRepository.save(member));
    }

    // ── DELETE ────────────────────────────────────────────────────────────
    public void deleteMember(Long id) {
        if (!memberRepository.existsById(id)) {
            throw new ResourceNotFoundException("Member", id);
        }
        memberRepository.deleteById(id);
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    public Member findMember(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member", id));
    }

    private MemberDto.Response toResponse(Member m) {
        MemberDto.Response r = new MemberDto.Response();
        r.setId(m.getId());
        r.setName(m.getName());
        r.setEmail(m.getEmail());
        r.setRole(m.getRole());
        r.setAssignedTasks(m.getTasks() != null ? m.getTasks().size() : 0);
        r.setCreatedAt(m.getCreatedAt());
        return r;
    }

    public MemberDto.Summary toSummary(Member m) {
        if (m == null) return null;
        MemberDto.Summary s = new MemberDto.Summary();
        s.setId(m.getId());
        s.setName(m.getName());
        s.setEmail(m.getEmail());
        s.setRole(m.getRole());
        return s;
    }
}
