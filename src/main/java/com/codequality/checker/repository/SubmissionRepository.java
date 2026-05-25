package com.codequality.checker.repository;

import com.codequality.checker.model.Submission;
import com.codequality.checker.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByUserOrderBySubmittedAtDesc(User user);
    Optional<Submission> findByIdAndUser(Long id, User user);

    @Query("SELECT COUNT(s), COALESCE(AVG(s.qualityScore), 0.0), COALESCE(MAX(s.qualityScore), 0) FROM Submission s WHERE s.user = :user")
    Object[] getStatsByUser(@Param("user") User user);
}
