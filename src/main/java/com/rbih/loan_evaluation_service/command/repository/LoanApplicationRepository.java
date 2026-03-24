package com.rbih.loan_evaluation_service.command.repository;

import java.util.UUID;

import com.rbih.loan_evaluation_service.command.domain.LoanApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplicationEntity, UUID> {

}
