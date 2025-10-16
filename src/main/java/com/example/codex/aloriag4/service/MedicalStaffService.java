package com.example.codex.aloriag4.service;

import com.example.codex.aloriag4.entity.MedicalStaffEntity;
import com.example.codex.aloriag4.entity.UserAccountEntity;
import com.example.codex.aloriag4.repository.MedicalStaffRepository;
import com.example.codex.aloriag4.repository.UserAccountRepository;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MedicalStaffService {

    @Autowired
    private MedicalStaffRepository repository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    // CREATE - Fixed version
    public MedicalStaffEntity addStaff(MedicalStaffEntity staff) {
        // If userAccount is provided with ID, link existing account
        if (staff.getUserAccount() != null && staff.getUserAccount().getAccountID() != null) {
            UserAccountEntity existingAccount = userAccountRepository.findById(staff.getUserAccount().getAccountID())
                    .orElseThrow(() -> new RuntimeException("UserAccount not found with ID: " + staff.getUserAccount().getAccountID()));
            
            staff.setUserAccount(existingAccount);
            // Don't set medicalStaff on existingAccount here to avoid circular reference during save
        }
        
        return repository.save(staff);
    }

    // CREATE - FIXED VERSION
    public MedicalStaffEntity addStaff(MedicalStaffEntity staff) {
        // If NO userAccount is provided, create fresh staff without links
        if (staff.getUserAccount() == null) {
            return repository.save(staff); // Save as completely new staff
        }
        
        // If userAccount IS provided, only then link to existing account
        if (staff.getUserAccount().getAccountID() != null) {
            UserAccountEntity existingAccount = userAccountRepository.findById(staff.getUserAccount().getAccountID())
                    .orElseThrow(() -> new RuntimeException("UserAccount not found with ID: " + staff.getUserAccount().getAccountID()));

            staff.setUserAccount(existingAccount);
        }

        return repository.save(staff);
    }
    // READ ALL
    public List<MedicalStaffEntity> getAllStaff() {
        return repository.findAll();
    }

    // READ ONE
    public Optional<MedicalStaffEntity> getStaffById(Long id) {
        return repository.findById(id);
    }

    // READ by Account ID
    public Optional<MedicalStaffEntity> getStaffByAccountId(Long accountId) {
        return repository.findByUserAccountAccountID(accountId);
    }

    // UPDATE
   // UPDATE - FIXED VERSION
public MedicalStaffEntity updateStaff(Long id, MedicalStaffEntity updatedStaff) {
    return repository.findById(id).map(staff -> {
        staff.setName(updatedStaff.getName());
        staff.setRole(updatedStaff.getRole()); // This updates medical staff role
        staff.setContactNo(updatedStaff.getContactNo());
        staff.setSpecialty(updatedStaff.getSpecialty());

        // ✅ Also update the linked UserAccount's role to keep them in sync
        if (staff.getUserAccount() != null) {
            UserAccountEntity userAccount = staff.getUserAccount();
            userAccount.setRole(updatedStaff.getRole()); // Sync the roles
            userAccountRepository.save(userAccount); // Save the account update
        }

        // Update linked account if provided (your existing code)
        if (updatedStaff.getUserAccount() != null && updatedStaff.getUserAccount().getAccountID() != null) {
            UserAccountEntity account = userAccountRepository.findById(updatedStaff.getUserAccount().getAccountID())
                    .orElseThrow(() -> new RuntimeException("UserAccount not found"));
            staff.setUserAccount(account);
        }

        return repository.save(staff);
    }).orElse(null);
    }
    // DELETE
   @Transactional
    public void deleteStaff(Long id) {
        try {
            MedicalStaffEntity staff = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medical staff not found"));
                
            // Handle the relationship
            if (staff.getUserAccount() != null) {
                // Break the circular reference
                staff.getUserAccount().setMedicalStaff(null);
                staff.setUserAccount(null);
            }
            
            repository.delete(staff);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete medical staff: " + e.getMessage());
        }
    }
}