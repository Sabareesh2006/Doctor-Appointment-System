package com.healthcare.repository;

import com.healthcare.model.Doctor;
import com.healthcare.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    
    Optional<Doctor> findByUser(User user);
    
    Optional<Doctor> findByUserId(Long userId);
    
    List<Doctor> findBySpecialty(String specialty);
    
    List<Doctor> findByAvailableTrue();
    
    List<Doctor> findBySpecialtyAndAvailableTrue(String specialty);
    
    Optional<Doctor> findByLicenseNumber(String licenseNumber);
    
    @Query("SELECT DISTINCT d.specialty FROM Doctor d WHERE d.available = true")
    List<String> findAllDistinctSpecialties();
    
    @Query("SELECT d FROM Doctor d WHERE d.available = true AND " +
           "(LOWER(d.specialty) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(d.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Doctor> searchDoctors(@Param("keyword") String keyword);
}
